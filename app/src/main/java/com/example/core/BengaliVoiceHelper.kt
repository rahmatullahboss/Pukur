package com.example.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class BengaliVoiceHelper(
    private val context: Context,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onPartialResult: (String) -> Unit,
    private val onFinalResult: (String) -> Unit,
    private val onSpeechError: (String) -> Unit,
    private val onSpeakingChanged: (Boolean) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val bnLocale = Locale.Builder().setLanguage("bn").setRegion("BD").build()
                val res = tts?.setLanguage(bnLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale.Builder().setLanguage("bn").build())
                }
                tts?.setSpeechRate(0.95f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = onSpeakingChanged(true)
                    override fun onDone(utteranceId: String?) = onSpeakingChanged(false)
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) = onSpeakingChanged(false)
                })
                ttsReady = true
            }
        }
    }

    fun startListening() {
        stopSpeaking()
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onSpeechError("এই ফোনে বাংলা ভয়েস রিকগনিশন পাওয়া যায়নি। লিখে প্রশ্ন করুন।")
            return
        }
        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) = onListeningChanged(true)
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() = onListeningChanged(false)
                    override fun onError(error: Int) {
                        onListeningChanged(false)
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "স্পষ্টভাবে শোনা যায়নি, আবার চেষ্টা করুন।"
                            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                "ভয়েস চেনার জন্য ইন্টারনেট সংযোগ প্রয়োজন।"
                            SpeechRecognizer.ERROR_AUDIO -> "মাইক্রোফোন ব্যবহারে সমস্যা হয়েছে।"
                            else -> "আবার বলুন অথবা লিখে প্রশ্ন করুন।"
                        }
                        onSpeechError(msg)
                    }

                    override fun onResults(results: Bundle?) {
                        onListeningChanged(false)
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull().orEmpty().trim()
                        if (text.isNotEmpty()) {
                            onFinalResult(text)
                        } else {
                            onSpeechError("কোনো কথা শোনা যায়নি। আবার চেষ্টা করুন।")
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull().orEmpty()
                        if (partial.isNotBlank()) onPartialResult(partial)
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "আপনার পুকুরের সমস্যা বলুন...")
            }
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            onListeningChanged(false)
            onSpeechError("ভয়েস চালু করতে সমস্যা হয়েছে: ${e.localizedMessage.orEmpty()}")
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {}
        onListeningChanged(false)
    }

    fun speak(text: String) {
        if (!ttsReady || text.isBlank()) return
        val cleaned = text.replace("*", "").replace("#", "").trim()
        tts?.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, "pukur_tts_${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {}
        onSpeakingChanged(false)
    }

    fun destroy() {
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
    }
}
