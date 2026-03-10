package com.autowall.app

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class WallpaperWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {
    override fun doWork(): Result {
        val typeString = inputData.getString("TYPE") ?: return Result.failure()
        val type = WallpaperManagerHelper.ScreenType.valueOf(typeString)
        
        val nextPath = WallpaperManagerHelper.getNextWallpaperPath(applicationContext, type)
        if (nextPath != null) {
            WallpaperManagerHelper.setWallpaper(applicationContext, nextPath, type)
            return Result.success()
        }
        return Result.failure()
    }
}
