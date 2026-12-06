package com.example.library

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity

/**
 * Базова активність: логує методи життєвого циклу (див. лекцію 2, п. 2.4.1).
 * Дивіться Logcat, фільтр по тегу з назвою класу (MainActivity, AddBookActivity ...).
 */
open class LoggingActivity : AppCompatActivity() {
    private val tag: String get() = javaClass.simpleName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BookRepository.init(applicationContext) // відкриває базу даних (Л.р. 5)
        Log.d(tag, "onCreate")
    }
    override fun onRestart() { super.onRestart(); Log.d(tag, "onRestart") }
    override fun onStart() { super.onStart(); Log.d(tag, "onStart") }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause") }
    override fun onStop() { super.onStop(); Log.d(tag, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy") }
}
