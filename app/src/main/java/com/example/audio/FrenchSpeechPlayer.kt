package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class FrenchSpeechPlayer(context: Context) {

  private val _isAvailable = MutableStateFlow(false)
  val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

  private val _activeUtteranceId = MutableStateFlow<String?>(null)
  val activeUtteranceId: StateFlow<String?> = _activeUtteranceId.asStateFlow()

  private var tts: TextToSpeech? = null

  init {
    try {
      tts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          val engine = tts ?: return@TextToSpeech
          val res = engine.setLanguage(Locale.FRENCH)
          val supported = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
          if (!supported) {
            val frRes = engine.setLanguage(Locale.FRANCE)
            _isAvailable.value = frRes != TextToSpeech.LANG_MISSING_DATA && frRes != TextToSpeech.LANG_NOT_SUPPORTED
          } else {
            _isAvailable.value = true
          }
          engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
              override fun onStart(utteranceId: String?) {
                _activeUtteranceId.value = utteranceId
              }

              override fun onDone(utteranceId: String?) {
                if (_activeUtteranceId.value == utteranceId) {
                  _activeUtteranceId.value = null
                }
              }

              @Deprecated("Deprecated in Java")
              override fun onError(utteranceId: String?) {
                if (_activeUtteranceId.value == utteranceId) {
                  _activeUtteranceId.value = null
                }
              }
            },
          )
        } else {
          _isAvailable.value = false
        }
      }
    } catch (_: Exception) {
      _isAvailable.value = false
    }
  }

  fun speak(text: String, utteranceId: String, slow: Boolean) {
    val engine = tts ?: return
    if (!_isAvailable.value) return
    val sanitized = cleanForSpeech(text)
    engine.setSpeechRate(if (slow) 0.68f else 0.96f)
    engine.speak(sanitized, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
  }

  fun speakSequence(items: List<Pair<String, String>>, slow: Boolean) {
    val engine = tts ?: return
    if (!_isAvailable.value || items.isEmpty()) return
    engine.setSpeechRate(if (slow) 0.68f else 0.96f)
    items.forEachIndexed { index, (id, text) ->
      val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
      engine.speak(cleanForSpeech(text), mode, null, id)
    }
  }

  fun stop() {
    tts?.stop()
    _activeUtteranceId.value = null
  }

  fun release() {
    tts?.stop()
    tts?.shutdown()
    tts = null
    _activeUtteranceId.value = null
  }

  private fun cleanForSpeech(text: String): String {
    return text
      .replace("(e)s", "")
      .replace("(e)", "")
      .replace("il / elle / on", "il")
      .replace("ils / elles", "ils")
  }
}
