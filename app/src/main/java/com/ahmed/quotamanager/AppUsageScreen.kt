package com.ahmed.quotamanager

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Native client for the separate Quota DPI application accounting API:
 * GET /api/usage/apps?days=...&user_id=...&device_id=...
 *
 * This is period-based nDPI application accounting, not /api/history/live.
 */
@Composable
internal fun AppUsageScreen(
    payload: JSONObject?,
    loading: Boolean,
    error: String?,
    users: List<JSONObject>,
    devices: List<JSONObject>,
    selectedDays: Int,
    selectedUserId: Int?,
    selectedDeviceId: Int?,
    onFiltersChange: (Int, Int?, Int?) -> Unit,
    onRefresh: () -> Unit
) {
    val apps = payload?.optJSONArray("apps").toAppUsageList() ?: emptyList()
    val classifiedBytes = apps.sumOf { it.optLong("total_bytes", 0L).coerceAtLeast(0L) }
    val maximumAppBytes = apps.maxOfOrNull { it.optLong("total_bytes", 0L).coerceAtLeast(0L) } ?: 1L
    val safeMaximum = maximumAppBytes.coerceAtLeast(1L)
    val collectorHealthy = payload?.optBoolean("capture_healthy", false) == true
    val gaps = payload?.optLong("nflog_sequence_gaps", 0L)?.coerceAtLeast(0L) ?: 0L
    val collectorAge = if (payload == null || payload.isNull("collector_age_seconds")) null
        else payload.optLong("collector_age_seconds", 0L).coerceAtLeast(0L)
    val currentUserLabel = when (selectedUserId) {
        null -> "All users"
        0 -> "Unassigned"
        else -> users.firstOrNull { it.optInt("id") == selectedUserId }?.optString("name")
            ?.takeIf { it.isNotBlank() } ?: "User " + selectedUserId
    }
    val availableDevices = devices
        .filter { selectedUserId == null || it.optInt("user_id", 0) == selectedUserId }
        .sortedBy { it.optString("name").lowercase(Locale.US) }
    val currentDeviceLabel = if (selectedDeviceId == null) "All devices"
        else availableDevices.firstOrNull { it.optInt("id") == selectedDeviceId }?.optString("name")
            ?.takeIf { it.isNotBlank() } ?: "Device " + selectedDeviceId
    val selectedPeriodLabel = when (selectedDays) {
        7 -> "7 days"
        30 -> "30 days"
        else -> "Today"
    }
    val fromDate = payload?.optString("from_date").orEmpty().ifBlank { "—" }
    val toDate = payload?.optString("to_date").orEmpty().ifBlank { "—" }
    val comparisonComplete = payload?.optBoolean("comparison_complete", false) == true
    val hasCoverage = payload != null && !payload.isNull("coverage_percent")
    val coveragePercent = payload?.optDouble("coverage_percent", Double.NaN) ?: Double.NaN
    val unreconciled = if (payload == null || payload.isNull("unreconciled_bytes")) null
        else payload.optLong("unreconciled_bytes", 0L).coerceAtLeast(0L)
    val quotaTotal = payload?.optLong("quota_total_bytes", 0L)?.coerceAtLeast(0L) ?: 0L
    val withinTolerance = payload?.optBoolean("within_tolerance", false) == true

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "Application usage",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp
                )
                Text(
                    "Actual forwarded packet bytes, classified per user and device.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
            OutlinedButton(onClick = onRefresh, enabled = !loading) {
                if (loading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                else {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Refresh")
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppUsageIntFilter(
                label = "User",
                selectedLabel = currentUserLabel,
                selectedValue = selectedUserId,
                options = buildList {
                    add(null to "All users")
                    add(0 to "Unassigned")
                    users.sortedBy { it.optString("name").lowercase(Locale.US) }.forEach {
                        add(it.optInt("id") to it.optString("name").ifBlank { "User " + it.optInt("id") })
                    }
                },
                onSelected = { onFiltersChange(selectedDays, it, null) }
            )
            AppUsageIntFilter(
                label = "Device",
                selectedLabel = currentDeviceLabel,
                selectedValue = selectedDeviceId,
                options = buildList {
                    add(null to "All devices")
                    availableDevices.forEach {
                        add(it.optInt("id") to it.optString("name").ifBlank { "Device " + it.optInt("id") })
                    }
                },
                onSelected = { onFiltersChange(selectedDays, selectedUserId, it) }
            )
            AppUsagePeriodFilter(
                selectedDays = selectedDays,
                selectedLabel = selectedPeriodLabel,
                onSelected = { onFiltersChange(it, selectedUserId, selectedDeviceId) }
            )
        }

        if (loading && payload == null) {
            UsageCard {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        if (!error.isNullOrBlank()) {
            UsageCard {
                Text("Could not load application usage", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                Text(error, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                Text(
                    "Check that quota-dpi.service and the Quota Manager API are running.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }

        if (payload != null) {
            Surface(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (collectorHealthy) MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.09f)
            ) {
                Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        if (collectorHealthy) "Collector online" else "Collector needs attention",
                        color = if (collectorHealthy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Text(
                        "Last update " + (collectorAge?.let { it.toString() + "s ago" } ?: "unknown") +
                            " · " + gaps + " capture gaps",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                AppUsageMetric(
                    title = "Classified traffic",
                    value = formatAppBytes(payload.optLong("application_total_bytes", 0L)),
                    subtitle = fromDate + " → " + toDate,
                    modifier = Modifier.weight(1f)
                )
                AppUsageMetric(
                    title = "Download",
                    value = formatAppBytes(payload.optLong("application_download_bytes", 0L)),
                    subtitle = "Received by clients",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                AppUsageMetric(
                    title = "Upload",
                    value = formatAppBytes(payload.optLong("application_upload_bytes", 0L)),
                    subtitle = "Sent by clients",
                    modifier = Modifier.weight(1f)
                )
                AppUsageMetric(
                    title = "Quota comparison",
                    value = if (comparisonComplete && hasCoverage && coveragePercent.isFinite())
                        String.format(Locale.US, "%.2f%%", coveragePercent) else "Not ready",
                    subtitle = if (comparisonComplete && hasCoverage) {
                        "Quota: " + formatAppBytes(quotaTotal) + " · difference: " +
                            formatAppBytes(unreconciled ?: 0L)
                    } else {
                        payload.optString(
                            "coverage_note",
                            "Partial first day; comparison withheld"
                        ).ifBlank { "Partial first day; comparison withheld" }
                    },
                    modifier = Modifier.weight(1f),
                    status = if (!comparisonComplete) null else if (withinTolerance) "Within tolerance" else "Check difference"
                )
            }

            UsageCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Applications breakdown", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "Sorted by traffic · " + fromDate + " to " + toDate,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }
                    Text(apps.size.toString() + " applications", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                }
                if (apps.isEmpty()) {
                    Text(
                        "No application traffic has been recorded for this filter and period yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    apps.forEachIndexed { index, app ->
                        val up = app.optLong("upload_bytes", 0L).coerceAtLeast(0L)
                        val down = app.optLong("download_bytes", 0L).coerceAtLeast(0L)
                        val total = app.optLong("total_bytes", up + down).coerceAtLeast(0L)
                        val share = if (classifiedBytes > 0L) total.toDouble() * 100.0 / classifiedBytes.toDouble() else 0.0
                        val bar = (total.toDouble() / safeMaximum.toDouble()).toFloat().coerceIn(0f, 1f)
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        app.optString("app_name").ifBlank { "Unknown" },
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    AppUsageCategory(app.optString("category").ifBlank { "Unspecified" })
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(formatAppBytes(total), color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(String.format(Locale.US, "%.1f%%", share), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                }
                            }
                            Box(
                                Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                if (bar > 0f) {
                                    Box(
                                        Modifier.fillMaxWidth(bar).height(6.dp).clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Upload  " + formatAppBytes(up), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                Text("Download  " + formatAppBytes(down), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            }
                            if (app.optLong("guessed_flows", 0L) > 0L || app.optLong("detected_flows", 0L) > 0L) {
                                Text(
                                    "Flows: " + app.optLong("flows", 0L) +
                                        " · detected: " + app.optLong("detected_flows", 0L) +
                                        " · guessed: " + app.optLong("guessed_flows", 0L),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp
                                )
                            }
                        }
                        if (index != apps.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        }
                    }
                }
            }

            val note = payload.optString("note").trim()
            if (note.isNotBlank()) {
                Text(note, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, lineHeight = 14.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun AppUsageIntFilter(
    label: String,
    selectedLabel: String,
    selectedValue: Int?,
    options: List<Pair<Int?, String>>,
    onSelected: (Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp)) {
            Text(label + ": " + selectedLabel, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.second, fontSize = 12.sp) },
                    onClick = {
                        expanded = false
                        if (option.first != selectedValue) onSelected(option.first)
                    }
                )
            }
        }
    }
}

@Composable
private fun AppUsagePeriodFilter(
    selectedDays: Int,
    selectedLabel: String,
    onSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp)) {
            Text("Period: " + selectedLabel, fontSize = 10.sp, maxLines = 1)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf(1 to "Today", 7 to "7 days", 30 to "30 days").forEach { (days, label) ->
                DropdownMenuItem(
                    text = { Text(label, fontSize = 12.sp) },
                    onClick = {
                        expanded = false
                        if (days != selectedDays) onSelected(days)
                    }
                )
            }
        }
    }
}

@Composable
private fun UsageCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
private fun AppUsageMetric(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    status: String? = null
) {
    Card(
        modifier,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = MaterialTheme.colorScheme.onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, lineHeight = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (!status.isNullOrBlank()) {
                Text(
                    status,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AppUsageCategory(category: String) {
    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(
            category,
            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 9.sp,
            maxLines = 1
        )
    }
}

private fun formatAppBytes(value: Long): String {
    val bytes = value.coerceAtLeast(0L).toDouble()
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var amount = bytes
    var unit = 0
    while (amount >= 1024.0 && unit < units.lastIndex) {
        amount /= 1024.0
        unit++
    }
    val decimals = if (unit <= 1) 0 else 1
    return String.format(Locale.US, "%." + decimals + "f %s", amount, units[unit])
}

private fun JSONArray?.toAppUsageList(): List<JSONObject> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optJSONObject(it) }
}
