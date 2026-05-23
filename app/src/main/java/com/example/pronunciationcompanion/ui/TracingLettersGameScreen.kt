package com.example.pronunciationcompanion.ui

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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.util.Locale
import androidx.compose.foundation.gestures.detectDragGestures
import kotlin.math.*

// ─── Data ─────────────────────────────────────────────────────────────────────

/**
 * A single stroke = an ordered list of guide points (normalised 0‥1).
 * Each stroke must be traced roughly in order from first to last point.
 */
data class LetterStroke(val points: List<Offset>)

/** Returns the strokes for [letter], each with dense ordered waypoints. */
fun getLetterStrokes(letter: Char): List<LetterStroke> = when (letter.uppercaseChar()) {

    'A' -> listOf(
        // Left leg: bottom-left → apex
        LetterStroke(listOf(Offset(.25f,.90f), Offset(.30f,.75f), Offset(.35f,.60f), Offset(.40f,.45f), Offset(.45f,.30f), Offset(.50f,.10f))),
        // Right leg: apex → bottom-right
        LetterStroke(listOf(Offset(.50f,.10f), Offset(.55f,.30f), Offset(.60f,.45f), Offset(.65f,.60f), Offset(.70f,.75f), Offset(.75f,.90f))),
        // Cross-bar
        LetterStroke(listOf(Offset(.33f,.58f), Offset(.42f,.58f), Offset(.50f,.58f), Offset(.58f,.58f), Offset(.67f,.58f)))
    )

    'B' -> listOf(
        // Vertical spine: top → bottom
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.28f,.25f), Offset(.28f,.40f), Offset(.28f,.55f), Offset(.28f,.70f), Offset(.28f,.90f))),
        // Top bump: spine-top → right → mid
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.45f,.10f), Offset(.62f,.15f), Offset(.70f,.25f), Offset(.70f,.38f), Offset(.62f,.47f), Offset(.45f,.50f), Offset(.28f,.50f))),
        // Bottom bump: mid → right → spine-bottom
        LetterStroke(listOf(Offset(.28f,.50f), Offset(.48f,.50f), Offset(.66f,.50f), Offset(.76f,.58f), Offset(.76f,.72f), Offset(.66f,.85f), Offset(.48f,.90f), Offset(.28f,.90f)))
    )

    'C' -> listOf(
        LetterStroke(listOf(
            Offset(.75f,.22f), Offset(.65f,.12f), Offset(.52f,.10f), Offset(.38f,.12f),
            Offset(.26f,.22f), Offset(.18f,.35f), Offset(.16f,.50f), Offset(.18f,.65f),
            Offset(.26f,.78f), Offset(.38f,.88f), Offset(.52f,.90f), Offset(.65f,.88f), Offset(.75f,.78f)
        ))
    )

    'D' -> listOf(
        // Vertical spine
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.28f,.30f), Offset(.28f,.50f), Offset(.28f,.70f), Offset(.28f,.90f))),
        // Curve: top → bulge → bottom
        LetterStroke(listOf(
            Offset(.28f,.10f), Offset(.42f,.10f), Offset(.56f,.14f),
            Offset(.68f,.24f), Offset(.74f,.36f), Offset(.76f,.50f),
            Offset(.74f,.64f), Offset(.68f,.76f), Offset(.56f,.86f),
            Offset(.42f,.90f), Offset(.28f,.90f)
        ))
    )

    'E' -> listOf(
        // Spine: top → bottom
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.28f,.28f), Offset(.28f,.50f), Offset(.28f,.72f), Offset(.28f,.90f))),
        // Top bar
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.40f,.10f), Offset(.52f,.10f), Offset(.64f,.10f), Offset(.72f,.10f))),
        // Mid bar
        LetterStroke(listOf(Offset(.28f,.50f), Offset(.40f,.50f), Offset(.52f,.50f), Offset(.62f,.50f))),
        // Bottom bar
        LetterStroke(listOf(Offset(.28f,.90f), Offset(.40f,.90f), Offset(.52f,.90f), Offset(.64f,.90f), Offset(.72f,.90f)))
    )

    'F' -> listOf(
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.28f,.28f), Offset(.28f,.50f), Offset(.28f,.72f), Offset(.28f,.90f))),
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.42f,.10f), Offset(.55f,.10f), Offset(.68f,.10f), Offset(.72f,.10f))),
        LetterStroke(listOf(Offset(.28f,.50f), Offset(.40f,.50f), Offset(.52f,.50f), Offset(.62f,.50f)))
    )

    'G' -> listOf(
        LetterStroke(listOf(
            Offset(.75f,.22f), Offset(.64f,.12f), Offset(.50f,.10f), Offset(.36f,.12f),
            Offset(.24f,.22f), Offset(.16f,.36f), Offset(.15f,.50f), Offset(.16f,.64f),
            Offset(.24f,.78f), Offset(.36f,.88f), Offset(.50f,.90f), Offset(.64f,.88f),
            Offset(.74f,.78f), Offset(.76f,.66f), Offset(.76f,.54f)
        )),
        LetterStroke(listOf(Offset(.76f,.54f), Offset(.65f,.54f), Offset(.55f,.54f)))
    )

    'H' -> listOf(
        LetterStroke(listOf(Offset(.24f,.10f), Offset(.24f,.28f), Offset(.24f,.50f), Offset(.24f,.72f), Offset(.24f,.90f))),
        LetterStroke(listOf(Offset(.24f,.50f), Offset(.36f,.50f), Offset(.50f,.50f), Offset(.64f,.50f), Offset(.76f,.50f))),
        LetterStroke(listOf(Offset(.76f,.10f), Offset(.76f,.28f), Offset(.76f,.50f), Offset(.76f,.72f), Offset(.76f,.90f)))
    )

    'I' -> listOf(
        LetterStroke(listOf(Offset(.36f,.10f), Offset(.46f,.10f), Offset(.50f,.10f), Offset(.54f,.10f), Offset(.64f,.10f))),
        LetterStroke(listOf(Offset(.50f,.10f), Offset(.50f,.28f), Offset(.50f,.50f), Offset(.50f,.72f), Offset(.50f,.90f))),
        LetterStroke(listOf(Offset(.36f,.90f), Offset(.46f,.90f), Offset(.50f,.90f), Offset(.54f,.90f), Offset(.64f,.90f)))
    )

    'J' -> listOf(
        LetterStroke(listOf(Offset(.40f,.10f), Offset(.50f,.10f), Offset(.60f,.10f), Offset(.68f,.10f))),
        LetterStroke(listOf(
            Offset(.60f,.10f), Offset(.60f,.28f), Offset(.60f,.50f), Offset(.60f,.70f),
            Offset(.58f,.80f), Offset(.50f,.88f), Offset(.40f,.90f), Offset(.30f,.86f), Offset(.24f,.76f)
        ))
    )

    'K' -> listOf(
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.28f,.28f), Offset(.28f,.50f), Offset(.28f,.72f), Offset(.28f,.90f))),
        LetterStroke(listOf(Offset(.72f,.10f), Offset(.62f,.20f), Offset(.52f,.32f), Offset(.44f,.42f), Offset(.28f,.50f))),
        LetterStroke(listOf(Offset(.28f,.50f), Offset(.44f,.60f), Offset(.54f,.70f), Offset(.62f,.80f), Offset(.72f,.90f)))
    )

    'L' -> listOf(
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.28f,.28f), Offset(.28f,.50f), Offset(.28f,.70f), Offset(.28f,.90f))),
        LetterStroke(listOf(Offset(.28f,.90f), Offset(.40f,.90f), Offset(.52f,.90f), Offset(.64f,.90f), Offset(.72f,.90f)))
    )

    'M' -> listOf(
        LetterStroke(listOf(Offset(.16f,.90f), Offset(.16f,.70f), Offset(.16f,.50f), Offset(.16f,.28f), Offset(.16f,.10f))),
        LetterStroke(listOf(Offset(.16f,.10f), Offset(.26f,.24f), Offset(.36f,.38f), Offset(.44f,.50f), Offset(.50f,.58f))),
        LetterStroke(listOf(Offset(.50f,.58f), Offset(.56f,.50f), Offset(.64f,.38f), Offset(.74f,.24f), Offset(.84f,.10f))),
        LetterStroke(listOf(Offset(.84f,.10f), Offset(.84f,.28f), Offset(.84f,.50f), Offset(.84f,.70f), Offset(.84f,.90f)))
    )

    'N' -> listOf(
        LetterStroke(listOf(Offset(.22f,.90f), Offset(.22f,.70f), Offset(.22f,.50f), Offset(.22f,.28f), Offset(.22f,.10f))),
        LetterStroke(listOf(Offset(.22f,.10f), Offset(.32f,.24f), Offset(.44f,.40f), Offset(.56f,.56f), Offset(.66f,.72f), Offset(.78f,.90f))),
        LetterStroke(listOf(Offset(.78f,.90f), Offset(.78f,.70f), Offset(.78f,.50f), Offset(.78f,.28f), Offset(.78f,.10f)))
    )

    'O' -> listOf(
        LetterStroke(listOf(
            Offset(.50f,.10f), Offset(.64f,.12f), Offset(.74f,.22f), Offset(.80f,.36f),
            Offset(.82f,.50f), Offset(.80f,.64f), Offset(.74f,.78f), Offset(.64f,.88f),
            Offset(.50f,.90f), Offset(.36f,.88f), Offset(.26f,.78f), Offset(.20f,.64f),
            Offset(.18f,.50f), Offset(.20f,.36f), Offset(.26f,.22f), Offset(.36f,.12f), Offset(.50f,.10f)
        ))
    )

    'P' -> listOf(
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.28f,.28f), Offset(.28f,.50f), Offset(.28f,.70f), Offset(.28f,.90f))),
        LetterStroke(listOf(
            Offset(.28f,.10f), Offset(.44f,.10f), Offset(.58f,.14f),
            Offset(.68f,.24f), Offset(.70f,.36f), Offset(.68f,.46f),
            Offset(.58f,.52f), Offset(.44f,.54f), Offset(.28f,.54f)
        ))
    )

    'Q' -> listOf(
        LetterStroke(listOf(
            Offset(.50f,.10f), Offset(.64f,.12f), Offset(.74f,.22f), Offset(.80f,.36f),
            Offset(.82f,.50f), Offset(.80f,.64f), Offset(.74f,.78f), Offset(.64f,.88f),
            Offset(.50f,.90f), Offset(.36f,.88f), Offset(.26f,.78f), Offset(.20f,.64f),
            Offset(.18f,.50f), Offset(.20f,.36f), Offset(.26f,.22f), Offset(.36f,.12f), Offset(.50f,.10f)
        )),
        LetterStroke(listOf(Offset(.58f,.70f), Offset(.66f,.80f), Offset(.74f,.88f), Offset(.80f,.94f)))
    )

    'R' -> listOf(
        LetterStroke(listOf(Offset(.28f,.10f), Offset(.28f,.28f), Offset(.28f,.50f), Offset(.28f,.70f), Offset(.28f,.90f))),
        LetterStroke(listOf(
            Offset(.28f,.10f), Offset(.44f,.10f), Offset(.58f,.14f),
            Offset(.68f,.24f), Offset(.70f,.36f), Offset(.68f,.46f),
            Offset(.58f,.52f), Offset(.44f,.54f), Offset(.28f,.54f)
        )),
        LetterStroke(listOf(Offset(.44f,.54f), Offset(.54f,.64f), Offset(.62f,.74f), Offset(.70f,.84f), Offset(.76f,.90f)))
    )

    'S' -> listOf(
        LetterStroke(listOf(
            Offset(.74f,.18f), Offset(.64f,.10f), Offset(.50f,.10f),
            Offset(.36f,.12f), Offset(.26f,.22f), Offset(.26f,.36f),
            Offset(.34f,.46f), Offset(.50f,.50f), Offset(.66f,.54f),
            Offset(.74f,.64f), Offset(.74f,.78f), Offset(.64f,.88f),
            Offset(.50f,.90f), Offset(.36f,.88f), Offset(.26f,.82f)
        ))
    )

    'T' -> listOf(
        LetterStroke(listOf(Offset(.18f,.10f), Offset(.30f,.10f), Offset(.44f,.10f), Offset(.50f,.10f), Offset(.56f,.10f), Offset(.70f,.10f), Offset(.82f,.10f))),
        LetterStroke(listOf(Offset(.50f,.10f), Offset(.50f,.28f), Offset(.50f,.50f), Offset(.50f,.70f), Offset(.50f,.90f)))
    )

    'U' -> listOf(
        LetterStroke(listOf(
            Offset(.24f,.10f), Offset(.24f,.28f), Offset(.24f,.50f), Offset(.24f,.68f),
            Offset(.26f,.78f), Offset(.34f,.88f), Offset(.44f,.92f),
            Offset(.56f,.92f), Offset(.66f,.88f), Offset(.74f,.78f),
            Offset(.76f,.68f), Offset(.76f,.50f), Offset(.76f,.28f), Offset(.76f,.10f)
        ))
    )

    'V' -> listOf(
        LetterStroke(listOf(Offset(.18f,.10f), Offset(.26f,.28f), Offset(.34f,.48f), Offset(.42f,.68f), Offset(.50f,.90f))),
        LetterStroke(listOf(Offset(.50f,.90f), Offset(.58f,.68f), Offset(.66f,.48f), Offset(.74f,.28f), Offset(.82f,.10f)))
    )

    'W' -> listOf(
        LetterStroke(listOf(Offset(.12f,.10f), Offset(.18f,.30f), Offset(.22f,.52f), Offset(.26f,.72f), Offset(.30f,.90f))),
        LetterStroke(listOf(Offset(.30f,.90f), Offset(.36f,.72f), Offset(.42f,.54f), Offset(.50f,.40f))),
        LetterStroke(listOf(Offset(.50f,.40f), Offset(.58f,.54f), Offset(.64f,.72f), Offset(.70f,.90f))),
        LetterStroke(listOf(Offset(.70f,.90f), Offset(.74f,.72f), Offset(.78f,.52f), Offset(.82f,.30f), Offset(.88f,.10f)))
    )

    'X' -> listOf(
        LetterStroke(listOf(Offset(.20f,.10f), Offset(.30f,.22f), Offset(.40f,.36f), Offset(.50f,.50f), Offset(.60f,.64f), Offset(.70f,.78f), Offset(.80f,.90f))),
        LetterStroke(listOf(Offset(.80f,.10f), Offset(.70f,.22f), Offset(.60f,.36f), Offset(.50f,.50f), Offset(.40f,.64f), Offset(.30f,.78f), Offset(.20f,.90f)))
    )

    'Y' -> listOf(
        LetterStroke(listOf(Offset(.20f,.10f), Offset(.28f,.22f), Offset(.36f,.34f), Offset(.44f,.44f), Offset(.50f,.52f))),
        LetterStroke(listOf(Offset(.80f,.10f), Offset(.72f,.22f), Offset(.64f,.34f), Offset(.56f,.44f), Offset(.50f,.52f))),
        LetterStroke(listOf(Offset(.50f,.52f), Offset(.50f,.64f), Offset(.50f,.76f), Offset(.50f,.90f)))
    )

    'Z' -> listOf(
        LetterStroke(listOf(Offset(.22f,.10f), Offset(.36f,.10f), Offset(.50f,.10f), Offset(.64f,.10f), Offset(.78f,.10f))),
        LetterStroke(listOf(Offset(.78f,.10f), Offset(.68f,.22f), Offset(.58f,.36f), Offset(.50f,.50f), Offset(.42f,.64f), Offset(.32f,.78f), Offset(.22f,.90f))),
        LetterStroke(listOf(Offset(.22f,.90f), Offset(.36f,.90f), Offset(.50f,.90f), Offset(.64f,.90f), Offset(.78f,.90f)))
    )

    else -> listOf(LetterStroke(listOf(Offset(.50f,.10f), Offset(.50f,.90f))))
}

// ─── Validation helpers ────────────────────────────────────────────────────────

/** Returns true if [pt] is within [radius] of [target] (both in canvas px). */
private fun near(pt: Offset, target: Offset, radius: Float) =
    (pt.x - target.x).pow(2) + (pt.y - target.y).pow(2) <= radius.pow(2)

/**
 * Checks whether [touchedPoints] cover all waypoints of [stroke] in approximate
 * order (each waypoint must be touched after the previous one).
 *
 * Additionally enforces that the user's path stays near the stroke —
 * more than [maxStrayRatio] of touches far from ANY guide point = invalid.
 */
fun isStrokeTraced(
    stroke: LetterStroke,
    touchedPoints: List<Offset>,
    cw: Float,
    ch: Float,
    hitRadius: Float = 58f,
    maxStrayRatio: Float = 0.55f   // allow up to 55 % stray touches
): Boolean {
    if (touchedPoints.isEmpty()) return false

    // Scale guide points to canvas px
    val guidePx = stroke.points.map { Offset(it.x * cw, it.y * ch) }

    // 1. Each guide point must be covered (order-aware)
    var guideIdx = 0
    for (pt in touchedPoints) {
        if (guideIdx >= guidePx.size) break
        if (near(pt, guidePx[guideIdx], hitRadius)) guideIdx++
    }
    if (guideIdx < guidePx.size) return false   // some guide points not reached

    // 2. Stray check — most touches should be near at least one guide point
    val strayCount = touchedPoints.count { pt ->
        guidePx.none { g -> near(pt, g, hitRadius * 1.6f) }
    }
    val strayRatio = strayCount.toFloat() / touchedPoints.size
    return strayRatio <= maxStrayRatio
}

// ─── Arrow drawing helper ─────────────────────────────────────────────────────

private fun DrawScope.drawArrow(from: Offset, to: Offset, color: Color, strokeW: Float = 6f) {
    drawLine(color, from, to, strokeW, cap = StrokeCap.Round)
    val angle = atan2((to.y - from.y).toDouble(), (to.x - from.x).toDouble())
    val arrowLen = 22f
    val spread   = 0.42f  // radians
    val tip1 = Offset(
        (to.x - arrowLen * cos(angle - spread)).toFloat(),
        (to.y - arrowLen * sin(angle - spread)).toFloat()
    )
    val tip2 = Offset(
        (to.x - arrowLen * cos(angle + spread)).toFloat(),
        (to.y - arrowLen * sin(angle + spread)).toFloat()
    )
    drawLine(color, to, tip1, strokeW, cap = StrokeCap.Round)
    drawLine(color, to, tip2, strokeW, cap = StrokeCap.Round)
}

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TracingLettersGameScreen(navController: NavController) {
    val context = LocalContext.current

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
    val strokes = remember(currentLetter) { getLetterStrokes(currentLetter) }

    // Per-stroke drawn points
    var currentStrokeIdx by remember { mutableStateOf(0) }      // which stroke user is on
    var strokeTouches   by remember { mutableStateOf(listOf<Offset>()) } // touches for current stroke
    var completedStrokes by remember { mutableStateOf(setOf<Int>()) }    // indices of done strokes
    var drawnPaths      by remember { mutableStateOf(listOf<List<Offset>>()) }  // rendered lines
    var currentPath     by remember { mutableStateOf(listOf<Offset>()) }

    var canvasW by remember { mutableStateOf(1f) }
    var canvasH by remember { mutableStateOf(1f) }

    var isCompleted by remember { mutableStateOf(false) }
    val starScale by animateFloatAsState(
        targetValue = if (isCompleted) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "star"
    )

    val pastelColors = listOf(
        Color(0xFFF8BBD0), Color(0xFFB3E5FC), Color(0xFFC8E6C9),
        Color(0xFFD1C4E9), Color(0xFFFFF9C4), Color(0xFFFFE0B2)
    )
    val bgColor = pastelColors[currentIndex % pastelColors.size]

    fun resetState() {
        currentStrokeIdx = 0
        strokeTouches    = listOf()
        completedStrokes = setOf()
        drawnPaths       = listOf()
        currentPath      = listOf()
        isCompleted      = false
    }

    LaunchedEffect(currentLetter) {
        tts?.speak(currentLetter.toString(), TextToSpeech.QUEUE_FLUSH, null, null)
        resetState()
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
                    containerColor = bgColor.copy(alpha = 0.85f)
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor.copy(alpha = 0.25f))
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Letter nav row ────────────────────────────────────────────────
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { if (currentIndex > 0) currentIndex-- }, enabled = currentIndex > 0) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Prev",
                        tint = if (currentIndex > 0) MaterialTheme.colorScheme.primary else Color.Gray)
                }
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier.size(88.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(currentLetter.toString(), fontSize = 50.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF37474F))
                    }
                }
                IconButton(onClick = { if (currentIndex < alphabet.lastIndex) currentIndex++ }, enabled = currentIndex < alphabet.lastIndex) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next",
                        tint = if (currentIndex < alphabet.lastIndex) MaterialTheme.colorScheme.primary else Color.Gray)
                }
            }

            Text(
                "Letter ${currentIndex + 1} of ${alphabet.size}",
                style = MaterialTheme.typography.bodySmall, color = Color.Gray
            )
            Spacer(Modifier.height(6.dp))

            // Stroke progress indicator
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                strokes.forEachIndexed { i, _ ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = when {
                                    i in completedStrokes -> Color(0xFF4CAF50)
                                    i == currentStrokeIdx -> MaterialTheme.colorScheme.primary
                                    else -> Color.LightGray
                                },
                                shape = CircleShape
                            )
                    )
                }
            }
            Spacer(Modifier.height(4.dp))

            // Instruction
            Text(
                text = when {
                    isCompleted -> "🎉 Excellent! All strokes done!"
                    strokes.size > 1 -> "Trace stroke ${currentStrokeIdx + 1} of ${strokes.size} — follow the arrows"
                    else -> "Trace the letter '$currentLetter' — follow the arrows"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (isCompleted) Color(0xFF2E7D32) else Color(0xFF37474F)
            )
            Spacer(Modifier.height(10.dp))

            // ── Canvas ────────────────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(currentLetter, currentStrokeIdx) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        if (!isCompleted) {
                                            currentPath = listOf(offset)
                                            strokeTouches = listOf(offset)
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        if (!isCompleted) {
                                            val pos = change.position
                                            currentPath = currentPath + pos
                                            strokeTouches = strokeTouches + pos
                                        }
                                    },
                                    onDragEnd = {
                                        if (!isCompleted && currentPath.isNotEmpty()) {
                                            // Save drawn path for rendering
                                            drawnPaths = drawnPaths + listOf(currentPath)
                                            currentPath = listOf()

                                            // Check current stroke
                                            val stroke = strokes[currentStrokeIdx]
                                            val ok = isStrokeTraced(stroke, strokeTouches, canvasW, canvasH)
                                            if (ok) {
                                                completedStrokes = completedStrokes + currentStrokeIdx
                                                if (completedStrokes.size == strokes.size) {
                                                    isCompleted = true
                                                    tts?.speak("Great job! ${currentLetter}", TextToSpeech.QUEUE_FLUSH, null, null)
                                                } else {
                                                    // advance to next stroke
                                                    currentStrokeIdx = (currentStrokeIdx + 1).coerceAtMost(strokes.lastIndex)
                                                    strokeTouches = listOf()
                                                }
                                            } else {
                                                // Wrong path — clear only the last drawn segment, keep touches
                                                strokeTouches = listOf()
                                            }
                                        }
                                    }
                                )
                            }
                    ) {
                        canvasW = size.width
                        canvasH = size.height

                        // ── Draw guide strokes with arrows ────────────────────
                        strokes.forEachIndexed { si, stroke ->
                            val guidePx = stroke.points.map { Offset(it.x * canvasW, it.y * canvasH) }
                            val isDone    = si in completedStrokes
                            val isCurrent = si == currentStrokeIdx && !isCompleted

                            // Dashed guide path
                            if (guidePx.size >= 2) {
                                val path = Path().apply {
                                    moveTo(guidePx.first().x, guidePx.first().y)
                                    for (p in guidePx.drop(1)) lineTo(p.x, p.y)
                                }
                                drawPath(
                                    path = path,
                                    color = when {
                                        isDone    -> Color(0xFF4CAF50).copy(alpha = 0.6f)
                                        isCurrent -> Color(0xFF1976D2).copy(alpha = 0.55f)
                                        else      -> Color(0xFFB0BEC5)
                                    },
                                    style = Stroke(
                                        width = if (isCurrent) 10f else 7f,
                                        pathEffect = PathEffect.dashPathEffect(
                                            if (isCurrent) floatArrayOf(22f, 12f)
                                            else floatArrayOf(14f, 10f), 0f
                                        )
                                    )
                                )
                            }

                            // START dot (larger, numbered)
                            val startPt = guidePx.first()
                            drawCircle(
                                color = if (isDone) Color(0xFF4CAF50) else if (isCurrent) Color(0xFF1565C0) else Color(0xFF90A4AE),
                                radius = if (isCurrent) 20f else 14f,
                                center = startPt
                            )
                            // Stroke number inside start dot
                            val numPaint = android.graphics.Paint().apply {
                                color = android.graphics.Color.WHITE
                                textSize = if (isCurrent) 26f else 18f
                                textAlign = android.graphics.Paint.Align.CENTER
                                isAntiAlias = true
                                typeface = android.graphics.Typeface.DEFAULT_BOLD
                            }
                            drawContext.canvas.nativeCanvas.drawText(
                                "${si + 1}",
                                startPt.x,
                                startPt.y + numPaint.textSize * 0.35f,
                                numPaint
                            )

                            // Arrows along the guide path (every ~3 segments)
                            val arrowColor = when {
                                isDone    -> Color(0xFF4CAF50).copy(alpha = 0.75f)
                                isCurrent -> Color(0xFF1976D2).copy(alpha = 0.85f)
                                else      -> Color(0xFF90A4AE)
                            }
                            val step = maxOf(1, guidePx.size / 4)
                            for (k in step until guidePx.size step step) {
                                val from = guidePx[k - 1]
                                val to   = guidePx[k]
                                val mid  = Offset((from.x + to.x) / 2f, (from.y + to.y) / 2f)
                                val ahead = Offset(mid.x + (to.x - from.x) * 0.18f, mid.y + (to.y - from.y) * 0.18f)
                                drawArrow(mid, ahead, arrowColor, if (isCurrent) 7f else 5f)
                            }

                            // END dot
                            val endPt = guidePx.last()
                            drawCircle(
                                color = if (isDone) Color(0xFF4CAF50) else Color(0xFFE53935).copy(alpha = if (isCurrent) 0.9f else 0.5f),
                                radius = 12f,
                                center = endPt
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 5f,
                                center = endPt
                            )
                        }

                        // ── Draw user's lines ─────────────────────────────────
                        val drawColor = if (isCompleted) Color(0xFF4CAF50) else Color(0xFF1976D2)
                        drawnPaths.forEach { pts -> drawUserPath(pts, drawColor) }
                        drawUserPath(currentPath, drawColor)
                    }

                    // Star on completion
                    if (isCompleted) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "⭐",
                                fontSize = (80 * starScale).sp,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = starScale; scaleY = starScale; alpha = starScale
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Bottom buttons ─────────────────────────────────────────────────
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                // Listen
                Button(
                    onClick = { tts?.speak(currentLetter.toString(), TextToSpeech.QUEUE_FLUSH, null, null) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Listen")
                }
                // Clear
                Button(
                    onClick = { resetState() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear")
                }
                // Next / Finish
                if (currentIndex < alphabet.lastIndex) {
                    Button(
                        onClick = { currentIndex++ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) Color(0xFF4CAF50) else Color(0xFF607D8B)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(if (isCompleted) "Next ➜" else "Skip")
                    }
                } else if (isCompleted) {
                    Button(
                        onClick = { navController.popBackStack() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Finish 🎓") }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ─── Draw helper ──────────────────────────────────────────────────────────────

private fun DrawScope.drawUserPath(points: List<Offset>, color: Color) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (p in points.drop(1)) lineTo(p.x, p.y)
    }
    drawPath(path, color, style = Stroke(width = 20f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}