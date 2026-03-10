package com.autowall.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WallpaperReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("WallpaperReceiver", "Alarm received")
        
        val typeString = intent.getStringExtra("TYPE") ?: return
        val type = WallpaperManagerHelper.ScreenType.valueOf(typeString)
        val intervalMillis = intent.getLongExtra("INTERVAL", 0L)
        val modeString = intent.getStringExtra("MODE") ?: WallpaperManagerHelper.RotationMode.INTERVAL.name
        val mode = WallpaperManagerHelper.RotationMode.valueOf(modeString)

        // Acquire WakeLock to ensure CPU runs during async operation
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "WallpaperApp:RotationWakeLock")
        wakeLock.acquire(10 * 60 * 1000L /*10 minutes*/)

        val pendingResult = goAsync()
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("WallpaperReceiver", "Changing wallpaper for $type")
                val nextPath = WallpaperManagerHelper.getNextWallpaperPath(context, type)
                if (nextPath != null) {
                    WallpaperManagerHelper.setWallpaper(context, nextPath, type)
                    withContext(Dispatchers.Main) {
                        // Optional: Toast for debugging, remove for production if annoying
                        // Toast.makeText(context, "Wallpaper updated", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.d("WallpaperReceiver", "No wallpaper path found")
                }

                rescheduleAlarm(context, type, intervalMillis, mode)

            } catch (e: Exception) {
                Log.e("WallpaperReceiver", "Error changing wallpaper", e)
            } finally {
                wakeLock.release()
                pendingResult.finish()
            }
        }
    }

    private fun rescheduleAlarm(context: Context, type: WallpaperManagerHelper.ScreenType, intervalMillis: Long, mode: WallpaperManagerHelper.RotationMode) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val nextIntent = Intent(context, WallpaperReceiver::class.java).apply {
            putExtra("TYPE", type.name)
            putExtra("INTERVAL", intervalMillis)
            putExtra("MODE", mode.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.ordinal,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime: Long
        val alarmType: Int

        if (mode == WallpaperManagerHelper.RotationMode.DAILY) {
            // Schedule for next day same time
            // We assume the current alarm fired at the correct time, so just add 24 hours
            // But to be safe and correct with wall clock (DST etc), we should use Calendar
            val calendar = java.util.Calendar.getInstance()
            calendar.timeInMillis = System.currentTimeMillis()
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
            triggerTime = calendar.timeInMillis
            alarmType = AlarmManager.RTC_WAKEUP
        } else {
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
        Log.d("WallpaperReceiver", "Rescheduled alarm for $type mode $mode")
    }
}
