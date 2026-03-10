package com.autowall.app

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _homeWallpaperPaths = MutableStateFlow<List<String>>(emptyList())
    val homeWallpaperPaths: StateFlow<List<String>> = _homeWallpaperPaths.asStateFlow()

    private val _lockWallpaperPaths = MutableStateFlow<List<String>>(emptyList())
    val lockWallpaperPaths: StateFlow<List<String>> = _lockWallpaperPaths.asStateFlow()

    private val _isHomeRotationEnabled = MutableStateFlow(false)
    val isHomeRotationEnabled: StateFlow<Boolean> = _isHomeRotationEnabled.asStateFlow()

    private val _isLockRotationEnabled = MutableStateFlow(false)
    val isLockRotationEnabled: StateFlow<Boolean> = _isLockRotationEnabled.asStateFlow()

    private val _homeRotationMode = MutableStateFlow(WallpaperManagerHelper.RotationMode.INTERVAL)
    val homeRotationMode: StateFlow<WallpaperManagerHelper.RotationMode> = _homeRotationMode.asStateFlow()

    private val _lockRotationMode = MutableStateFlow(WallpaperManagerHelper.RotationMode.INTERVAL)
    val lockRotationMode: StateFlow<WallpaperManagerHelper.RotationMode> = _lockRotationMode.asStateFlow()

    private val workManager = WorkManager.getInstance(application)
    
    private fun getWorkName(type: WallpaperManagerHelper.ScreenType) = "wallpaper_rotation_work_${type.name}"

    init {
        loadImages()
        checkStatus(WallpaperManagerHelper.ScreenType.HOME)
        checkStatus(WallpaperManagerHelper.ScreenType.LOCK)
    }

    fun loadImages() {
        viewModelScope.launch(Dispatchers.IO) {
            _homeWallpaperPaths.value = WallpaperManagerHelper.getSavedWallpaperPaths(getApplication(), WallpaperManagerHelper.ScreenType.HOME)
            _lockWallpaperPaths.value = WallpaperManagerHelper.getSavedWallpaperPaths(getApplication(), WallpaperManagerHelper.ScreenType.LOCK)
        }
    }

    fun addImages(uris: List<Uri>, type: WallpaperManagerHelper.ScreenType) {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            uris.forEach { uri ->
                val path = WallpaperManagerHelper.saveImageToInternalStorage(context, uri)
                if (path != null) {
                    WallpaperManagerHelper.addWallpaperPath(context, path, type)
                }
            }
            loadImages()
        }
    }

    fun removeImage(path: String, type: WallpaperManagerHelper.ScreenType) {
        viewModelScope.launch(Dispatchers.IO) {
            WallpaperManagerHelper.removeWallpaperPath(getApplication(), path, type)
            loadImages()
        }
    }

    fun reorderImages(newPaths: List<String>, type: WallpaperManagerHelper.ScreenType) {
        // Update StateFlow immediately for UI responsiveness
        if (type == WallpaperManagerHelper.ScreenType.HOME) {
            _homeWallpaperPaths.value = newPaths
        } else {
            _lockWallpaperPaths.value = newPaths
        }
        
        // Persist in background
        viewModelScope.launch(Dispatchers.IO) {
            WallpaperManagerHelper.saveOrderedPaths(getApplication(), type, newPaths)
        }
    }

    fun shuffleImages(type: WallpaperManagerHelper.ScreenType) {
        viewModelScope.launch(Dispatchers.IO) {
            WallpaperManagerHelper.shuffleWallpapers(getApplication(), type)
            loadImages()
        }
    }

    fun startRotation(
        type: WallpaperManagerHelper.ScreenType,
        mode: WallpaperManagerHelper.RotationMode,
        intervalMinutes: Long = 15,
        dailyTimeMinutes: Int = 0
    ) {
        val context = getApplication<Application>()
        
        // Reset index to start from first wallpaper
        WallpaperManagerHelper.resetIndex(context, type)
        
        // Save state
        WallpaperManagerHelper.saveRotationState(context, type, true, intervalMinutes, mode, dailyTimeMinutes)

        // Set the first wallpaper IMMEDIATELY
        viewModelScope.launch(Dispatchers.IO) {
            val nextPath = WallpaperManagerHelper.getNextWallpaperPath(context, type)
            if (nextPath != null) {
                WallpaperManagerHelper.setWallpaper(context, nextPath, type)
            }
        }
        
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, WallpaperReceiver::class.java).apply {
            putExtra("TYPE", type.name)
            putExtra("INTERVAL", intervalMinutes * 60 * 1000)
            putExtra("MODE", mode.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.ordinal, // Unique request code
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime: Long
        val alarmType: Int

        if (mode == WallpaperManagerHelper.RotationMode.DAILY) {
            val calendar = java.util.Calendar.getInstance()
            val hour = dailyTimeMinutes / 60
            val minute = dailyTimeMinutes % 60
            calendar.set(java.util.Calendar.HOUR_OF_DAY, hour)
            calendar.set(java.util.Calendar.MINUTE, minute)
            calendar.set(java.util.Calendar.SECOND, 0)
            calendar.set(java.util.Calendar.MILLISECOND, 0)

            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
            triggerTime = calendar.timeInMillis
            alarmType = AlarmManager.RTC_WAKEUP
        } else {
            val intervalMillis = intervalMinutes * 60 * 1000
            triggerTime = SystemClock.elapsedRealtime() + intervalMillis
            alarmType = AlarmManager.ELAPSED_REALTIME_WAKEUP
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    alarmType,
                    triggerTime,
                    pendingIntent
                )
            } else {
                // Fallback to inexact alarm if permission is missing
                alarmManager.setAndAllowWhileIdle(
                    alarmType,
                    triggerTime,
                    pendingIntent
                )
            }
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                alarmType,
                triggerTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                alarmType,
                triggerTime,
                pendingIntent
            )
        }
        
        // Cancel any existing WorkManager work for this type (cleanup)
        workManager.cancelUniqueWork(getWorkName(type))

        updateStatus(type, true)
        Toast.makeText(context, "${type.name} Rotation started", Toast.LENGTH_SHORT).show()
    }

    fun stopRotation(type: WallpaperManagerHelper.ScreenType) {
        val context = getApplication<Application>()
        
        // Save state (only update enabled flag)
        WallpaperManagerHelper.setRotationEnabled(context, type, false)
        
        // Cancel WorkManager
        workManager.cancelUniqueWork(getWorkName(type))
        
        // Cancel AlarmManager
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, WallpaperReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.ordinal,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }

        updateStatus(type, false)
        Toast.makeText(context, "${type.name} Rotation stopped", Toast.LENGTH_SHORT).show()
    }

    private fun checkStatus(type: WallpaperManagerHelper.ScreenType) {
        val context = getApplication<Application>()
        val isEnabled = WallpaperManagerHelper.isRotationEnabled(context, type)
        updateStatus(type, isEnabled)
        
        val mode = WallpaperManagerHelper.getRotationMode(context, type)
        if (type == WallpaperManagerHelper.ScreenType.HOME) {
            _homeRotationMode.value = mode
        } else {
            _lockRotationMode.value = mode
        }
    }
    
    private fun updateStatus(type: WallpaperManagerHelper.ScreenType, isEnabled: Boolean) {
        if (type == WallpaperManagerHelper.ScreenType.HOME) {
            _isHomeRotationEnabled.value = isEnabled
        } else {
            _isLockRotationEnabled.value = isEnabled
        }
    }
}
