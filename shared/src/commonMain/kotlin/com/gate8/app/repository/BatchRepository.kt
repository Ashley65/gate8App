package com.gate8.app.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.gate8.app.database.AppDatabase
import com.gate8.app.database.Chapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class BatchRepository(private val database: AppDatabase) {
    private val queries = database.batchReaderQueries

    fun getPendingGenerations(): Flow<List<Chapter>> {
        return queries.getPendingGenerations()
            .asFlow()
            .mapToList(Dispatchers.IO)
    }

    suspend fun getNextPendingJob(): Chapter? = withContext(Dispatchers.IO) {
        queries.getNextPendingJob().executeAsOneOrNull()
    }

    suspend fun updateStatus(id: Long, status: String) = withContext(Dispatchers.IO) {
        queries.updateStatus(status = status, id = id)
    }

    suspend fun updateSourceText(id: Long, text: String) = withContext(Dispatchers.IO) {
        queries.updateSourceText(source_text = text, id = id)
    }

    suspend fun updateStatusToDownloading(id: Long, serverFilename: String) = withContext(Dispatchers.IO) {
        queries.updateStatusToDownloading(server_filename = serverFilename, id = id)
    }

    suspend fun markAsDownloaded(id: Long, localPath: String, serverFilename: String) = withContext(Dispatchers.IO) {
        queries.markAsDownloaded(
            local_file_path = localPath,
            server_filename = serverFilename,
            id = id
        )
    }
}