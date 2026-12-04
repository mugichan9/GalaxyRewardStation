package jp.galaxy.reward.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardDao {
    @Query("SELECT * FROM point_records ORDER BY createdAt DESC")
    fun observePoints(): Flow<List<PointRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoint(record: PointRecord): Long

    @Delete
    suspend fun deletePoint(record: PointRecord)

    @Query("SELECT * FROM campaigns ORDER BY CASE WHEN deadline IS NULL THEN 1 ELSE 0 END, deadline ASC, createdAt DESC")
    fun observeCampaigns(): Flow<List<Campaign>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: Campaign): Long

    @Delete
    suspend fun deleteCampaign(campaign: Campaign)
}
