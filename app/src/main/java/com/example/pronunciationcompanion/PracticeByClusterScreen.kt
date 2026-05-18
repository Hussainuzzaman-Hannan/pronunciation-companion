package com.example.pronunciationcompanion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pronunciationcompanion.model.Word
import com.example.pronunciationcompanion.viewmodel.PracticeByClusterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeByClusterScreen(
    navController: NavController,
    viewModel: PracticeByClusterViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val words by viewModel.words.collectAsState()
    val clusters = words.map { it.cluster }.distinct()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.practice_by_cluster_title)) })
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(clusters.size) {
                index ->
                val cluster = clusters[index]
                Button(
                    onClick = { navController.navigate("cluster_practice/${cluster}") },
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(text = cluster ?: "")
                }
            }
        }
    }
}