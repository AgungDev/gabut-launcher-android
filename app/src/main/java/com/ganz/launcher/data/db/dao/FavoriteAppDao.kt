package com.ganz.launcher.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ganz.launcher.data.db.entity.FavoriteAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteAppDao {
    @Query("SELECT * FROM favorite_apps ORDER BY orderIndex ASC")
    fun getFavoriteApps(): Flow<List<FavoriteAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteAppEntity)

    @Query("DELETE FROM favorite_apps WHERE packageName = :packageName")
    suspend fun removeFavorite(packageName: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAllFavorites(favorites: List<FavoriteAppEntity>)

    @Query("DELETE FROM favorite_apps")
    suspend fun clearAll()
}
