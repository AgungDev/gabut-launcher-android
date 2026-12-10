package com.ganz.launcher.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_apps")
data class RecentAppEntity(
    @PrimaryKey val packageName: String,
    val lastLaunchedTimestamp: Long = System.currentTimeMillis()
)
