package com.example.pronunciationcompanion

import android.app.Application
import android.content.Context
import com.example.pronunciationcompanion.data.WordRepository
import com.example.pronunciationcompanion.data.WordDatabase

interface AppContainer {
    val wordRepository: WordRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val wordRepository: WordRepository by lazy {
        WordRepository(context, WordDatabase.getDatabase(context).wordDao())
    }
}

class MyApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
