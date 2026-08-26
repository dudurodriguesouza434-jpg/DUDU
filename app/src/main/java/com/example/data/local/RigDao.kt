package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.RigEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RigDao {
    @Query("SELECT * FROM rigs ORDER BY id ASC")
    fun getAllRigs(): Flow<List<RigEntity>>

    @Query("SELECT * FROM rigs WHERE id = :id LIMIT 1")
    suspend fun getRigById(id: Long): RigEntity?

    @Query("SELECT * FROM rigs WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultRig(): RigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRig(rig: RigEntity): Long

    @Update
    suspend fun updateRig(rig: RigEntity)

    @Delete
    suspend fun deleteRig(rig: RigEntity)

    @Query("UPDATE rigs SET isDefault = 0")
    suspend fun clearDefaultFlags()

    @Query("UPDATE rigs SET isDefault = 1 WHERE id = :id")
    suspend fun setDefaultRig(id: Long)
}
