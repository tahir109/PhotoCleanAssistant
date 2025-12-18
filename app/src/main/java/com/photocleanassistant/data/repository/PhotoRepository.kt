package com.photocleanassistant.data.repository

import com.photocleanassistant.data.local.MediaDao
import com.photocleanassistant.data.local.MediaEntity
import com.photocleanassistant.model.MediaItem
import com.photocleanassistant.model.PhotoCluster
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date

class PhotoRepository(private val mediaDao: MediaDao) {

    /**
     * Returns all discovered clusters as a flow.
     */
    fun getClusters(): Flow<List<PhotoCluster>> {
        return mediaDao.getClusters().map { entities ->
            entities.groupBy { it.clusterId }
                .map { (clusterId, items) ->
                    PhotoCluster(
                        id = clusterId ?: "",
                        items = items.map { it.toModel() }
                    ).let { cluster ->
                        // Automatically determine the best quality item
                        cluster.copy(suggestedKeepId = cluster.findBestQualityItem()?.id)
                    }
                }
        }
    }

    suspend fun saveMediaItems(items: List<MediaItem>) {
        mediaDao.insertAll(items.map { it.toEntity() })
    }

    // Mapper extensions
    private fun MediaEntity.toModel() = MediaItem(
        id = id,
        filename = filename,
        mimeType = mimeType,
        creationTime = Date(creationTime),
        sizeBytes = sizeBytes,
        width = width,
        height = height,
        thumbnailUrl = thumbnailUrl
    )

    private fun MediaItem.toEntity() = MediaEntity(
        id = id,
        filename = filename,
        mimeType = mimeType,
        creationTime = creationTime.time,
        sizeBytes = sizeBytes,
        width = width,
        height = height,
        thumbnailUrl = thumbnailUrl
    )
}
