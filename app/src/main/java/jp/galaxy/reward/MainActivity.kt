package jp.galaxy.reward

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import jp.galaxy.reward.data.Campaign as RewardCampaign
import jp.galaxy.reward.data.PointRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Bg = Color(0xFF10131B)
private val SurfaceDark = Color(0xFF1B2130)
private val Accent = Color(0xFF8EA7FF)
private val Muted = Color(0xFF9AA5B8)

class MainActivity : ComponentActivity() {
    private val model: AppViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RewardApp(model) }
    }
}

@Composable
private fun RewardApp(model: AppViewModel) {
    val points by model.points.collectAsStateWithLifecycle()
    val campaigns by model.campaigns.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, secondary = Color(0xFF75D6C2), background = Bg,
        surface = SurfaceDark, onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            topBar = {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Text("GALAXY REWARD STATION", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text(listOf("ダッシュボード", "ポイント管理", "懸賞管理")[tab], fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
            },
            bottomBar = {
                NavigationBar(containerColor = SurfaceDark, contentColor = Color.White) {
                    NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("ホーム") })
                    NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.PointOfSale, null) }, label = { Text("ポイント") })
                    NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Campaign, null) }, label = { Text("懸賞") })
                }
            }
        ) { padding ->
            when (tab) {
                0 -> Dashboard(Modifier.padding(padding), points, campaigns, onPoints = { tab = 1 }, onCampaigns = { tab = 2 })
                1 -> PointsScreen(Modifier.padding(padding), points, model)
                else -> CampaignScreen(Modifier.padding(padding), campaigns, model)
            }
        }
    }
}

@Composable
private fun Dashboard(modifier: Modifier, points: List<PointRecord>, campaigns: List<RewardCampaign>, onPoints: () -> Unit, onCampaigns: () -> Unit) {
    val totalYen = points.sumOf { it.yenValue }
    val totalPoints = points.sumOf { it.points }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("登録済みの換算額", color = Muted, fontSize = 13.sp)
                Text("¥${totalYen}", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text("合計 ${totalPoints} pt  •  記録 ${points.size} 件", color = Muted, fontSize = 12.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryCard("ポイント記録", "${points.size}件", Modifier.weight(1f), onPoints)
            SummaryCard("懸賞リスト", "${campaigns.size}件", Modifier.weight(1f), onCampaigns)
        }
        Text("最近のポイント記録", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        if (points.isEmpty()) EmptyHint("ポイント記録はまだありません。")
        else points.take(3).forEach { PointRow(it, {}) }
        Text("懸賞の状況", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        if (campaigns.isEmpty()) EmptyHint("懸賞を登録すると、ここに表示されます。")
        else campaigns.take(3).forEach { CampaignRow(it, {}, {}, {}) }
        Text("※表示金額は登録した記録の合計です。実際の残高とは自動連携されません。", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) { Text(title, color = Muted, fontSize = 12.sp); Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun PointsScreen(modifier: Modifier, points: List<PointRecord>, model: AppViewModel) {
    var showAdd by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("ポイント・換金記録", fontWeight = FontWeight.Bold); Text("サービスごとの獲得実績を記録", color = Muted, fontSize = 12.sp) }
            FilledTonalButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null); Text("追加") }
        }
        Spacer(Modifier.height(12.dp))
        if (points.isEmpty()) EmptyHint("右上の「追加」から、ポイント獲得や交換を記録してください。")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
            items(points, key = { it.id }) { item -> PointRow(item) { model.deletePoint(item) } }
        }
    }
    if (showAdd) AddPointDialog(onDismiss = { showAdd = false }, onSave = { s, p, y, m -> model.addPoint(s, p, y, m); showAdd = false })
}

@Composable
private fun PointRow(item: PointRecord, onDelete: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.service, fontWeight = FontWeight.SemiBold)
                Text("${item.points} pt  •  ${dateText(item.createdAt)}", color = Muted, fontSize = 12.sp)
                if (item.memo.isNotBlank()) Text(item.memo, color = Muted, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("¥${item.yenValue}", color = Color(0xFF75D6C2), fontWeight = FontWeight.Bold)
                TextButton(onClick = onDelete, contentPadding = PaddingValues(0.dp)) { Text("削除", color = Color(0xFFFF8F8F), fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun CampaignScreen(modifier: Modifier, campaigns: List<RewardCampaign>, model: AppViewModel) {
    var showAdd by remember { mutableStateOf(false) }
    var editingCampaign by remember { mutableStateOf<RewardCampaign?>(null) }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("応募したい懸賞をまとめて管理", color = Muted, fontSize = 12.sp) }
            FilledTonalButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null); Text("追加") }
        }
        Spacer(Modifier.height(12.dp))
        if (campaigns.isEmpty()) EmptyHint("懸賞情報を登録すると、応募状況を管理できます。")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
            items(campaigns, key = { it.id }) { item ->
                CampaignRow(item, { model.updateCampaignStatus(item, nextStatus(item.status)) }, { model.deleteCampaign(item) }, { showAdd = true; editingCampaign = item })
            }
        }
    }
    if (showAdd) AddCampaignDialog(existing = editingCampaign, onDismiss = { showAdd = false; editingCampaign = null }, onSave = { id, t, o, p, u, d, m -> model.saveCampaign(id, t, o, p, u, d, m, editingCampaign?.status ?: "未応募"); showAdd = false; editingCampaign = null })
}

@Composable
private fun CampaignRow(item: RewardCampaign, onStatus: () -> Unit, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(item.status, color = Accent, fontSize = 11.sp)
            }
            if (item.organizer.isNotBlank()) Text("主催：${item.organizer}", color = Muted, fontSize = 12.sp)
            if (item.prize.isNotBlank()) Text("賞品：${item.prize}", color = Color(0xFF75D6C2), fontSize = 12.sp)
            item.deadline?.let { Text("締切：${dateText(it)}", color = Muted, fontSize = 12.sp) }
            if (item.url.isNotBlank()) {
                val context = androidx.compose.ui.platform.LocalContext.current
                Text(
                    item.url,
                    color = Accent,
                    fontSize = 11.sp,
                    maxLines = 1,
                    modifier = Modifier.clickable {
                        val normalized = if (item.url.startsWith("http://") || item.url.startsWith("https://")) item.url else "https://${item.url}"
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized))) }
                    }
                )
            }
            if (item.memo.isNotBlank()) Text(item.memo, color = Muted, fontSize = 12.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) { Text("編集") }
                TextButton(onClick = onStatus) { Text("状況を変更") }
                TextButton(onClick = onDelete) { Text("削除", color = Color(0xFFFF8F8F)) }
            }
        }
    }
}

@Composable
private fun AddPointDialog(onDismiss: () -> Unit, onSave: (String, Long, Long, String) -> Unit) {
    var service by remember { mutableStateOf("") }; var pts by remember { mutableStateOf("") }; var yen by remember { mutableStateOf("") }; var memo by remember { mutableStateOf("") }
    val validNumbers = (pts.toLongOrNull() ?: -1L) >= 0L && (yen.toLongOrNull() ?: -1L) >= 0L
    AlertDialog(onDismissRequest = onDismiss, title = { Text("ポイント記録を追加") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(service, { service = it }, label = { Text("サービス名（例：Powl）" ) }, singleLine = true)
            OutlinedTextField(pts, { pts = it }, label = { Text("ポイント数") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            OutlinedTextField(yen, { yen = it }, label = { Text("円換算額") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            OutlinedTextField(memo, { memo = it }, label = { Text("メモ（任意）") }, singleLine = true)
        } }, confirmButton = { TextButton(onClick = { val p = pts.toLongOrNull(); val y = yen.toLongOrNull(); if (service.isNotBlank() && p != null && y != null) onSave(service.trim(), p, y, memo.trim()) }, enabled = service.isNotBlank() && pts.toLongOrNull() != null && yen.toLongOrNull() != null && validNumbers) { Text("保存") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } })
}

@Composable
private fun AddCampaignDialog(existing: RewardCampaign?, onDismiss: () -> Unit, onSave: (Long, String, String, String, String, String, String) -> Unit) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var organizer by remember { mutableStateOf(existing?.organizer ?: "") }
    var prize by remember { mutableStateOf(existing?.prize ?: "") }
    var url by remember { mutableStateOf(existing?.url ?: "") }
    var deadline by remember { mutableStateOf(existing?.deadline?.let { SimpleDateFormat("yyyy-MM-dd", Locale.JAPAN).format(Date(it)) } ?: "") }
    val deadlineValid = deadline.isBlank() || isValidDateText(deadline)
    var memo by remember { mutableStateOf(existing?.memo ?: "") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "懸賞を登録" else "懸賞を編集") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedTextField(title, { title = it }, label = { Text("懸賞名（必須）") }, singleLine = true)
            OutlinedTextField(organizer, { organizer = it }, label = { Text("主催者") }, singleLine = true)
            OutlinedTextField(prize, { prize = it }, label = { Text("賞品") }, singleLine = true)
            OutlinedTextField(url, { url = it }, label = { Text("応募ページURL") }, singleLine = true)
            OutlinedTextField(
                deadline,
                { deadline = it },
                label = { Text("締切（YYYY-MM-DD）") },
                singleLine = true,
                isError = !deadlineValid,
                supportingText = { if (!deadlineValid) Text("日付を YYYY-MM-DD 形式で正しく入力してください") }
            )
            OutlinedTextField(memo, { memo = it }, label = { Text("メモ") }, singleLine = true)
        } }, confirmButton = { TextButton(onClick = { if (title.isNotBlank()) onSave(existing?.id ?: 0L, title.trim(), organizer.trim(), prize.trim(), url.trim(), deadline.trim(), memo.trim()) }, enabled = title.isNotBlank() && deadlineValid) { Text("保存") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } })
}

@Composable
private fun EmptyHint(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Text(message, color = Muted, modifier = Modifier.padding(18.dp), fontSize = 13.sp)
    }
}

private fun nextStatus(current: String): String = when (current) {
    "未応募" -> "応募済み"
    "応募済み" -> "当選"
    "当選" -> "落選"
    else -> "未応募"
}

private fun dateText(time: Long): String = SimpleDateFormat("yyyy/MM/dd", Locale.JAPAN).format(Date(time))

private fun isValidDateText(text: String): Boolean = runCatching {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.JAPAN).apply { isLenient = false }
    val position = java.text.ParsePosition(0)
    val parsed = format.parse(text, position)
    parsed != null && position.index == text.length && format.format(parsed) == text
}.getOrDefault(false)
