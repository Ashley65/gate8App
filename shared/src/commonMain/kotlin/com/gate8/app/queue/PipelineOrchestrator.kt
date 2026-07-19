package com.gate8.app.queue

import com.gate8.app.database.Chapter
import com.gate8.app.network.Gate8ApiClient
import com.gate8.app.repository.BatchRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock


class PipelineOrchestrator(
    private val repository: BatchRepository,
    private val apiClient: Gate8ApiClient,
){
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private var isRunning = false

    fun startProcessing() {
        scope.launch {
            repository.getPendingGenerations()
                .distinctUntilChanged()
                .collect { pendingList ->
                    if (pendingList.isNotEmpty()) {
                        triggerQueueProcess()
                    }
                }
        }
    }

    private suspend fun triggerQueueProcess() = mutex.withLock {
        if (isRunning) return@withLock
        isRunning = true

        scope.launch(Dispatchers.IO) {
            try {
                processNextInQueue()
            } finally {
                mutex.withLock { isRunning = false }
            }
        }
    }

    private suspend fun processNextInQueue() {
        // Query the single next job to process
        val nextJob = repository.getNextPendingJob() ?: return

        try {
            when (nextJob.status) {
                "QUEUED" -> {
                    // Stage 1: Local or remote grammar correction
                    repository.updateStatus(nextJob.id, "GRAMMAR_CHECK")
                    val cleanedText = cleanTextForTts(nextJob.source_text)

                    // Save corrected text and bump state to GENERATING
                    repository.updateSourceText(nextJob.id, cleanedText)
                    repository.updateStatus(nextJob.id, "GENERATING")
                    processNextInQueue() // Loop directly to pick up in next state
                }

                "GENERATING" -> {
                    // Stage 2: Fire TTS request via Ktor client to your Mac Mini edge pipeline
                    val ttsResponse = apiClient.generateSpeech(
                        text = nextJob.source_text,
                        voice = nextJob.voice_model,
                        speed = nextJob.speed.toFloat()
                    )

                    if (ttsResponse != null && ttsResponse.status == "success") {
                        // Mark download ready and capture server filename
                        repository.updateStatusToDownloading(
                            id = nextJob.id,
                            serverFilename = ttsResponse.filename
                        )
                        processNextInQueue()
                    } else {
                        repository.updateStatus(nextJob.id, "FAILED")
                    }
                }

                "DOWNLOADING" -> {
                    // Stage 3: Fetch file to local Android /ios native file system
                    val filename = nextJob.server_filename ?: throw IllegalStateException("No filename provided")

                    val localUri = apiClient.downloadAudioFile(filename) // returns platform storage path
                    if (localUri != null) {
                        repository.markAsDownloaded(
                            id = nextJob.id,
                            localPath = localUri,
                            serverFilename = filename
                        )
                        // Trigger next task in sequence!
                        processNextInQueue()
                    } else {
                        repository.updateStatus(nextJob.id, "FAILED")
                    }
                }

                else -> { /* Noop if already ready or failed */ }
            }
        } catch (e: Exception) {
            println("Pipeline Error on Chapter ${nextJob.id}: ${e.message}")
            repository.updateStatus(nextJob.id, "FAILED")
        }
    }

    private fun cleanTextForTts(input: String): String {
        // Carry over desktop parsing logic: regex out markdown, fix formatting, etc.
        return input.replace(Regex("[#*`_]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}