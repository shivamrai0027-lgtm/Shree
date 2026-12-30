package com.shree.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        val heading = TextView(this).apply { text = "Shree ✨\nYour voice assistant"; textSize = 26f }
        status = TextView(this).apply { text = "Tap the microphone button and speak."; textSize = 16f }
        val listen = Button(this).apply { text = "🎙 Speak to Shree"; setOnClickListener { listen() } }
        val accessibility = Button(this).apply {
            text = "Enable phone control"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        layout.addView(heading); layout.addView(status); layout.addView(listen); layout.addView(accessibility)
        setContentView(layout)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
        }
    }

    private fun listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Speech recognition is not available on this phone."); return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.text = "Listening…" }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { status.text = "Processing…" }
            override fun onError(error: Int) { status.text = "I couldn't hear that. Tap and try again." }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                status.text = "You said: $words"
                handle(words.lowercase(Locale.getDefault()))
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, " बोलिए, मैं सुन रही हूँ")
        }
        recognizer?.startListening(intent)
    }

    private fun handle(command: String) {
        when {
            command.contains("home") || command.contains("होम") -> navigation("home")
            command.contains("back") || command.contains("वापस") -> navigation("back")
            command.contains("recent") || command.contains("हाल के") -> navigation("recent")
            command.contains("notification") || command.contains("नोटिफिकेशन") -> navigation("notifications")
            command.contains("quick settings") || command.contains("क्विक सेटिंग") -> navigation("quick settings")
            command.contains("youtube") || command.contains("यूट्यूब") -> openApp("com.google.android.youtube")
            command.contains("whatsapp") || command.contains("व्हाट्सएप") -> openApp("com.whatsapp")
            command.contains("camera") || command.contains("कैमरा") -> openApp("com.android.camera2")
            command.contains("सेटिंग") || command.contains("settings") -> startActivity(Intent(Settings.ACTION_SETTINGS))
            else -> speak("मैंने सुना: $command. यह कमांड अभी उपलब्ध नहीं है।")
        }
    }

    private fun navigation(action: String) {
        val service = ShreeAccessibilityService.active
        if (service == null) {
            speak("Phone control चालू करने के लिए Enable phone control दबाकर Shree Voice Control enable करें.")
        } else if (service.doCommand(action)) speak("जी, कर दिया।")
        else speak("यह काम अभी नहीं हो पाया।")
    }

    private fun openApp(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) { startActivity(launch); speak("जी, खोल रही हूँ।") }
        else speak("यह ऐप फोन में नहीं मिला।")
    }

    private fun speak(message: String) {
        status.text = message
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "shree_reply")
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) tts?.language = Locale("hi", "IN")
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
}
