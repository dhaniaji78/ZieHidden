package com.ziehidden.app

import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import java.util.concurrent.TimeUnit

object UnusedAppDetector {

    fun getUnusedApps(context: Context, daysThreshold: Long = 30): List<String> {
        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.DAYS.toMillis(daysThreshold)

        val stats: List<UsageStats> = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        ) ?: return emptyList()

        // Kumpulkan waktu terakhir dipakai untuk setiap package
        val lastUsedMap = stats.associate { it.packageName to it.lastTimeUsed }
        val pm = context.packageManager
        val unusedApps = mutableListOf<String>()

        val installedApps = pm.getInstalledApplications(0)
        for (app in installedApps) {
            // Lewati aplikasi sistem bawaan
            val isSystemApp = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystemApp || app.packageName == context.packageName) continue

            val lastUsed = lastUsedMap[app.packageName] ?: 0L
            // Jika belum pernah dibuka atau terakhir dibuka lebih dari batas hari
            if (lastUsed == 0L || (endTime - lastUsed) > TimeUnit.DAYS.toMillis(daysThreshold)) {
                val appName = pm.getApplicationLabel(app).toString()
                unusedApps.add("$appName (${app.packageName})")
            }
        }
        return unusedApps
    }
}
