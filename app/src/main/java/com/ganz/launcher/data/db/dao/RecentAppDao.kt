package com.ganz.launcher.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ganz.launcher.data.db.entity.RecentAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentAppDao {
    @Query("SELECT * FROM recent_apps ORDER BY lastLaunchedTimestamp DESC LIMIT 10")
    fun getRecentApps(): Flow<List<RecentAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecent(recent: RecentAppEntity)

    @Query("DELETE FROM recent_apps WHERE packageName = :packageName")
    suspend fun removeRecent(packageName: String)
}
