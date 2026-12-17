package com.ganz.launcher.feature.home.widgets.performance

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

@Immutable
data class DevicePerformanceSnapshot(
    val ramUsedBytes: Long = 0L,
    val ramTotalBytes: Long = 1L,
    val ramAvailableBytes: Long = 0L,
    val ramUsagePercent: Int = 0,
    val isLowMemory: Boolean = false,
    val diskUsedBytes: Long = 0L,
    val diskTotalBytes: Long = 1L,
    val diskAvailableBytes: Long = 0L,
    val diskUsagePercent: Int = 0
)

@Immutable
data class CleanMemoryResult(
    val totalFreedBytes: Long,
    val cacheFreedBytes: Long,
    val ramFreedBytes: Long,
    val updatedSnapshot: DevicePerformanceSnapshot
)

/**
 * Reads live device RAM & internal disk usage and performs safe local cache/memory cleanup
 * without requiring special permissions.
 */
object PerformanceMonitor {

    fun readSnapshot(context: Context): DevicePerformanceSnapshot {
        val (ramUsed, ramTotal, ramAvail, isLowMem) = readRamStats(context)
        val (diskUsed, diskTotal, diskAvail) = readDiskStats()

        return DevicePerformanceSnapshot(
            ramUsedBytes = ramUsed,
            ramTotalBytes = ramTotal,
            ramAvailableBytes = ramAvail,
            ramUsagePercent = computeUsagePercent(ramUsed, ramTotal),
            isLowMemory = isLowMem,
            diskUsedBytes = diskUsed,
            diskTotalBytes = diskTotal,
            diskAvailableBytes = diskAvail,
            diskUsagePercent = computeUsagePercent(diskUsed, diskTotal)
        )
    }

    suspend fun cleanMemory(context: Context): CleanMemoryResult = withContext(Dispatchers.IO) {
        val before = readSnapshot(context)

        var cacheFreed = 0L
        cacheFreed += clearDirectoryContents(context.cacheDir)
        context.externalCacheDir?.let { extCache ->
            cacheFreed += clearDirectoryContents(extCache)
        }

        // Request JVM garbage collection and give Android a brief moment to reclaim pages
        Runtime.getRuntime().gc()
        System.gc()
        delay(350L)

        val after = readSnapshot(context)
        val ramFreed = (after.ramAvailableBytes - before.ramAvailableBytes).coerceAtLeast(0L)
        val totalFreed = ramFreed + cacheFreed

        CleanMemoryResult(
            totalFreedBytes = totalFreed,
            cacheFreedBytes = cacheFreed,
            ramFreedBytes = ramFreed,
            updatedSnapshot = after
        )
    }

    fun computeUsagePercent(usedBytes: Long, totalBytes: Long): Int {
        if (totalBytes <= 0L) return 0
        val ratio = usedBytes.coerceIn(0L, totalBytes).toDouble() / totalBytes.toDouble()
        return (ratio * 100.0).roundToInt().coerceIn(0, 100)
    }

    fun formatBytesCompact(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        val gb = 1024.0 * 1024.0 * 1024.0
        val mb = 1024.0 * 1024.0
        val kb = 1024.0
        return when {
            safe >= gb -> {
                val value = safe / gb
                if (value >= 100.0) String.format(Locale.US, "%.0f GB", value)
                else String.format(Locale.US, "%.1f GB", value)
            }
            safe >= mb -> String.format(Locale.US, "%.0f MB", safe / mb)
            safe >= kb -> String.format(Locale.US, "%.0f KB", safe / kb)
            else -> "$safe B"
        }
    }

    fun healthLabel(ramPercent: Int, diskPercent: Int): String {
        val peak = maxOf(ramPercent, diskPercent)
        return when {
            peak >= 90 -> "Penuh"
            peak >= 80 -> "Tinggi"
            peak >= 60 -> "Normal"
            else -> "Optimal"
        }
    }

    private data class RamStats(
        val used: Long,
        val total: Long,
        val avail: Long,
        val lowMem: Boolean
    )

    private fun readRamStats(context: Context): RamStats {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            val total = info.totalMem.coerceAtLeast(1L)
            val avail = info.availMem.coerceIn(0L, total)
            val used = (total - avail).coerceAtLeast(0L)
            RamStats(used = used, total = total, avail = avail, lowMem = info.lowMemory)
        } catch (_: Exception) {
            RamStats(used = 0L, total = 1L, avail = 0L, lowMem = false)
        }
    }

    private fun readDiskStats(): Triple<Long, Long, Long> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes.coerceAtLeast(1L)
            val avail = stat.availableBytes.coerceIn(0L, total)
            val used = (total - avail).coerceAtLeast(0L)
            Triple(used, total, avail)
        } catch (_: Exception) {
            Triple(0L, 1L, 0L)
        }
    }

    private fun clearDirectoryContents(dir: File?): Long {
        if (dir == null || !dir.exists() || !dir.isDirectory) return 0L
        var freed = 0L
        val children = dir.listFiles() ?: return 0L
        for (child in children) {
            freed += deleteRecursivelyAndMeasure(child)
        }
        return freed
    }

    private fun deleteRecursivelyAndMeasure(file: File): Long {
        if (file.isDirectory) {
            var freed = 0L
            file.listFiles()?.forEach { child ->
                freed += deleteRecursivelyAndMeasure(child)
            }
            file.delete()
            return freed
        }
        val length = file.length()
        return if (file.delete()) length else 0L
    }
}
