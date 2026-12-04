package jp.galaxy.reward.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "point_records")
data class PointRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val service: String,
    val points: Long,
    val yenValue: Long,
    val memo: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "campaigns")
data class Campaign(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val organizer: String = "",
    val prize: String = "",
    val url: String = "",
    val deadline: Long? = null,
    val status: String = "未応募",
    val memo: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
