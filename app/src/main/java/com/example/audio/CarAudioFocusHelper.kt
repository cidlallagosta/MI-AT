package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID

/**
 * Manages transient audio focus (AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK) with
 * AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE so XYAuto / Topway / FYT
 * car MCUs automatically duck FM radio or music while MI🤖AT speaks or invokes voice.
 */
class CarAudioFocusHelper(
    context: Context,
    private val onStatusChange: (isSpeakingOrDucking: Boolean) -> Unit = {},
) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val navAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private var activeFocusRequest: AudioFocusRequest? = null
    private var hasTransientFocus = false
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: Pair<String, Locale>? = null

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS ||
            change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
        ) {
            stopSpeakingAndReleaseFocus()
        }
    }

    fun requestDuckingFocus(): Boolean {
        val am = audioManager ?: return false
        if (hasTransientFocus) return true

        val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(navAudioAttributes)
                .setAcceptsDelayedFocusGain(false)
                .setWillPauseWhenDucked(false)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
            activeFocusRequest = request
            am.requestAudioFocus(request)
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_NOTIFICATION,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
            )
        }

        hasTransientFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        if (hasTransientFocus) {
            onStatusChange(true)
        }
        return hasTransientFocus
    }

    fun abandonFocus() {
        val am = audioManager ?: return
        if (!hasTransientFocus && activeFocusRequest == null) return

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activeFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                activeFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        }
        hasTransientFocus = false
        onStatusChange(false)
    }

    fun speakAnnouncement(message: String, locale: Locale) {
        if (message.isBlank()) return
        ensureTtsInitialized()
        if (!ttsReady) {
            pendingSpeech = message to locale
            return
        }
        playSpeechInternal(message, locale)
    }

    private fun ensureTtsInitialized() {
        if (tts != null) return
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    tts?.setAudioAttributes(navAudioAttributes)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            onStatusChange(true)
                        }

                        override fun onDone(utteranceId: String?) {
                            abandonFocus()
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            abandonFocus()
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            abandonFocus()
                        }

                        override fun onStop(utteranceId: String?, interrupted: Boolean) {
                            abandonFocus()
                        }
                    })
                    pendingSpeech?.let { (text, loc) ->
                        pendingSpeech = null
                        playSpeechInternal(text, loc)
                    }
                }
            }
        }
    }

    private fun playSpeechInternal(message: String, locale: Locale) {
        val engine = tts ?: return
        requestDuckingFocus()
        runCatching {
            val langResult = engine.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                langResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                engine.setLanguage(Locale.forLanguageTag("es"))
            }
            engine.setAudioAttributes(navAudioAttributes)
            val utteranceId = UUID.randomUUID().toString()
            engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }.onFailure {
            abandonFocus()
        }
    }

    fun stopSpeakingAndReleaseFocus() {
        pendingSpeech = null
        runCatching { tts?.stop() }
        abandonFocus()
    }

    fun release() {
        stopSpeakingAndReleaseFocus()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
    }
}
