package com.photocleanassistant.model

/**
 * Represents a group of similar or duplicate media items.
 */
data class PhotoCluster(
    val id: String,
    val items: List<MediaItem>,
    val clusterType: ClusterType = ClusterType.EXACT_DUPLICATE,
    val suggestedKeepId: String? = null
) {
    enum class ClusterType {
        EXACT_DUPLICATE,
        NEAR_DUPLICATE,
        BURST_SHOT,
        SIMILAR_SCENE
    }

    val count: Int get() = items.size
    
    /**
     * Finds the suggested item to keep based on resolution and size.
     */
    fun findBestQualityItem(): MediaItem? {
        return items.maxWithOrNull(
            compareBy<MediaItem> { it.width * it.height }
                .thenBy { it.sizeBytes }
        )
    }
}
