package com.autowall.app

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.edit
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object WallpaperManagerHelper {

    private const val PREFS_NAME = "wallpaper_prefs"
    
    // Keys for Home Screen
    private const val KEY_HOME_PATHS = "home_wallpaper_paths"
    private const val KEY_HOME_INDEX = "home_current_index"
    
    // Keys for Lock Screen
    private const val KEY_LOCK_PATHS = "lock_wallpaper_paths"
    private const val KEY_LOCK_INDEX = "lock_current_index"

    // Keys for Rotation State
    private const val KEY_HOME_ENABLED = "home_rotation_enabled"
    private const val KEY_LOCK_ENABLED = "lock_rotation_enabled"
    private const val KEY_HOME_INTERVAL = "home_rotation_interval"
    private const val KEY_LOCK_INTERVAL = "lock_rotation_interval"
    private const val KEY_HOME_MODE = "home_rotation_mode"
    private const val KEY_LOCK_MODE = "lock_rotation_mode"
    private const val KEY_HOME_TIME = "home_rotation_time"
    private const val KEY_LOCK_TIME = "lock_rotation_time"
    
    // Keys for Ordered Paths
    private const val KEY_HOME_PATHS_ORDERED = "home_wallpaper_paths_ordered"
    private const val KEY_LOCK_PATHS_ORDERED = "lock_wallpaper_paths_ordered"

    enum class ScreenType {
        HOME, LOCK
    }

    enum class RotationMode {
        INTERVAL, DAILY
    }

    fun saveRotationState(context: Context, type: ScreenType, isEnabled: Boolean, intervalMinutes: Long, mode: RotationMode = RotationMode.INTERVAL, timeMinutes: Int = 0) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val enabledKey = if (type == ScreenType.HOME) KEY_HOME_ENABLED else KEY_LOCK_ENABLED
        val intervalKey = if (type == ScreenType.HOME) KEY_HOME_INTERVAL else KEY_LOCK_INTERVAL
        val modeKey = if (type == ScreenType.HOME) KEY_HOME_MODE else KEY_LOCK_MODE
        val timeKey = if (type == ScreenType.HOME) KEY_HOME_TIME else KEY_LOCK_TIME
        
        prefs.edit {
            putBoolean(enabledKey, isEnabled)
            putLong(intervalKey, intervalMinutes)
            putString(modeKey, mode.name)
            putInt(timeKey, timeMinutes)
        }
    }

    fun setRotationEnabled(context: Context, type: ScreenType, isEnabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val enabledKey = if (type == ScreenType.HOME) KEY_HOME_ENABLED else KEY_LOCK_ENABLED
        prefs.edit { putBoolean(enabledKey, isEnabled) }
    }

    fun getRotationMode(context: Context, type: ScreenType): RotationMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (type == ScreenType.HOME) KEY_HOME_MODE else KEY_LOCK_MODE
        val modeName = prefs.getString(key, RotationMode.INTERVAL.name)
        return try {
            RotationMode.valueOf(modeName ?: RotationMode.INTERVAL.name)
        } catch (e: Exception) {
            RotationMode.INTERVAL
        }
    }

    fun getRotationTime(context: Context, type: ScreenType): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (type == ScreenType.HOME) KEY_HOME_TIME else KEY_LOCK_TIME
        return prefs.getInt(key, 0) // Minutes from midnight
    }

    fun isRotationEnabled(context: Context, type: ScreenType): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (type == ScreenType.HOME) KEY_HOME_ENABLED else KEY_LOCK_ENABLED
        return prefs.getBoolean(key, false)
    }

    fun getRotationInterval(context: Context, type: ScreenType): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (type == ScreenType.HOME) KEY_HOME_INTERVAL else KEY_LOCK_INTERVAL
        return prefs.getLong(key, 15)
    }

    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val fileName = "wp_${UUID.randomUUID()}.jpg"
            val file = File(context.filesDir, fileName)
            val outputStream = FileOutputStream(file)
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getSavedWallpaperPaths(context: Context, type: ScreenType): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (type == ScreenType.HOME) KEY_HOME_PATHS_ORDERED else KEY_LOCK_PATHS_ORDERED
        val jsonString = prefs.getString(key, null)
        
        if (jsonString != null) {
            val list = mutableListOf<String>()
            try {
                val jsonArray = org.json.JSONArray(jsonString)
                for (i in 0 until jsonArray.length()) {
                    list.add(jsonArray.getString(i))
                }
                return list
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Fallback to old Set for migration
        val oldKey = if (type == ScreenType.HOME) KEY_HOME_PATHS else KEY_LOCK_PATHS
        val oldSet = prefs.getStringSet(oldKey, emptySet()) ?: emptySet()
        if (oldSet.isNotEmpty()) {
            val list = oldSet.toList()
            saveOrderedPaths(context, type, list) // Migrate
            return list
        }
        return emptyList()
    }
    
    fun saveOrderedPaths(context: Context, type: ScreenType, paths: List<String>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (type == ScreenType.HOME) KEY_HOME_PATHS_ORDERED else KEY_LOCK_PATHS_ORDERED
        val jsonArray = org.json.JSONArray(paths)
        prefs.edit { putString(key, jsonArray.toString()) }
    }

    fun addWallpaperPath(context: Context, path: String, type: ScreenType) {
        val currentPaths = getSavedWallpaperPaths(context, type).toMutableList()
        if (!currentPaths.contains(path)) {
            currentPaths.add(path)
            saveOrderedPaths(context, type, currentPaths)
        }
    }

    fun removeWallpaperPath(context: Context, path: String, type: ScreenType) {
        val currentPaths = getSavedWallpaperPaths(context, type).toMutableList()
        if (currentPaths.remove(path)) {
            saveOrderedPaths(context, type, currentPaths)
        }
        
        // Only delete file if it's not used in the other list
        val otherType = if (type == ScreenType.HOME) ScreenType.LOCK else ScreenType.HOME
        val otherPaths = getSavedWallpaperPaths(context, otherType)
        if (!otherPaths.contains(path)) {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }
    }

    fun getNextWallpaperPath(context: Context, type: ScreenType): String? {
        val paths = getSavedWallpaperPaths(context, type)
        if (paths.isEmpty()) return null

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val indexKey = if (type == ScreenType.HOME) KEY_HOME_INDEX else KEY_LOCK_INDEX
        
        var currentIndex = prefs.getInt(indexKey, 0)

        // Always loop back to start if index exceeds list size
        if (currentIndex >= paths.size) {
            currentIndex = 0
        }

        val path = paths[currentIndex]

        // Update index for next time, using modulo to ensure it loops
        val nextIndex = (currentIndex + 1) % paths.size
        prefs.edit {
            putInt(indexKey, nextIndex)
        }

        return path
    }

    fun shuffleWallpapers(context: Context, type: ScreenType) {
        val currentPaths = getSavedWallpaperPaths(context, type).toMutableList()
        if (currentPaths.isNotEmpty()) {
            currentPaths.shuffle()
            saveOrderedPaths(context, type, currentPaths)
        }
    }

    fun resetIndex(context: Context, type: ScreenType) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val indexKey = if (type == ScreenType.HOME) KEY_HOME_INDEX else KEY_LOCK_INDEX
        prefs.edit {
            putInt(indexKey, 0)
        }
    }

    fun setWallpaper(context: Context, path: String, type: ScreenType): Boolean {
        return try {
            val file = File(path)
            if (!file.exists()) {
                android.util.Log.e("WallpaperHelper", "File does not exist: $path")
                return false
            }
            
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            if (bitmap == null) {
                android.util.Log.e("WallpaperHelper", "Failed to decode bitmap from: $path")
                return false
            }
            
            val wallpaperManager = WallpaperManager.getInstance(context)
            
            if (type == ScreenType.LOCK) {
                // Check if device supports separate lock screen wallpaper
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    try {
                        // Try setting lock screen wallpaper
                        wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                        android.util.Log.d("WallpaperHelper", "Lock screen wallpaper set successfully")
                        return true
                    } catch (e: Exception) {
                        android.util.Log.e("WallpaperHelper", "Lock screen not supported, setting both screens", e)
                        // If lock screen setting fails, set both (some devices don't support separate lock screen)
                        wallpaperManager.setBitmap(bitmap, null, true)
                        return true
                    }
                } else {
                    // For older Android versions, set both screens
                    android.util.Log.d("WallpaperHelper", "Android < N, setting both screens")
                    wallpaperManager.setBitmap(bitmap, null, true)
                    return true
                }
            } else {
                // Set home screen wallpaper
                wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                android.util.Log.d("WallpaperHelper", "Home screen wallpaper set successfully")
                return true
            }
        } catch (e: Exception) {
            android.util.Log.e("WallpaperHelper", "Failed to set wallpaper", e)
            e.printStackTrace()
            false
        }
    }
}
