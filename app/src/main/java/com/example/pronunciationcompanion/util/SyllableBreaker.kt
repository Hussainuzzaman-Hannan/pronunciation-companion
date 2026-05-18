package com.example.pronunciationcompanion.util

object SyllableBreaker {

    // A very basic rule-based syllable breaker
    // This is a simplified implementation and may not be accurate for all English words.
    // For more accuracy, a dictionary-based approach or a more complex rule set is needed.
    fun getSyllables(word: String): List<String> {
        if (word.isEmpty()) return emptyList()

        val lowerCaseWord = word.lowercase()
        val syllables = mutableListOf<String>()
        val vowels = "aeiouy"

        var currentSyllable = StringBuilder()
        var lastCharWasVowel = false

        for (i in lowerCaseWord.indices) {
            val char = lowerCaseWord[i]
            val isVowel = vowels.contains(char)

            currentSyllable.append(char)

            if (isVowel && !lastCharWasVowel) {
                // Start of a new potential syllable (vowel sound)
                if (i > 0 && !vowels.contains(lowerCaseWord[i - 1])) {
                    // If previous char was a consonant, and current is a vowel, it's likely a new syllable
                    if (currentSyllable.length > 1) {
                        syllables.add(currentSyllable.substring(0, currentSyllable.length - 1))
                        currentSyllable = StringBuilder().append(char)
                    }
                }
            } else if (!isVowel && lastCharWasVowel) {
                // Consonant after a vowel, potential end of syllable
                if (i < lowerCaseWord.length - 1 && vowels.contains(lowerCaseWord[i + 1])) {
                    // If next char is a vowel, split before this consonant
                    syllables.add(currentSyllable.toString())
                    currentSyllable = StringBuilder()
                }
            }
            lastCharWasVowel = isVowel
        }

        if (currentSyllable.isNotEmpty()) {
            syllables.add(currentSyllable.toString())
        }

        // Basic cleanup and merge for common cases (e.g., double consonants)
        val refinedSyllables = mutableListOf<String>()
        var temp = ""
        for (syllable in syllables) {
            temp += syllable
            if (temp.length > 1 && vowels.contains(temp.last()) && temp.lastIndex > 0 && !vowels.contains(temp[temp.lastIndex - 1])) {
                // If ends with vowel and previous is consonant, and not a single vowel syllable
                refinedSyllables.add(temp)
                temp = ""
            } else if (syllable == syllables.last() && temp.isNotEmpty()) {
                refinedSyllables.add(temp)
            }
        }

        if (refinedSyllables.isEmpty() && word.isNotEmpty()) {
            return listOf(word) // Fallback if no syllables found
        }

        return refinedSyllables.filter { it.isNotBlank() }
    }
}
