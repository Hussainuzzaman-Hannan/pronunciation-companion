package com.example.pronunciationcompanion

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pronunciationcompanion.MyApplication
import com.example.pronunciationcompanion.ui.WordViewModel
import com.example.pronunciationcompanion.viewmodel.PracticeByClusterViewModel
import com.example.pronunciationcompanion.viewmodel.QuizViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyApplication
            PracticeByClusterViewModel(
                application.container.wordRepository
            )
        }
        initializer {
            val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyApplication
            QuizViewModel(
                application.container.wordRepository
            )
        }

        initializer {
            val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyApplication
            WordViewModel(
                application, application.container.wordRepository
            )
        }
    }
}