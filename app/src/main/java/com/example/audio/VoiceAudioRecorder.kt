package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt

/**
 * Lightweight PCM-to-WAV microphone recorder for Gemini Audio Transcription (`gemini-3.5-transcribe`).
 * Captures 16 kHz, 16-bit mono PCM audio and wraps it with a standard RIFF/WAVE header.
 */
class VoiceAudioRecorder {

  private var audioRecord: AudioRecord? = null
  private var recordingJob: Job? = null
  private val pcmBuffer = ByteArrayOutputStream()

  private val _isRecording = MutableStateFlow(false)
  val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

  private val _amplitude = MutableStateFlow(0f)
  val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

  @SuppressLint("MissingPermission")
  fun startRecording(
    context: Context,
    scope: CoroutineScope,
    onMaxDurationReached: () -> Unit = {},
    onError: (String) -> Unit = {}
  ): Boolean {
    if (_isRecording.value) return true

    val granted = ContextCompat.checkSelfPermission(
      context,
      android.Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED
    if (!granted) {
      onError("Microphone permission is required to record audio.")
      return false
    }

    val sampleRate = 16_000
    val channelConfig = AudioFormat.CHANNEL_IN_MONO
    val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
      .coerceAtLeast(4096)

    val recorder = try {
      AudioRecord(
        MediaRecorder.AudioSource.MIC,
        sampleRate,
        channelConfig,
        audioFormat,
        minBufferSize * 2
      )
    } catch (e: Exception) {
      onError("Unable to initialize microphone: ${e.localizedMessage ?: "hardware error"}")
      return false
    }

    if (recorder.state != AudioRecord.STATE_INITIALIZED) {
      recorder.release()
      onError("Microphone failed to initialize. Please try again.")
      return false
    }

    synchronized(pcmBuffer) {
      pcmBuffer.reset()
    }
    audioRecord = recorder
    _isRecording.value = true
    _amplitude.value = 0f

    // Max ~45 seconds at 16kHz 16-bit mono = 1,440,000 bytes (well under 20MB inline limit)
    val maxPcmBytes = sampleRate * 2 * 45

    recordingJob = scope.launch(Dispatchers.IO) {
      val chunk = ByteArray(minBufferSize)
      try {
        recorder.startRecording()
        while (isActive && _isRecording.value) {
          val read = recorder.read(chunk, 0, chunk.size)
          if (read > 0) {
            val totalSize = synchronized(pcmBuffer) {
              pcmBuffer.write(chunk, 0, read)
              pcmBuffer.size()
            }
            _amplitude.value = computeNormalizedRms(chunk, read)
            if (totalSize >= maxPcmBytes) {
              _isRecording.value = false
              withContext(Dispatchers.Main) {
                onMaxDurationReached()
              }
              break
            }
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        withContext(Dispatchers.Main) {
          onError("Audio capture interrupted: ${e.localizedMessage ?: "unknown error"}")
        }
      } finally {
        runCatching { recorder.stop() }
        runCatching { recorder.release() }
        if (audioRecord === recorder) {
          audioRecord = null
        }
        _amplitude.value = 0f
      }
    }

    return true
  }

  suspend fun stopAndGetWavBytes(): ByteArray? {
    _isRecording.value = false
    val job = recordingJob
    recordingJob = null
    job?.join()

    val pcmBytes = synchronized(pcmBuffer) {
      val bytes = pcmBuffer.toByteArray()
      pcmBuffer.reset()
      bytes
    }

    if (pcmBytes.size < 1600) {
      // Less than 50ms of audio captured
      return null
    }
    return wrapPcmAsWav(pcmBytes, sampleRate = 16_000, channels = 1, bitsPerSample = 16)
  }

  fun cancel() {
    _isRecording.value = false
    recordingJob?.cancel()
    recordingJob = null
    runCatching { audioRecord?.stop() }
    runCatching { audioRecord?.release() }
    audioRecord = null
    synchronized(pcmBuffer) {
      pcmBuffer.reset()
    }
    _amplitude.value = 0f
  }

  private fun computeNormalizedRms(bytes: ByteArray, length: Int): Float {
    var sum = 0.0
    var samples = 0
    var i = 0
    while (i + 1 < length) {
      val low = bytes[i].toInt() and 0xFF
      val high = bytes[i + 1].toInt()
      val sample = (high shl 8) or low
      sum += sample * sample.toDouble()
      samples++
      i += 2
    }
    if (samples == 0) return 0f
    val rms = sqrt(sum / samples)
    return (rms / 12000.0).toFloat().coerceIn(0f, 1f)
  }

  companion object {
    fun wrapPcmAsWav(
      pcmData: ByteArray,
      sampleRate: Int = 16_000,
      channels: Int = 1,
      bitsPerSample: Int = 16
    ): ByteArray {
      val byteRate = sampleRate * channels * bitsPerSample / 8
      val blockAlign = channels * bitsPerSample / 8
      val dataSize = pcmData.size
      val chunkSize = 36 + dataSize

      val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
        put("RIFF".toByteArray(Charsets.US_ASCII))
        putInt(chunkSize)
        put("WAVE".toByteArray(Charsets.US_ASCII))
        put("fmt ".toByteArray(Charsets.US_ASCII))
        putInt(16) // Subchunk1Size for PCM
        putShort(1.toShort()) // AudioFormat = 1 (PCM)
        putShort(channels.toShort())
        putInt(sampleRate)
        putInt(byteRate)
        putShort(blockAlign.toShort())
        putShort(bitsPerSample.toShort())
        put("data".toByteArray(Charsets.US_ASCII))
        putInt(dataSize)
      }.array()

      return header + pcmData
    }
  }
}
