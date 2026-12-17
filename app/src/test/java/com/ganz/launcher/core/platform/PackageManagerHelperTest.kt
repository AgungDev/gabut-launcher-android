package com.ganz.launcher.core.platform

import android.content.pm.ApplicationInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PackageManagerHelperTest {

    @Test
    fun isGamePackage_detectsCategoryFlagAndKnownGames() {
        // Android O+ CATEGORY_GAME
        assertTrue(
            PackageManagerHelper.isGamePackage(
                category = ApplicationInfo.CATEGORY_GAME,
                flags = 0,
                packageName = "com.example.unknownapp",
                isSystemApp = false
            )
        )

        // Legacy FLAG_IS_GAME
        @Suppress("DEPRECATION")
        assertTrue(
            PackageManagerHelper.isGamePackage(
                category = null,
                flags = ApplicationInfo.FLAG_IS_GAME,
                packageName = "com.example.legacygame",
                isSystemApp = false
            )
        )

        // Known game package fallback
        assertTrue(
            PackageManagerHelper.isGamePackage(
                category = null,
                flags = 0,
                packageName = "com.mobile.legends",
                isSystemApp = false
            )
        )

        // Regular non-game app & launcher itself must not match
        assertFalse(
            PackageManagerHelper.isGamePackage(
                category = ApplicationInfo.CATEGORY_SOCIAL,
                flags = 0,
                packageName = "com.whatsapp",
                isSystemApp = false
            )
        )
        assertFalse(
            PackageManagerHelper.isGamePackage(
                category = ApplicationInfo.CATEGORY_GAME,
                flags = 0,
                packageName = "com.ganz.launcher",
                isSystemApp = false
            )
        )
    }
}
