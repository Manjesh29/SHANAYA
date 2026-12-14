package com.shanaya.assistant

import android.app.Activity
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
import java.util.Locale
import kotlin.system.exitProcess

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var status: TextView? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("crash", MODE_PRIVATE)
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            prefs.edit().putString("trace", Log.getStackTraceString(e)).commit()
            exitProcess(1)
        }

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
        val tv = TextView(this)
        tv.text = "CRASH LOG (screenshot bhejo):\n\n" + trace.take(3000)
        tv.textSize = 11f
        tv.setTextColor(Color.WHITE)
        tv.setPadding(24, 80, 24, 24)
        val sv = ScrollView(this)
        sv.setBackgroundColor(Color.BLACK)
        sv.addView(tv)
        setContentView(sv)
    }

    private fun buildUi() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER
        root.setBackgroundColor(Color.parseColor("#05080F"))
        root.setPadding(48, 48, 48, 48)

        val title = TextView(this)
        title.text = "SHANAYA"
        title.textSize = 36f
        title.setTextColor(Color.parseColor("#00E5FF"))
        title.gravity = Gravity.CENTER

        val greeting = TextView(this)
        greeting.text = "नमस्ते Manjesh"
        greeting.textSize = 20f
        greeting.setTextColor(Color.WHITE)
        greeting.gravity = Gravity.CENTER
        greeting.setPadding(0, 24, 0, 48)

        val st = TextView(this)
        st.text = "Mic dabao aur bolo"
        st.textSize = 16f
        st.setTextColor(Color.parseColor("#B0BEC5"))
        st.gravity = Gravity.CENTER
        st.setPadding(0, 0, 0, 48)
        status = st

        val micButton = Button(this)
        micButton.text = "Bolo"
        micButton.setOnClickListener { startListening() }

        root.addView(title)
        root.addView(greeting)
        root.addView(st)
        root.addView(micButton)
        setContentView(root)
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
        try {
            startActivityForResult(intent, 100)
        } catch (e: Exception) {
            status?.text = "Speech recognition available nahi hai"
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100) {
            val text = data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (text != null) {
                status?.text = "Tumne kaha: $text"
                speak("Tumne kaha, $text")
            } else {
                status?.text = "Kuch sunai nahi diya"
            }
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
