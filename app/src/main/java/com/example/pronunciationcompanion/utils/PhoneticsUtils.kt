package com.example.pronunciationcompanion.utils

import com.example.pronunciationcompanion.data.local.WordEntity

fun extractConsonantClusters(word: String): List<String> {
    val clusters = mutableListOf<String>()
    val vowels = "aeiouAEIOU"
    var currentCluster = StringBuilder()

    for (char in word) {
        if (char.isLetter() && char !in vowels) {
            currentCluster.append(char)
        } else {
            if (currentCluster.length >= 2) {
                clusters.add(currentCluster.toString())
            }
            currentCluster = StringBuilder()
        }
    }

    // Add the last cluster if it exists and has at least 2 consonants
    if (currentCluster.length >= 2) {
        clusters.add(currentCluster.toString())
    }

    return clusters
}

fun mapWordsToConsonantClusters(wordEntities: List<WordEntity>): Map<String, List<String>> {
    val clusterMap = mutableMapOf<String, MutableList<String>>()

    for (wordEntity in wordEntities) {
        val word = wordEntity.word
        val clustersInWord = extractConsonantClusters(word)

        for (cluster in clustersInWord) {
            clusterMap.getOrPut(cluster) { mutableListOf() }.add(word)
        }
    }

    return clusterMap
}