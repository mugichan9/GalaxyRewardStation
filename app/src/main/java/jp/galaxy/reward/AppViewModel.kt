package jp.galaxy.reward

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import jp.galaxy.reward.data.Campaign
import jp.galaxy.reward.data.PointRecord
import jp.galaxy.reward.data.RewardDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.text.ParsePosition

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = RewardDatabase.get(application).rewardDao()
    val points = dao.observePoints().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val campaigns = dao.observeCampaigns().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addPoint(service: String, points: Long, yen: Long, memo: String) = viewModelScope.launch {
        dao.insertPoint(PointRecord(service = service, points = points, yenValue = yen, memo = memo))
    }
    fun deletePoint(record: PointRecord) = viewModelScope.launch { dao.deletePoint(record) }
    fun saveCampaign(id: Long, title: String, organizer: String, prize: String, url: String, deadlineText: String, memo: String, status: String) = viewModelScope.launch {
        val deadline = deadlineText.takeIf { it.isNotBlank() }?.let { text ->
            runCatching {
                val format = SimpleDateFormat("yyyy-MM-dd", Locale.JAPAN).apply { isLenient = false }
                val position = ParsePosition(0)
                val parsed = format.parse(text, position)
                parsed?.takeIf { position.index == text.length }?.time
            }.getOrNull()
        }
        dao.insertCampaign(Campaign(id = id, title = title, organizer = organizer, prize = prize, url = url, deadline = deadline, status = status, memo = memo))
    }
    fun updateCampaignStatus(campaign: Campaign, status: String) = viewModelScope.launch {
        dao.insertCampaign(campaign.copy(status = status))
    }
    fun deleteCampaign(campaign: Campaign) = viewModelScope.launch { dao.deleteCampaign(campaign) }
}
