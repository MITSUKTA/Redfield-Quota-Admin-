package com.ahmed.quotamanager

import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.max

@Composable
internal fun AnalyticsScreen(
    dashboard: JSONObject,
    monitoringPayload: JSONObject,
    dailyUsageRows: List<JSONObject>,
    dailyUsageSince: String,
    dailyUsageLoading: Boolean,
    dailyUsageError: String?,
    onRefresh: () -> Unit,
    isArabic: Boolean
) {
    val devices = dashboard.optJSONArray("devices").toAnalyticsObjects()
    val users = dashboard.optJSONArray("users").toAnalyticsObjects().associateBy { it.optInt("id") }
    val forecast = monitoringPayload.optJSONObject("forecast") ?: JSONObject()
    val rows = monitoringPayload.optJSONArray("daily_usage")?.toAnalyticsObjects() ?: dailyUsageRows
    val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(if (isArabic) "المتابعة والتحليلات" else "Monitoring & Analytics",
                        color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text(if (isArabic) "توقعات الباقة وتحليل الاستهلاك من سيرفر Redfield" else "Server-powered quota forecasts and usage insights",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                Surface(onClick = onRefresh, enabled = !dailyUsageLoading, shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        if (dailyUsageLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Filled.Refresh, contentDescription = if (isArabic) "تحديث" else "Refresh", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            when {
                dailyUsageLoading && monitoringPayload.length() == 0 -> {
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.fillMaxWidth().padding(28.dp), horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                !dailyUsageError.isNullOrBlank() && monitoringPayload.length() == 0 ->
                    ServerStateCard(dailyUsageError, isArabic)
                else -> {
                    ServerForecastCard(forecast, isArabic)
                    ServerDailyTrendCard(rows, isArabic)
                    SectionHeading(if (isArabic) "تحليل الأجهزة" else "Device intelligence",
                        if (isArabic) "الاستهلاك اللي السيرفر سجّله للأجهزة خلال دورة الباقة" else "Metered usage reported by the server for this quota period")
                    ServerDeviceRanking(devices, users, isArabic)
                    if (!dailyUsageError.isNullOrBlank()) {
                        Text(dailyUsageError, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ServerForecastCard(data: JSONObject, isArabic: Boolean) {
    // Keep every value server-owned: this composable only presents the API response.
    val used = data.optDouble("used_gb", 0.0).coerceAtLeast(0.0)
    val total = data.optDouble("total_gb", 0.0).coerceAtLeast(0.0)
    val remaining = data.optDouble("remaining_gb", 0.0).coerceAtLeast(0.0)
    val percent = data.optDouble("used_percent", if (total > 0.0) used / total * 100.0 else 0.0).coerceIn(0.0, 100.0)
    val daysLeft = data.optInt("days_left", 0).coerceAtLeast(0)
    val average = data.optDouble("average_daily_gb", 0.0).coerceAtLeast(0.0)
    val depletion = if (data.isNull("depletion_days")) null else data.optInt("depletion_days", -1).takeIf { it >= 0 }
    val targetDaily = data.optDouble("target_daily_gb", 0.0).coerceAtLeast(0.0)
    val projectedRemaining = data.optDouble("projected_remaining_gb", Double.NaN)
    val depletionBeforeReset = if (data.isNull("depletion_before_reset_days")) null
        else data.optInt("depletion_before_reset_days", -1).takeIf { it >= 0 }
    val risk = data.optString("risk", "unknown")
    val overQuota = data.optBoolean("over_quota", false)
    val highRisk = overQuota || risk == "high" || (depletion != null && depletion < daysLeft)
    val accent = if (highRisk) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val warningText = when {
        overQuota -> if (isArabic) "الباقة خلصت. زوّد الرصيد عشان الاتصال يرجع." else "The bundle is exhausted. Top up to restore access."
        risk == "high" -> if (isArabic) "معدل استهلاكك الحالي ممكن يخلّص الباقة قبل التجديد." else "At the current pace, the bundle may run out before renewal."
        risk == "low" -> (if (isArabic) data.optString("message_ar") else data.optString("message_en"))
            .ifBlank { data.optString("message") }
        else -> (if (isArabic) data.optString("message_ar") else data.optString("message_en"))
            .ifBlank { data.optString("message") }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 17.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // Quiet, compact heading: no oversized icon tile or competing typography.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(34.dp).clip(CircleShape)
                        .background(accent.copy(alpha = .10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.TrendingUp, null, tint = accent, modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (isArabic) "توقع استهلاك الباقة" else "Smart quota prediction",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Text(
                        if (isArabic) "دورة الباقة الحالية" else "Current billing period",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
                Text(
                    percent.serverNumber() + "%",
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp
                )
            }

            Box(
                Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    Modifier.fillMaxWidth((percent / 100.0).toFloat()).height(8.dp)
                        .clip(CircleShape).background(accent)
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ForecastValue(if (isArabic) "المستخدم" else "Used", used.gbLabel(), Modifier.weight(1f))
                ForecastValue(if (isArabic) "المتبقي" else "Remaining", remaining.gbLabel(), Modifier.weight(1f))
                ForecastValue(if (isArabic) "للتجديد" else "To reset", daysLeft.toString() + if (isArabic) " يوم" else " days", Modifier.weight(1f))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        if (isArabic) "المتوسط اليومي" else "Daily average",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    Text(
                        average.gbLabel(),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 21.sp
                    )
                }
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        if (isArabic) "المتبقي عند التجديد" else "Left at renewal",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    Text(
                        if (projectedRemaining.isFinite()) projectedRemaining.gbLabel() else "—",
                        color = if (highRisk) accent else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 21.sp
                    )
                }
            }

            if (warningText.isNotBlank()) {
                Surface(
                    color = if (highRisk) accent.copy(alpha = .07f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            warningText,
                            color = if (highRisk) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (risk == "high" && !overQuota) {
                            val depletionText = when {
                                depletion == null -> ""
                                depletionBeforeReset != null && depletionBeforeReset > 0 ->
                                    if (isArabic) "الباقة ممكن تخلص خلال $depletion يوم، قبل التجديد بـ $depletionBeforeReset يوم."
                                    else "Runs out in $depletion days · $depletion days before renewal"
                                else -> if (isArabic) "الباقة ممكن تخلص خلال حوالي $depletion يوم." else "Estimated depletion: $depletion days"
                            }
                            if (depletionText.isNotBlank()) {
                                Text(depletionText, color = accent.copy(alpha = .88f), fontSize = 10.sp)
                            }
                            if (targetDaily > 0.0) {
                                Text(
                                    (if (isArabic) "حاول متعدّيش " else "Daily target ") + targetDaily.gbLabel(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            val windowDays = data.optInt("window_days", 30)
            Text(
                if (isArabic) "المتوسط متحسب على آخر $windowDays يوم، حتى الأيام اللي مفيهاش استهلاك."
                else "Average over the last $windowDays days, including zero-use days.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun ForecastValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, maxLines = 1)
        Text(
            value,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ServerDailyTrendCard(rows: List<JSONObject>, isArabic: Boolean) {
    // Use server-provided calendar dates and decimal-GB totals without local recalculation.
    val days = rows.sortedBy { it.optString("date") }.takeLast(7)
    val values: List<Double> = days.map { it.dailyUsageGb() }
    val maxValue: Double = max(0.01, values.maxOrNull() ?: 0.0)
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
                Spacer(Modifier.width(9.dp))
                Text(if (isArabic) "اتجاه الاستهلاك اليومي" else "Daily usage trend",
                    color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.weight(1f))
                Text(if (isArabic) "آخر 7 أيام" else "Last 7 days",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            days.forEachIndexed { index, row ->
                val amount = values[index]
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(row.optString("date").takeLast(5), modifier = Modifier.width(42.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Box(Modifier.weight(1f).height(9.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                        if (amount > 0.0) Box(Modifier.fillMaxWidth((amount / maxValue).toFloat()).fillMaxHeight()
                            .clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    }
                    Text(amount.gbLabel(), modifier = Modifier.width(66.dp), textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
    }
}

@Composable
private fun ServerDeviceRanking(devices: List<JSONObject>, users: Map<Int, JSONObject>, isArabic: Boolean) {
    val sorted = devices.sortedByDescending { it.optDouble("device_used_gb", 0.0) }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        if (sorted.isEmpty()) {
            Text(if (isArabic) "مفيش أجهزة متوصلة دلوقتي." else "No managed devices available.",
                Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        } else {
            Column(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 7.dp)) {
                sorted.take(12).forEachIndexed { index, device ->
                    val owner = users[device.optInt("user_id")]
                    val name = device.optString("name").ifBlank { device.optString("vendor").ifBlank { (if (isArabic) "جهاز " else "Device ") + device.optInt("id") } }
                    val used = device.optDouble("device_used_gb", 0.0).coerceAtLeast(0.0)
                    val ownerUsed = owner?.optDouble("used_gb", used) ?: used
                    val share = if (ownerUsed > 0.0) (used / ownerUsed * 100.0).coerceIn(0.0, 100.0) else 0.0
                    Row(Modifier.fillMaxWidth().padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = .12f),
                            modifier = Modifier.size(38.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("#" + (index + 1), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(owner?.optString("name").orEmpty().ifBlank { if (isArabic) "مش متحدد له مستخدم" else "Unassigned" },
                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(used.gbLabel(), color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(String.format(Locale.US, "%.1f%%", share), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                    }
                    if (index != sorted.take(12).lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .35f))
                }
            }
        }
    }
}

@Composable
private fun ServerStateCard(message: String?, isArabic: Boolean) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(if (isArabic) "مش قادرين نجيب بيانات المتابعة" else "Monitoring data unavailable",
                color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(message ?: if (isArabic) "اتأكد إن سيرفر Redfield بيدعم واجهة Monitoring API." else "The Redfield server does not expose the Monitoring API yet.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}

private fun Double.serverNumber(): String = String.format(Locale.US, "%.1f", this.coerceAtLeast(0.0)).removeSuffix(".0")
private fun Double.gbNumber(): String = serverNumber()
private fun Double.gbLabel(): String = "${serverNumber()} GB"

private fun JSONArray?.toAnalyticsObjects(): List<JSONObject> = if (this == null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }
