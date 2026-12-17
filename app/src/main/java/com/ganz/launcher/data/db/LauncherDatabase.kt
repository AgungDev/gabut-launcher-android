package com.ganz.launcher.data.db

import android.content.Context
import android.os.Build
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ganz.launcher.data.db.dao.DockAppDao
import com.ganz.launcher.data.db.dao.FavoriteAppDao
import com.ganz.launcher.data.db.dao.HomeItemDao
import com.ganz.launcher.data.db.dao.RecentAppDao
import com.ganz.launcher.data.db.dao.SettingsDao
import com.ganz.launcher.data.db.dao.WidgetConfigDao
import com.ganz.launcher.data.db.entity.DockAppEntity
import com.ganz.launcher.data.db.entity.FavoriteAppEntity
import com.ganz.launcher.data.db.entity.HomeItemEntity
import com.ganz.launcher.data.db.entity.RecentAppEntity
import com.ganz.launcher.data.db.entity.ThemeSettingsEntity
import com.ganz.launcher.data.db.entity.WidgetConfigEntity

@Database(
    entities = [
        ThemeSettingsEntity::class,
        FavoriteAppEntity::class,
        RecentAppEntity::class,
        DockAppEntity::class,
        WidgetConfigEntity::class,
        HomeItemEntity::class,
    ],
    version = 9,
    exportSchema = false
)
abstract class LauncherDatabase : RoomDatabase() {

    abstract fun settingsDao(): SettingsDao
    abstract fun favoriteAppDao(): FavoriteAppDao
    abstract fun recentAppDao(): RecentAppDao
    abstract fun dockAppDao(): DockAppDao
    abstract fun widgetConfigDao(): WidgetConfigDao
    abstract fun homeItemDao(): HomeItemDao

    companion object {
        @Volatile
        private var INSTANCE: LauncherDatabase? = null

        private const val INSERT_DEFAULT_CLOCK_SQL =
            "INSERT OR IGNORE INTO `home_items` " +
                "(`id`, `itemType`, `pageIndex`, `colSpan`, `rowSpan`, `orderIndex`, `gridCol`, `gridRow`, " +
                "`packageName`, `folderTitle`, `folderPackagesCsv`, `appWidgetId`, `widgetProviderComponent`, `widgetLabel`) " +
                "VALUES ('default_gabut_clock', 'CLOCK_WIDGET', 0, 2, 1, -5, 0, 0, '', '', '', -1, '', 'Jam & Tanggal')"

        private const val INSERT_DEFAULT_PERFORMANCE_SQL =
            "INSERT OR IGNORE INTO `home_items` " +
                "(`id`, `itemType`, `pageIndex`, `colSpan`, `rowSpan`, `orderIndex`, `gridCol`, `gridRow`, " +
                "`packageName`, `folderTitle`, `folderPackagesCsv`, `appWidgetId`, `widgetProviderComponent`, `widgetLabel`) " +
                "VALUES ('default_gabut_performance', 'PERFORMANCE_WIDGET', 0, 2, 1, -4, 2, 0, '', '', '', -1, '', 'Cek Performa')"

        private const val INSERT_DEFAULT_FAVORITES_SQL =
            "INSERT OR IGNORE INTO `home_items` " +
                "(`id`, `itemType`, `pageIndex`, `colSpan`, `rowSpan`, `orderIndex`, `gridCol`, `gridRow`, " +
                "`packageName`, `folderTitle`, `folderPackagesCsv`, `appWidgetId`, `widgetProviderComponent`, `widgetLabel`) " +
                "VALUES ('default_gabut_favorites', 'FAVORITES_WIDGET', 0, 2, 1, -3, 0, 1, '', '', '', -1, '', 'Aplikasi Favorit')"

        private const val INSERT_DEFAULT_LOCK_SCREEN_SQL =
            "INSERT OR IGNORE INTO `home_items` " +
                "(`id`, `itemType`, `pageIndex`, `colSpan`, `rowSpan`, `orderIndex`, `gridCol`, `gridRow`, " +
                "`packageName`, `folderTitle`, `folderPackagesCsv`, `appWidgetId`, `widgetProviderComponent`, `widgetLabel`) " +
                "VALUES ('default_gabut_lock_screen', 'LOCK_SCREEN_WIDGET', 0, 2, 1, -2, 2, 1, '', '', '', -1, '', 'Kunci Layar')"

        private const val INSERT_DEFAULT_RECENTS_SQL =
            "INSERT OR IGNORE INTO `home_items` " +
                "(`id`, `itemType`, `pageIndex`, `colSpan`, `rowSpan`, `orderIndex`, `gridCol`, `gridRow`, " +
                "`packageName`, `folderTitle`, `folderPackagesCsv`, `appWidgetId`, `widgetProviderComponent`, `widgetLabel`) " +
                "VALUES ('default_gabut_recents', 'RECENTS_WIDGET', 0, 4, 1, -1, 0, 2, '', '', '', -1, '', 'Aplikasi Terbaru')"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `home_items` (
                        `id` TEXT NOT NULL,
                        `itemType` TEXT NOT NULL,
                        `pageIndex` INTEGER NOT NULL,
                        `colSpan` INTEGER NOT NULL,
                        `rowSpan` INTEGER NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `packageName` TEXT NOT NULL,
                        `folderTitle` TEXT NOT NULL,
                        `folderPackagesCsv` TEXT NOT NULL,
                        `appWidgetId` INTEGER NOT NULL,
                        `widgetProviderComponent` TEXT NOT NULL,
                        `widgetLabel` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("DELETE FROM `widget_configs`")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `home_items` ADD COLUMN `gridCol` INTEGER NOT NULL DEFAULT -1")
                db.execSQL("ALTER TABLE `home_items` ADD COLUMN `gridRow` INTEGER NOT NULL DEFAULT -1")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(INSERT_DEFAULT_CLOCK_SQL)
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(INSERT_DEFAULT_FAVORITES_SQL)
                db.execSQL(INSERT_DEFAULT_RECENTS_SQL)
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "UPDATE `home_items` SET `colSpan` = 2, `rowSpan` = 1 WHERE `id` = 'default_gabut_favorites'"
                )
                db.execSQL(
                    "UPDATE `home_items` SET `gridRow` = 2 WHERE `id` = 'default_gabut_recents' AND `gridRow` = 3"
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    db.execSQL(INSERT_DEFAULT_LOCK_SCREEN_SQL)
                }
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(INSERT_DEFAULT_PERFORMANCE_SQL)
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "UPDATE `home_items` " +
                        "SET `colSpan` = 2, `rowSpan` = 1, `gridCol` = 2, `gridRow` = 0, `orderIndex` = -4 " +
                        "WHERE `id` = 'default_gabut_performance'"
                )
            }
        }

        fun getInstance(context: Context): LauncherDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LauncherDatabase::class.java,
                    "gabut_launcher.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9
                    )
                    .addCallback(
                        object : Callback() {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                super.onCreate(db)
                                seedDefaultData(db)
                            }
                        }
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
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

                db.execSQL(INSERT_DEFAULT_CLOCK_SQL)
                db.execSQL(INSERT_DEFAULT_PERFORMANCE_SQL)
                db.execSQL(INSERT_DEFAULT_FAVORITES_SQL)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    db.execSQL(INSERT_DEFAULT_LOCK_SCREEN_SQL)
                }
                db.execSQL(INSERT_DEFAULT_RECENTS_SQL)
            } catch (_: Exception) {
                // Fail gracefully
            }
        }
    }
}
