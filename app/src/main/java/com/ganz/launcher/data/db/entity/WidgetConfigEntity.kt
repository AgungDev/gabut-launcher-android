package com.ganz.launcher.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "widget_configs")
data class WidgetConfigEntity(
    @PrimaryKey val widgetId: String,
    val widgetType: String,
    val widgetSize: String,
    val pageIndex: Int,
    val displayOrder: Int = 0
)
