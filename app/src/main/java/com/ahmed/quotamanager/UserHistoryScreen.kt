package com.ahmed.quotamanager

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

private enum class HistoryTab { Apps, Websites }

@Composable
internal fun UserHistoryScreen(
    usersPayload: JSONObject?,
    loading: Boolean,
    error: String?,
    selectedDays: Int,
    onDaysChange: (Int) -> Unit,
    onRefresh: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedUserId by remember { mutableStateOf<Int?>(null) }
    var selectedTab by remember(selectedUserId) { mutableStateOf(HistoryTab.Apps) }

    val allUsers = remember(usersPayload) {
        val array = usersPayload?.optJSONArray("users") ?: usersPayload?.optJSONArray("items") ?: JSONArray()
        (0 until array.length()).mapNotNull { array.optJSONObject(it) }
    }
    val visibleUsers = allUsers.filter {
        it.historyName().contains(search, ignoreCase = true)
    }
    // The API exposes the total per user, not a top-level total. Sum those totals
    // so the page summary reflects the same records shown in each user row.
    val totalQueries = allUsers.sumOf { it.historyQueries() }
    val totalUsers = usersPayload?.optInt("user_count", allUsers.size) ?: allUsers.size
    val selectedUser = selectedUserId?.let { id ->
        allUsers.firstOrNull { it.optInt("user_id", it.optInt("id")) == id }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    if (selectedUser == null) "Browsing insights" else selectedUser.historyName(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (selectedUser == null) "Activity by user across assigned devices"
                    else "App and website share for the selected period",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            if (selectedUser != null) {
                IconButton(onClick = { selectedUserId = null; search = "" }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back to users")
                }
            }
            IconButton(onClick = onRefresh, enabled = !loading) {
                if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Icon(Icons.Filled.Refresh, contentDescription = "Refresh history")
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            listOf(1 to "24 hours", 3 to "3 days", 7 to "7 days", 14 to "14 days", 30 to "30 days").forEach { (days, label) ->
                FilterChip(
                    selected = selectedDays == days,
                    onClick = { if (selectedDays != days) onDaysChange(days) },
                    label = { Text(label, fontSize = 12.sp) },
                    enabled = !loading
                )
            }
        }

        if (!error.isNullOrBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    error,
                    modifier = Modifier.padding(13.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 12.sp
                )
            }
        }

        if (selectedUser == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryMetric(
                    title = "Users",
                    value = totalUsers.toString(),
                    icon = Icons.Filled.People,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetric(
                    title = "DNS queries",
                    value = totalQueries.toLocaleCount(),
                    icon = Icons.Filled.History,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                label = { Text("Search users") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
            )

            Text(
                "Choose a user to see how their DNS activity is distributed.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )

            when {
                loading && allUsers.isEmpty() -> Box(
                    Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                visibleUsers.isEmpty() -> HistoryEmptyState(
                    if (search.isBlank()) "No browsing activity yet" else "No users found",
                    if (search.isBlank()) "Check the AdGuard Query Log integration and try refreshing."
                    else "Try another name."
                )

                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visibleUsers, key = { it.optInt("user_id", it.optInt("id")).toString() }) { user ->
                        UserPickerRow(
                            user = user,
                            onClick = {
                                selectedUserId = user.optInt("user_id", user.optInt("id"))
                                selectedTab = HistoryTab.Apps
                            }
                        )
                    }
                }
            }
        } else {
            UserBreakdown(
                user = selectedUser,
                selectedTab = selectedTab,
                onTabChange = { selectedTab = it }
            )
        }
    }
}

@Composable
private fun SummaryMetric(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun UserPickerRow(user: JSONObject, onClick: () -> Unit) {
    val name = user.historyName()
    val deviceCount = user.optInt("device_count", user.optJSONArray("devices")?.length() ?: 0)
    val activeCount = user.optInt("active_device_count", deviceCount)
    val totalQueries = user.historyQueries()
    val deviceLabel = deviceCount.toString() + if (deviceCount == 1) " device" else " devices"
    val activityLabel = if (activeCount < deviceCount) deviceLabel + " · " + activeCount + " active" else deviceLabel

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(43.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(
                    activityLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
            // Keep the user list lightweight; counts are only used to calculate
            // each category's percentage on the detail screen.
            Text(
                if (totalQueries > 0) "View" else "No activity",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            )
            Icon(Icons.Filled.ChevronRight, contentDescription = "View user history", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun UserBreakdown(user: JSONObject, selectedTab: HistoryTab, onTabChange: (HistoryTab) -> Unit) {
    val total = user.historyQueries()
    val apps = user.optJSONArray("top_apps") ?: JSONArray()
    val websites = user.optJSONArray("top_websites") ?: JSONArray()

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        user.historyName().firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(user.historyName(), color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(
                        "Share of this user's DNS queries",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HistoryTabPill(
                label = "Apps",
                selected = selectedTab == HistoryTab.Apps,
                modifier = Modifier.weight(1f),
                onClick = { onTabChange(HistoryTab.Apps) }
            )
            HistoryTabPill(
                label = "Websites",
                selected = selectedTab == HistoryTab.Websites,
                modifier = Modifier.weight(1f),
                onClick = { onTabChange(HistoryTab.Websites) }
            )
        }

        when (selectedTab) {
            HistoryTab.Apps -> {
                val appRows = (0 until apps.length()).mapNotNull { apps.optJSONObject(it) }
                val listedAppQueries = appRows.sumOf { it.optLong("queries", 0L).coerceAtLeast(0L) }
                val otherQueries = user.optLong(
                    "unclassified_queries",
                    (total - listedAppQueries).coerceAtLeast(0L)
                ).coerceAtLeast(0L)
                val displayRows = appRows.map { app ->
                    HistoryShareRow(
                        name = app.optString("name").ifBlank { "Unknown app" },
                        subtitle = app.optString("category").ifBlank { "App or service" },
                        iconId = app.optString("icon").ifBlank { app.optString("name") },
                        brandColor = app.optString("color"),
                        queries = app.optLong("queries", 0L).coerceAtLeast(0L),
                        total = total
                    )
                }.toMutableList()
                if (otherQueries > 0L || displayRows.isEmpty()) {
                    displayRows.add(
                        HistoryShareRow(
                            name = "Others",
                            subtitle = "Unclassified domains",
                            iconId = "others",
                            brandColor = "#64748B",
                            queries = otherQueries,
                            total = total
                        )
                    )
                }
                ShareRows(
                    rows = displayRows.sortedByDescending { it.percent },
                    emptyText = "No app activity in this period.",
                    modifier = Modifier.weight(1f)
                )
            }
            HistoryTab.Websites -> {
                val domainRows = (0 until websites.length()).mapNotNull { websites.optJSONObject(it) }.map { site ->
                    HistoryShareRow(
                        name = site.optString("domain").ifBlank { "Unknown website" },
                        subtitle = "Website",
                        iconId = "website",
                        brandColor = "#4263EB",
                        queries = site.optLong("queries", 0L).coerceAtLeast(0L),
                        total = total
                    )
                }
                ShareRows(
                    rows = domainRows.sortedByDescending { it.percent },
                    emptyText = "No websites found in this period.",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private data class HistoryShareRow(
    val name: String,
    val subtitle: String,
    val iconId: String,
    val brandColor: String,
    val queries: Long,
    val total: Long
) {
    val percent: Double = if (total > 0L) (queries.toDouble() / total.toDouble() * 100.0) else 0.0
}

@Composable
private fun HistoryTabPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val blue = Color(0xFF4677F3)
    Box(
        modifier
            .height(43.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (selected) blue else Color(0xFF192539))
            .border(
                width = 1.dp,
                color = if (selected) blue else Color(0xFF31435E),
                shape = RoundedCornerShape(13.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) Color.White else Color(0xFFCAD5E6),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ShareRows(rows: List<HistoryShareRow>, emptyText: String, modifier: Modifier = Modifier) {
    if (rows.isEmpty()) {
        HistoryEmptyState("Nothing to show", emptyText, modifier)
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(rows, key = { "${it.iconId}:${it.name}" }) { row ->
            HistoryShareCard(row)
        }
    }
}

@Composable
private fun HistoryShareCard(row: HistoryShareRow) {
    val iconName = row.resolvedIconName()
    val accent = historyBrandColor(iconName, row.brandColor)
    val tileColor = when (iconName) {
        "amazon" -> Color.White
        else -> accent
    }
    val context = LocalContext.current
    val iconResource = remember(iconName, context) {
        context.resources.getIdentifier("ic_brand_$iconName", "drawable", context.packageName)
    }
    val tileShape = RoundedCornerShape(13.dp)
    val tileModifier = Modifier
        .size(43.dp)
        .clip(tileShape)
        .then(
            if (iconName == "instagram") {
                Modifier.background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFEDA75), Color(0xFFDD2A7B), Color(0xFF515BD4))
                    ),
                    tileShape
                )
            } else {
                Modifier.background(tileColor, tileShape)
            }
        )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF27374F)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131D2F)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(tileModifier, contentAlignment = Alignment.Center) {
                if (iconResource != 0) {
                    Image(
                        painter = painterResource(iconResource),
                        contentDescription = null,
                        modifier = Modifier.size(25.dp),
                        contentScale = ContentScale.Fit,
                        colorFilter = if (iconName == "snapchat") {
                            ColorFilter.tint(Color(0xFF141414))
                        } else null
                    )
                } else {
                    Text(
                        row.name.split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.toString() }
                            .joinToString("").take(2).ifBlank { "•" },
                        color = if (iconName == "snapchat") Color.Black else Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    row.name,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    row.subtitle,
                    color = Color(0xFF99AAC6),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier.fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF29394F))
                ) {
                    Box(
                        Modifier.fillMaxWidth(
                            min(1f, max(0f, row.percent.toFloat() / 100f))
                        )
                            .fillMaxHeight()
                            .background(accent)
                    )
                }
            }
            Text(
                String.format(Locale.US, "%.1f%%", row.percent),
                modifier = Modifier.width(59.dp),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.End
            )
        }
    }
}

private fun HistoryShareRow.resolvedIconName(): String {
    val key = iconId.trim().lowercase(Locale.US)
    val label = name.trim().lowercase(Locale.US)
    return when {
        key == "website" -> "website"
        key.contains("capcut") || label.contains("capcut") || label.contains("cap cut") -> "capcut"
        key.contains("chatgpt") || key == "openai" || key == "ai" ||
            label.contains("chatgpt") || label.contains("openai") || label.contains("gpt") -> "openai"
        key.contains("google") || label.contains("google") || key.contains("gmail") || label.contains("gmail") ||
            key.contains("googleapis") || label.contains("googleapis") || key.contains("gstatic") || label.contains("gstatic") -> "google"
        key.contains("instagram") || label.contains("instagram") -> "instagram"
        key.contains("facebook") || label.contains("facebook") -> "facebook"
        key.contains("tiktok") || label.contains("tiktok") -> "tiktok"
        key.contains("whatsapp") || label.contains("whatsapp") -> "whatsapp"
        key.contains("snapchat") || label.contains("snapchat") -> "snapchat"
        key.contains("spotify") || label.contains("spotify") -> "spotify"
        key.contains("cloudflare") || label.contains("cloudflare") -> "cloudflare"
        key.contains("amazon") || key == "aws" || label.contains("amazon") -> "amazon"
        key.contains("netflix") || label.contains("netflix") -> "netflix"
        key.contains("youtube") || label.contains("youtube") -> "youtube"
        key.contains("discord") || label.contains("discord") -> "discord"
        key.contains("telegram") || label.contains("telegram") -> "telegram"
        key.contains("twitch") || label.contains("twitch") -> "twitch"
        key.contains("github") || label.contains("github") -> "github"
        key.contains("reddit") || label.contains("reddit") -> "reddit"
        key.contains("pinterest") || label.contains("pinterest") -> "pinterest"
        key.contains("roblox") || label.contains("roblox") -> "roblox"
        key.contains("steam") || label.contains("steam") -> "steam"
        key.contains("playstation") || label.contains("playstation") -> "playstation"
        key.contains("epicgames") || label.contains("epic games") -> "epicgames"
        key.contains("twitter") || label.contains("twitter") || label == "x" -> "twitter"
        key.contains("zoom") || label.contains("zoom") -> "zoom"
        key.contains("apple") || label.contains("apple") -> "apple"
        key == "others" || key == "other" || key == "unknown" || label == "others" -> "others"
        key.matches(Regex("[a-z0-9]+")) && key.isNotBlank() -> key
        else -> "others"
    }
}

private fun historyBrandColor(iconName: String, rawColor: String): Color {
    return when (iconName) {
        "capcut" -> Color(0xFF121212)
        "google" -> Color(0xFFFFFFFF)
        "instagram" -> Color(0xFF833AB4)
        "facebook" -> Color(0xFF1877F2)
        "tiktok" -> Color(0xFF101014)
        "spotify" -> Color(0xFF1DB954)
        "youtube", "netflix" -> Color(0xFFE50914)
        "whatsapp" -> Color(0xFF25D366)
        "discord" -> Color(0xFF5865F2)
        "telegram" -> Color(0xFF229ED9)
        "snapchat" -> Color(0xFFFFFC00)
        "twitch" -> Color(0xFF9146FF)
        "openai" -> Color(0xFF10A37F)
        "amazon" -> Color(0xFFFF9900)
        "others" -> Color(0xFF64748B)
        "website" -> Color(0xFF4263EB)
        "google" -> Color(0xFF4285F4)
        "cloudflare" -> Color(0xFFF48120)
        "apple" -> Color(0xFF202124)
        "twitter" -> Color(0xFF1DA1F2)
        else -> try {
            Color(android.graphics.Color.parseColor(rawColor))
        } catch (_: Exception) {
            Color(0xFF4263EB)
        }
    }
}

@Composable
private fun HistoryEmptyState(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
        Text(title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}

private fun JSONObject.historyName(): String =
    optString("user_name").ifBlank { optString("name").ifBlank { optString("username").ifBlank { "User " + optInt("user_id") } } }

private fun JSONObject.historyQueries(): Long =
    optLong("total_queries", optLong("query_count", optLong("queries", 0L))).coerceAtLeast(0L)

private fun Long.toLocaleCount(): String = String.format(Locale.US, "%,d", this)
