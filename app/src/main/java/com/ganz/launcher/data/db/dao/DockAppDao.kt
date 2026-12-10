package com.ganz.launcher.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ganz.launcher.data.db.entity.DockAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DockAppDao {
    @Query("SELECT * FROM dock_apps ORDER BY positionIndex ASC")
    fun getDockApps(): Flow<List<DockAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDockApps(dockApps: List<DockAppEntity>)
}
