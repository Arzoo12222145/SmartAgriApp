package com.example.smartagri2

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CropDao {
    @Insert
    suspend fun insert(crop: Crop)

    @Query("SELECT * FROM crop ORDER BY timestamp DESC")
    fun getAllCrops(): Flow<List<Crop>>
}