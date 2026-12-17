package com.ganz.launcher.core.platform

import java.util.Locale

/**
 * Policy for permanently pinned favorite apps in the `com.ganz.*` family
 * (e.g., `com.ganz.neraca`). These apps always appear first in Favorites
 * and cannot be removed from Favorites.
 */
object PinnedFavorites {
    private const val PINNED_PREFIX = "com.ganz."
    private const val LAUNCHER_PACKAGE = "com.ganz.launcher"

    fun isPinnedPackage(packageName: String): Boolean {
        val lower = packageName.trim().lowercase(Locale.ROOT)
        return lower.startsWith(PINNED_PREFIX) && lower != LAUNCHER_PACKAGE
    }

    fun getInstalledPinnedPackages(installedApps: List<AppInfo>): Set<String> {
        return installedApps
            .asSequence()
            .filter { isPinnedPackage(it.packageName) }
            .map { it.packageName }
            .toSet()
    }

    fun mergeFavoritePackages(
        userFavorites: Set<String>,
        installedApps: List<AppInfo>
    ): Set<String> {
        val pinned = getInstalledPinnedPackages(installedApps)
        if (pinned.isEmpty()) return userFavorites
        return buildSet {
            addAll(pinned)
            addAll(userFavorites)
        }
    }

    fun resolveOrderedFavoriteApps(
        installedApps: List<AppInfo>,
        userFavorites: Set<String>,
        appsByPackage: Map<String, AppInfo> = installedApps.associateBy { it.packageName }
    ): List<AppInfo> {
        val pinnedApps = installedApps
            .filter { isPinnedPackage(it.packageName) }
            .sortedBy { it.label.lowercase(Locale.ROOT) }
        val pinnedSet = pinnedApps.map { it.packageName }.toSet()

        val otherFavs = userFavorites
            .asSequence()
            .filterNot { it in pinnedSet }
            .mapNotNull { appsByPackage[it] }
            .toList()

        val combined = pinnedApps + otherFavs
        return if (combined.isNotEmpty()) {
            combined
        } else {
            installedApps.take(4)
        }
    }
}
