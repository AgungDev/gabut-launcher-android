package com.ganz.launcher.core.platform

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import java.util.Locale

object PackageManagerHelper {

    private const val TAG = "PackageManagerHelper"

    fun getInstalledApps(context: Context, iconCache: AppIconCache? = null): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = try {
            pm.queryIntentActivities(intent, 0)
        } catch (e: Exception) {
            Log.e(TAG, "Error querying launcher intent activities", e)
            emptyList()
        }

        val appList = mutableListOf<AppInfo>()
        val seenPackages = mutableSetOf<String>()

        for (ri in resolveInfos) {
            val packageName = ri.activityInfo.packageName
            if (seenPackages.contains(packageName)) continue
            seenPackages.add(packageName)

            val label = ri.loadLabel(pm).toString()

            val iconBitmap = if (iconCache != null) {
                iconCache.getOrLoadIcon(context, packageName) {
                    try {
                        ri.loadIcon(pm)
                    } catch (e: Exception) {
                        pm.defaultActivityIcon
                    }
                }
            } else {
                val icon = try {
                    ri.loadIcon(pm)
                } catch (e: Exception) {
                    pm.defaultActivityIcon
                }
                try {
                    icon.toBitmap(width = 96, height = 96, config = android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
                } catch (e: Exception) {
                    null
                }
            }

            val appInfo = ri.activityInfo.applicationInfo
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            val canUninstall = !isSystem || isUpdatedSystem

            val lowerPkg = packageName.lowercase(Locale.ROOT)
            val lowerLabel = label.lowercase(Locale.ROOT)

            val isMedia = isMediaApp(appInfo, lowerPkg, lowerLabel)
            val category = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                appInfo.category
            } else {
                null
            }
            val isGame = isGamePackage(
                category = category,
                flags = appInfo.flags,
                packageName = lowerPkg,
                isSystemApp = isSystem
            )

            val firstInstall = try {
                pm.getPackageInfo(packageName, 0).firstInstallTime
            } catch (e: Exception) {
                0L
            }

            appList.add(
                AppInfo(
                    packageName = packageName,
                    label = label,
                    icon = null,
                    iconBitmap = iconBitmap,
                    isSystemApp = isSystem,
                    isMediaApp = isMedia,
                    isGameApp = isGame,
                    canUninstall = canUninstall,
                    firstInstallTime = firstInstall
                )
            )
        }

        return appList.sortedBy { it.label.lowercase(Locale.ROOT) }
    }

    private fun isMediaApp(appInfo: ApplicationInfo, packageName: String, label: String): Boolean {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return true
            }
        }
        val mediaKeywords = listOf(
            "youtube", "spotify", "music", "video", "media", "camera", "kamera",
            "galeri", "gallery", "foto", "photo", "player", "tiktok", "netflix",
            "tv", "sound", "radio", "podcast", "stream", "vlc", "mp3"
        )
        return mediaKeywords.any { packageName.contains(it) || label.contains(it) }
    }

    @Suppress("DEPRECATION")
    fun isGamePackage(
        category: Int?,
        flags: Int,
        packageName: String,
        isSystemApp: Boolean
    ): Boolean {
        val lowerPkg = packageName.lowercase(Locale.ROOT)
        if (lowerPkg == "com.ganz.launcher") return false
        if (category == ApplicationInfo.CATEGORY_GAME) return true
        if ((flags and ApplicationInfo.FLAG_IS_GAME) != 0) return true
        if (isSystemApp) return false

        val knownGamePackages = listOf(
            "com.mobile.legends",
            "com.tencent.ig",
            "com.pubg.",
            "com.dts.freefire",
            "com.mihoyo.",
            "com.hoyoverse.",
            "com.supercell.",
            "com.roblox.",
            "com.mojang.minecraft",
            "com.activision.callofduty",
            "com.garena.game",
            "com.riotgames.",
            "com.gameloft.",
            "com.king.",
            "com.kiloo.subwaysurf",
            "com.innersloth.",
            "com.nianticlabs.",
            "com.netease.",
            "com.ea.gp.",
            "com.ea.game.",
            "com.miniclip.",
            "com.rovio.",
            "com.zynga.",
            "com.konami.",
            "com.igg."
        )
        return knownGamePackages.any { lowerPkg.startsWith(it) || lowerPkg.contains(it) }
    }

    fun launchApp(context: Context, packageName: String) {
        val pm = context.packageManager
        val launchIntent = pm.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(launchIntent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to launch app $packageName", e)
                Toast.makeText(context, "Tidak dapat membuka aplikasi", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Aplikasi tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    fun openAppDetails(context: Context, packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open app info for $packageName", e)
        }
    }

    fun uninstallApp(context: Context, packageName: String) {
        try {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            if (isSystem && !isUpdatedSystem) {
                Toast.makeText(
                    context,
                    "Aplikasi sistem tidak dapat dicopot, membuka Info Aplikasi",
                    Toast.LENGTH_SHORT
                ).show()
                openAppDetails(context, packageName)
                return
            }
        } catch (_: Exception) {
            // Proceed to ACTION_DELETE fallback
        }

        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initiate uninstall for $packageName", e)
            openAppDetails(context, packageName)
        }
    }

    fun cleanLauncherMemory(context: Context) {
        try {
            System.gc()
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            am?.let {
                val memoryInfo = ActivityManager.MemoryInfo()
                it.getMemoryInfo(memoryInfo)
                val availMb = memoryInfo.availMem / (1024 * 1024)
                Toast.makeText(context, "Memori dibersihkan! RAM Tersedia: ${availMb} MB", Toast.LENGTH_SHORT).show()
            } ?: run {
                Toast.makeText(context, "Memori launcher telah dibersihkan", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Pembersihan memori selesai", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchDefaultDialer(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            launchApp(context, "com.android.dialer")
        }
    }

    fun launchDefaultContacts(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("content://contacts/people")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_APP_CONTACTS)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e2: Exception) {
                launchApp(context, "com.android.contacts")
            }
        }
    }

    fun launchDefaultGallery(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                type = "image/*"
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_APP_GALLERY)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e2: Exception) {
                launchApp(context, "com.google.android.apps.photos")
            }
        }
    }

    fun launchDefaultMusic(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                type = "audio/*"
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(android.provider.MediaStore.INTENT_ACTION_MUSIC_PLAYER).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e2: Exception) {
                launchApp(context, "com.google.android.music")
            }
        }
    }

    fun openDefaultHomeSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}

