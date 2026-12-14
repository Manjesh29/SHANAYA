package com.shanaya.assistant

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale
import kotlin.system.exitProcess

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private var ttsReady = false

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val text = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (text != null) {
            status.text = "Tumne kaha: $text"
            speak("Tumne kaha, $text")
        } else {
            status.text = "Kuch sunai nahi diya"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("crash", MODE_PRIVATE)
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            prefs.edit().putString("trace", Log.getStackTraceString(e)).commit()
            exitProcess(1)
        }

        super.onCreate(savedInstanceState)

        val lastCrash = prefs.getString("trace", null)
        if (lastCrash != null) {
            prefs.edit().remove("trace").commit()
            showCrash(lastCrash)
            return
        }

        try {
            buildUi()
            tts = TextToSpeech(this, this)
        } catch (e: Throwable) {
            showCrash(Log.getStackTraceString(e))
        }
    }

    private fun showCrash(trace: String) {
        val tv = TextView(this).apply {
            text = "CRASH LOG (screenshot bhejo):\n\n" + trace.take(3000)
            textSize = 11f
            setTextColor(Color.WHITE)
            setTextIsSelectable(true)
            setPadding(24, 48, 24, 24)
        }
        val sv = ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(tv)
        }
        setContentView(sv)
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#05080F"))
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "SHANAYA"
            textSize = 36f
            setTextColor(Color.parseColor("#00E5FF"))
            gravity = Gravity.CENTER
        }

        val greeting = TextView(this).apply {
            text = "नमस्ते Manjesh ❤️"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 48)
        }

        status = TextView(this).apply {
            text = "Mic dabao aur bolo"
            textSize = 16f
            setTextColor(Color.parseColor("#B0BEC5"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 48)
        }

        val micButton = Button(this).apply {
            text = "🎤 Bolo"
            setOnClickListener { startListening() }
        }

        root.addView(title)
        root.addView(greeting)
        root.addView(status)
        root.addView(micButton)
        setContentView(root)
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Bolo Manjesh...")
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            status.text = "Speech recognition available nahi hai"
        }
    }

    private fun speak(message: String) {
        if (ttsReady) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "shanaya")
    }

    override fun onInit(code: Int) {
        if (code == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hi", "IN")
            ttsReady = true
            speak("नमस्ते Manjesh")
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
