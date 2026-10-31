package com.ahmed.quotamanager

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

private const val ANALYTICS_GB = 1024.0 * 1024.0 * 1024.0

@Composable
internal fun AnalyticsScreen(
    dashboard: JSONObject,
    dailyUsageRows: List<JSONObject>,
    dailyUsageSince: String,
    dailyUsageLoading: Boolean,
    dailyUsageError: String?,
    onRefresh: () -> Unit,
    isArabic: Boolean
) {
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val devices = dashboard.optJSONArray("devices").toAnalyticsObjects()
    val users = dashboard.optJSONArray("users").toAnalyticsObjects().associateBy { it.optInt("id") }
    val bundle = dashboard.optJSONObject("bundle") ?: JSONObject()

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (isArabic) "المراقبة والتحليلات" else "Monitoring & Analytics", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(if (isArabic) "توقع استهلاك الباقة وتحليل الأجهزة" else "Quota forecasts and device usage insights", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            Surface(Modifier.size(38.dp).clickable(onClick = onRefresh), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Refresh, contentDescription = if (isArabic) "تحديث التحليلات" else "Refresh analytics", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        QuotaForecastCard(bundle, dailyUsageRows, dailyUsageSince, isArabic)
        DailyUsageTrendCard(dailyUsageRows, dailyUsageLoading, dailyUsageError, isArabic)

        AnalyticsSectionTitle(if (isArabic) "تحليل الأجهزة" else "Device intelligence", if (isArabic) "ترتيب الأجهزة حسب الاستهلاك المقاس خلال دورة الباقة الحالية" else "Ranked by metered usage in the current quota period")
        DeviceRankingCard(devices, users, isArabic)

        Spacer(Modifier.height(4.dp))
    }
    }
}

@Composable
private fun QuotaForecastCard(bundle: JSONObject, dailyRows: List<JSONObject>, dailySince: String, isArabic: Boolean) {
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
                    Text(if (isArabic) "التوقع الذكي للباقة" else "Smart quota prediction", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(if (isArabic) "دورة الفاتورة الحالية" else "Current billing period", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text((progress * 100).toInt().toString() + "%", color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(Modifier.fillMaxWidth(progress).height(9.dp).clip(CircleShape).background(accent))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ForecastMetric(if (isArabic) "المستخدم" else "Used", used.fmtAnalytics() + " GB")
                ForecastMetric(if (isArabic) "المتبقي" else "Remaining", remaining.fmtAnalytics() + " GB")
                ForecastMetric(if (isArabic) "أيام حتى التجديد" else "Days to reset", if (daysLeft >= 0) daysLeft.toString() else "—")
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            if (forecast == null || forecast.averageDailyGb <= 0.0) {
                Text(
                    if (isArabic) "لا تتوفر بيانات يومية كافية لإعداد توقع موثوق حتى الآن. سيظهر التقدير بعد أن يسجل الخادم الاستهلاك اليومي." else "Not enough daily usage history to make a reliable forecast yet. The estimate will appear after the server records metered usage.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 17.sp
                )
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (isArabic) "متوسط الاستهلاك اليومي" else "Average per day", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { Text(forecast.averageDailyGb.fmtAnalytics() + " GB", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (isArabic) "موعد النفاد المتوقع" else "Estimated depletion", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        val label = when (forecast.depletionDays) {
                            0 -> if (isArabic) "انتهت الباقة" else "Already exhausted"
                            null -> if (isArabic) "بعد التجديد" else "After renewal"
                            else -> if (isArabic) "خلال ${forecast.depletionDays} يومًا" else "In " + forecast.depletionDays + " days"
                        }
                        Text(label, color = accent, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                }
                val message = when {
                    total <= 0.0 -> if (isArabic) "حدد حجم الباقة لمقارنة التوقع بحد البيانات." else "Set a bundle size to compare the forecast with your quota."
                    forecast.daysLeft <= 0 -> if (isArabic) "فترة الباقة الحالية قاربت على التجديد." else "The current quota period is at or near renewal."
                    danger -> if (isArabic) "وفقًا لمعدل الاستهلاك الحالي، قد تنفد الباقة قبل موعد التجديد." else "At the current pace, the bundle may run out before the renewal date."
                    else -> if (isArabic) "وفقًا لمعدل الاستهلاك الحالي، من المتوقع أن تكفيك البيانات المتبقية حتى التجديد." else "At the current pace, the remaining allowance is expected to last through renewal."
                }
                Text(message, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 15.sp)
                Text(if (isArabic) "المتوسط محسوب على آخر 30 يومًا تقويميًا، بما فيها أيام عدم الاستخدام." else "Average calculated from the last 30 calendar days, including zero-usage days.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, lineHeight = 14.sp)
            }
        }
    }
}

@Composable
private fun ForecastMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun DailyUsageTrendCard(rows: List<JSONObject>, loading: Boolean, error: String?, isArabic: Boolean) {
    // Build seven consecutive calendar-day rows. The API omits zero-usage dates,
    // so add explicit zeroes instead of showing fewer than seven bars.
    val rowsByDate = rows.associateBy { it.optString("date") }
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, -6)
    }
    val recent = (0 until 7).map {
        val date = dateFormat.format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        rowsByDate[date] ?: JSONObject().put("date", date).put("total_bytes", 0L)
    }
    val amounts = recent.map { it.dailyUsageGb() }
    val maxGb = amounts.maxOrNull()?.coerceAtLeast(0.01) ?: 0.01

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    if (isArabic) "اتجاه الاستهلاك اليومي" else "Daily usage trend",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    if (isArabic) "آخر 7 أيام" else "Last 7 days",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp
                )
            }

            when {
                loading && rows.isEmpty() -> {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    }
                }
                !error.isNullOrBlank() && rows.isEmpty() -> {
                    Text(error, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, lineHeight = 15.sp)
                }
                rows.isEmpty() -> {
                    Text(
                        if (isArabic) "لا توجد سجلات استهلاك يومية متاحة حتى الآن." else "No daily usage records are available yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
                else -> {
                    recent.forEachIndexed { index, item ->
                        val amount = amounts[index]
                        val fraction = (amount / maxGb).toFloat().coerceIn(0f, 1f)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    item.optString("date").takeLast(5),
                                    modifier = Modifier.width(43.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier.weight(1f).height(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                if (fraction > 0f) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(fraction).height(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }

                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    amount.fmtAnalytics() + " GB",
                                    modifier = Modifier.width(60.dp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.End,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    val total = amounts.sum()
                    val average = if (amounts.isNotEmpty()) total / amounts.size else 0.0
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            if (isArabic) "الإجمالي: " + total.fmtAnalytics() + " GB" else "Total: " + total.fmtAnalytics() + " GB",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                        Text(
                            if (isArabic) "المتوسط اليومي: " + average.fmtAnalytics() + " GB" else "Daily average: " + average.fmtAnalytics() + " GB",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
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
    isArabic: Boolean
) {
    val ranked = devices.sortedByDescending { it.optDouble("device_used_gb", 0.0) }
    if (ranked.isEmpty()) {
        EmptyAnalyticsCard(if (isArabic) "لم يُرجع الخادم أي أجهزة مُدارة." else "No managed devices were returned by the server.")
        return
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 7.dp)
        ) {
            ranked.take(12).forEachIndexed { index, device ->
                val id = device.optInt("id")
                val user = users[device.optInt("user_id")]
                val name = device.optString("name")
                    .ifBlank { device.optString("vendor").ifBlank { (if (isArabic) "جهاز " else "Device ") + id } }
                val used = device.optDouble("device_used_gb", 0.0).coerceAtLeast(0.0)
                val userUsed = user?.optDouble("used_gb", device.optDouble("used_gb", 0.0))
                    ?: device.optDouble("used_gb", 0.0)
                val share = if (userUsed > 0.0) {
                    (used / userUsed * 100.0).coerceIn(0.0, 100.0)
                } else 0.0

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "#" + (index + 1),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            name,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            user?.optString("name").orEmpty()
                                .ifBlank { device.optString("user_name").ifBlank { if (isArabic) "غير منسوب لمستخدم" else "Unassigned user" } },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                used.fmtAnalytics() + " GB",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                            Text(
                                share.fmtAnalytics() + (if (isArabic) "% من استهلاك المستخدم" else "% of user usage"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (index != ranked.take(12).lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                }
            }
            Text(
                if (isArabic) "مرتبة حسب استهلاك الإنترنت المسجل لكل جهاز خلال دورة الباقة الحالية." else "Ranked by each device's metered internet usage during the current quota period.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp,
                lineHeight = 13.sp,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 9.dp)
            )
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
    // The API supplies a 30-calendar-day window; an omitted date has zero metered use.
    val calendar = Calendar.getInstance().apply {
        time = Date()
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, -29)
    }
    val windowStart = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
    val windowRows = rows.filter {
        val date = it.optString("date")
        date >= windowStart && date <= today
    }
    if (windowRows.isEmpty()) return null

    val observedUsage = windowRows.sumOf { it.dailyUsageGb() }
    if (observedUsage <= 0.0) return null
    val average = observedUsage / 30.0
    if (average <= 0.0) return null

    val daysLeft = bundle.optInt("days_left", -1).let { configured ->
        if (configured >= 0) configured else {
            val endDate = bundle.optString("period_end")
            if (endDate.isBlank()) 0 else analyticsDateDifference(today, endDate).coerceAtLeast(0)
        }
    }
    val remaining = bundle.optDouble("remaining_gb", 0.0).coerceAtLeast(0.0)
    val depletion = if (remaining <= 0.0) 0 else ceil(remaining / average).toInt().coerceAtLeast(1)
    return QuotaForecast(
        averageDailyGb = average,
        observedDays = 30,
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

private fun Double.fmtAnalytics(): String = String.format(Locale.US, "%.1f", this)

private fun JSONArray?.toAnalyticsObjects(): List<JSONObject> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optJSONObject(it) }
}

