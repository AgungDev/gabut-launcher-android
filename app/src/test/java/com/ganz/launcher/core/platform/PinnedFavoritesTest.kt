package com.ganz.launcher.core.platform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinnedFavoritesTest {

    @Test
    fun isPinnedPackage_matchesGanzAppsExceptLauncher() {
        assertTrue(PinnedFavorites.isPinnedPackage("com.ganz.neraca"))
        assertTrue(PinnedFavorites.isPinnedPackage("com.ganz.kasir"))
        assertTrue(PinnedFavorites.isPinnedPackage("COM.GANZ.NERACA"))
        assertFalse(PinnedFavorites.isPinnedPackage("com.ganz.launcher"))
        assertFalse(PinnedFavorites.isPinnedPackage("com.whatsapp"))
    }

    @Test
    fun resolveOrderedFavoriteApps_placesGanzAppsFirstEvenIfNotInUserFavorites() {
        val whatsapp = AppInfo(packageName = "com.whatsapp", label = "WhatsApp")
        val youtube = AppInfo(packageName = "com.google.android.youtube", label = "YouTube")
        val neraca = AppInfo(packageName = "com.ganz.neraca", label = "Neraca")
        val kasir = AppInfo(packageName = "com.ganz.kasir", label = "Kasir")
        val launcher = AppInfo(packageName = "com.ganz.launcher", label = "GABUT")

        val installed = listOf(whatsapp, youtube, neraca, kasir, launcher)
        val userFavs = setOf("com.whatsapp", "com.google.android.youtube")

        val ordered = PinnedFavorites.resolveOrderedFavoriteApps(
            installedApps = installed,
            userFavorites = userFavs
        )

        assertEquals(
            listOf("com.ganz.kasir", "com.ganz.neraca", "com.whatsapp", "com.google.android.youtube"),
            ordered.map { it.packageName }
        )
    }

    @Test
    fun mergeFavoritePackages_alwaysRetainsInstalledGanzApps() {
        val neraca = AppInfo(packageName = "com.ganz.neraca", label = "Neraca")
        val chrome = AppInfo(packageName = "com.android.chrome", label = "Chrome")

        // Even when user clears all favorites, com.ganz.neraca stays pinned
        val merged = PinnedFavorites.mergeFavoritePackages(
            userFavorites = emptySet(),
            installedApps = listOf(neraca, chrome)
        )

        assertTrue(merged.contains("com.ganz.neraca"))
        assertFalse(merged.contains("com.android.chrome"))
    }
}
