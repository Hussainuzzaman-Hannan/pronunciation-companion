package com.example.pronunciationcompanion.ui

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pronunciationcompanion.model.Word
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.sqrt
import kotlin.random.Random

// ─── Data model ──────────────────────────────────────────────────────────────

enum class BubbleState { ALIVE, POPPING, DEAD }

data class Bubble(
    val id: Int,
    val word: Word,
    val isTarget: Boolean,          // true = correct answer
    var x: Float,                   // canvas px
    var y: Float,                   // canvas px
    val radius: Float,
    val color: Color,
    val speedY: Float,              // px/frame upward drift
    val speedX: Float,              // px/frame horizontal wobble
    var phase: Float = Random.nextFloat() * 6.28f,  // wobble phase
    var state: BubbleState = BubbleState.ALIVE,
    var popProgress: Float = 0f     // 0→1 during pop animation
)

// ─── Game modes ───────────────────────────────────────────────────────────────

enum class GameMode(val label: String, val description: String) {
    WORD_TO_MEANING("Word → Meaning", "Hear the word, pop the correct Bengali meaning"),
    MEANING_TO_WORD("Meaning → Word", "See the Bengali meaning, pop the correct English word"),
    SOUND_TO_WORD("Listen & Pop", "Hear the word, pop the matching bubble")
}

// ─── Constants ────────────────────────────────────────────────────────────────

private const val BUBBLE_COUNT = 5          // total bubbles on screen
private const val FRAMES_PER_SEC = 60
private const val FRAME_MS = 1000L / FRAMES_PER_SEC
private const val POP_DURATION_FRAMES = 18  // frames for pop animation

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BubblePopGameScreen(navController: NavController, words: List<Word>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // TTS
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) engine?.setLanguage(Locale.US)
        }
        engine
    }
    DisposableEffect(Unit) { onDispose { tts?.stop(); tts?.shutdown() } }

    // Filter words that have both word and bengaliMeaning
    val validWords = remember(words) {
        words.filter { !it.word.isNullOrBlank() && !it.bengaliMeaning.isNullOrBlank() }
    }

    // Game state
    var gameMode by remember { mutableStateOf(GameMode.SOUND_TO_WORD) }
    var score by remember { mutableStateOf(0) }
    var lives by remember { mutableStateOf(3) }
    var round by remember { mutableStateOf(1) }
    var gameOver by remember { mutableStateOf(false) }
    var gameWon by remember { mutableStateOf(false) }
    var showModeSelect by remember { mutableStateOf(true) }

    // Prompt (what the player needs to find)
    var promptWord by remember { mutableStateOf<Word?>(null) }
    var promptText by remember { mutableStateOf("") }

    // Bubbles
    var bubbles by remember { mutableStateOf(listOf<Bubble>()) }
    val bubblesState = rememberUpdatedState(bubbles)
    var canvasWidth by remember { mutableStateOf(0f) }
    var canvasHeight by remember { mutableStateOf(0f) }

    // Pop feedback
    var feedbackText by remember { mutableStateOf("") }
    var feedbackColor by remember { mutableStateOf(Color.Green) }
    var showFeedback by remember { mutableStateOf(false) }

    // Bubble colours
    val bubbleColors = listOf(
        Color(0xFFF48FB1), Color(0xFF81D4FA), Color(0xFFA5D6A7),
        Color(0xFFCE93D8), Color(0xFFFFCC80), Color(0xFF80DEEA),
        Color(0xFFEF9A9A), Color(0xFFB0BEC5)
    )

    // ── Helpers ──────────────────────────────────────────────────────────────

    fun speakWord(word: Word) {
        tts?.speak(word.word, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    fun spawnBubbles(target: Word, allWords: List<Word>, cw: Float, ch: Float) {
        if (cw == 0f || ch == 0f) return
        val distractors = allWords.filter { it.id != target.id }.shuffled().take(BUBBLE_COUNT - 1)
        val pool = (distractors + target).shuffled()

        val radius = (cw * 0.13f).coerceIn(60f, 120f)
        val placed = mutableListOf<Bubble>()
        var idCounter = 0

        pool.forEach { word ->
            val isTarget = word.id == target.id
            val label = when (gameMode) {
                GameMode.WORD_TO_MEANING, GameMode.SOUND_TO_WORD -> word.bengaliMeaning ?: word.word
                GameMode.MEANING_TO_WORD -> word.word
            }
            // Find a non-overlapping position
            var attempts = 0
            var bx: Float
            var by: Float
            do {
                bx = Random.nextFloat() * (cw - radius * 2) + radius
                by = ch * 0.4f + Random.nextFloat() * (ch * 0.5f)
                attempts++
            } while (attempts < 20 && placed.any { b ->
                    val dx = b.x - bx; val dy = b.y - by
                    sqrt(dx * dx + dy * dy) < (b.radius + radius + 10f)
                })

            placed.add(
                Bubble(
                    id = idCounter++,
                    word = word,
                    isTarget = isTarget,
                    x = bx,
                    y = by,
                    radius = radius,
                    color = bubbleColors.random(),
                    speedY = Random.nextFloat() * 0.6f + 0.3f,
                    speedX = (Random.nextFloat() - 0.5f) * 0.4f
                )
            )
        }
        bubbles = placed
    }

    fun startRound(allWords: List<Word>, cw: Float, ch: Float) {
        if (allWords.size < BUBBLE_COUNT) return
        val target = allWords.random()
        promptWord = target
        promptText = when (gameMode) {
            GameMode.WORD_TO_MEANING -> "Find the Bengali meaning of: ${target.word}"
            GameMode.MEANING_TO_WORD -> "Find the English word for: ${target.bengaliMeaning}"
            GameMode.SOUND_TO_WORD   -> "Listen and pop the correct word!"
        }
        spawnBubbles(target, allWords, cw, ch)

        // Speak for listening modes
        if (gameMode == GameMode.SOUND_TO_WORD || gameMode == GameMode.WORD_TO_MEANING) {
            speakWord(target)
        }
    }

    fun onBubbleTapped(bubble: Bubble) {
        if (bubble.state != BubbleState.ALIVE || gameOver) return

        if (bubble.isTarget) {
            // Correct!
            score += 10
            feedbackText = "✅ Correct! +10"
            feedbackColor = Color(0xFF2E7D32)
            bubbles = bubbles.map {
                if (it.id == bubble.id) it.copy(state = BubbleState.POPPING) else it
            }
            scope.launch {
                showFeedback = true
                delay(900)
                showFeedback = false
                if (validWords.size >= BUBBLE_COUNT) {
                    round++
                    if (round > 10) {
                        gameWon = true
                    } else {
                        startRound(validWords, canvasWidth, canvasHeight)
                    }
                }
            }
        } else {
            // Wrong
            lives--
            feedbackText = "❌ Wrong! -1 life"
            feedbackColor = Color(0xFFC62828)
            bubbles = bubbles.map {
                if (it.id == bubble.id) it.copy(state = BubbleState.POPPING) else it
            }
            scope.launch {
                showFeedback = true
                delay(700)
                showFeedback = false
                if (lives <= 0) gameOver = true
            }
        }
    }

    // ── Game loop (animation) ─────────────────────────────────────────────────
    LaunchedEffect(bubbles, gameOver, gameWon) {
        if (gameOver || gameWon || bubbles.isEmpty()) return@LaunchedEffect
        delay(FRAME_MS)

        bubbles = bubbles.map { b ->
            when (b.state) {
                BubbleState.ALIVE -> {
                    val newPhase = b.phase + 0.04f
                    var nx = b.x + b.speedX * kotlin.math.sin(newPhase.toDouble()).toFloat() * 1.5f
                    var ny = b.y - b.speedY
                    // Bounce off walls
                    if (nx - b.radius < 0f) nx = b.radius
                    if (nx + b.radius > canvasWidth) nx = canvasWidth - b.radius
                    // Wrap around top → bottom
                    if (ny + b.radius < 0f) ny = canvasHeight + b.radius
                    b.copy(x = nx, y = ny, phase = newPhase)
                }
                BubbleState.POPPING -> {
                    val newPop = b.popProgress + 1f / POP_DURATION_FRAMES
                    if (newPop >= 1f) b.copy(state = BubbleState.DEAD, popProgress = 1f)
                    else b.copy(popProgress = newPop)
                }
                BubbleState.DEAD -> b
            }
        }
    }

    // ── Start first round when canvas ready ───────────────────────────────────
    var canvasReady by remember { mutableStateOf(false) }

    LaunchedEffect(canvasReady, gameMode) {
        if (canvasReady && canvasWidth > 0 && canvasHeight > 0 && validWords.size >= BUBBLE_COUNT) {
            startRound(validWords, canvasWidth, canvasHeight)
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────

    // Mode selection overlay
    if (showModeSelect) {
        ModeSelectScreen(
            onModeSelected = { mode ->
                gameMode = mode
                score = 0; lives = 3; round = 1
                gameOver = false; gameWon = false
                showModeSelect = false
            },
            onBack = { navController.popBackStack() }
        )
        return
    }

    // Game over / win overlay
    if (gameOver || gameWon) {
        GameEndScreen(
            won = gameWon,
            score = score,
            onRestart = {
                score = 0; lives = 3; round = 1
                gameOver = false; gameWon = false
                bubbles = listOf()
                if (canvasWidth > 0 && validWords.size >= BUBBLE_COUNT)
                    startRound(validWords, canvasWidth, canvasHeight)
            },
            onChangMode = { showModeSelect = true },
            onBack = { navController.popBackStack() }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bubble Pop 🫧", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1565C0).copy(alpha = 0.85f),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A237E), Color(0xFF283593), Color(0xFF1565C0))
                    )
                )
                .padding(padding)
        ) {
            Column(Modifier.fillMaxSize()) {

                // ── HUD ──────────────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudChip(label = "Score", value = "$score", color = Color(0xFF4CAF50))
                    HudChip(label = "Round", value = "$round/10", color = Color(0xFF29B6F6))
                    HudChip(label = "Lives", value = "❤️".repeat(lives.coerceAtLeast(0)), color = Color(0xFFEF5350))
                }

                // ── Prompt card ───────────────────────────────────────────────
                promptWord?.let { pw ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = promptText,
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (gameMode == GameMode.SOUND_TO_WORD || gameMode == GameMode.WORD_TO_MEANING) {
                                IconButton(onClick = { speakWord(pw) }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak",
                                        tint = Color(0xFF81D4FA)
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Feedback ─────────────────────────────────────────────────
                if (showFeedback) {
                    Text(
                        text = feedbackText,
                        color = feedbackColor,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        textAlign = TextAlign.Center
                    )
                }

                // ── Canvas ────────────────────────────────────────────────────
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            canvasWidth = size.width.toFloat()
                            canvasHeight = size.height.toFloat()
                            if (!canvasReady && canvasWidth > 0 && canvasHeight > 0) {
                                canvasReady = true
                            }
                            detectTapGestures { tapOffset ->
                                val hit = bubblesState.value
                                    .filter { it.state == BubbleState.ALIVE }
                                    .firstOrNull { b ->
                                        val dx = tapOffset.x - b.x
                                        val dy = tapOffset.y - b.y
                                        sqrt(dx * dx + dy * dy) <= b.radius
                                    }
                                hit?.let { onBubbleTapped(it) }
                            }
                        }
                ) {
                    if (size.width > 0 && size.height > 0) {
                        canvasWidth = size.width
                        canvasHeight = size.height
                    }

                    bubbles.forEach { bubble ->
                        when (bubble.state) {
                            BubbleState.ALIVE  -> drawBubble(bubble, gameMode)
                            BubbleState.POPPING -> drawPoppingBubble(bubble)
                            BubbleState.DEAD   -> { /* nothing */ }
                        }
                    }
                }
            }
        }
    }
}

// ─── Canvas draw helpers ──────────────────────────────────────────────────────

private fun DrawScope.drawBubble(bubble: Bubble, gameMode: GameMode) {
    val center = Offset(bubble.x, bubble.y)
    val r = bubble.radius

    // Bubble body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                bubble.color.copy(alpha = 0.55f),
                bubble.color.copy(alpha = 0.25f)
            ),
            center = center,
            radius = r
        ),
        radius = r,
        center = center
    )

    // Bubble rim
    drawCircle(
        color = bubble.color.copy(alpha = 0.8f),
        radius = r,
        center = center,
        style = Stroke(width = 3f)
    )

    // Shine highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.45f),
        radius = r * 0.28f,
        center = Offset(center.x - r * 0.3f, center.y - r * 0.3f)
    )

    // Label: MEANING_TO_WORD → show English word; others → show Bengali meaning
    val label = when (gameMode) {
        GameMode.MEANING_TO_WORD -> bubble.word.word ?: ""
        else -> bubble.word.bengaliMeaning?.takeIf { it.isNotBlank() } ?: bubble.word.word ?: ""
    }
    val paint = android.graphics.Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = (r * 0.38f).coerceIn(24f, 44f)
        textAlign = android.graphics.Paint.Align.CENTER
        isAntiAlias = true
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    drawContext.canvas.nativeCanvas.drawText(
        label,
        center.x,
        center.y + paint.textSize * 0.35f,
        paint
    )
}

private fun DrawScope.drawPoppingBubble(bubble: Bubble) {
    val p = bubble.popProgress          // 0 → 1
    val center = Offset(bubble.x, bubble.y)
    val r = bubble.radius * (1f + p * 0.4f)
    val alpha = (1f - p).coerceIn(0f, 1f)

    // Expanding ring
    drawCircle(
        color = bubble.color.copy(alpha = alpha * 0.7f),
        radius = r,
        center = center,
        style = Stroke(width = (6f * (1f - p)).coerceAtLeast(1f))
    )

    // Sparkle dots
    val sparkleCount = 8
    for (i in 0 until sparkleCount) {
        val angle = (i.toFloat() / sparkleCount) * 2f * Math.PI.toFloat()
        val dist = bubble.radius * (0.8f + p * 0.8f)
        val sx = center.x + dist * kotlin.math.cos(angle.toDouble()).toFloat()
        val sy = center.y + dist * kotlin.math.sin(angle.toDouble()).toFloat()
        drawCircle(
            color = bubble.color.copy(alpha = alpha),
            radius = 6f * (1f - p) + 2f,
            center = Offset(sx, sy)
        )
    }
}

// ─── Composable helpers ───────────────────────────────────────────────────────

@Composable
private fun HudChip(label: String, value: String, color: Color) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeSelectScreen(
    onModeSelected: (GameMode) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bubble Pop 🫧", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1565C0),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF1A237E), Color(0xFF1565C0)))
                )
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    "Choose Game Mode",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(8.dp))
                GameMode.entries.forEach { mode ->
                    Card(
                        onClick = { onModeSelected(mode) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                mode.label,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                mode.description,
                                color = Color.White.copy(alpha = 0.75f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameEndScreen(
    won: Boolean,
    score: Int,
    onRestart: () -> Unit,
    onChangMode: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1A237E), Color(0xFF1565C0)))
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
            modifier = Modifier.padding(32.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    if (won) "🎉 You Win!" else "💔 Game Over",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    "Final Score: $score",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFFFD54F)
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onRestart,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Play Again")
                }
                OutlinedButton(
                    onClick = onChangMode,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Change Mode")
                }
                TextButton(onClick = onBack) {
                    Text("Back to Games", color = Color.White.copy(alpha = 0.7f))
                }
            }
        }
    }
}