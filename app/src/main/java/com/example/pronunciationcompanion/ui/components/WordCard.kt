package com.example.pronunciationcompanion.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pronunciationcompanion.model.Word

@Composable
fun WordCard(word: Word, onWordSelected: (Word) -> Unit) {
    val clusterColor = getClusterColor(word.cluster ?: "")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onWordSelected(word) }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HighlightedText(fullText = word.word, highlight = word.cluster ?: "")
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = clusterColor)
            ) {
                Text(
                    text = word.cluster ?: "",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

fun getClusterColor(cluster: String): Color {
    return when (cluster) {
        "str" -> Color(0xFF2196F3) // Blue
        "spl" -> Color(0xFFFFC107) // Amber
        "tr" -> Color(0xFF4CAF50) // Green
        "dr" -> Color(0xFF9C27B0) // Purple
        else -> Color.Gray // Default color
    }
}