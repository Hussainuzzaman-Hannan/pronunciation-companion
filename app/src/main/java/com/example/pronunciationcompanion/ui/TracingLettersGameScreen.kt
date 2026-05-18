package com.example.pronunciationcompanion.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.util.Locale
import androidx.compose.foundation.gestures.detectDragGestures
import kotlin.math.sqrt

// ─── Data ────────────────────────────────────────────────────────────────────

/** A single guide point on the letter path (normalised 0‥1 coordinates). */
data class GuidePoint(val x: Float, val y: Float)

/**
 * Returns a list of guide points that roughly follow the shape of [letter].
 * Coordinates are in the range [0, 1] so they scale to any canvas size.
 */
fun getLetterGuidePoints(letter: Char): List<GuidePoint> = when (letter.uppercaseChar()) {
    'A' -> listOf(
        GuidePoint(0.5f, 0.1f),
        GuidePoint(0.25f, 0.9f),
        GuidePoint(0.5f, 0.1f),
        GuidePoint(0.75f, 0.9f),
        GuidePoint(0.35f, 0.55f),
        GuidePoint(0.65f, 0.55f)
    )
    'B' -> listOf(
        GuidePoint(0.25f, 0.1f), GuidePoint(0.25f, 0.9f),
        GuidePoint(0.25f, 0.1f), GuidePoint(0.65f, 0.1f),
        GuidePoint(0.75f, 0.2f), GuidePoint(0.75f, 0.45f),
        GuidePoint(0.65f, 0.5f), GuidePoint(0.25f, 0.5f),
        GuidePoint(0.65f, 0.5f), GuidePoint(0.75f, 0.55f),
        GuidePoint(0.75f, 0.8f), GuidePoint(0.65f, 0.9f),
        GuidePoint(0.25f, 0.9f)
    )
    'C' -> listOf(
        GuidePoint(0.75f, 0.2f), GuidePoint(0.55f, 0.1f),
        GuidePoint(0.3f, 0.1f), GuidePoint(0.15f, 0.3f),
        GuidePoint(0.15f, 0.7f), GuidePoint(0.3f, 0.9f),
        GuidePoint(0.55f, 0.9f), GuidePoint(0.75f, 0.8f)
    )
    'D' -> listOf(
        GuidePoint(0.25f, 0.1f), GuidePoint(0.25f, 0.9f),
        GuidePoint(0.25f, 0.1f), GuidePoint(0.55f, 0.1f),
        GuidePoint(0.75f, 0.25f), GuidePoint(0.75f, 0.75f),
        GuidePoint(0.55f, 0.9f), GuidePoint(0.25f, 0.9f)
    )
    'E' -> listOf(
        GuidePoint(0.7f, 0.1f), GuidePoint(0.25f, 0.1f),
        GuidePoint(0.25f, 0.5f), GuidePoint(0.6f, 0.5f),
        GuidePoint(0.25f, 0.5f), GuidePoint(0.25f, 0.9f),
        GuidePoint(0.7f, 0.9f)
    )
    'F' -> listOf(
        GuidePoint(0.7f, 0.1f), GuidePoint(0.25f, 0.1f),
        GuidePoint(0.25f, 0.5f), GuidePoint(0.6f, 0.5f),
        GuidePoint(0.25f, 0.5f), GuidePoint(0.25f, 0.9f)
    )
    'G' -> listOf(
        GuidePoint(0.75f, 0.2f), GuidePoint(0.55f, 0.1f),
        GuidePoint(0.3f, 0.1f), GuidePoint(0.15f, 0.3f),
        GuidePoint(0.15f, 0.7f), GuidePoint(0.3f, 0.9f),
        GuidePoint(0.6f, 0.9f), GuidePoint(0.75f, 0.75f),
        GuidePoint(0.75f, 0.55f), GuidePoint(0.55f, 0.55f)
    )
    'H' -> listOf(
        GuidePoint(0.25f, 0.1f), GuidePoint(0.25f, 0.9f),
        GuidePoint(0.25f, 0.5f), GuidePoint(0.75f, 0.5f),
        GuidePoint(0.75f, 0.1f), GuidePoint(0.75f, 0.9f)
    )
    'I' -> listOf(
        GuidePoint(0.3f, 0.1f), GuidePoint(0.7f, 0.1f),
        GuidePoint(0.5f, 0.1f), GuidePoint(0.5f, 0.9f),
        GuidePoint(0.3f, 0.9f), GuidePoint(0.7f, 0.9f)
    )
    'J' -> listOf(
        GuidePoint(0.3f, 0.1f), GuidePoint(0.7f, 0.1f),
        GuidePoint(0.6f, 0.1f), GuidePoint(0.6f, 0.75f),
        GuidePoint(0.5f, 0.9f), GuidePoint(0.3f, 0.9f),
        GuidePoint(0.2f, 0.75f)
    )
    'K' -> listOf(
        GuidePoint(0.25f, 0.1f), GuidePoint(0.25f, 0.9f),
        GuidePoint(0.25f, 0.5f), GuidePoint(0.75f, 0.1f),
        GuidePoint(0.25f, 0.5f), GuidePoint(0.75f, 0.9f)
    )
    'L' -> listOf(
        GuidePoint(0.25f, 0.1f), GuidePoint(0.25f, 0.9f),
        GuidePoint(0.25f, 0.9f), GuidePoint(0.75f, 0.9f)
    )
    'M' -> listOf(
        GuidePoint(0.15f, 0.9f), GuidePoint(0.15f, 0.1f),
        GuidePoint(0.5f, 0.55f),
        GuidePoint(0.85f, 0.1f), GuidePoint(0.85f, 0.9f)
    )
    'N' -> listOf(
        GuidePoint(0.2f, 0.9f), GuidePoint(0.2f, 0.1f),
        GuidePoint(0.8f, 0.9f),
        GuidePoint(0.8f, 0.1f), GuidePoint(0.8f, 0.9f)
    )
    'O' -> listOf(
        GuidePoint(0.5f, 0.1f), GuidePoint(0.75f, 0.2f),
        GuidePoint(0.85f, 0.5f), GuidePoint(0.75f, 0.8f),
        GuidePoint(0.5f, 0.9f), GuidePoint(0.25f, 0.8f),
        GuidePoint(0.15f, 0.5f), GuidePoint(0.25f, 0.2f),
        GuidePoint(0.5f, 0.1f)
    )
    'P' -> listOf(
        GuidePoint(0.25f, 0.9f), GuidePoint(0.25f, 0.1f),
        GuidePoint(0.6f, 0.1f), GuidePoint(0.75f, 0.2f),
        GuidePoint(0.75f, 0.4f), GuidePoint(0.6f, 0.5f),
        GuidePoint(0.25f, 0.5f)
    )
    'Q' -> listOf(
        GuidePoint(0.5f, 0.1f), GuidePoint(0.75f, 0.2f),
        GuidePoint(0.85f, 0.5f), GuidePoint(0.75f, 0.8f),
        GuidePoint(0.5f, 0.9f), GuidePoint(0.25f, 0.8f),
        GuidePoint(0.15f, 0.5f), GuidePoint(0.25f, 0.2f),
        GuidePoint(0.5f, 0.1f),
        GuidePoint(0.55f, 0.65f), GuidePoint(0.8f, 0.9f)
    )
    'R' -> listOf(
        GuidePoint(0.25f, 0.9f), GuidePoint(0.25f, 0.1f),
        GuidePoint(0.6f, 0.1f), GuidePoint(0.75f, 0.2f),
        GuidePoint(0.75f, 0.4f), GuidePoint(0.6f, 0.5f),
        GuidePoint(0.25f, 0.5f),
        GuidePoint(0.5f, 0.5f), GuidePoint(0.75f, 0.9f)
    )
    'S' -> listOf(
        GuidePoint(0.75f, 0.15f), GuidePoint(0.5f, 0.1f),
        GuidePoint(0.25f, 0.2f), GuidePoint(0.25f, 0.45f),
        GuidePoint(0.5f, 0.5f), GuidePoint(0.75f, 0.55f),
        GuidePoint(0.75f, 0.8f), GuidePoint(0.5f, 0.9f),
        GuidePoint(0.25f, 0.85f)
    )
    'T' -> listOf(
        GuidePoint(0.15f, 0.1f), GuidePoint(0.85f, 0.1f),
        GuidePoint(0.5f, 0.1f), GuidePoint(0.5f, 0.9f)
    )
    'U' -> listOf(
        GuidePoint(0.2f, 0.1f), GuidePoint(0.2f, 0.75f),
        GuidePoint(0.35f, 0.9f), GuidePoint(0.65f, 0.9f),
        GuidePoint(0.8f, 0.75f), GuidePoint(0.8f, 0.1f)
    )
    'V' -> listOf(
        GuidePoint(0.15f, 0.1f), GuidePoint(0.5f, 0.9f),
        GuidePoint(0.85f, 0.1f)
    )
    'W' -> listOf(
        GuidePoint(0.1f, 0.1f), GuidePoint(0.25f, 0.9f),
        GuidePoint(0.5f, 0.5f),
        GuidePoint(0.75f, 0.9f), GuidePoint(0.9f, 0.1f)
    )
    'X' -> listOf(
        GuidePoint(0.2f, 0.1f), GuidePoint(0.8f, 0.9f),
        GuidePoint(0.5f, 0.5f),
        GuidePoint(0.8f, 0.1f), GuidePoint(0.2f, 0.9f)
    )
    'Y' -> listOf(
        GuidePoint(0.2f, 0.1f), GuidePoint(0.5f, 0.5f),
        GuidePoint(0.8f, 0.1f),
        GuidePoint(0.5f, 0.5f), GuidePoint(0.5f, 0.9f)
    )
    'Z' -> listOf(
        GuidePoint(0.2f, 0.1f), GuidePoint(0.8f, 0.1f),
        GuidePoint(0.2f, 0.9f), GuidePoint(0.8f, 0.9f)
    )
    else -> listOf(GuidePoint(0.5f, 0.5f))
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

private fun distance(a: Offset, b: Offset): Float {
    val dx = a.x - b.x
    val dy = a.y - b.y
    return sqrt(dx * dx + dy * dy)
}

/**
 * Checks whether every guide point for [letter] has been touched closely
 * enough by at least one point in [touchedPoints].
 *
 * @param hitRadius  The pixel radius within which a touch counts as "hitting" a guide point.
 */
fun isLetterTraced(
    letter: Char,
    touchedPoints: List<Offset>,
    canvasWidth: Float,
    canvasHeight: Float,
    hitRadius: Float = 60f
): Boolean {
    val guides = getLetterGuidePoints(letter)
    return guides.all { gp ->
        val target = Offset(gp.x * canvasWidth, gp.y * canvasHeight)
        touchedPoints.any { distance(it, target) < hitRadius }
    }
}

// ─── Screen ──────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TracingLettersGameScreen(navController: NavController) {
    val context = LocalContext.current

    // TTS
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) engine?.setLanguage(Locale.US)
        }
        engine
    }
    DisposableEffect(Unit) { onDispose { tts?.stop(); tts?.shutdown() } }

    val alphabet = ('A'..'Z').toList()
    var currentIndex by remember { mutableStateOf(0) }
    val currentLetter = alphabet[currentIndex]

    // Drawing state
    var drawnPaths by remember { mutableStateOf(listOf<List<Offset>>()) }
    var currentPath by remember { mutableStateOf(listOf<Offset>()) }
    var allTouched by remember { mutableStateOf(listOf<Offset>()) }

    // Canvas size (captured during draw)
    var canvasSize by remember { mutableStateOf(Offset(1f, 1f)) }

    // Completion state
    var isCompleted by remember { mutableStateOf(false) }
    var showStar by remember { mutableStateOf(false) }
    val starScale by animateFloatAsState(
        targetValue = if (showStar) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    // Pastel colour per letter
    val pastelColors = listOf(
        Color(0xFFF8BBD0), Color(0xFFB3E5FC), Color(0xFFC8E6C9),
        Color(0xFFD1C4E9), Color(0xFFFFF9C4), Color(0xFFFFE0B2),
        Color(0xFFF0F4C3), Color(0xFFD7CCC8)
    )
    val bgColor = pastelColors[currentIndex % pastelColors.size]

    // Speak letter on first show and when letter changes
    LaunchedEffect(currentLetter) {
        tts?.speak(currentLetter.toString(), TextToSpeech.QUEUE_FLUSH, null, null)
        // Reset state
        drawnPaths = listOf()
        currentPath = listOf()
        allTouched = listOf()
        isCompleted = false
        showStar = false
    }

    fun resetCanvas() {
        drawnPaths = listOf()
        currentPath = listOf()
        allTouched = listOf()
        isCompleted = false
        showStar = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tracing Letters", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor.copy(alpha = 0.8f)
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor.copy(alpha = 0.3f))
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── Letter indicator row ──────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Prev button
                IconButton(
                    onClick = {
                        if (currentIndex > 0) currentIndex--
                    },
                    enabled = currentIndex > 0
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous",
                        tint = if (currentIndex > 0) MaterialTheme.colorScheme.primary
                        else Color.Gray
                    )
                }

                // Letter badge
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier.size(90.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = currentLetter.toString(),
                            fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF37474F)
                        )
                    }
                }

                // Next button
                IconButton(
                    onClick = {
                        if (currentIndex < alphabet.lastIndex) currentIndex++
                    },
                    enabled = currentIndex < alphabet.lastIndex
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next",
                        tint = if (currentIndex < alphabet.lastIndex) MaterialTheme.colorScheme.primary
                        else Color.Gray
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Progress indicator
            Text(
                text = "Letter ${currentIndex + 1} of ${alphabet.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(Modifier.height(8.dp))

            // ── Instruction ───────────────────────────────────────────────
            Text(
                text = if (isCompleted) "🎉 Well done! Great tracing!" else "Trace the letter '$currentLetter' with your finger",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (isCompleted) Color(0xFF2E7D32) else Color(0xFF37474F)
            )

            Spacer(Modifier.height(12.dp))

            // ── Canvas ────────────────────────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(currentLetter) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        if (!isCompleted) {
                                            currentPath = listOf(offset)
                                            allTouched = allTouched + offset
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        if (!isCompleted) {
                                            val pos = change.position
                                            currentPath = currentPath + pos
                                            allTouched = allTouched + pos

                                            // Check completion
                                            val traced = isLetterTraced(
                                                currentLetter,
                                                allTouched,
                                                canvasSize.x,
                                                canvasSize.y
                                            )
                                            if (traced) {
                                                isCompleted = true
                                                showStar = true
                                                tts?.speak(
                                                    "Great job! ${currentLetter}",
                                                    TextToSpeech.QUEUE_FLUSH, null, null
                                                )
                                                drawnPaths = drawnPaths + listOf(currentPath)
                                                currentPath = listOf()
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        if (!isCompleted && currentPath.isNotEmpty()) {
                                            drawnPaths = drawnPaths + listOf(currentPath)
                                            currentPath = listOf()
                                        }
                                    }
                                )
                            }
                    ) {
                        canvasSize = Offset(size.width, size.height)

                        // Draw guide dots
                        val guides = getLetterGuidePoints(currentLetter)
                        guides.forEach { gp ->
                            val cx = gp.x * size.width
                            val cy = gp.y * size.height
                            val touched = allTouched.any {
                                distance(it, Offset(cx, cy)) < 60f
                            }
                            drawCircle(
                                color = if (touched) Color(0xFF4CAF50) else Color(0xFFBBDEFB),
                                radius = 22f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = if (touched) Color(0xFF1B5E20) else Color(0xFF1565C0),
                                radius = 22f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 3f)
                            )
                        }

                        // Draw guide path (dashed look using short segments)
                        if (guides.size > 1) {
                            for (i in 0 until guides.size - 1) {
                                val from = Offset(guides[i].x * size.width, guides[i].y * size.height)
                                val to = Offset(guides[i + 1].x * size.width, guides[i + 1].y * size.height)
                                drawLine(
                                    color = Color(0xFFB3E5FC),
                                    start = from,
                                    end = to,
                                    strokeWidth = 6f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f)
                                )
                            }
                        }

                        // Draw completed paths
                        val drawColor = if (isCompleted) Color(0xFF4CAF50) else Color(0xFF1976D2)
                        drawnPaths.forEach { path ->
                            drawUserPath(path, drawColor)
                        }
                        // Draw current path
                        drawUserPath(currentPath, drawColor)
                    }

                    // Completion star overlay
                    if (showStar) {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "⭐",
                                fontSize = (80 * starScale).sp,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = starScale
                                    scaleY = starScale
                                    alpha = starScale
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Bottom buttons ────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Listen button
                Button(
                    onClick = {
                        tts?.speak(currentLetter.toString(), TextToSpeech.QUEUE_FLUSH, null, null)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Listen")
                }

                // Clear button
                Button(
                    onClick = { resetCanvas() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Clear", modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Clear")
                }

                // Next letter button (always visible, green when completed)
                if (currentIndex < alphabet.lastIndex) {
                    Button(
                        onClick = { currentIndex++ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) Color(0xFF4CAF50) else Color(0xFF607D8B)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(if (isCompleted) "Next ➜" else "Skip")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next", modifier = Modifier.size(18.dp))
                    }
                } else if (isCompleted) {
                    Button(
                        onClick = { navController.popBackStack() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Finish 🎓")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ─── Draw helper ─────────────────────────────────────────────────────────────

private fun DrawScope.drawUserPath(points: List<Offset>, color: Color) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = 18f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}