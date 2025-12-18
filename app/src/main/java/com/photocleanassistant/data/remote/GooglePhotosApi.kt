package com.photocleanassistant.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface GooglePhotosApi {
    @GET("v1/mediaItems")
    suspend fun listMediaItems(
        @Header("Authorization") token: String,
        @Query("pageSize") pageSize: Int = 100,
        @Query("pageToken") pageToken: String? = null
    ): MediaItemsResponse
}

data class MediaItemsResponse(
    @SerializedName("mediaItems") val items: List<RemoteMediaItem>?,
    val nextPageToken: String?
)

data class RemoteMediaItem(
    val id: String,
    val filename: String,
    val mimeType: String,
    val mediaMetadata: RemoteMetadata,
    val baseUrl: String
)

data class RemoteMetadata(
    val creationTime: String,
    val width: String?,
    val height: String?,
    val photo: PhotoMetadata?
)

data class PhotoMetadata(
    val cameraMake: String?,
    val cameraModel: String?,
    val focalLength: Double?,
    val apertureFNumber: Double?,
    val isoEquivalent: Int?
)
