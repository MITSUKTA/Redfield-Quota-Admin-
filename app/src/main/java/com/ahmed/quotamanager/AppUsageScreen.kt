package com.ahmed.quotamanager

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Native presentation for the server's /api/history/live response.
 *
 * Important: this is live traffic classification, not historical per-application
 * byte accounting. The backend endpoint currently returns active_app and recent
 * flow destinations rather than a period-based application usage ledger.
 */
@Composable
internal fun AppUsageScreen(
    live: JSONObject?,
    loading: Boolean,
    error: String?,
    devices: List<JSONObject>,
    onRefresh: () -> Unit
) {
    var selectedDeviceId by remember { mutableStateOf<Int?>(null) }
    val selectedDevice = devices.firstOrNull { it.optInt("id") == selectedDeviceId }
    val topLevelDevices = live?.optJSONArray("devices").toObjects()
    val selectedDeviceData = topLevelDevices.firstOrNull { it.optInt("id") == selectedDeviceId }
    val top = selectedDeviceData ?: live?.optJSONObject("top_consumer") ?: JSONObject()
    val activeApp = top.optJSONObject("active_app") ?: JSONObject()
    val appName = activeApp.optString("name").ifBlank { "Live traffic" }
    val appCategory = activeApp.optString("category").ifBlank { "Observed destinations" }
    val appIcon = activeApp.optString("icon").ifBlank { "activity" }
    val totalDown = if (selectedDeviceData != null) top.optLong("down_bps", 0L).coerceAtLeast(0L)
        else live?.optLong("total_down_bps", 0L)?.coerceAtLeast(0L) ?: 0L
    val totalUp = if (selectedDeviceData != null) top.optLong("up_bps", 0L).coerceAtLeast(0L)
        else live?.optLong("total_up_bps", 0L)?.coerceAtLeast(0L) ?: 0L
    val destinations = (top.optJSONArray("top_destinations") ?: top.optJSONArray("destinations")).toObjects()
    val recentSites = top.optJSONArray("recent_sites").toObjects()
    val recentDomains = top.optJSONArray("recent_domains").toStrings()
    val showDnsFallback = destinations.isEmpty() && (recentSites.isNotEmpty() || recentDomains.isNotEmpty())
    val activityRows = when {
        destinations.isNotEmpty() -> destinations
        recentSites.isNotEmpty() -> recentSites
        else -> recentDomains.map { JSONObject().put("domain", it).put("up_bps", 0L).put("down_bps", 0L) }
    }
    val maxRate = activityRows.maxOfOrNull {
        it.optLong("up_bps", 0L).coerceAtLeast(0L) + it.optLong("down_bps", 0L).coerceAtLeast(0L)
    }?.coerceAtLeast(1L) ?: 1L

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("App Usage", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                Text("Live network usage by device and destination", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            Surface(
                Modifier.size(38.dp).clip(CircleShape).clickable(onClick = onRefresh),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Filled.Refresh, contentDescription = "Refresh app usage", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Be explicit about the backend's current data semantics rather than presenting
        // DNS lookups/active flows as historical per-app byte totals.
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        ) {
            Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Apps, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Live view · current device traffic and recently contacted destinations. This is not historical MB/GB per app.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }

        if (devices.isNotEmpty()) {
            Text("Device", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                FilterChip(
                    selected = selectedDeviceId == null,
                    onClick = { selectedDeviceId = null },
                    label = { Text("All devices", fontSize = 10.sp) }
                )
                devices.take(5).forEach { device ->
                    FilterChip(
                        selected = selectedDeviceId == device.optInt("id"),
                        onClick = { selectedDeviceId = device.optInt("id") },
                        label = {
                            Text(
                                device.optString("name").ifBlank { "Device ${device.optInt("id")}" },
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }

        if (!error.isNullOrBlank()) {
            UsageCard {
                Text(error, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
            }
        }

        UsageCard {
            Text("Current network activity", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Text(appName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                UsagePill(appCategory)
            }
            Text(
                top.optString("name").ifBlank { "No active top-consumer device" } +
                    top.optString("user_name").takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .45f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                RateMetric("Download", totalDown)
                RateMetric("Upload", totalUp)
            }
            if (top.has("ip") && top.optString("ip").isNotBlank()) {
                Text("Device IP · " + top.optString("ip"), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
            }
        }

        UsageCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (selectedDevice == null) "Top destinations" else "Device destinations", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(if (showDnsFallback) "Last 5 min · DNS" else "Live sample", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
            }
            when {
                loading && live == null -> Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                }
                live == null -> Text("Refresh to load live application activity.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                activityRows.isEmpty() -> Text("No destination details were returned for the current sample.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                else -> activityRows.take(12).forEachIndexed { index, item ->
                    val label = item.optString("domain").ifBlank { item.optString("name").ifBlank { "Unknown destination" } }
                    val up = item.optLong("up_bps", 0L).coerceAtLeast(0L)
                    val down = item.optLong("down_bps", 0L).coerceAtLeast(0L)
                    val share = ((up + down).toDouble() / maxRate.toDouble()).toFloat().coerceIn(0f, 1f)
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (showDnsFallback) "${item.optLong("hits", 0L)} lookups" else formatRate(up + down),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }
                        val rowProgress = if (showDnsFallback) {
                            val maxHits = activityRows.maxOfOrNull { it.optLong("hits", 0L) }?.coerceAtLeast(1L) ?: 1L
                            (item.optLong("hits", 0L).toFloat() / maxHits.toFloat()).coerceIn(0f, 1f)
                        } else share
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                            if (rowProgress > 0f) {
                                Box(Modifier.fillMaxWidth(rowProgress).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                            }
                        }
                        Text(
                            if (showDnsFallback) "Domain lookups · not measured traffic" else "↓ ${formatRate(down)}   ↑ ${formatRate(up)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.sp
                        )
                    }
                    if (index != activityRows.take(12).lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .3f))
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun UsageCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
    }
}

@Composable
private fun UsagePill(label: String) {
    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(label, Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
    }
}

@Composable
private fun RateMetric(label: String, bps: Long) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        Text(formatRate(bps), color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 20.sp)
    }
}

private fun formatRate(value: Long): String {
    val mbps = value.coerceAtLeast(0L).toDouble() / 1_000_000.0
    return String.format(Locale.US, "%.2f Mbps", mbps)
}

private fun JSONArray?.toObjects(): List<JSONObject> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optJSONObject(it) }
}

private fun JSONArray?.toStrings(): List<String> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optString(it, null)?.trim()?.takeIf { value -> value.isNotBlank() } }
}
