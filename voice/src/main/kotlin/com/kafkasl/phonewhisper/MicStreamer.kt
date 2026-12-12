package com.kafkasl.phonewhisper

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/** Streams 16 kHz mono 16-bit PCM chunks from the device microphone while buffering PCM for fallback. */
class MicStreamer(
    private val sampleRate: Int = 16000,
    private val chunkBytes: Int = 3200
) {
    private val active = AtomicBoolean(false)
    private var recorder: AudioRecord? = null
    private var captureThread: Thread? = null
    private val pcmLock = Any()
    private val pcmBuffer = ByteArrayOutputStream()

    val isRecording: Boolean get() = active.get()

    @SuppressLint("MissingPermission")
    fun start(onChunk: (ByteArray, Int) -> Unit): Boolean {
        if (!active.compareAndSet(false, true)) return false
        synchronized(pcmLock) { pcmBuffer.reset() }
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val rec = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC, sampleRate,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minBuf, chunkBytes * 2)
            )
        } catch (_: SecurityException) {
            active.set(false)
            return false
        }
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            rec.release()
            active.set(false)
            return false
        }
        recorder = rec
        rec.startRecording()
        captureThread = thread(name = "pw-mic-streamer") {
            val buf = ByteArray(chunkBytes)
            while (active.get()) {
                val n = try { rec.read(buf, 0, buf.size) } catch (_: Exception) { -1 }
                if (n > 0) {
                    synchronized(pcmLock) { pcmBuffer.write(buf, 0, n) }
                    onChunk(buf, n)
                } else if (n < 0) {
                    break
                }
            }
        }
        return true
    }

    fun stop(): ByteArray {
        active.set(false)
        val rec = recorder
        recorder = null
        try { rec?.stop() } catch (_: Exception) {}
        try { captureThread?.join(500) } catch (_: InterruptedException) {}
        captureThread = null
        try { rec?.release() } catch (_: Exception) {}
        return synchronized(pcmLock) { pcmBuffer.toByteArray() }
    }
}
