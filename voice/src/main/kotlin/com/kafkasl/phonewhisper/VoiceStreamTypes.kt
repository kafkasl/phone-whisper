package com.kafkasl.phonewhisper

interface LiveStreamSession {
    fun sendPcm(pcm: ByteArray, length: Int = pcm.size)
    fun finish()
    fun cancel()
}

interface StreamListener {
    fun onReady() {}
    fun onTranscriptUpdate(committed: String, interim: String)
    fun onFinalized(fullText: String)
    fun onError(message: String, partialCommitted: String)
}

data class RestResult(val text: String?, val error: String?)
