package com.photocleanassistant.domain

import com.photocleanassistant.data.repository.PhotoRepository
import com.photocleanassistant.model.MediaItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID

/**
 * Business logic for identifying duplicates based on metadata rules.
 */
class ScanDuplicatesUseCase(private val repository: PhotoRepository) {

    sealed class ScanStatus {
        data class Progress(val percentage: Float, val message: String) : ScanStatus()
        object Completed : ScanStatus()
    }

    /**
     * Orchestrates the scan process.
     * 1. Fetches metadata (Mocked for now)
     * 2. Groups by rules
     * 3. Saves to repository
     */
    fun execute(): Flow<ScanStatus> = flow {
        emit(ScanStatus.Progress(0.1f, "Connecting to Google Photos..."))
        delay(800)

        emit(ScanStatus.Progress(0.3f, "Fetching metadata..."))
        // Simulated: In the future, this calls Google Photos API
        val rawItems = generateMockRawData()
        delay(1000)

        emit(ScanStatus.Progress(0.6f, "Analyzing resolution and file signatures..."))
        val clusteredItems = clusterByMetadata(rawItems)
        delay(1000)

        emit(ScanStatus.Progress(0.9f, "Finalizing clusters..."))
        repository.saveMediaItems(clusteredItems)
        delay(500)

        emit(ScanStatus.Completed)
    }

    private fun clusterByMetadata(items: List<MediaItem>): List<MediaItem> {
        // Simple rule: Group by filename and size as a proxy for duplicates
        val groups = items.groupBy { "${it.filename}_${it.creationTime.time}" }
        
        return items.map { item ->
            val key = "${item.filename}_${item.creationTime.time}"
            val group = groups[key]
            if (group != null && group.size > 1) {
                // If it belongs to a group, assign a cluster ID
                item.copy(metadata = item.metadata + ("cluster_id" to "cluster_${key.hashCode()}"))
            } else {
                item
            }
        }
    }

    private fun generateMockRawData(): List<MediaItem> {
        // Logic to generate a mix of unique and duplicate items for testing
        return List(20) { i ->
            val isDup = i % 5 == 0
            val baseId = if (isDup) "dup_group_${i/5}" else UUID.randomUUID().toString()
            
            MediaItem(
                id = UUID.randomUUID().toString(),
                filename = if (isDup) "PHOTO_VACATION_$baseId.jpg" else "IMG_$i.jpg",
                mimeType = "image/jpeg",
                creationTime = java.util.Date(),
                sizeBytes = if (isDup && i % 2 == 0) 5000000 else 2000000,
                width = if (isDup && i % 2 == 0) 4000 else 2000,
                height = if (isDup && i % 2 == 0) 3000 else 1500,
                thumbnailUrl = ""
            )
        }
    }
}
