package com.ahmed.quotamanager

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun NetworkQualityScreen(
    status: JSONObject,
    settings: JSONObject,
    history: List<JSONObject>,
    result: JSONObject?,
    loading: Boolean,
    busy: Boolean,
    message: String?,
    messageIsError: Boolean,
    isArabic: Boolean,
    onRefresh: () -> Unit,
    onRunTest: (String, String) -> Unit,
    onSaveSettings: (JSONObject) -> Unit
) {
    var gameId by remember { mutableStateOf("pubg_mobile") }
    var enabled by remember(settings) { mutableStateOf(settings.optBoolean("enabled", false)) }
    var interval by remember(settings) { mutableStateOf(settings.optInt("interval_sec", 60).toString()) }
    var iface by remember(settings) { mutableStateOf(settings.optString("interface", "auto")) }
    var targetsText by remember(settings) {
        mutableStateOf(settings.optJSONArray("targets").toNqObjectList().joinToString(", ") {
            val label = it.optString("label")
            val host = it.optString("host")
            if (label.isNotBlank() && label != host) label + "=" + host else host
        })
    }
    var warnLatency by remember(settings) { mutableStateOf(settings.optDouble("warn_latency_ms", 150.0).toString()) }
    var poorLatency by remember(settings) { mutableStateOf(settings.optDouble("poor_latency_ms", 300.0).toString()) }
    var warnJitter by remember(settings) { mutableStateOf(settings.optDouble("warn_jitter_ms", 30.0).toString()) }
    var warnLoss by remember(settings) { mutableStateOf(settings.optDouble("warn_loss_pct", 3.0).toString()) }
    var poorLoss by remember(settings) { mutableStateOf(settings.optDouble("poor_loss_pct", 15.0).toString()) }

    val worker = status.optJSONObject("worker") ?: JSONObject()
    val latestTargets = status.optJSONArray("latest_targets").toNqObjectList()
    val events = status.optJSONArray("events").toNqObjectList()
    val chartRows = history.filter { it.optBoolean("success") && it.has("latency_ms") }
        .sortedBy { it.optDouble("ts") }.takeLast(120)
    val state = status.optString("state", "unknown")
    val averagePingMs = status.optDoubleOrNull("average_ms_recent")
    val pingColor = when {
        averagePingMs == null -> MaterialTheme.colorScheme.primary
        averagePingMs > 150.0 -> Color(0xFFFF5C5C)
        averagePingMs > 100.0 -> Color(0xFFFFBE46)
        else -> Color(0xFF32B68A)
    }
    val visibleState = when {
        averagePingMs != null && averagePingMs > 100.0 -> "unstable"
        averagePingMs != null -> "stable"
        else -> state
    }
    val stateColor = when (visibleState) {
        "stable" -> Color(0xFF32B68A)
        "unstable" -> if (averagePingMs != null && averagePingMs > 150.0) Color(0xFFFF5C5C) else Color(0xFFFFBE46)
        "poor" -> Color(0xFFE45D6C)
        else -> MaterialTheme.colorScheme.outline
    }
    val green = Color(0xFF32B68A)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val context = LocalContext.current

    fun t(en: String, ar: String = en): String = if (isArabic) ar else en

    LaunchedEffect(Unit) {
        while (true) {
            delay(15000)
            if (!busy && !loading) onRefresh()
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(t("Internet connection quality", "جودة الإنترنت"), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(
                    t("Gateway latency, packet loss, stability and diagnostics", "زمن استجابة البوابة وفقد الحزم واستقرار الاتصال والفحوصات"),
                    color = muted, fontSize = 12.sp
                )
            }
            IconButton(onClick = onRefresh, enabled = !loading && !busy) {
                Icon(Icons.Filled.Refresh, contentDescription = t("Refresh", "تحديث"))
            }
        }

        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (message != null) NqMessage(message, messageIsError, isArabic)

        NqCard(t("Connection quality", "جودة الاتصال"), t("Live server-side measurements", "قياسات السيرفر الحالية")) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(t("Connection state", "حالة الاتصال"), color = muted, fontSize = 12.sp)
                NqPill(nqStateLabel(visibleState, isArabic), stateColor)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NqMetric(t("Average Ping", "متوسط Ping"), nqMs(averagePingMs), Modifier.weight(1f), pingColor)
                NqMetric("P95", nqMs(status.optDoubleOrNull("p95_ms_recent")), Modifier.weight(1f), Color(0xFFE1A541))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NqMetric(t("Jitter", "التذبذب"), nqMs(status.optDoubleOrNull("jitter_ms_recent")), Modifier.weight(1f), green)
                NqMetric(t("Packet loss", "فقد الحزم"), nqPercent(status.optDoubleOrNull("packet_loss_recent")), Modifier.weight(1f), Color(0xFFE45D6C))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NqMetric(t("Availability", "نسبة الإتاحة"), nqPercent(status.optDoubleOrNull("availability_recent")), Modifier.weight(1f), green)
                NqMetric(t("Today's average", "متوسط اليوم"), nqMs(status.optDoubleOrNull("daily_average_ms")), Modifier.weight(1f), MaterialTheme.colorScheme.primary)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(t("Last reading", "آخر قياس") + ": " + nqDate(status.optDoubleOrNull("last_read")), color = muted, fontSize = 11.sp)
                Text(t("Window", "نافذة القياس") + ": " + status.optInt("window_minutes") + " " + t("min", "دقيقة"), color = muted, fontSize = 11.sp)
            }
            Text(
                t("Today's packet loss", "فقد الحزم اليوم") + ": " + nqPercent(status.optDoubleOrNull("daily_packet_loss")) +
                    "  ·  " + t("Samples", "العينات") + ": " + status.optInt("daily_samples"),
                color = muted, fontSize = 11.sp
            )
        }

        NqCard(t("General diagnostics", "الفحص العام"), t("ICMP, DNS and HTTPS/TLS checks", "اختبارات ICMP وDNS وHTTPS/TLS")) {
            Text(
                t("Runs the configured targets and saves the readings to the history.", "يفحص الأهداف المضبوطة ويحفظ القراءات في السجل."),
                color = muted, fontSize = 12.sp
            )
            Button(onClick = { onRunTest("general", gameId) }, enabled = !busy && !loading, modifier = Modifier.fillMaxWidth()) {
                Text(t("Run general test", "بدء الفحص العام"))
            }
        }

        NqCard(t("Game connectivity test", "اختبار اتصال الألعاب"), t("Check the game's public service endpoint", "اختبار الوصول إلى خادم الخدمة العامة للعبة")) {
            var gameExpanded by remember { mutableStateOf(false) }
            NqStyledDropdown(
                expanded = gameExpanded,
                onExpandedChange = { gameExpanded = it },
                selected = if (gameId == "pubg_mobile") "PUBG Mobile" else "Free Fire",
                label = t("Select game", "اختر اللعبة"),
                options = listOf("PUBG Mobile", "Free Fire"),
                onSelect = { selected ->
                    gameId = if (selected == "PUBG Mobile") "pubg_mobile" else "free_fire"
                    gameExpanded = false
                },
                enabled = !busy
            )
            Button(onClick = { onRunTest("gaming", gameId) }, enabled = !busy && !loading, modifier = Modifier.fillMaxWidth()) {
                Text(t("Test selected game", "اختبار اللعبة المختارة"))
            }
            Text(
                t(
                    "The result is an ICMP/TCP estimate for the public game domain, not live match UDP ping.",
                    "النتيجة تقدير ICMP/TCP لخدمة اللعبة العامة، وليست بينج UDP لسيرفر الماتش الفعلي."
                ),
                color = muted, fontSize = 11.sp
            )
        }

        result?.let { NqTestResult(it, isArabic) }

        NqCard(t("Monitoring worker", "عامل المراقبة"), t("Background monitor process", "حالة عملية المراقبة في الخلفية")) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (worker.optBoolean("running")) t("Running", "يعمل") else t("Stopped", "متوقف"), fontWeight = FontWeight.SemiBold)
                NqPill(
                    if (worker.optBoolean("running")) "RUNNING" else "STOPPED",
                    if (worker.optBoolean("running")) green else Color(0xFFE1A541)
                )
            }
            NqPair(t("Started at", "بدأ في"), nqDate(worker.optDoubleOrNull("started_at")))
            NqPair(t("Last cycle started", "بداية آخر دورة"), nqDate(worker.optDoubleOrNull("last_cycle_started_at")))
            NqPair(t("Last cycle completed", "اكتمال آخر دورة"), nqDate(worker.optDoubleOrNull("last_cycle_completed_at")))
            NqPair(t("Completed cycles", "الدورات المكتملة"), worker.optInt("completed_cycles").toString())
            val workerError = worker.optString("last_error")
            if (workerError.isNotBlank() && workerError != "null") {
                Text(t("Last worker error", "آخر خطأ في المراقبة"), color = Color(0xFFE1A541), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text(workerError, color = muted, fontSize = 11.sp)
            }
        }

        NqCard(t("Automatic monitoring settings", "إعدادات المراقبة التلقائية"), t("Configure the server-side worker", "ضبط عامل المراقبة على السيرفر")) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(t("Enable automatic monitoring", "تفعيل المراقبة التلقائية"), fontWeight = FontWeight.SemiBold)
                    Text(t("The gateway records readings in the background", "تسجل البوابة القراءات تلقائيًا في الخلفية"), color = muted, fontSize = 11.sp)
                }
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }

            var intervalExpanded by remember { mutableStateOf(false) }
            NqStyledDropdown(
                expanded = intervalExpanded,
                onExpandedChange = { intervalExpanded = it },
                selected = interval + " " + t("seconds", "ثانية"),
                label = t("Monitoring interval", "فاصل المراقبة"),
                options = listOf(30, 60, 120, 300, 900, 1800, 3600).map { it.toString() + " " + t("seconds", "ثانية") },
                onSelect = { selected ->
                    interval = selected.substringBefore(" ").toIntOrNull()?.toString() ?: interval
                    intervalExpanded = false
                },
                enabled = !busy
            )

            OutlinedTextField(
                value = iface, onValueChange = { iface = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text(t("ICMP network interface", "واجهة شبكة ICMP")) }, singleLine = true
            )
            OutlinedTextField(
                value = targetsText, onValueChange = { targetsText = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text(t("Targets (comma-separated)", "أهداف القياس (مفصولة بفواصل)")) },
                supportingText = { Text(t("Enter host or label=host. Use between 1 and 6 targets.", "اكتب العنوان أو الاسم=العنوان. من هدف واحد إلى 6 أهداف.")) },
                minLines = 2
            )

            Text(t("Instability thresholds", "حدود عدم الاستقرار"), fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = warnLatency, onValueChange = { warnLatency = it }, modifier = Modifier.weight(1f),
                    label = { Text(t("Warning Ping (ms)", "تحذير Ping (ms)")) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = poorLatency, onValueChange = { poorLatency = it }, modifier = Modifier.weight(1f),
                    label = { Text(t("Poor Ping (ms)", "Ping سيئ (ms)")) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = warnJitter, onValueChange = { warnJitter = it }, modifier = Modifier.weight(1f),
                    label = { Text(t("Warning jitter (ms)", "تحذير التذبذب (ms)")) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = warnLoss, onValueChange = { warnLoss = it }, modifier = Modifier.weight(1f),
                    label = { Text(t("Warning loss (%)", "تحذير فقد الحزم (%)")) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
            OutlinedTextField(
                value = poorLoss, onValueChange = { poorLoss = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text(t("Poor loss (%)", "فقد الحزم السيئ (%)")) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            val retention = settings.optInt("retention_days", 30)
            Text(t("History retention", "مدة الاحتفاظ بالسجل") + ": " + retention + " " + t("days", "يومًا"),
                color = muted, fontSize = 11.sp)

            Button(onClick = {
                val parsedTargets = mutableListOf<JSONObject>()
                val seenHosts = mutableSetOf<String>()
                val targetParts = targetsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                var targetError: String? = null
                for (part in targetParts) {
                    val equalsAt = part.indexOf('=')
                    val label = if (equalsAt > 0) part.substring(0, equalsAt).trim() else part
                    val host = if (equalsAt > 0) part.substring(equalsAt + 1).trim() else part
                    if (host.isBlank() || label.isBlank() || host.length > 253 || host.any { it == '/' || it == '\\' || it == '\n' || it == '\r' }) {
                        targetError = t("Invalid target entry.", "عنوان قياس غير صالح.")
                        break
                    }
                    if (seenHosts.add(host.lowercase(Locale.US))) {
                        parsedTargets.add(JSONObject().put("label", label.take(40)).put("host", host))
                    }
                }
                val intervalValue = interval.toIntOrNull()
                val warnLatencyValue = warnLatency.toDoubleOrNull()
                val poorLatencyValue = poorLatency.toDoubleOrNull()
                val warnJitterValue = warnJitter.toDoubleOrNull()
                val warnLossValue = warnLoss.toDoubleOrNull()
                val poorLossValue = poorLoss.toDoubleOrNull()
                val error = when {
                    targetError != null -> targetError
                    parsedTargets.isEmpty() || parsedTargets.size > 6 -> t("Add 1 to 6 unique targets.", "أضف من هدف واحد إلى 6 أهداف مختلفة.")
                    intervalValue == null || intervalValue !in 30..3600 -> t("Interval must be 30–3600 seconds.", "الفاصل يجب أن يكون من 30 إلى 3600 ثانية.")
                    !iface.matches(Regex("(?i)^auto$|^[A-Za-z0-9_.:-]{1,15}$")) -> t("Enter a valid network interface or auto.", "أدخل واجهة شبكة صحيحة أو auto.")
                    warnLatencyValue == null || warnLatencyValue !in 20.0..2000.0 -> t("Warning Ping must be 20–2000 ms.", "تحذير Ping يجب أن يكون من 20 إلى 2000 ms.")
                    poorLatencyValue == null || poorLatencyValue !in 50.0..5000.0 || poorLatencyValue <= (warnLatencyValue ?: 0.0) -> t("Poor Ping must be 50–5000 ms and above warning.", "Ping السيئ يجب أن يكون من 50 إلى 5000 وأعلى من التحذير.")
                    warnJitterValue == null || warnJitterValue !in 1.0..500.0 -> t("Warning jitter must be 1–500 ms.", "تحذير التذبذب يجب أن يكون من 1 إلى 500 ms.")
                    warnLossValue == null || warnLossValue !in 0.1..50.0 -> t("Warning packet loss must be 0.1–50%.", "تحذير فقد الحزم يجب أن يكون من 0.1 إلى 50%.")
                    poorLossValue == null || poorLossValue <= (warnLossValue ?: 0.0) || poorLossValue > 100.0 -> t("Poor packet loss must be above warning and at most 100%.", "فقد الحزم السيئ يجب أن يكون أعلى من التحذير وحتى 100%.")
                    else -> null
                }
                if (error != null) {
                    Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                } else {
                    val targetsJson = JSONArray()
                    parsedTargets.forEach { targetsJson.put(it) }
                    onSaveSettings(
                        JSONObject()
                            .put("enabled", enabled)
                            .put("interval_sec", intervalValue)
                            .put("interface", iface.trim().ifBlank { "auto" })
                            .put("targets", targetsJson)
                            .put("warn_latency_ms", warnLatencyValue)
                            .put("poor_latency_ms", poorLatencyValue)
                            .put("warn_jitter_ms", warnJitterValue)
                            .put("warn_loss_pct", warnLossValue)
                            .put("poor_loss_pct", poorLossValue)
                    )
                }
            }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(t("Save monitoring settings", "حفظ إعدادات المراقبة"))
            }
        }

        NqCard(t("Latest reading per target", "آخر قراءة لكل هدف"), t("Most recent ICMP probe results", "أحدث نتائج قياس ICMP لكل وجهة")) {
            if (latestTargets.isEmpty()) {
                NqEmpty(t("No target readings yet", "لا توجد قراءات للأهداف بعد"))
            } else {
                latestTargets.forEach { target ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(target.optString("label"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(target.optString("host"), color = muted, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(nqMs(target.optDoubleOrNull("latency_ms")), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            NqPill(if (target.optBoolean("success")) t("REACHABLE", "متاح") else t("UNREACHABLE", "غير متاح"),
                                if (target.optBoolean("success")) green else Color(0xFFE45D6C))
                        }
                    }
                    Text(
                        t("Loss", "الفقد") + ": " + nqPercent(target.optDoubleOrNull("packet_loss")) +
                            " · " + t("Jitter", "التذبذب") + ": " + nqMs(target.optDoubleOrNull("jitter_ms")) +
                            " · " + nqDate(target.optDoubleOrNull("ts")),
                        color = muted, fontSize = 10.sp
                    )
                    val probeError = target.optString("error")
                    if (probeError.isNotBlank() && probeError != "null") Text(probeError, color = Color(0xFFE1A541), fontSize = 10.sp)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        NqCard(t("Latency trend", "تغير زمن الاستجابة"), t("Average latency and P95 from the last 24 hours", "متوسط زمن الاستجابة وP95 خلال آخر 24 ساعة")) {
            if (chartRows.size < 2) {
                NqEmpty(t("Not enough readings for a chart yet", "لا توجد قراءات كافية للرسم البياني بعد"))
            } else {
                NqChart(chartRows)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(nqDate(chartRows.first().optDoubleOrNull("ts")), color = muted, fontSize = 10.sp)
                    Text(nqDate(chartRows.last().optDoubleOrNull("ts")), color = muted, fontSize = 10.sp)
                }
                Text(t("Blue: average latency · Green: P95 latency", "الأزرق: متوسط الاستجابة · الأخضر: P95"), color = muted, fontSize = 10.sp)
            }
        }

        NqCard(t("Connection state events", "أحداث حالة الاتصال"), t("Changes recorded by the server", "التغيرات المسجلة بواسطة السيرفر")) {
            if (events.isEmpty()) {
                NqEmpty(t("No state changes recorded", "لا توجد تغيرات مسجلة في حالة الاتصال"))
            } else {
                events.forEach { event ->
                    NqPair(nqDate(event.optDoubleOrNull("ts")), nqStateLabel(event.optString("state"), isArabic))
                    Text(event.optString("message"), color = muted, fontSize = 11.sp)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        NqCard(t("Last 24 hours", "آخر 24 ساعة"), t("Automatic and manual monitoring history", "سجل المراقبة التلقائية واليدوية")) {
            if (history.isEmpty()) {
                NqEmpty(t("No history available", "لا يوجد سجل متاح"))
            } else {
                history.take(40).forEach { row ->
                    NqPair(nqDate(row.optDoubleOrNull("ts")), nqMs(row.optDoubleOrNull("latency_ms")))
                    Text(
                        row.optInt("reachable_targets").toString() + "/" + row.optInt("total_targets") +
                            " · " + t("Loss", "الفقد") + ": " + nqPercent(row.optDoubleOrNull("packet_loss")) +
                            " · " + t("Jitter", "التذبذب") + ": " + nqMs(row.optDoubleOrNull("jitter_ms")),
                        color = muted, fontSize = 11.sp
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        Text(
            t("These measurements describe the gateway's internet path. They are not per-device Wi-Fi or live game-server UDP latency.",
              "القياسات دي بتوصف اتصال بوابة الإنترنت. مش قياس واي فاي لكل جهاز ولا بينج UDP لسيرفر الماتش الفعلي."),
            color = muted, fontSize = 11.sp
        )
    }
}

@Composable
private fun NqStyledDropdown(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    selected: String,
    label: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    enabled: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    val menuShape = RoundedCornerShape(14.dp)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = scheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Box {
            Surface(
                onClick = { if (enabled) onExpandedChange(true) },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                shape = menuShape,
                color = scheme.surfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(selected, Modifier.weight(1f), color = scheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = scheme.primary)
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                modifier = Modifier
            ) {
                Surface(
                    shape = menuShape,
                    color = scheme.surfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant),
                    shadowElevation = 10.dp
                ) {
                    Column {
                        options.forEach { option ->
                            val isSelected = option == selected
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        option,
                                        color = if (isSelected) scheme.primary else scheme.onSurface,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                onClick = { onSelect(option) },
                                modifier = Modifier.background(
                                    if (isSelected) scheme.primary.copy(alpha = 0.12f) else Color.Transparent
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NqMessage(message: String, isError: Boolean, isArabic: Boolean) {
    val color = if (isError) Color(0xFFE45D6C) else Color(0xFF32B68A)
    Surface(shape = RoundedCornerShape(12.dp), color = color.copy(alpha = .12f)) {
        Text(message, Modifier.fillMaxWidth().padding(11.dp), color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
    }
}

@Composable
private fun NqCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            if (subtitle.isNotBlank()) Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            content()
        }
    }
}

@Composable
private fun NqMetric(title: String, value: String, modifier: Modifier, tint: Color) {
    Card(
        modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Text(value, color = tint, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
    }
}

@Composable
private fun NqPill(label: String, tint: Color) {
    Surface(shape = RoundedCornerShape(30.dp), color = tint.copy(alpha = .13f)) {
        Text(label, Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = tint, fontWeight = FontWeight.Bold, fontSize = 10.sp)
    }
}

@Composable
private fun NqPair(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text(value, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun NqEmpty(text: String) {
    Text(text, Modifier.fillMaxWidth().padding(14.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, fontSize = 12.sp)
}

@Composable
private fun NqChart(rows: List<JSONObject>) {
    val points = rows.takeLast(100)
    val average = points.map { it.optDouble("latency_ms", 0.0).toFloat() }
    val p95 = points.map { it.optDouble("p95_ms", it.optDouble("latency_ms", 0.0)).toFloat() }
    val maximum = maxOf(10f, (average + p95).maxOrNull() ?: 10f) * 1.15f
    // Read theme colors in the composable scope. Canvas drawing callbacks are not composable.
    val chartBackground = MaterialTheme.colorScheme.surfaceVariant
    val chartGrid = MaterialTheme.colorScheme.outlineVariant
    val averageColor = MaterialTheme.colorScheme.primary
    Canvas(
        Modifier.fillMaxWidth().height(170.dp)
            .background(chartBackground, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        fun drawSeries(values: List<Float>, color: Color) {
            if (values.size < 2) return
            val path = Path()
            values.forEachIndexed { index, value ->
                val x = size.width * index.toFloat() / (values.size - 1)
                val y = size.height - (value / maximum).coerceIn(0f, 1f) * size.height
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color, style = Stroke(width = 3.dp.toPx()))
        }
        for (index in 1..3) {
            val y = size.height * index / 4f
            drawLine(chartGrid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        drawSeries(p95, Color(0xFF32B68A))
        drawSeries(average, averageColor)
    }
}

@Composable
private fun NqTestResult(result: JSONObject, isArabic: Boolean) {
    val gaming = result.optString("mode") == "gaming"
    val green = Color(0xFF32B68A)
    fun t(en: String, ar: String = en) = if (isArabic) ar else en
    NqCard(
        if (gaming) t("Game connectivity result", "نتيجة اختبار اللعبة") else t("General test result", "نتيجة الفحص العام"),
        if (gaming) result.optString("game_label") else t("Gateway diagnostics", "فحص البوابة")
    ) {
        if (gaming) {
            val icmp = result.optJSONObject("icmp") ?: JSONObject()
            val tcp = result.optJSONObject("tcp") ?: JSONObject()
            val reachable = icmp.optBoolean("success") || tcp.optBoolean("success")
            NqPair(t("Target", "الوجهة"), result.optString("host") + ":" + result.optInt("port"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NqMetric("ICMP Ping", nqMs(icmp.optDoubleOrNull("latency_ms")), Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                NqMetric(t("Packet loss", "فقد الحزم"), nqPercent(icmp.optDoubleOrNull("packet_loss")), Modifier.weight(1f), Color(0xFFE1A541))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NqMetric(t("TCP connect", "زمن اتصال TCP"), nqMs(tcp.optDoubleOrNull("latency_ms")), Modifier.weight(1f), green)
                NqPill(if (reachable) t("REACHABLE", "متاح") else t("UNREACHABLE", "غير متاح"), if (reachable) green else Color(0xFFE45D6C))
            }
            Text(result.optString("note"), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        } else {
            val summary = result.optJSONObject("summary") ?: JSONObject()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NqMetric(t("Average Ping", "متوسط Ping"), nqMs(summary.optDoubleOrNull("average_ms")), Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                NqMetric(t("Jitter", "التذبذب"), nqMs(summary.optDoubleOrNull("jitter_ms")), Modifier.weight(1f), green)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NqMetric(t("Packet loss", "فقد الحزم"), nqPercent(summary.optDoubleOrNull("packet_loss")), Modifier.weight(1f), Color(0xFFE1A541))
                NqMetric(t("Reachable targets", "الأهداف المتاحة"), summary.optInt("reachable_targets").toString() + "/" + summary.optInt("total_targets"), Modifier.weight(1f), MaterialTheme.colorScheme.primary)
            }
            result.optJSONArray("results").toNqObjectList().forEach { target ->
                NqPair(target.optString("label"), nqMs(target.optDoubleOrNull("latency_ms")))
                Text(
                    t("Loss", "الفقد") + ": " + nqPercent(target.optDoubleOrNull("packet_loss")) +
                        " · " + t("Jitter", "التذبذب") + ": " + nqMs(target.optDoubleOrNull("jitter_ms")),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp
                )
                if (target.optString("error").isNotBlank()) Text(target.optString("error"), color = Color(0xFFE1A541), fontSize = 10.sp)
            }
            val dns = result.optJSONObject("dns") ?: JSONObject()
            val https = result.optJSONObject("https") ?: JSONObject()
            NqPair("DNS", if (dns.optBoolean("success")) t("Reachable", "متاح") else t("Failed", "فشل"))
            NqPair("HTTPS/TLS", if (https.optBoolean("success")) t("Reachable", "متاح") else t("Failed", "فشل"))
            if (dns.optDoubleOrNull("latency_ms") != null) NqPair(t("DNS time", "زمن DNS"), nqMs(dns.optDoubleOrNull("latency_ms")))
            if (https.optDoubleOrNull("latency_ms") != null) NqPair(t("TLS time", "زمن TLS"), nqMs(https.optDoubleOrNull("latency_ms")))
        }
    }
}

private fun JSONArray?.toNqObjectList(): List<JSONObject> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optJSONObject(it) }
}

private fun JSONObject.optDoubleOrNull(key: String): Double? {
    if (!has(key) || isNull(key)) return null
    return optDouble(key, Double.NaN).takeIf { it.isFinite() }
}

private fun nqMs(value: Double?): String =
    value?.takeIf { it.isFinite() }?.let { String.format(Locale.US, "%.1f ms", it) } ?: "—"

private fun nqPercent(value: Double?): String =
    value?.takeIf { it.isFinite() }?.let { String.format(Locale.US, "%.1f%%", it) } ?: "—"

private fun nqDate(timestamp: Double?): String {
    if (timestamp == null || !timestamp.isFinite() || timestamp <= 0.0) return "—"
    return SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date((timestamp * 1000.0).toLong()))
}

private fun nqStateLabel(state: String, isArabic: Boolean): String = if (isArabic) when (state) {
    "stable" -> "مستقر"
    "unstable" -> "غير مستقر"
    "poor" -> "ضعيف"
    else -> "غير معروف"
} else when (state) {
    "stable" -> "Stable"
    "unstable" -> "Unstable"
    "poor" -> "Poor"
    else -> "Unknown"
}
