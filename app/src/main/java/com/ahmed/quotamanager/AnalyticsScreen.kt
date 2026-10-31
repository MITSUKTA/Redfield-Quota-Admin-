package com.ahmed.quotamanager

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

private const val ANALYTICS_GB = 1024.0 * 1024.0 * 1024.0

@Composable
internal fun AnalyticsScreen(
    dashboard: JSONObject,
    dailyUsageRows: List<JSONObject>,
    dailyUsageSince: String,
    dailyUsageLoading: Boolean,
    dailyUsageError: String?,
    liveDeviceRows: List<JSONObject>,
    browsingAnalytics: JSONObject?,
    browsingLoading: Boolean,
    browsingError: String?,
    selectedDeviceId: Int?,
    windowHours: Int,
    onWindowChange: (Int) -> Unit,
    onSelectDevice: (Int?) -> Unit,
    onRefresh: () -> Unit
) {
    val devices = dashboard.optJSONArray("devices").toAnalyticsObjects()
    val users = dashboard.optJSONArray("users").toAnalyticsObjects().associateBy { it.optInt("id") }
    val bundle = dashboard.optJSONObject("bundle") ?: JSONObject()
    val liveById = liveDeviceRows.associateBy { it.optInt("id") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Monitoring & Analytics", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Quota forecasts, device intelligence and browsing insights", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            Surface(Modifier.size(38.dp).clickable(onClick = onRefresh), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh analytics", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        QuotaForecastCard(bundle, dailyUsageRows, dailyUsageSince)
        DailyUsageTrendCard(dailyUsageRows, dailyUsageLoading, dailyUsageError)

        AnalyticsSectionTitle("Device intelligence", "Ranked by metered usage in the current quota period")
        DeviceRankingCard(devices, users, liveById, selectedDeviceId, onSelectDevice)

        AnalyticsSectionTitle(
            if (selectedDeviceId == null) "Browsing analytics" else "Device browsing insights",
            if (selectedDeviceId == null) "DNS-query classification across all managed devices"
            else devices.firstOrNull { it.optInt("id") == selectedDeviceId }?.optString("name")?.ifBlank { "Selected device" } ?: "Selected device"
        )

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf(24 to "24 hours", 168 to "7 days", 336 to "14 days").forEach { (hours, label) ->
                FilterChip(
                    selected = windowHours == hours,
                    onClick = { if (windowHours != hours) onWindowChange(hours) },
                    label = { Text(label, fontSize = 11.sp) },
                    enabled = !browsingLoading
                )
            }
            if (selectedDeviceId != null) {
                FilterChip(selected = false, onClick = { onSelectDevice(null) }, label = { Text("All devices", fontSize = 11.sp) }, enabled = !browsingLoading)
            }
        }

        BrowsingAnalyticsCard(browsingAnalytics, browsingLoading, browsingError, windowHours)

        Text(
            "Quota forecasts use metered daily traffic. App and website insights use DNS query counts, not per-site MB/GB measurements.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun QuotaForecastCard(bundle: JSONObject, dailyRows: List<JSONObject>, dailySince: String) {
    val used = bundle.optDouble("used_gb", 0.0).coerceAtLeast(0.0)
    val total = bundle.optDouble("total_gb", 0.0).coerceAtLeast(0.0)
    val remaining = bundle.optDouble("remaining_gb", (total - used).coerceAtLeast(0.0)).coerceAtLeast(0.0)
    val daysLeft = bundle.optInt("days_left", -1)
    val forecast = calculateQuotaForecast(bundle, dailyRows, dailySince)
    val progress = if (total > 0.0) (used / total).toFloat().coerceIn(0f, 1f) else 0f
    val danger = forecast != null && forecast.daysLeft > 0 && forecast.projectedUseAtReset > total && total > 0.0
    val accent = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.TrendingUp, null, tint = accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("Smart quota prediction", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Current billing period", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                }
                Text((progress * 100).toInt().toString() + "%", color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(Modifier.fillMaxWidth(progress).height(9.dp).clip(CircleShape).background(accent))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ForecastMetric("Used", used.fmtAnalytics() + " GB")
                ForecastMetric("Remaining", remaining.fmtAnalytics() + " GB")
                ForecastMetric("Days to reset", if (daysLeft >= 0) daysLeft.toString() else "—")
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            if (forecast == null || forecast.averageDailyGb <= 0.0) {
                Text(
                    "Not enough daily usage history to make a reliable forecast yet. The estimate will appear after the server records metered usage.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 15.sp
                )
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Average per day", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        Text(forecast.averageDailyGb.fmtAnalytics() + " GB", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Estimated depletion", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        val label = when (forecast.depletionDays) {
                            0 -> "Already exhausted"
                            null -> "After renewal"
                            else -> "In " + forecast.depletionDays + " days"
                        }
                        Text(label, color = accent, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                }
                val message = when {
                    total <= 0.0 -> "Set a bundle size to compare the forecast with your quota."
                    forecast.daysLeft <= 0 -> "The current quota period is at or near renewal."
                    danger -> "At the current pace, the bundle may run out before the renewal date."
                    else -> "At the current pace, the remaining allowance is expected to last through renewal."
                }
                Text(message, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 15.sp)
                Text("Estimate based on " + forecast.observedDays + " day(s) of available daily records.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun ForecastMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
        Text(value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun DailyUsageTrendCard(rows: List<JSONObject>, loading: Boolean, error: String?) {
    val recent = rows.sortedBy { it.optString("date") }.takeLast(7)
    val amounts = recent.map { it.dailyUsageGb() }
    val maxGb = amounts.maxOrNull()?.coerceAtLeast(0.01) ?: 0.01
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text("Daily usage trend", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.weight(1f))
                Text("Last " + recent.size + " recorded days", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
            }
            if (loading && recent.isEmpty()) {
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            } else if (!error.isNullOrBlank() && recent.isEmpty()) {
                Text(error, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, lineHeight = 15.sp)
            } else if (recent.isEmpty()) {
                Text("No daily usage records are available yet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            } else {
                Row(Modifier.fillMaxWidth().height(76.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.Bottom) {
                    recent.forEachIndexed { index, item ->
                        val amount = amounts[index]
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            Text(amount.fmtAnalytics(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp, maxLines = 1)
                            Spacer(Modifier.height(4.dp))
                            Box(
                                Modifier.fillMaxWidth().height((52f * (amount / maxGb).toFloat()).coerceAtLeast(3f).dp)
                                    .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(item.optString("date").takeLast(5), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceRankingCard(
    devices: List<JSONObject>,
    users: Map<Int, JSONObject>,
    liveById: Map<Int, JSONObject>,
    selectedDeviceId: Int?,
    onSelectDevice: (Int?) -> Unit
) {
    val ranked = devices.sortedByDescending { it.optDouble("device_used_gb", 0.0) }
    if (ranked.isEmpty()) {
        EmptyAnalyticsCard("No managed devices were returned by the server.")
        return
    }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 7.dp)) {
            ranked.take(12).forEachIndexed { index, device ->
                val id = device.optInt("id")
                val user = users[device.optInt("user_id")]
                val live = liveById[id]
                val name = device.optString("name").ifBlank { device.optString("vendor").ifBlank { "Device " + id } }
                val used = device.optDouble("device_used_gb", 0.0).coerceAtLeast(0.0)
                val userUsed = user?.optDouble("used_gb", device.optDouble("used_gb", 0.0)) ?: device.optDouble("used_gb", 0.0)
                val share = if (userUsed > 0.0) (used / userUsed * 100.0).coerceIn(0.0, 100.0) else 0.0
                val down = (live?.optLong("down_bps", 0L) ?: 0L).coerceAtLeast(0L) / 1_000_000.0
                val up = (live?.optLong("up_bps", 0L) ?: 0L).coerceAtLeast(0L) / 1_000_000.0
                val sites = live?.optJSONArray("recent_domains").toAnalyticsStrings().take(2)

                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(if (selectedDeviceId == id) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface)
                        .clickable { onSelectDevice(id) }.padding(horizontal = 7.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("#" + (index + 1), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(user?.optString("name").orEmpty().ifBlank { device.optString("user_name").ifBlank { "Unassigned user" } }, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, maxLines = 1)
                        if (sites.isNotEmpty()) Text("Recent DNS: " + sites.joinToString(" · "), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(used.fmtAnalytics() + " GB", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(share.fmtAnalytics() + "% of user usage", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp)
                        Text("↓ " + down.fmtAnalytics() + " · ↑ " + up.fmtAnalytics() + " Mbps", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp)
                    }
                }
                if (index != ranked.take(12).lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            }
            Text(
                "Device usage is metered traffic for this quota period. Live rates appear only when the gateway reports a current sample.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, lineHeight = 13.sp,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun BrowsingAnalyticsCard(analytics: JSONObject?, loading: Boolean, error: String?, windowHours: Int) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text("DNS activity", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.weight(1f))
                Text(analyticsWindowLabel(windowHours), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
            }
            if (loading && analytics == null) {
                Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                }
            }
            if (!error.isNullOrBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, lineHeight = 15.sp)

            if (analytics != null) {
                val total = analytics.optLong("total_queries", 0L).coerceAtLeast(0L)
                val apps = analytics.optJSONArray("top_apps").toAnalyticsObjects()
                val appQueries = analytics.optLong("app_queries", 0L).coerceAtLeast(0L)
                val unclassified = analytics.optLong("unclassified_queries", 0L).coerceAtLeast(0L)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnalyticsStat("DNS queries", total.analyticsCount(), Modifier.weight(1f))
                    AnalyticsStat("Recognized apps", appQueries.analyticsCount(), Modifier.weight(1f))
                    AnalyticsStat("Other sites", unclassified.analyticsCount(), Modifier.weight(1f))
                }

                val categories = apps.groupBy { it.optString("category").ifBlank { "Other" } }
                    .mapValues { (_, items) -> items.sumOf { it.optLong("queries", 0L).coerceAtLeast(0L) } }
                    .entries.sortedByDescending { it.value }.take(5)
                if (categories.isNotEmpty()) {
                    Text("Top categories", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    categories.forEach { AnalyticsBarRow(it.key, it.value, max(1L, total)) }
                }
                if (apps.isNotEmpty()) {
                    Text("Top apps & services", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    apps.take(5).forEach { app ->
                        AnalyticsBarRow(app.optString("name").ifBlank { "Unknown service" }, app.optLong("queries", 0L).coerceAtLeast(0L), max(1L, total))
                    }
                }
                val sites = analytics.optJSONArray("top_websites").toAnalyticsObjects()
                if (sites.isNotEmpty()) {
                    Text("Top websites", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    sites.take(6).forEach { site ->
                        AnalyticsBarRow(site.optString("domain").ifBlank { "Unknown website" }, site.optLong("queries", 0L).coerceAtLeast(0L), max(1L, total))
                    }
                }
                // The server's hourly timeline is capped at 72 buckets; for longer windows it is not a complete recent series.
                val timeline = if (windowHours <= 24) analytics.optJSONArray("timeline").toAnalyticsObjects().takeLast(24) else emptyList()
                if (timeline.isNotEmpty()) {
                    Text("Hourly activity · last 24 hours", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    val maximum = timeline.maxOfOrNull { it.optLong("queries", 0L) }?.coerceAtLeast(1L) ?: 1L
                    Row(Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
                        timeline.forEach { item ->
                            val ratio = item.optLong("queries", 0L).coerceAtLeast(0L).toFloat() / maximum.toFloat()
                            Box(
                                Modifier.weight(1f).height((48f * ratio).coerceAtLeast(2f).dp)
                                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.78f))
                            )
                        }
                    }
                }
                if (total == 0L && !loading) Text("No DNS queries were recorded in this period.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            } else if (error.isNullOrBlank() && !loading) {
                Text("Refresh to load DNS analytics.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun AnalyticsStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(11.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)).padding(9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp, maxLines = 2)
    }
}

@Composable
private fun AnalyticsBarRow(label: String, value: Long, total: Long) {
    val progress = (value.toDouble() / max(1L, total).toDouble()).toFloat().coerceIn(0f, 1f)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Text(value.analyticsCount() + " · " + (progress * 100).toInt() + "%", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
        }
        Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
            Box(Modifier.fillMaxWidth(progress).height(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
    }
}

@Composable
private fun AnalyticsSectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
    }
}

@Composable
private fun EmptyAnalyticsCard(message: String) {
    Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Text(message, Modifier.fillMaxWidth().padding(14.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
    }
}

private data class QuotaForecast(
    val averageDailyGb: Double,
    val observedDays: Int,
    val daysLeft: Int,
    val depletionDays: Int?,
    val projectedUseAtReset: Double
)

private fun calculateQuotaForecast(bundle: JSONObject, rows: List<JSONObject>, dailySince: String): QuotaForecast? {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val periodStart = bundle.optString("period_start").ifBlank { rows.minOfOrNull { it.optString("date") }.orEmpty() }
    val availableStart = dailySince.ifBlank { rows.minOfOrNull { it.optString("date") }.orEmpty() }
    val observedStart = when {
        periodStart.isBlank() -> availableStart
        availableStart.isBlank() -> periodStart
        periodStart >= availableStart -> periodStart
        else -> availableStart
    }
    if (observedStart.isBlank() || observedStart > today) return null

    val daysObserved = (analyticsDateDifference(observedStart, today) + 1).coerceAtLeast(1)
    val observedUsage = rows.filter { it.optString("date") >= observedStart && it.optString("date") <= today }.sumOf { it.dailyUsageGb() }
    if (observedUsage <= 0.0) return null
    val average = observedUsage / daysObserved.toDouble()
    if (average <= 0.0) return null

    val daysLeft = bundle.optInt("days_left", -1).let { configured ->
        if (configured >= 0) configured else {
            val end = bundle.optString("period_end")
            if (end.isBlank()) 0 else analyticsDateDifference(today, end).coerceAtLeast(0)
        }
    }
    val remaining = bundle.optDouble("remaining_gb", 0.0).coerceAtLeast(0.0)
    val depletion = if (remaining <= 0.0) 0 else ceil(remaining / average).toInt().coerceAtLeast(1)
    return QuotaForecast(
        averageDailyGb = average,
        observedDays = daysObserved,
        daysLeft = daysLeft,
        depletionDays = if (depletion == 0 || depletion <= daysLeft) depletion else null,
        projectedUseAtReset = bundle.optDouble("used_gb", 0.0).coerceAtLeast(0.0) + average * daysLeft
    )
}

private fun JSONObject.dailyUsageGb(): Double {
    val totalBytes = optLong("total_bytes", -1L)
    if (totalBytes >= 0L) return totalBytes.toDouble() / ANALYTICS_GB
    val up = optLong("up_bytes", -1L)
    val down = optLong("down_bytes", -1L)
    if (up >= 0L || down >= 0L) return (up.coerceAtLeast(0L) + down.coerceAtLeast(0L)).toDouble() / ANALYTICS_GB
    return optDouble("used_gb", optDouble("usage_gb", optDouble("total_gb", 0.0))).coerceAtLeast(0.0)
}

private fun analyticsDateDifference(startText: String, endText: String): Int {
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    val start = runCatching { parser.parse(startText) }.getOrNull() ?: return 0
    val end = runCatching { parser.parse(endText) }.getOrNull() ?: return 0
    val first = Calendar.getInstance().apply { time = start; set(Calendar.HOUR_OF_DAY, 12) }
    val last = Calendar.getInstance().apply { time = end; set(Calendar.HOUR_OF_DAY, 12) }
    return ((last.timeInMillis - first.timeInMillis) / 86_400_000L).toInt()
}

private fun analyticsWindowLabel(hours: Int): String = when (hours) {
    24 -> "24 hours"
    168 -> "7 days"
    336 -> "14 days"
    else -> hours.toString() + " hours"
}

private fun Long.analyticsCount(): String = String.format(Locale.US, "%,d", this)
private fun Double.fmtAnalytics(): String = String.format(Locale.US, "%.1f", this)

private fun JSONArray?.toAnalyticsObjects(): List<JSONObject> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optJSONObject(it) }
}

private fun JSONArray?.toAnalyticsStrings(): List<String> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optString(it, null)?.trim()?.takeIf { value -> value.isNotBlank() } }
}
