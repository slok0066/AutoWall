package com.autowall.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Boot completed, rescheduling wallpapers")
            rescheduleRotation(context, WallpaperManagerHelper.ScreenType.HOME)
            rescheduleRotation(context, WallpaperManagerHelper.ScreenType.LOCK)
        }
    }

    private fun rescheduleRotation(context: Context, type: WallpaperManagerHelper.ScreenType) {
        if (!WallpaperManagerHelper.isRotationEnabled(context, type)) return

        val intervalMinutes = WallpaperManagerHelper.getRotationInterval(context, type)
        val mode = WallpaperManagerHelper.getRotationMode(context, type)
        val dailyTimeMinutes = WallpaperManagerHelper.getRotationTime(context, type)
        
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, WallpaperReceiver::class.java).apply {
            putExtra("TYPE", type.name)
            putExtra("INTERVAL", intervalMinutes * 60 * 1000)
            putExtra("MODE", mode.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.ordinal,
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
    }
}
