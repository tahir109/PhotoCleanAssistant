package com.photocleanassistant.model

import java.util.Date

/**
 * Represents a single media item from Google Photos.
 */
data class MediaItem(
    val id: String,
    val filename: String,
    val mimeType: String,
    val creationTime: Date,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val thumbnailUrl: String,
    val metadata: Map<String, String> = emptyMap()
) {
    val resolution: String get() = "${width}x${height}"
    val sizeInMb: Double get() = sizeBytes / (1024.0 * 1024.0)
}
