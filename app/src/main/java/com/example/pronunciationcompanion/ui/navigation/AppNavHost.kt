package com.example.pronunciationcompanion.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pronunciationcompanion.data.WordDatabase
import com.example.pronunciationcompanion.data.WordRepository
import com.example.pronunciationcompanion.ui.home.ClusterScreen
import com.example.pronunciationcompanion.ui.home.ClusterWordListScreen
import com.example.pronunciationcompanion.ClusterQuizScreen
import com.example.pronunciationcompanion.AlphabetScreen

object Routes {
    const val CLUSTERS_SCREEN = "clusters"
    const val CLUSTER_WORD_LIST_SCREEN = "words_for_cluster"
    const val CLUSTER_ARG = "cluster"
    const val ALPHABET_SCREEN = "alphabet"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Obtain WordRepository instance. In a real app, use Dependency Injection (e.g., Hilt).
    val wordDao = WordDatabase.getDatabase(context).wordDao()
    val wordRepository = WordRepository(context, wordDao)

    NavHost(navController = navController, startDestination = Routes.CLUSTERS_SCREEN) {
        composable(Routes.CLUSTERS_SCREEN) {
            ClusterScreen(
                onClusterClick = {
                    cluster ->
                    // Encode the cluster string to handle special characters in the URL
                    val encodedCluster = Uri.encode(cluster)
                    navController.navigate("${Routes.CLUSTER_WORD_LIST_SCREEN}/$encodedCluster")
                }
            )
        }

        composable(
            route = "${Routes.CLUSTER_WORD_LIST_SCREEN}/{${Routes.CLUSTER_ARG}}",
            arguments = listOf(navArgument(Routes.CLUSTER_ARG) { type = NavType.StringType })
        ) {
            backStackEntry ->
            val cluster = backStackEntry.arguments?.getString(Routes.CLUSTER_ARG)
            if (cluster != null) {
                // Decode the cluster string
                val decodedCluster = Uri.decode(cluster)
                ClusterWordListScreen(cluster = decodedCluster, wordRepository = wordRepository)
            }
        }

        composable(
            route = "cluster_quiz/{${Routes.CLUSTER_ARG}}",
            arguments = listOf(navArgument(Routes.CLUSTER_ARG) { type = NavType.StringType })
        ) {
            backStackEntry ->
            val cluster = backStackEntry.arguments?.getString(Routes.CLUSTER_ARG)
            if (cluster != null) {
                val decodedCluster = Uri.decode(cluster)
                ClusterQuizScreen(cluster = decodedCluster, navController = navController, onQuizComplete = { /* TODO: Handle quiz completion */ })
            }
        }
        composable(Routes.ALPHABET_SCREEN) {
            AlphabetScreen(navController = navController)
        }
    }
}
