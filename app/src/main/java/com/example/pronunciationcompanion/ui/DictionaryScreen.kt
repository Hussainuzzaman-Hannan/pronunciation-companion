package com.example.pronunciationcompanion.ui

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log
import java.util.Locale

// ─── Data ─────────────────────────────────────────────────────────────────────

data class DictEntry(val english: String, val bangla: String)

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(navController: NavController) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Load dictionary from assets once
    val dictionary = remember {
        mutableStateOf<Map<String, String>>(emptyMap())
    }
    LaunchedEffect(Unit) {
        dictionary.value = withContext(Dispatchers.IO) {
            try {
                val map = mutableMapOf<String, String>()
                context.assets.open("dict_en_bn.json")
                    .bufferedReader(Charsets.UTF_8)
                    .useLines { lines ->
                        lines.forEach { line ->
                            val trimmed = line.trim()
                            if (trimmed.startsWith("\"") && trimmed.contains("\": \"")) {
                                val colonIdx = trimmed.indexOf("\": \"")
                                if (colonIdx > 0) {
                                    val key = trimmed.substring(1, colonIdx).lowercase()
                                    val valueStart = colonIdx + 4
                                    val valueEnd = trimmed.lastIndexOf("\"")
                                    if (valueEnd > valueStart) {
                                        val value = trimmed.substring(valueStart, valueEnd)
                                        if (key.isNotBlank() && value.isNotBlank()) {
                                            map[key] = value
                                        }
                                    }
                                }
                            }
                        }
                    }
                Log.d("Dictionary", "Loaded ${'$'}{map.size} entries")
                map
            } catch (e: Exception) {
                Log.e("Dictionary", "Failed to load dictionary", e)
                emptyMap()
            }
        }
    }

    // TTS
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) engine?.setLanguage(Locale.US)
        }
        engine
    }
    DisposableEffect(Unit) { onDispose { tts?.stop(); tts?.shutdown() } }

    var searchText by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<DictEntry>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }

    fun doSearch(query: String) {
        keyboardController?.hide()
        searched = true
        val q = query.trim().lowercase()
        if (q.isBlank()) {
            results = emptyList()
            return
        }
        val dict = dictionary.value
        results = dict.entries
            .filter { (k, _) -> k.startsWith(q) || k.contains(q) }
            .sortedWith(compareBy(
                { !it.key.startsWith(q) },   // exact prefix first
                { it.key.length }              // shorter words first
            ))
            .map { DictEntry(it.key, it.value) }
            .take(50)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("English → বাংলা অভিধান", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
        ) {
            // ── Search bar ────────────────────────────────────────────────────
            Surface(shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = {
                            searchText = it
                            if (it.length >= 2) doSearch(it)
                            else if (it.isBlank()) { results = emptyList(); searched = false }
                        },
                        placeholder = { Text("ইংরেজি শব্দ লিখুন...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { doSearch(searchText) }),
                        trailingIcon = {
                            IconButton(onClick = { doSearch(searchText) }) {
                                Icon(Icons.Default.Search, "Search", tint = Color(0xFF1565C0))
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1565C0),
                            unfocusedBorderColor = Color(0xFFBBDEFB)
                        )
                    )
                }
            }

            // ── Results ───────────────────────────────────────────────────────
            if (dictionary.value.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (results.isEmpty() && searched && searchText.isNotBlank()) {
                // Not found
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("😕", style = MaterialTheme.typography.displaySmall)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "\"$searchText\" পাওয়া যায়নি",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "অন্য বানান চেষ্টা করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9E9E9E)
                        )
                    }
                }
            } else if (results.isEmpty()) {
                // Initial state
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📖", style = MaterialTheme.typography.displayMedium)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "ইংরেজি শব্দ লিখুন",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF757575)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${dictionary.value.size}+ শব্দ অফলাইনে পাওয়া যাবে",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9E9E9E)
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(results) { entry ->
                        DictCard(
                            entry = entry,
                            onSpeak = { tts?.speak(entry.english, TextToSpeech.QUEUE_FLUSH, null, null) }
                        )
                    }
                }
            }
        }
    }
}

// ─── Word Card ────────────────────────────────────────────────────────────────

@Composable
private fun DictCard(entry: DictEntry, onSpeak: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.english,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1565C0)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = entry.bangla,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF212121)
                )
            }
            IconButton(onClick = onSpeak) {
                Icon(
                    Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Speak",
                    tint = Color(0xFF1565C0)
                )
            }
        }
    }
}