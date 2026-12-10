package com.ganz.launcher.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dock_apps")
data class DockAppEntity(
    @PrimaryKey val positionIndex: Int,
    val packageName: String
)
