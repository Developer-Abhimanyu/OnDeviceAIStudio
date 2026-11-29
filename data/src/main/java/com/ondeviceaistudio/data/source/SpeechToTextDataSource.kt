package com.ondeviceaistudio.data.source

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.ondeviceaistudio.domain.model.SpeechToTextAvailability
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

@Singleton
class SpeechToTextDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    fun checkAvailability(): SpeechToTextAvailability {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return SpeechToTextAvailability.UNSUPPORTED
        }

        return if (
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
        ) {
            SpeechToTextAvailability.AVAILABLE
        } else {
            SpeechToTextAvailability.UNSUPPORTED
        }
    }

    suspend fun startListening(): String =
        withContext(Dispatchers.Main.immediate) {
            suspendCancellableCoroutine { continuation ->

                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                    continuation.resumeWithException(
                        UnsupportedOperationException(
                            "On-device speech recognition requires Android 12 or higher."
                        )
                    )
                    return@suspendCancellableCoroutine
                }

                if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) {
                    continuation.resumeWithException(
                        UnsupportedOperationException(
                            "On-device speech recognition is not available on this device."
                        )
                    )
                    return@suspendCancellableCoroutine
                }

                val recognizer =
                    SpeechRecognizer.createOnDeviceSpeechRecognizer(context)

                val mainHandler = Handler(Looper.getMainLooper())
                val isDestroyed = AtomicBoolean(false)

                fun destroyRecognizer() {
                    if (isDestroyed.compareAndSet(false, true)) {
                        recognizer.destroy()
                    }
                }

                continuation.invokeOnCancellation {
                    mainHandler.post {
                        destroyRecognizer()
                    }
                }

                recognizer.setRecognitionListener(
                    object : RecognitionListener {

                        override fun onReadyForSpeech(params: Bundle?) = Unit

                        override fun onBeginningOfSpeech() = Unit

                        override fun onRmsChanged(rmsdB: Float) = Unit

                        override fun onBufferReceived(buffer: ByteArray?) = Unit

                        override fun onEndOfSpeech() = Unit

                        override fun onError(error: Int) {
                            if (continuation.isActive) {
                                continuation.resumeWithException(
                                    IllegalStateException(
                                        "Speech recognition failed. Error code: $error"
                                    )
                                )
                            }

                            destroyRecognizer()
                        }

                        override fun onResults(results: Bundle?) {
                            val recognizedText = results
                                ?.getStringArrayList(
                                    SpeechRecognizer.RESULTS_RECOGNITION
                                )
                                ?.firstOrNull()
                                .orEmpty()

                            if (continuation.isActive) {
                                if (recognizedText.isBlank()) {
                                    continuation.resumeWithException(
                                        IllegalStateException(
                                            "No speech could be recognized."
                                        )
                                    )
                                } else {
                                    continuation.resume(recognizedText)
                                }
                            }

                            destroyRecognizer()
                        }

                        override fun onPartialResults(
                            partialResults: Bundle?
                        ) = Unit

                        override fun onEvent(
                            eventType: Int,
                            params: Bundle?
                        ) = Unit
                    }
                )

                val intent = Intent(
                    RecognizerIntent.ACTION_RECOGNIZE_SPEECH
                ).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )

                    putExtra(
                        RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                        false
                    )
                }

                try {
                    recognizer.startListening(intent)
                } catch (exception: Exception) {
                    destroyRecognizer()

                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }
            }
        }
}
