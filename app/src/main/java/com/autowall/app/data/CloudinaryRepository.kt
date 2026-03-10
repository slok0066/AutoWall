package com.autowall.app.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CloudinaryRepository(private val api: CloudinaryApi = CloudinaryApi.create()) {
    
    suspend fun getWallpapersByCategory(category: WallpaperCategory?): Result<List<CloudinaryWallpaper>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = if (category != null) {
                    api.getWallpapersByTag(category.tag, maxResults = 50)
                } else {
                    api.getWallpapers(maxResults = 50)
                }
                Result.success(response.resources)
            } catch (e: Exception) {
                Log.e("CloudinaryRepo", "Error fetching wallpapers", e)
                Result.failure(e)
            }
        }
    }
    
    suspend fun searchWallpapers(query: String): Result<List<CloudinaryWallpaper>> {
        return withContext(Dispatchers.IO) {
            try {
                // Get all wallpapers and filter by query
                val response = api.getWallpapers(maxResults = 100)
                val filtered = response.resources.filter { wallpaper ->
                    wallpaper.publicId.contains(query, ignoreCase = true) ||
                    wallpaper.tags.any { it.contains(query, ignoreCase = true) }
                }
                Result.success(filtered)
            } catch (e: Exception) {
                Log.e("CloudinaryRepo", "Error searching wallpapers", e)
                Result.failure(e)
            }
        }
    }
}
