package com.ganz.launcher.feature.home.widgets.performance

import org.junit.Assert.assertEquals
import org.junit.Test

class PerformanceMonitorTest {

    @Test
    fun computeUsagePercent_handlesNormalAndEdgeValues() {
        assertEquals(0, PerformanceMonitor.computeUsagePercent(0L, 100L))
        assertEquals(50, PerformanceMonitor.computeUsagePercent(50L, 100L))
        assertEquals(100, PerformanceMonitor.computeUsagePercent(150L, 100L))
        assertEquals(0, PerformanceMonitor.computeUsagePercent(10L, 0L))
        assertEquals(0, PerformanceMonitor.computeUsagePercent(-5L, 100L))
    }

    @Test
    fun formatBytesCompact_formatsUnitsCleanly() {
        val kb = 1024L
        val mb = kb * 1024L
        val gb = mb * 1024L

        assertEquals("512 B", PerformanceMonitor.formatBytesCompact(512L))
        assertEquals("64 KB", PerformanceMonitor.formatBytesCompact(64L * kb))
        assertEquals("256 MB", PerformanceMonitor.formatBytesCompact(256L * mb))
        assertEquals("4.5 GB", PerformanceMonitor.formatBytesCompact((4.5 * gb).toLong()))
        assertEquals("128 GB", PerformanceMonitor.formatBytesCompact(128L * gb))
    }

    @Test
    fun healthLabel_returnsExpectedTier() {
        assertEquals("Optimal", PerformanceMonitor.healthLabel(ramPercent = 40, diskPercent = 55))
        assertEquals("Normal", PerformanceMonitor.healthLabel(ramPercent = 65, diskPercent = 50))
        assertEquals("Tinggi", PerformanceMonitor.healthLabel(ramPercent = 50, diskPercent = 82))
        assertEquals("Penuh", PerformanceMonitor.healthLabel(ramPercent = 92, diskPercent = 45))
    }
}
