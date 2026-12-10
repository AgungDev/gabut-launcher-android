package com.ganz.launcher.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ganz.launcher.data.db.dao.DockAppDao
import com.ganz.launcher.data.db.dao.FavoriteAppDao
import com.ganz.launcher.data.db.dao.RecentAppDao
import com.ganz.launcher.data.db.dao.SettingsDao
import com.ganz.launcher.data.db.dao.WidgetConfigDao
import com.ganz.launcher.data.db.entity.DockAppEntity
import com.ganz.launcher.data.db.entity.FavoriteAppEntity
import com.ganz.launcher.data.db.entity.RecentAppEntity
import com.ganz.launcher.data.db.entity.ThemeSettingsEntity
import com.ganz.launcher.data.db.entity.WidgetConfigEntity

@Database(
    entities = [
        ThemeSettingsEntity::class,
        FavoriteAppEntity::class,
        RecentAppEntity::class,
        DockAppEntity::class,
        WidgetConfigEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LauncherDatabase : RoomDatabase() {

    abstract fun settingsDao(): SettingsDao
    abstract fun favoriteAppDao(): FavoriteAppDao
    abstract fun recentAppDao(): RecentAppDao
    abstract fun dockAppDao(): DockAppDao
    abstract fun widgetConfigDao(): WidgetConfigDao

    companion object {
        @Volatile
        private var INSTANCE: LauncherDatabase? = null

        fun getInstance(context: Context): LauncherDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LauncherDatabase::class.java,
                    "gabut_launcher.db"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        seedDefaultData(db)
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private fun seedDefaultData(db: SupportSQLiteDatabase) {
            try {
                db.execSQL(
                    "INSERT OR REPLACE INTO theme_settings (id, isAutoTheme, mainBgHex, secBgHex, glassPanelHex, violetHex, blueHex, cyanHex, wallpaperUri) " +
                    "VALUES (1, 1, '#050713', '#10152B', '#171B35', '#842BFF', '#287BFF', '#36CFFF', '')"
                )

                db.execSQL(
                    "INSERT OR REPLACE INTO favorite_apps (packageName, orderIndex) VALUES " +
                    "('com.google.android.youtube', 0), " +
                    "('com.whatsapp', 1), " +
                    "('com.android.chrome', 2), " +
                    "('com.android.vending', 3)"
                )

                db.execSQL(
                    "INSERT OR REPLACE INTO dock_apps (positionIndex, packageName) VALUES " +
                    "(0, 'com.android.dialer'), " +
                    "(1, 'com.android.mms'), " +
                    "(2, 'app_drawer_action'), " +
                    "(3, 'com.android.camera'), " +
                    "(4, 'com.android.settings')"
                )

                db.execSQL(
                    "INSERT OR REPLACE INTO widget_configs (widgetId, widgetType, widgetSize, pageIndex, displayOrder) VALUES " +
                    "('w1', 'CLOCK_DATE', 'MEDIUM', 1, 0), " +
                    "('w2', 'WEATHER', 'SMALL', 1, 1), " +
                    "('w3', 'SEARCH_BAR', 'FULL', 1, 2), " +
                    "('w4', 'FAVORITES', 'MEDIUM', 1, 3), " +
                    "('w5', 'SHORTCUTS', 'SMALL', 1, 4), " +
                    "('w6', 'RECENTS', 'FULL', 1, 5), " +
                    "('w7', 'PERFORMANCE', 'FULL', 0, 6), " +
                    "('w8', 'FAVORITES', 'FULL', 2, 7)"
                )
            } catch (e: Exception) {
                // Fail gracefully
            }
        }
    }
}
