package com.ganz.launcher.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "home_items")
data class HomeItemEntity(
    @PrimaryKey val id: String,
    val itemType: String,
    val pageIndex: Int = 0,
    val colSpan: Int = 1,
    val rowSpan: Int = 1,
    val orderIndex: Int = 0,
    val gridCol: Int = -1,
    val gridRow: Int = -1,
    val packageName: String = "",
    val folderTitle: String = "",
    val folderPackagesCsv: String = "",
    val appWidgetId: Int = -1,
    val widgetProviderComponent: String = "",
    val widgetLabel: String = ""
)
