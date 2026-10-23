package com.ahmed.quotamanager

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private data class HistoryWindow(val days: Int, val label: String)

@Composable
internal fun UserHistoryScreen(
    usersPayload: JSONObject?,
    userPayloads: Map<Int, JSONObject>,
    loading: Boolean,
    error: String?,
    selectedDays: Int,
    onDaysChange: (Int) -> Unit,
    onRefresh: () -> Unit,
    onOpenUser: (Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val windows = listOf(
        HistoryWindow(1, "24 hours"),
        HistoryWindow(3, "3 days"),
        HistoryWindow(7, "7 days"),
        HistoryWindow(14, "14 days"),
        HistoryWindow(30, "30 days")
    )
    val userArray = usersPayload?.optJSONArray("users")
        ?: usersPayload?.optJSONArray("items")
        ?: JSONArray()
    val userRows = (0 until userArray.length()).mapNotNull { userArray.optJSONObject(it) }
        .filter {
            val name = it.optString("user_name", it.optString("name", it.optString("username", "")))
            name.contains(search, ignoreCase = true)
        }
    val totalQueries = usersPayload?.optLong("total_queries", usersPayload?.optLong("summed_queries", 0L)) ?: 0L
    val totalUsers = usersPayload?.optInt("total_users", userRows.size) ?: userRows.size
    val totalDomains = usersPayload?.optInt("unique_domains", -1) ?: -1

    Column(
        Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Browsing insights", style = MaterialTheme.typography.titleLarge, color = Ink, fontWeight = FontWeight.Bold)
                Text("DNS activity across each user's assigned devices", color = Muted, fontSize = 12.sp)
            }
            IconButton(onClick = onRefresh, enabled = !loading) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh history", tint = Blue)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            windows.forEach { window ->
                FilterChip(
                    selected = selectedDays == window.days,
                    onClick = { if (selectedDays != window.days) onDaysChange(window.days) },
                    label = { Text(window.label, fontSize = 11.sp) },
                    enabled = !loading
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HistoryMetricCard("DNS queries", totalQueries.toString(), Icons.Filled.History, Modifier.weight(1f))
            HistoryMetricCard("Users", totalUsers.toString(), Icons.Filled.People, Modifier.weight(1f))
            HistoryMetricCard("Unique domains", if (totalDomains >= 0) totalDomains.toString() else "—", Icons.Filled.Language, Modifier.weight(1f))
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search users") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
        )
        Text(
            "Ranked by DNS query count. Query counts are not data usage in MB or GB.",
            color = Muted, fontSize = 11.sp
        )
        if (!error.isNullOrBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = ErrorSurface), shape = RoundedCornerShape(14.dp)) {
                Text(error, modifier = Modifier.padding(13.dp), color = MessageErrorText, fontSize = 12.sp)
            }
        }
        if (loading && userRows.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Blue)
            }
        } else if (userRows.isEmpty()) {
            EmptyState(
                if (search.isBlank()) "No browsing history yet" else "No users match this search",
                if (search.isBlank()) "Check that AdGuard Query Log integration is active and the selected period contains DNS events."
                else "Try a different user name."
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(userRows, key = { it.optInt("user_id", it.optInt("id")).toString() }) { user ->
                    val id = user.optInt("user_id", user.optInt("id"))
                    val detail = userPayloads[id]
                    UserHistoryCard(user, detail, onClick = { onOpenUser(id) })
                }
            }
        }
    }
}

@Composable
private fun HistoryMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(icon, contentDescription = null, tint = Blue, modifier = Modifier.size(17.dp))
            Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(title, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun UserHistoryCard(user: JSONObject, detail: JSONObject?, onClick: () -> Unit) {
    val name = user.optString("user_name", user.optString("name", user.optString("username", "User " + user.optInt("user_id"))))
    val queries = user.optLong("query_count", user.optLong("queries", user.optLong("total_queries", 0L)))
    val domains = user.optInt("unique_domains", -1)
    val knownShare = user.optDouble("known_app_share_percent", user.optDouble("known_service_share", -1.0))
    val unclassifiedQueries = user.optLong("unclassified_queries", 0L)
    val devices = user.optJSONArray("devices") ?: JSONArray()
    val apps = detail?.optJSONArray("top_apps")
        ?: user.optJSONArray("top_apps")
        ?: user.optJSONArray("top_apps_services")
        ?: JSONArray()
    val websites = detail?.optJSONArray("top_websites")
        ?: user.optJSONArray("top_websites")
        ?: user.optJSONArray("top_domains")
        ?: JSONArray()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        buildString {
                            append("User ID ").append(user.optInt("user_id", user.optInt("id")))
                            if (devices.length() > 0) append(" · ").append(devices.length()).append(" devices")
                        },
                        color = Muted, fontSize = 11.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(queries.toString(), color = Blue, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("DNS queries", color = Muted, fontSize = 10.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                HistoryValueTile("Unique domains", if (domains >= 0) domains.toString() else "—", Modifier.weight(1f))
                HistoryValueTile("Known app share", if (knownShare >= 0) knownShare.fmt() + "%" else "—", Modifier.weight(1f))
                HistoryValueTile("Unclassified", unclassifiedQueries.toString(), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Top apps & services", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    if (apps.length() == 0) Text("No app breakdown returned", color = Muted, fontSize = 10.sp)
                    else (0 until minOf(apps.length(), 5)).forEach { index ->
                        val item = apps.optJSONObject(index) ?: return@forEach
                        HistoryRankRow(item.optString("name", item.optString("app", item.optString("service", "Unknown"))),
                            item.optLong("queries", item.optLong("query_count", item.optLong("count", 0L))),
                            item.optDouble("percent", item.optDouble("share_percent", 0.0)))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Top websites", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    if (websites.length() == 0) Text("No website breakdown returned", color = Muted, fontSize = 10.sp)
                    else (0 until minOf(websites.length(), 5)).forEach { index ->
                        val item = websites.optJSONObject(index) ?: return@forEach
                        HistoryRankRow(item.optString("domain", item.optString("website", item.optString("name", "Unknown"))),
                            item.optLong("queries", item.optLong("query_count", item.optLong("count", 0L))),
                            item.optDouble("percent", item.optDouble("share_percent", 0.0)))
                    }
                }
            }
            if (detail == null) {
                Text("Select the user to load detailed analytics.", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun HistoryValueTile(title: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(AppSurfaceAlt, RoundedCornerShape(12.dp)).padding(9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Muted, fontSize = 9.sp)
        Text(value, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun HistoryRankRow(label: String, queries: Long, percent: Double) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label.ifBlank { "Unknown" }, color = Ink, fontSize = 10.sp, maxLines = 1)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.weight(1f).height(4.dp).background(AppTrack, RoundedCornerShape(4.dp))
            ) {
                Box(
                    Modifier.fillMaxWidth((percent / 100.0).toFloat().coerceIn(0f, 1f))
                        .height(4.dp).background(Mint, RoundedCornerShape(4.dp))
                )
            }
            Spacer(Modifier.width(5.dp))
            Text(queries.toString(), color = Muted, fontSize = 9.sp)
        }
    }
}
