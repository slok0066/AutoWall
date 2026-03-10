package com.autowall.app

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.widget.Toast
import com.autowall.app.data.CloudinaryWallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object WallpaperDownloadManager {
    
    private const val DOWNLOAD_FOLDER = "AutoWall"
    
    fun getDownloadDirectory(): File {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val autoWallDir = File(downloadsDir, DOWNLOAD_FOLDER)
        if (!autoWallDir.exists()) {
            autoWallDir.mkdirs()
        }
        return autoWallDir
    }
    
    fun downloadWallpaper(context: Context, wallpaper: CloudinaryWallpaper): Boolean {
        try {
            // Create consistent filename based on publicId to prevent duplicates
            val cleanId = wallpaper.publicId.replace("/", "_").replace(" ", "_")
            val fileName = "library_${cleanId}.jpg"
            
            // Check if already downloaded
            val downloadDir = getDownloadDirectory()
            val existingFile = File(downloadDir, fileName)
            if (existingFile.exists()) {
                Toast.makeText(context, "Already downloaded", Toast.LENGTH_SHORT).show()
                return false
            }
            
            val downloadUrl = wallpaper.getFullUrl()
            
            val request = DownloadManager.Request(Uri.parse(downloadUrl))
                .setTitle("AutoWall")
                .setDescription("Downloading wallpaper...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "$DOWNLOAD_FOLDER/$fileName"
                )
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            
            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)
            
            Toast.makeText(context, "Download started...", Toast.LENGTH_SHORT).show()
            return true
            
        } catch (e: Exception) {
            Log.e("WallpaperDownload", "Error downloading wallpaper", e)
            Toast.makeText(context, "Download failed: ${e.message}", Toast.LENGTH_SHORT).show()
            return false
        }
    }
    
    suspend fun getDownloadedWallpapers(): List<File> = withContext(Dispatchers.IO) {
        try {
            val downloadDir = getDownloadDirectory()
            val files = downloadDir.listFiles { file ->
                file.isFile && file.name.startsWith("library_") && 
                (file.name.endsWith(".jpg") || file.name.endsWith(".jpeg") || file.name.endsWith(".png"))
            }?.toList() ?: emptyList()
            
            // Sort by newest first (descending modification time)
            files.sortedByDescending { it.lastModified() }
        } catch (e: Exception) {
            Log.e("WallpaperDownload", "Error getting downloaded wallpapers", e)
            emptyList()
        }
    }
    
    fun deleteDownloadedWallpaper(file: File): Boolean {
        return try {
            file.delete()
        } catch (e: Exception) {
            Log.e("WallpaperDownload", "Error deleting file", e)
            false
        }
    }
    
    suspend fun addDownloadedToRotation(
        context: Context,
        file: File,
        type: WallpaperManagerHelper.ScreenType
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            // Copy file to internal storage
            val internalFile = File(context.filesDir, "wp_${System.currentTimeMillis()}.jpg")
            file.copyTo(internalFile, overwrite = true)
            
            // Add to wallpaper rotation
            WallpaperManagerHelper.addWallpaperPath(context, internalFile.absolutePath, type)
            true
        } catch (e: Exception) {
            Log.e("WallpaperDownload", "Error adding to rotation", e)
            false
        }
    }
    
    suspend fun downloadAndAddToRotation(
        context: Context,
        wallpaper: CloudinaryWallpaper,
        type: WallpaperManagerHelper.ScreenType
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            // Download directly to internal storage
            val fileName = "wp_${System.currentTimeMillis()}.jpg"
            val internalFile = File(context.filesDir, fileName)
            
            // Download the image
            val url = java.net.URL(wallpaper.getFullUrl())
            url.openStream().use { input ->
                internalFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            // Add to wallpaper rotation
            WallpaperManagerHelper.addWallpaperPath(context, internalFile.absolutePath, type)
            true
        } catch (e: Exception) {
            Log.e("WallpaperDownload", "Error downloading and adding to rotation", e)
            false
        }
    }
}
