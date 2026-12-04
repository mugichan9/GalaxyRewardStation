package jp.galaxy.reward.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PointRecord::class, Campaign::class],
    version = 1,
    exportSchema = false
)
abstract class RewardDatabase : RoomDatabase() {
    abstract fun rewardDao(): RewardDao

    companion object {
        @Volatile private var INSTANCE: RewardDatabase? = null

        fun get(context: Context): RewardDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                RewardDatabase::class.java,
                "galaxy_reward_station.db"
            ).build().also { INSTANCE = it }
        }
    }
}
