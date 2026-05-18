package com.example.pronunciationcompanion

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentsGuideScreen(
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("অভিভাবকদের জন্য নির্দেশিকা") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Tip of the Day Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = "Tip", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "দিনের টিপস",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "প্রতিদিন আপনার সন্তানের সাথে ৫টি নতুন শব্দ অনুশীলন করুন।",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Text(
                text = "গুরুত্বপূর্ণ নির্দেশিকা",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn {
                items(parentingTips) { tip ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(8.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = tip.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tip.description,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (tip.hasAudio) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(onClick = { /* TODO: Implement audio playback for tip */ }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, "Play Audio")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("শুনুন")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class ParentingTip(
    val title: String,
    val description: String,
    val hasAudio: Boolean = false
)

val parentingTips = listOf(
    ParentingTip(
        title = "উচ্চারণ শেখানোর পদ্ধতি",
        description = "আপনার সন্তানের সাথে শব্দের সঠিক উচ্চারণ অনুশীলন করুন। প্রথমে আপনি বলুন, তারপর তাকে বলতে উৎসাহিত করুন।"
    ),
    ParentingTip(
        title = "শিশুর অগ্রগতি পর্যবেক্ষণ",
        description = "অ্যাপের 'অগ্রগতি' বিভাগটি নিয়মিত দেখুন। এটি আপনার সন্তানের শেখার ধরণ বুঝতে সাহায্য করবে।"
    ),
    ParentingTip(
        title = "দৈনিক অনুশীলনের টিপস",
        description = "প্রতিদিন একটি নির্দিষ্ট সময় নির্ধারণ করুন যখন আপনি এবং আপনার সন্তান একসাথে অনুশীলন করবেন। এটি একটি রুটিন তৈরি করতে সাহায্য করবে।"
    ),
    ParentingTip(
        title = "উৎসাহ দিন",
        description = "সঠিক উচ্চারণের জন্য আপনার সন্তানকে প্রশংসা করুন। ভুল করলে ধৈর্য ধরে আবার চেষ্টা করতে উৎসাহিত করুন।"
    ),
    ParentingTip(
        title = "মৌখিক নির্দেশিকা ব্যবহার করুন",
        description = "অ্যাপের 'মুখ/ভয়েস আকৃতি নির্দেশিকা' ব্যবহার করে শব্দের সঠিক মুখভঙ্গি শেখান।",
        hasAudio = true
    )
)
