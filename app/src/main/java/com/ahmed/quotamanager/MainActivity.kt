package com.ahmed.quotamanager

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceError
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.ValueCallback
import android.app.DownloadManager
import android.content.Intent
import android.os.Environment
import android.widget.Toast
import android.os.Bundle
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val appDarkModeState = mutableStateOf(true)
private val appPaletteIdState = mutableStateOf("cobalt")
private val appBackgroundEffectIdState = mutableStateOf("mesh")
private val appQuotaGaugeStyleState = mutableStateOf("digital")
private val appArabicLanguageState = mutableStateOf(false)

private val arabicUiText: Map<String, String> = mapOf(
    "Connecting to your server" to "بنتصل بالسيرفر",
    "Native network administration" to "تحكّم في شبكتك من الموبايل",
    "Sign in" to "تسجيل الدخول",
    "Server URL" to "عنوان السيرفر",
    "Admin password" to "باسورد الأدمن",
    "Remember password and sign in automatically" to "افتكر الباسورد وسجّل دخول لوحدك",
    "Two-factor code" to "كود التحقق",
    "Verify and sign in" to "اتأكد وسجّل دخول",
    "Network overview" to "نظرة عامة على الشبكة",
    "Monthly data used" to "استهلاك الباقة الشهرية",
    "GB remaining" to "جيجا فاضلة",
    "% used" to "% مستخدم",
    "Real-Time Bandwidth Monitor" to "متابعة سرعة النت لحظة بلحظة",
    "All managed devices" to "كل الأجهزة اللي متوصلة",
    "LIVE" to "مباشر",
    "TOP CONSUMER RIGHT NOW" to "أكتر جهاز بيسحب دلوقتي",
    "DOWNLOAD" to "تنزيل",
    "UPLOAD" to "رفع",
    "SHARE" to "النسبة",
    "Speed values use the server's latest measured counter sample." to "السرعة حسب آخر قراءة سجلها السيرفر.",
    "CURRENT ACTIVITY" to "النشاط الحالي",
    "Today's total usage" to "استهلاك النهارده",
    "Tap to view the last 30 days" to "اضغط عشان تشوف استهلاك آخر 30 يوم",
    "Last 30 days" to "آخر 30 يوم",
    "Total traffic across all managed devices" to "إجمالي استهلاك كل الأجهزة",
    "Daily usage" to "الاستهلاك اليومي",
    "No history is available yet. Check the server connection and try again." to "مفيش سجل استهلاك لسه. اتأكد إن السيرفر متوصل وجرب تاني.",
    "Tap a bar or date to see usage by user" to "اضغط على يوم عشان تشوف استهلاك كل مستخدم",
    "DAY BY DAY" to "يوم بيوم",
    "Download + upload · Tap a day" to "تنزيل ورفع · اختار يوم",
    "Usage by user · " to "استهلاك المستخدمين · ",
    "Each user's download, upload and total for this day." to "استهلاك كل مستخدم في التنزيل والرفع وإجمالي اليوم.",
    "No user-level usage was recorded for this day." to "مفيش استهلاك متسجل للمستخدمين في اليوم ده.",
    "Close" to "قفل",
    "Search devices" to "دوّر على جهاز",
    "Tap card to edit settings" to "اضغط على الكارت عشان تعدّل إعداداته",
    "GB used" to "جيجا مستخدمة",
    "Status: " to "الحالة: ",
    "Top up" to "زوّد الرصيد",
    "IP address" to "عنوان IP",
    "MAC address" to "عنوان MAC",
    "GB used by this device" to "استهلاك الجهاز ده بالجيجا",
    "Device name" to "اسم الجهاز",
    "Assigned user: " to "المستخدم: ",
    "Changing the assigned user moves this device and makes it inherit the new user's quota policy." to "لما تغيّر المستخدم، الجهاز هيتنقل لحسابه وهيطبق عليه نظام الباقة بتاعه.",
    "This is the gateway device. The server does not allow it to be reassigned." to "ده جهاز البوابة، والسيرفر مش بيسمح بتغيير المستخدم بتاعه.",
    "Download (Mbps)" to "سرعة التنزيل (Mbps)",
    "Upload (Mbps)" to "سرعة الرفع (Mbps)",
    "Upstream DNS server" to "سيرفر DNS الأساسي",
    "Save device settings" to "احفظ إعدادات الجهاز",
    "Back to devices" to "ارجع للأجهزة",
    "Search users" to "دوّر على مستخدم",
    "Reset emergency-data request?" to "تصفّر طلب الجيجا الطارئة؟",
    "Reset rescue" to "تصفير الجيجا الطارئة",
    "Cancel" to "إلغاء",
    "User name" to "اسم المستخدم",
    "Quota mode" to "نظام الباقة",
    "Disabled" to "مقفول",
    "Auto" to "تلقائي",
    "Fixed quota" to "باقة محددة",
    "Fixed allowance (GB)" to "حجم الباقة (GB)",
    "Max download (Mbps)" to "أقصى سرعة تنزيل (Mbps)",
    "Max upload (Mbps)" to "أقصى سرعة رفع (Mbps)",
    "Set a speed limit to 0 for unlimited speed. These limits apply to all devices owned by this user." to "خلي حد السرعة 0 عشان يبقى من غير حد. الحدود دي بتتطبق على كل أجهزة المستخدم.",
    "Enable daily throttle" to "فعّل تقليل السرعة اليومي",
    "Daily allowance (GB)" to "استهلاك اليوم المسموح (GB)",
    "Throttled download" to "سرعة التنزيل بعد التقليل",
    "Throttled upload" to "سرعة الرفع بعد التقليل",
    "Throttle speeds are in Mbps." to "سرعات التقليل بوحدة Mbps.",
    "Blank = inherit default" to "سيبه فاضي عشان يستخدم الافتراضي",
    "History retention (days)" to "مدة الاحتفاظ بالسجل (بالأيام)",
    "Blank = server default; 0 = off" to "سيبه فاضي لإعداد السيرفر؛ 0 يعني إيقاف",
    "History retention must be between 0 and 365 days, or blank to use the server default." to "مدة الاحتفاظ لازم تكون من 0 لـ365 يوم، أو سيبها فاضية لاستخدام إعداد السيرفر.",
    "Exempt from quota" to "استثناء من الباقة",
    "Never quota-block this user; manual admin blocks still apply." to "المستخدم ده مش هيتوقف بسبب الباقة، لكن الحظر اليدوي لسه شغال.",
    "Bypass shared VPN tunnel" to "تخطّي VPN المشترك",
    "Route this user's devices directly instead of through the shared VPN." to "خلّي أجهزة المستخدم تتصل مباشرة بدل VPN المشترك.",
    "No devices are assigned to this user." to "مفيش أجهزة متسجلة للمستخدم ده.",
    "Save user settings" to "احفظ إعدادات المستخدم",
    "Back to users" to "ارجع للمستخدمين",
    "This is a protected system user. Deletion is not allowed by the server." to "ده مستخدم نظام محمي ومش مسموح يتشال.",
    "Search DNS rules" to "دوّر في قواعد DNS",
    "custom rules" to "قواعد مخصصة",
    "Delete" to "حذف",
    "Download Mbps" to "سرعة التنزيل Mbps",
    "Upload Mbps" to "سرعة الرفع Mbps",
    "LAN rate Mbps" to "سرعة الشبكة الداخلية Mbps",
    "Rate limits are applied by the server. Changes can affect all connected devices." to "السيرفر هو اللي بيطبق حدود السرعة. أي تغيير ممكن يأثر على كل الأجهزة.",
    "Create account" to "اعمل حساب",
    "Linked to: " to "مرتبط بـ: ",
    "Emergency data: " to "الجيجا الطارئة: ",
    "Edit" to "تعديل",
    "Reset emergency-data request" to "تصفير طلب الجيجا الطارئة",
    "Login username" to "اسم الدخول",
    "Emergency data allowance (GB per period)" to "الجيجا الطارئة (GB لكل فترة)",
    "Account enabled" to "الحساب شغال",
    "Themes & Appearance" to "الشكل والألوان",
    "Customize Redfield's colours" to "غيّر ألوان Redfield",
    "Choose a palette below. The change applies immediately to the app and is saved on this device." to "اختار ألوان من تحت، والتغيير هيظهر فورًا ويتحفظ على الموبايل ده.",
    "Your palette, background effect and GB gauge style are saved on this device." to "الألوان وشكل الخلفية ومقياس الباقة بيتحفظوا على الموبايل ده.",
    "Administration" to "الإدارة",
    "Advanced tools and application settings" to "أدوات وإعدادات متقدمة للتطبيق",
    "Sign out" to "تسجيل خروج",
    "Firewall status" to "حالة الـFirewall",
    "Mode: " to "الوضع: ",
    "Enabled: " to "شغال: ",
    "IPv4 or IPv6 address" to "عنوان IPv4 أو IPv6",
    "Reason" to "السبب",
    "Ban for 30 minutes" to "احظر لمدة 30 دقيقة",
    "Unban" to "إلغاء الحظر",
    "Latest server log entries" to "آخر سجلات السيرفر",
    "Add user" to "ضيف مستخدم",
    "A new user will use the server's automatic quota policy. You can adjust details from the server dashboard." to "المستخدم الجديد هيبدأ بنظام الباقة التلقائي. تقدر تعدّل التفاصيل من لوحة تحكم السيرفر.",
    "Create" to "إنشاء",
    "Add device" to "ضيف جهاز",
    "The server creates an automatic user account for the new device." to "السيرفر هيعمل حساب مستخدم تلقائي للجهاز الجديد.",
    "Additional GB" to "جيجا إضافية",
    "The extra allowance is added immediately by the server." to "السيرفر هيضيف الجيجا الإضافية فورًا.",
    "Add DNS rule" to "ضيف قاعدة DNS",
    "Domain" to "الدومين",
    "Action" to "الإجراء",
    "Block" to "حظر",
    "Allow" to "سماح",
    "Scope" to "النطاق",
    "Add rule" to "ضيف القاعدة",
    "Confirm" to "تأكيد",
    "Internet online" to "النت شغال",
    "Internet offline" to "النت فاصل",
    "Checking connectivity" to "بنتأكد من الاتصال",
    "ONLINE" to "متصل",
    "OFFLINE" to "مش متصل",
    "UNKNOWN" to "مش معروف",
    "AVAILABLE" to "متاح",
    "UNAVAILABLE" to "مش متاح",
    "DNS rules" to "قواعد DNS",
    "Review and manage domain filters" to "راجع وتحكّم في فلترة المواقع",
    "Manage devices" to "إدارة الأجهزة",
    "View clients, usage and access" to "شوف الأجهزة واستهلاكها وتحكّم في اتصالها",
    "Manage users" to "إدارة المستخدمين",
    "Quotas, blocks and top-ups" to "الباقات والحظر وزيادة الرصيد",
    "Network configuration" to "إعدادات الشبكة",
    "Bandwidth shaping and routing" to "التحكم في السرعة وتوجيه الاتصال",
    "Status, recent events and temporary IP bans" to "الحالة وآخر الأحداث وحظر IP مؤقت",
    "System logs" to "سجلات النظام",
    "Review recent server events" to "راجع آخر أحداث السيرفر",
    "Quota accounts" to "حسابات Quota",
    "Create and manage read-only customer app logins" to "اعمل وأدِر حسابات دخول للعرض بس",
    "Monitoring & Analytics" to "المتابعة والتحليلات",
    "Quota forecasts and device usage insights" to "توقع استهلاك الباقة وتحليل استهلاك الأجهزة",
    "Choose the colours used across the whole app" to "اختار ألوان التطبيق كله",
    "Server URL and sign-in session" to "عنوان السيرفر وتسجيل الدخول",
    "Device identity" to "بيانات الجهاز",
    "Rename this device or assign it to a different user. Device-level settings remain separate from user settings." to "غيّر اسم الجهاز أو اربطه بمستخدم تاني. إعدادات الجهاز منفصلة عن إعدادات المستخدم.",
    "Access controls" to "التحكم في الاتصال",
    "These switches apply to this device only." to "الاختيارات دي بتأثر على الجهاز ده بس.",
    "Device speed limits" to "حدود سرعة الجهاز",
    "Limits are independent of the owning user's aggregate speed policy. Set 0 for unlimited." to "حدود الجهاز مستقلة عن حدود المستخدم. خليها 0 عشان السرعة تبقى مفتوحة.",
    "Device DNS" to "DNS الجهاز",
    "Optional DNS override. Leave blank to inherit the default or the assigned user's DNS." to "تقدر تحدد DNS مختلف. سيبه فاضي عشان يستخدم الافتراضي أو DNS بتاع المستخدم.",
    "General" to "عام",
    "Edit this user's account and quota policy." to "عدّل حساب المستخدم ونظام الباقة بتاعه.",
    "Daily throttle" to "تقليل السرعة اليومي",
    "Apply reduced speeds after this user's total daily usage reaches the allowance." to "قلّل السرعة لما استهلاك المستخدم في اليوم يوصل للحد المحدد.",
    "DNS and history" to "DNS والسجل",
    "Customize this user's DNS resolver and history retention." to "اختار DNS للمستخدم وحدد مدة الاحتفاظ بالسجل.",
    "Quota and routing" to "الباقة والتوجيه",
    "Optional exceptions that apply to this user and all of their devices." to "استثناءات اختيارية بتتطبق على المستخدم وكل أجهزته.",
    "Assigned devices" to "الأجهزة المرتبطة",
    "These devices inherit the user's quota, routing and aggregate speed policy." to "الأجهزة دي بتستخدم باقة المستخدم وإعدادات التوجيه والسرعة بتاعته.",
    "Traffic shaping" to "التحكم في السرعة",
    "Set total WAN rates and LAN pass-through." to "حدد سرعة الإنترنت وسرعة مرور الشبكة الداخلية.",
    "Network behavior" to "طريقة عمل الشبكة",
    "These switches change gateway enforcement." to "الاختيارات دي بتغيّر طريقة تحكم البوابة.",
    "Temporary IP ban" to "حظر IP مؤقت",
    "Bans expire automatically. Do not ban the gateway or the client subnet." to "الحظر بينتهي لوحده. متحظرش البوابة أو نطاق الشبكة الداخلية.",
    "Manual admin block" to "حظر يدوي من الأدمن",
    "Disconnect internet access for this device." to "اقطع النت عن الجهاز ده.",
    "Bypass quota block" to "تخطي حظر الباقة",
    "Prevent quota-based blocking for this device only." to "امنع قطع النت بسبب الباقة عن الجهاز ده بس.",
    "Bypass shared VPN" to "تخطّي VPN المشترك",
    "Route this device directly instead of through the shared VPN." to "خلّي الجهاز يتصل مباشرة بدل VPN المشترك.",
    "Enable traffic shaping" to "فعّل التحكم في السرعة",
    "Apply rate limits to client traffic" to "طبّق حدود السرعة على الأجهزة",
    "VPN sharing" to "مشاركة VPN",
    "Route eligible client traffic through the configured tunnel" to "مرّر اتصال الأجهزة المحددة من خلال نفق VPN المُعدّ",
    "Decline randomized MACs" to "ارفض MAC العشوائي",
    "Block new devices using randomized MAC addresses" to "امنع الأجهزة الجديدة اللي بتستخدم MAC عشوائي",
    "Connected" to "متصل",
    "Blocked" to "محظور",
    "Users" to "المستخدمين",
    "Days left" to "الأيام المتبقية",
    "No devices found" to "ملقيناش أجهزة",
    "Try a different search or refresh the dashboard." to "جرّب اسم تاني أو حدّث الصفحة.",
    "No users found" to "ملقيناش مستخدمين",
    "No DNS rules" to "مفيش قواعد DNS",
    "Create a custom rule with the plus button." to "اعمل قاعدة جديدة من زر الإضافة.",
    "No internet users found" to "ملقيناش مستخدمين إنترنت",
    "Create an internet user in the Users tab first." to "اعمل مستخدم إنترنت من تبويب المستخدمين الأول.",
    "No Quota accounts yet" to "مفيش حسابات Quota لسه",
    "Create an account to let someone view their own quota." to "اعمل حساب عشان المستخدم يشوف استهلاكه بس.",
    "No active bans shown" to "مفيش عناوين IP محظورة حاليًا",
    "The server may not currently have any temporary IP bans." to "ممكن السيرفر ميبقاش عامل حظر IP مؤقت دلوقتي.",
    "No log entries" to "مفيش سجلات",
    "The server has not returned any log lines." to "السيرفر مرجعش أي سجلات.",
    "Remove device?" to "تشيل الجهاز؟",
    "Removing this device permanently blacklists its MAC address until it is removed from the server deny list." to "لما تشيل الجهاز، عنوان MAC بتاعه هيتحظر لحد ما تمسحه من قائمة الحظر في السيرفر.",
    "Delete Quota account?" to "تحذف حساب Quota؟",
    "No quota limit" to "من غير حد للباقة",
    "Quota exempt" to "مستثنى من الباقة",
    "Auto quota" to "باقة تلقائية",
    "Quota limit reached" to "وصل للحد المسموح",
    "Access is blocked" to "الاتصال محظور",
    "Unlimited quota" to "باقة مفتوحة",
    "No quota assigned" to "مفيش باقة متحددة",
    "Daily throttle active" to "تقليل السرعة اليومي شغال",
    "Daily throttle enabled" to "تقليل السرعة اليومي مفعّل",
    "Daily throttle off" to "تقليل السرعة اليومي مقفول",
    "Preset managed" to "إعداد تلقائي",
    "Manual rule" to "قاعدة يدوية",
    "Saving…" to "بيحفظ…",
    "Save network settings" to "احفظ إعدادات الشبكة",
    "Disable" to "إيقاف",
    "Enable" to "تشغيل",
    "Create Quota account" to "اعمل حساب Quota",
    "Edit Quota account" to "عدّل حساب Quota",
    "Initial password (12+ characters)" to "باسورد مبدئي (12 حرف أو أكتر)",
    "New password (optional)" to "باسورد جديد (اختياري)",
    "No current IP" to "مفيش IP حالي",
    "Unnamed device" to "جهاز من غير اسم",
    "Temporary block" to "حظر مؤقت",
    "No user" to "مفيش مستخدم",
    "Quick access" to "وصول سريع",
    "Open a management section" to "افتح قسم من أقسام الإدارة",
    "Quota login accounts" to "حسابات دخول Quota",
    "Create restricted app logins. Each account belongs to one existing internet user." to "اعمل حسابات دخول محدودة، كل حساب مرتبط بمستخدم إنترنت موجود.",
    "Color palette" to "مجموعة الألوان",
    "Six palettes inspired by the web dashboard." to "6 مجموعات ألوان مستوحاة من لوحة الويب.",
    "Background Particle FX" to "تأثيرات الخلفية",
    "Choose a subtle background pattern." to "اختار شكل هادي للخلفية.",
    "Monthly quota gauge" to "مقياس الباقة الشهرية",
    "These styles change the actual GB meter on Overview." to "الأنماط دي بتغيّر شكل مقياس الجيجا في الرئيسية.",
    "Active bans" to "الحظر الحالي",
    "Recent firewall events" to "آخر أحداث الـFirewall",
    "Latest entries" to "آخر السجلات",
    "No managed devices were returned by the server." to "السيرفر مرجعش أجهزة مُدارة.",
    "DIGITAL" to "رقمي",
    "HORIZON" to "أفق",
    "NEEDLE" to "مؤشر",
    "IP ban requested." to "طلب حظر IP اتبعت.",
    "Device access blocked." to "اتقطع اتصال الجهاز.",
    "Device admin block cleared." to "اتشال الحظر اليدوي عن الجهاز.",
    "Device created." to "الجهاز اتضاف.",
    "Device quota topped up." to "اتضاف رصيد لباقة الجهاز.",
    "Device removed and MAC blacklisted." to "الجهاز اتشال واتحط عنوان MAC في قائمة الحظر.",
    "User created." to "المستخدم اتضاف.",
    "User settings saved." to "إعدادات المستخدم اتحفظت.",
    "User access blocked." to "اتحظر اتصال المستخدم.",
    "User admin block cleared." to "اتشال الحظر اليدوي عن المستخدم.",
    "DNS rule created." to "قاعدة DNS اتضافت.",
    "DNS rule deleted." to "قاعدة DNS اتمسحت.",
    "Quota account created." to "حساب Quota اتعمل.",
    "Quota account updated." to "حساب Quota اتحدّث.",
    "Quota account deleted." to "حساب Quota اتمسح.",
    "Network settings saved." to "إعدادات الشبكة اتحفظت.",
    "Firewall ban removed." to "اتشال حظر عنوان IP.",
    "Reset emergency-data eligibility for " to "إعادة تفعيل الجيجا الطارئة للمستخدم ",
    "of " to "من ",
    "remaining" to "فاضل",
    "used" to "مستخدم",
    "devices" to "أجهزة",
    "users" to "مستخدمين",
    "managed accounts" to "حسابات مُدارة",
    "in billing period" to "في دورة المحاسبة",
    "Browsing insights" to "ملخص التصفح",
    "No browsing activity yet" to "مفيش نشاط تصفح لسه",
    "Check the AdGuard Query Log integration and try refreshing." to "راجع ربط AdGuard Query Log وجرب تحدّث.",
    "Try another name." to "جرّب اسم تاني.",
    "View browsing and app activity by user" to "شوف المواقع والتطبيقات اللي كل مستخدم استخدمها",
    "Apps" to "التطبيقات",
    "Websites" to "المواقع",
    "View" to "عرض",
    "No activity" to "مفيش نشاط",
    "device" to "جهاز",
    "active" to "نشط",
    "View user history" to "عرض سجل المستخدم",
    "Share of this user's DNS queries" to "نسبة استعلامات DNS للمستخدم ده",
    "Unclassified domains" to "دومينات مش متصنفة",
    "App or service" to "تطبيق أو خدمة",
    "Unknown app" to "تطبيق غير معروف",
    "Unknown website" to "موقع غير معروف",
    "Website" to "موقع",
    "No app activity in this period." to "مفيش نشاط تطبيقات في الفترة دي.",
    "No websites found in this period." to "ملقيناش مواقع في الفترة دي.",
    "Nothing to show" to "مفيش حاجة تتعرض",
    "Total queries" to "إجمالي استعلامات DNS",
    "DNS queries" to "استعلامات DNS",
    "Selected period" to "الفترة المحددة",
    "Last 7 days" to "آخر 7 أيام",
    "Last 14 days" to "آخر 14 يوم",
    "Refresh" to "تحديث",
    "Server-powered quota forecasts and usage insights" to "توقعات الباقة وتحليل الاستهلاك من السيرفر",
    "Smart quota prediction" to "توقع استهلاك الباقة",
    "Device intelligence" to "تحليل الأجهزة",
    "Daily usage trend" to "اتجاه الاستهلاك اليومي",
    "Usage trend" to "تطور الاستهلاك",
    "Quota forecast" to "توقع الباقة",
    "Average daily usage" to "متوسط الاستهلاك اليومي",
    "Projected remaining at renewal" to "المتبقي المتوقع وقت التجديد",
    "Recommended daily target" to "الاستهلاك اليومي المقترح",
    "Depletion before reset" to "الباقة هتخلص قبل التجديد",
    "Days remaining" to "الأيام المتبقية",
    "High usage" to "استهلاك عالي",
    "Moderate usage" to "استهلاك متوسط",
    "Low usage" to "استهلاك قليل",
    "On track" to "ماشي تمام",
    "At risk" to "فيه احتمال تخلص",
    "No history" to "مفيش سجل",
    "Metered usage reported by the server for this quota period" to "استهلاك الأجهزة المسجل على السيرفر خلال دورة الباقة",
    "No device usage data" to "مفيش بيانات استهلاك للأجهزة",
    "User" to "المستخدم",
    "Device" to "الجهاز",
    "Usage" to "الاستهلاك",
    "Share" to "النسبة",
    "Forecast confidence" to "مدى دقة التوقع",
    "Low confidence" to "دقة التوقع قليلة",
    "Medium confidence" to "دقة التوقع متوسطة",
    "High confidence" to "دقة التوقع عالية",
    "Data usage" to "استهلاك البيانات",
    "Total used" to "إجمالي المستخدم",
    "Remaining" to "المتبقي",
    "Quota" to "الباقة",
    "per day" to "في اليوم",
    "per month" to "في الشهر",
    "Today" to "النهارده",
    "Yesterday" to "امبارح",
    "This week" to "الأسبوع ده",
    "Last week" to "الأسبوع اللي فات",
    "No data available" to "مفيش بيانات متاحة",
    "Loading…" to "بيحمّل…",
    "Error" to "حصل خطأ",
    "Retry" to "جرّب تاني",
    "Back" to "رجوع",
    "Done" to "تمام",
    "Save" to "حفظ",
    "Apply" to "تطبيق",
    "Settings" to "الإعدادات",
    "Network settings" to "إعدادات الشبكة",
    "WAN" to "الـWAN",
    "LAN" to "الشبكة المحلية",
    "LAN managed devices" to "أجهزة الشبكة المحلية",
    "Local network traffic" to "حركة الشبكة المحلية",
    "LAN device traffic" to "حركة الأجهزة داخل الشبكة",
    "Total local traffic across all managed devices" to "إجمالي حركة الشبكة المحلية لكل الأجهزة",
    "Local network download + upload · Tap a day" to "تنزيل ورفع الشبكة المحلية · اختار يوم",
    "Each user's local network download, upload and total for this day." to "استهلاك كل مستخدم داخل الشبكة المحلية في التنزيل والرفع وإجمالي اليوم.",
    "WAN controls" to "التحكم في الـWAN",
    "Gateway WAN, PPPoE and DSL line management" to "إدارة اتصال البوابة وPPPoE وخط الـDSL",
    "WAN status" to "حالة الـWAN",
    "Live information from the gateway" to "بيانات مباشرة من البوابة",
    "PPPOE" to "PPPoE",
    "SOURCE" to "المصدر",
    "TOPOLOGY" to "وضع الشبكة",
    "INTERNET" to "الإنترنت",
    "PEER IP" to "عنوان الطرف الآخر",
    "PUBLIC IP" to "الـPublic IP",
    "Last renewed" to "آخر تجديد",
    "AUTO-RENEW COUNTDOWN" to "الوقت المتبقي للتجديد التلقائي",
    "Next automatic renewal" to "التجديد التلقائي الجاي",
    "AUTO REBOOT IN" to "إعادة تشغيل الراوتر بعد",
    "Next automatic router reboot" to "ميعاد إعادة تشغيل الراوتر الجاي",
    "Restart PPPoE — renew public IP" to "جدّد اتصال PPPoE وغيّر الـPublic IP",
    "Reboot router" to "أعد تشغيل الراوتر",
    "Automatic router reboot" to "إعادة تشغيل الراوتر تلقائي",
    "WAN settings" to "إعدادات الـWAN",
    "PPPoE username" to "اسم مستخدم PPPoE",
    "PPPoE password" to "باسورد PPPoE",
    "MTU" to "MTU",
    "Reconnect" to "إعادة الاتصال",
    "Renew IP" to "تجديد الـIP",
    "Router" to "الراوتر",
    "DSL line" to "خط الـDSL",
    "Up" to "شغال",
    "Down" to "فاصل",
    "Online" to "متصل",
    "Offline" to "مش متصل",
    "dashboard" to "لوحة التحكم",
    "hours ago" to "من ساعات",
    "hour ago" to "من ساعة",
    "minutes ago" to "من دقايق",
    "minute ago" to "من دقيقة",
    "seconds ago" to "من ثواني",
    "second ago" to "من ثانية",
    "ago" to "فات",
    "No browsing activity" to "مفيش نشاط تصفح",
    "Network activity" to "نشاط الشبكة",
    "General Traffic" to "استهلاك عام",
    "All" to "الكل",
    "Details" to "التفاصيل",
    "View details" to "عرض التفاصيل",
    "Activity" to "النشاط",
    "History" to "السجل",
    "Browsing history" to "سجل التصفح",
    "User history" to "سجل المستخدمين",
    "No results" to "مفيش نتائج",
    "Search" to "بحث",
    "Clear" to "مسح",
    "Unknown" to "غير معروف",
    "Other" to "تاني",
    "Others" to "أخرى",
    "User ID" to "رقم المستخدم",
    "device_count" to "عدد الأجهزة",
    "active_device_count" to "عدد الأجهزة النشطة",
    "Total" to "الإجمالي",
    "Selected day" to "اليوم المختار",
    "Weekly usage" to "استهلاك الأسبوع",
    "Monthly usage" to "استهلاك الشهر",
    "Download" to "تنزيل",
    "Upload" to "رفع",
    "No activity yet" to "مفيش نشاط لسه",
    "Current activity" to "النشاط الحالي",
    "Quota Manager" to "مدير الباقة",
    "Internet user" to "مستخدم الإنترنت",
    "Customer" to "العميل",
    "Profile" to "الملف الشخصي",
    "Network" to "الشبكة",
    "Internet" to "الإنترنت",
    "Security" to "الأمان",
    "Firewall" to "الـFirewall",
    "More" to "المزيد",
    "Overview" to "الرئيسية",
    "Devices" to "الأجهزة",
    "connected" to "متصل",
    "disconnected" to "مش متصل",
    "inactive" to "غير نشط",
    "blocked" to "محظور",
    "enabled" to "شغال",
    "disabled" to "مقفول",
    "No" to "لأ",
    "Yes" to "أيوه",
    "min" to "د",
    "minutes" to "دقيقة",
    "days" to "يوم",
    "GB" to "جيجا",
    "MB" to "ميجا",
    "Redfield" to "Redfield",
    "TikTok" to "TikTok",
    "Chrome" to "Chrome",
    "YouTube" to "YouTube",
    "Netflix" to "Netflix",
    "Spotify" to "Spotify",
    "Internet connectivity" to "اتصال الإنترنت",
    "Internet connection works" to "النت شغال",
    "Connection" to "الاتصال",
    "WAN controls" to "التحكم في اتصال الـWAN",
    "Gateway WAN, PPPoE and DSL line management" to "إدارة اتصال الـWAN وPPPoE وخط الـDSL من البوابة",
    "WAN status" to "حالة الـWAN",
    "Live information from the gateway." to "بيانات مباشرة من البوابة.",
    "SOURCE" to "المصدر",
    "PPPOE" to "PPPoE",
    "Repeatedly restarts the physical router. DSL, Wi-Fi and Internet will be unavailable during each reboot." to "هيعيد تشغيل الراوتر بشكل متكرر. DSL والواي فاي والإنترنت هيفصلوا مع كل إعادة تشغيل.",
    "Auto reboot" to "إعادة تشغيل تلقائي",
    "Reboot every (minutes · min 5)" to "إعادة التشغيل كل (دقيقة · الحد الأدنى 5)",
    "Save auto reboot" to "احفظ إعدادات إعادة التشغيل التلقائي",
    "The gateway does not expose the recurring auto-reboot API yet. Update the server before enabling this option." to "السيرفر لسه مش موفر API لإعادة التشغيل المتكرر. حدّث السيرفر قبل ما تفعّل الاختيار ده.",
    "Automatic public IP renewal" to "تجديد الـPublic IP تلقائي",
    "Each scheduled PPPoE redial briefly interrupts Internet." to "كل إعادة اتصال PPPoE مجدولة هتفصل النت لفترة قصيرة.",
    "Auto-renew" to "تجديد تلقائي",
    "Renew every (minutes · min 5)" to "تجديد الاتصال كل (دقيقة · الحد الأدنى 5)",
    "Save auto-renew" to "احفظ إعدادات التجديد التلقائي",
    "Every N minutes" to "كل عدد دقايق",
    "Daily at a set time" to "كل يوم في ساعة ثابتة",
    "Renewal time" to "ساعة التجديد",
    "Peak-hour limits" to "حدود وقت الذروة",
    "These speeds replace the line totals during the set times. 0 = unchanged." to "السرعات دي بتحل محل إجمالي الخط في الأوقات المحددة. 0 = من غير تغيير.",
    "Enable peak-hour limits" to "تفعيل حدود الذروة",
    "From" to "من",
    "To" to "لحد",
    "Remove period" to "امسح الفترة",
    "Add period" to "إضافة فترة",
    "Save peak limits" to "احفظ حدود الذروة",
    "No periods yet" to "مفيش فترات لسه",
    "Peak limits are active now" to "الذروة شغالة دلوقتي",
    "PPPoE MTU / MRU" to "إعدادات MTU / MRU للـPPPoE",
    "MTU and MRU are changed together. Applying the value restarts quota-wan-ppp and briefly disconnects Internet." to "MTU وMRU بيتغيروا مع بعض. تطبيق القيمة هيعيد تشغيل خدمة quota-wan-ppp وهيفصل النت لحظات.",
    "CURRENT MTU" to "MTU الحالي",
    "SAVED MTU" to "MTU المحفوظ",
    "SAVED MRU" to "MRU المحفوظ",
    "New MTU (1280–1492)" to "MTU جديد (من 1280 لـ1492)",
    "Apply MTU" to "طبّق MTU",
    "DSL line statistics" to "إحصائيات خط الـDSL",
    "Read-only sync and line-health data from the bridged ZTE router." to "بيانات قراءة فقط عن سرعة المزامنة وحالة الخط من راوتر ZTE اللي على وضع Bridge.",
    "Router reachable" to "الراوتر متاح",
    "Stale · last successful reading" to "بيانات قديمة · آخر قراءة ناجحة",
    "Monitoring disabled" to "المتابعة متوقفة",
    "Not configured" to "مش متظبط",
    "Monitor unavailable" to "المتابعة مش متاحة",
    "Refresh data" to "حدّث البيانات",
    "DOWNLOAD RATE" to "سرعة التنزيل",
    "UPLOAD RATE" to "سرعة الرفع",
    "Enable DSL monitoring to retrieve sync rates, SNR, attenuation and line errors." to "فعّل متابعة DSL عشان تجيب سرعات المزامنة وSNR والتوهين وأخطاء الخط.",
    "Configure the ZTE router admin account below and enable monitoring to retrieve DSL statistics." to "ظبّط حساب أدمن راوتر ZTE تحت وفعّل المتابعة عشان تظهر إحصائيات DSL.",
    "Hide details" to "اخفي التفاصيل",
    "Show line details" to "اعرض تفاصيل الخط",
    "Attainable rate" to "السرعة القصوى المتوقعة",
    "Noise margin" to "هامش التشويش",
    "Line attenuation" to "توهين الخط",
    "Output power" to "قدرة الإرسال",
    "Interleave depth" to "عمق التداخل",
    "Interleave delay" to "تأخير التداخل",
    "CRC errors" to "أخطاء CRC",
    "FEC errors" to "أخطاء FEC",
    "Data path" to "مسار البيانات",
    "Showtime" to "وقت الاتصال",
    "Encapsulation" to "نوع التغليف",
    "Last updated" to "آخر تحديث",
    "The router is unreachable. Values shown are the last successful DSL sample." to "الراوتر مش متاح دلوقتي. القيم المعروضة هي آخر قراءة ناجحة لخط DSL.",
    "Router connection settings" to "إعدادات الاتصال بالراوتر",
    "Enable DSL monitoring" to "فعّل متابعة DSL",
    "Router IP address" to "عنوان IP الراوتر",
    "Router username" to "اسم مستخدم الراوتر",
    "Router password" to "باسورد الراوتر",
    "Stored — leave blank to keep" to "متسجل — سيبه فاضي عشان يفضل زي ما هو",
    "Enter router admin password" to "اكتب باسورد أدمن الراوتر",
    "Save router settings" to "احفظ إعدادات الراوتر",
    "Router credentials stay on the Redfield gateway; the app receives only status and line readings." to "بيانات دخول الراوتر بتفضل على بوابة Redfield؛ التطبيق بيستقبل الحالة وقراءات الخط بس.",
    "WAN mode" to "وضع WAN",
    "WAN (strong) mode enabled" to "وضع WAN المباشر شغال",
    "LAN mode enabled" to "وضع LAN شغال",
    "Hide WAN settings" to "اخفي إعدادات WAN",
    "Show WAN settings" to "اعرض إعدادات WAN",
    "In strong WAN mode the gateway dials PPPoE itself. The ZTE router must be in Bridge/AP mode." to "في وضع WAN المباشر، البوابة نفسها بتعمل اتصال PPPoE. لازم راوتر ZTE يكون على وضع Bridge/AP.",
    "WAN interface (optional · two-NIC only)" to "واجهة WAN (اختياري · للأجهزة بمنفذين شبكة بس)",
    "e.g. eth1" to "مثال: eth1",
    "Enter ISP password" to "اكتب باسورد الشركة",
    "Test PPPoE connection" to "اختبر اتصال PPPoE",
    "Apply now" to "طبّق دلوقتي",
    "Revert to LAN" to "ارجع لوضع LAN",
    "Return the router to routed/NAT mode before applying LAN mode." to "رجّع الراوتر لوضع Routed/NAT قبل ما تطبّق وضع LAN.",
    "A topology change rewires the gateway and schedules a gateway restart. Internet may be interrupted until it reconnects." to "تغيير وضع الشبكة بيعيد ضبط توصيلات البوابة وبيحدد إعادة تشغيلها. النت ممكن يفصل لحد ما الاتصال يرجع.",
    "Apply WAN (strong) mode?" to "تطبّق وضع WAN المباشر؟",
    "Revert to LAN mode?" to "ترجع لوضع LAN؟",
    "Apply PPPoE MTU/MRU?" to "تطبّق MTU/MRU للـPPPoE؟",
    "Renew the public IP?" to "تجدّد الـPublic IP؟",
    "Reboot router?" to "تعيد تشغيل الراوتر؟",
    "The gateway will reconfigure interfaces and DNS/DHCP, dial PPPoE and schedule its own restart. The router must already be in Bridge/AP mode." to "البوابة هتعيد ضبط واجهات الشبكة وDNS/DHCP، وهتعمل اتصال PPPoE وتحدد إعادة تشغيل لنفسها. لازم الراوتر يكون بالفعل على Bridge/AP.",
    "The gateway will restore LAN topology and schedule a restart. Put the router back into routed/NAT mode first." to "البوابة هترجع إعدادات LAN وتحدد إعادة تشغيل. رجّع الراوتر لوضع Routed/NAT الأول.",
    "The gateway will restart the PPPoE dial to request a new public IP. Internet will pause briefly during reconnection." to "البوابة هتعيد اتصال PPPoE عشان تطلب Public IP جديد. النت هيفصل لحظات وقت إعادة الاتصال.",
    "This restarts the router. DSL, Wi-Fi and Internet will be unavailable for several minutes." to "ده هيعيد تشغيل الراوتر. DSL والواي فاي والإنترنت هيفصلوا كام دقيقة.",
    "Auto-renew disabled" to "التجديد التلقائي متوقف",
    "Paused · PPPoE offline" to "متوقف مؤقتًا · اتصال PPPoE فاصل",
    "Waiting for first renewal timestamp" to "مستني أول ميعاد تجديد",
    "Renewal due · waiting for gateway" to "ميعاد التجديد جه · مستني البوابة",
    "Auto reboot API unavailable" to "API إعادة التشغيل التلقائي مش متاح",
    "Auto reboot disabled" to "إعادة التشغيل التلقائي متوقفة",
    "Waiting for next reboot time" to "مستني ميعاد إعادة التشغيل الجاي",
    "Reboot due · waiting for gateway" to "ميعاد إعادة التشغيل جه · مستني البوابة",
    "OFF" to "مقفول",
    "PAUSED" to "متوقف مؤقتًا",
    "Just now" to "دلوقتي",
    "1 minute ago" to "من دقيقة",
    "1 hour ago" to "من ساعة",
    "1 day ago" to "من يوم",
    "1 week ago" to "من أسبوع",
    "1 month ago" to "من شهر",
    "1 year ago" to "من سنة",
    "Device not found" to "الجهاز مش موجود",
    "User not found" to "المستخدم مش موجود",
    "Refresh the device list and try again." to "حدّث قائمة الأجهزة وجرب تاني.",
    "Refresh the user list and try again." to "حدّث قائمة المستخدمين وجرب تاني.",
    "Not available" to "مش متاح",
    "Remove device" to "إزالة الجهاز",
    "Add user" to "ضيف مستخدم",
    "Add DNS rule" to "ضيف قاعدة DNS",
    "THROTTLED" to "السرعة متقللة",
    "SYSTEM" to "النظام",
    "GUEST" to "ضيف",
    "Device identity" to "بيانات الجهاز",
    "Rename this device or assign it to a different user. Device-level settings remain separate from user settings." to "غيّر اسم الجهاز أو اربطه بمستخدم تاني. إعدادات الجهاز منفصلة عن إعدادات المستخدم.",
    "Access controls" to "التحكم في الاتصال",
    "These switches apply to this device only." to "الاختيارات دي بتأثر على الجهاز ده بس.",
    "Device speed limits" to "حدود سرعة الجهاز",
    "Limits are independent of the owning user's aggregate speed policy. Set 0 for unlimited." to "حدود الجهاز مستقلة عن حدود المستخدم. خليها 0 عشان السرعة تبقى مفتوحة.",
    "Device DNS" to "DNS الجهاز",
    "Optional DNS override. Leave blank to inherit the default or the assigned user's DNS." to "تقدر تحدد DNS مختلف. سيبه فاضي عشان يستخدم الافتراضي أو DNS بتاع المستخدم.",
    "General" to "عام",
    "Edit this user's account and quota policy." to "عدّل حساب المستخدم ونظام الباقة بتاعه.",
    "Daily throttle" to "تقليل السرعة اليومي",
    "Apply reduced speeds after this user's total daily usage reaches the allowance." to "قلّل السرعة لما استهلاك المستخدم في اليوم يوصل للحد المحدد.",
    "DNS and history" to "DNS والسجل",
    "Customize this user's DNS resolver and history retention." to "اختار DNS للمستخدم وحدد مدة الاحتفاظ بالسجل.",
    "Quota and routing" to "الباقة والتوجيه",
    "Optional exceptions that apply to this user and all of their devices." to "استثناءات اختيارية بتتطبق على المستخدم وكل أجهزته.",
    "Assigned devices" to "الأجهزة المرتبطة",
    "These devices inherit the user's quota, routing and aggregate speed policy." to "الأجهزة دي بتستخدم باقة المستخدم وإعدادات التوجيه والسرعة بتاعته.",
    "Traffic shaping" to "التحكم في السرعة",
    "Set total WAN rates and LAN pass-through." to "حدد سرعة الإنترنت وسرعة مرور الشبكة الداخلية.",
    "Network behavior" to "طريقة عمل الشبكة",
    "These switches change gateway enforcement." to "الاختيارات دي بتغيّر طريقة تحكم البوابة.",
    "Temporary IP ban" to "حظر IP مؤقت",
    "Bans expire automatically. Do not ban the gateway or the client subnet." to "الحظر بينتهي لوحده. متحظرش البوابة أو نطاق الشبكة الداخلية.",
    "Active bans" to "الحظر الحالي",
    "entries" to "إدخالات",
    "Recent firewall events" to "آخر أحداث الـFirewall",
    "Latest entries" to "آخر السجلات",
    "No active bans shown" to "مفيش عناوين IP محظورة حاليًا",
    "The server may not currently have any temporary IP bans." to "ممكن السيرفر ميبقاش عامل حظر IP مؤقت دلوقتي.",
    "The server has not returned any log lines." to "السيرفر مرجعش أي سجلات.",
    "Quick access" to "وصول سريع",
    "Open a management section" to "افتح قسم من أقسام الإدارة",
    "Manage devices" to "إدارة الأجهزة",
    "View clients, usage and access" to "شوف الأجهزة واستهلاكها وتحكّم في اتصالها",
    "Manage users" to "إدارة المستخدمين",
    "Quotas, blocks and top-ups" to "الباقات والحظر وزيادة الرصيد",
    "Color palette" to "مجموعة الألوان",
    "Six palettes inspired by the web dashboard." to "6 مجموعات ألوان مستوحاة من لوحة الويب.",
    "Background Particle FX" to "تأثيرات الخلفية",
    "Choose a subtle background pattern." to "اختار شكل هادي للخلفية.",
    "Monthly quota gauge" to "مقياس الباقة الشهرية",
    "These styles change the actual GB meter on Overview." to "الأنماط دي بتغيّر شكل مقياس الجيجا في الرئيسية.",
    "User history" to "سجل المستخدمين",
    "View browsing and app activity by user" to "شوف المواقع والتطبيقات اللي كل مستخدم استخدمها",
    "Review and manage domain filters" to "راجع وتحكّم في فلترة المواقع",
    "Network configuration" to "إعدادات الشبكة",
    "Bandwidth shaping and routing" to "التحكم في السرعة وتوجيه الاتصال",
    "Status, recent events and temporary IP bans" to "الحالة وآخر الأحداث وحظر IP مؤقت",
    "Review recent server events" to "راجع آخر أحداث السيرفر",
    "Create and manage read-only customer app logins" to "اعمل وأدِر حسابات دخول للعرض بس",
    "Monitoring & Analytics" to "المتابعة والتحليلات",
    "Quota forecasts and device usage insights" to "توقع استهلاك الباقة وتحليل استهلاك الأجهزة",
    "Themes & Appearance" to "الشكل والألوان",
    "Choose the colours used across the whole app" to "اختار ألوان التطبيق كله",
    "Settings" to "الإعدادات",
    "Server URL and sign-in session" to "عنوان السيرفر وتسجيل الدخول",
    "Search devices" to "دوّر على جهاز",
    "Search users" to "دوّر على مستخدم",
    "Search DNS rules" to "دوّر في قواعد DNS",
    "Device name" to "اسم الجهاز",
    "User name" to "اسم المستخدم",
    "Assigned user: " to "المستخدم: ",
    "Download (Mbps)" to "سرعة التنزيل (Mbps)",
    "Upload (Mbps)" to "سرعة الرفع (Mbps)",
    "Upstream DNS server" to "سيرفر DNS الأساسي",
    "Save device settings" to "احفظ إعدادات الجهاز",
    "Back to devices" to "ارجع للأجهزة",
    "Back to users" to "ارجع للمستخدمين",
    "Fixed allowance (GB)" to "حجم الباقة (GB)",
    "Max download (Mbps)" to "أقصى سرعة تنزيل (Mbps)",
    "Max upload (Mbps)" to "أقصى سرعة رفع (Mbps)",
    "Daily allowance (GB)" to "استهلاك اليوم المسموح (GB)",
    "Throttled download" to "سرعة التنزيل بعد التقليل",
    "Throttled upload" to "سرعة الرفع بعد التقليل",
    "History retention (days)" to "مدة الاحتفاظ بالسجل (بالأيام)",
    "Blank = server default; 0 = off" to "سيبه فاضي لإعداد السيرفر؛ 0 يعني إيقاف",
    "Blank = inherit default" to "سيبه فاضي عشان يستخدم الافتراضي",
    "Internet connection works" to "النت شغال",
    "Connection security" to "أمان الاتصال",
    "Session security" to "أمان الجلسة",
    "Configure router admin credentials in DSL settings below to enable router reboot." to "ظبّط بيانات دخول أدمن الراوتر في إعدادات DSL اللي تحت عشان تقدر تعيد تشغيله.",
    "Unblock" to "رفع الحظر",
    "DEVICE STATUS" to "حالة الأجهزة",
    "Firewall is not enabled or not available on the server." to "الـFirewall مش شغال أو مش متاح على السيرفر."
)

private fun uiText(value: String): String {
    if (!appArabicLanguageState.value) return value
    arabicUiText[value]?.let { return it }
    val trimmed = value.trim()
    arabicUiText[trimmed]?.let { return it }
    val lower = trimmed.lowercase()
    arabicUiText.entries.firstOrNull { it.key.equals(trimmed, ignoreCase = true) }?.let { return it.value }
    val normalized = lower.replace('_', ' ').replace('-', ' ')
    arabicUiText.entries.firstOrNull { it.key.lowercase() == normalized }?.let { return it.value }
    return value
}
private fun ltrText(value: String): String = "\u2066" + value + "\u2069"

/**
 * Formats gateway timestamps as compact elapsed-time labels.
 * Accepts ISO-8601 timestamps (including UTC offsets/fractional seconds)
 * and epoch seconds/milliseconds. Invalid or missing values stay explicit.
 */
internal fun relativeTime(
    rawValue: String,
    nowMillis: Long = System.currentTimeMillis(),
    isArabic: Boolean = appArabicLanguageState.value
): String {
    val raw = rawValue.trim()
    if (raw.isEmpty() || raw.equals("null", ignoreCase = true)) return "—"
    val timestampMillis = parseTimestampMillis(raw) ?: return raw
    val seconds = ((nowMillis - timestampMillis).coerceAtLeast(0L)) / 1_000L
    if (isArabic) {
        fun count(value: Long, unit: String) = "من " + ltrText(value.toString()) + " " + unit
        return when {
            seconds < 45L -> "دلوقتي"
            seconds < 90L -> "من دقيقة"
            seconds < 45L * 60L -> count(seconds / 60L, "دقيقة")
            seconds < 90L * 60L -> "من ساعة"
            seconds < 22L * 60L * 60L -> count(seconds / 3_600L, "ساعة")
            seconds < 36L * 60L * 60L -> "من يوم"
            seconds < 7L * 24L * 60L * 60L -> count(seconds / 86_400L, "يوم")
            seconds < 14L * 24L * 60L * 60L -> "من أسبوع"
            seconds < 30L * 24L * 60L * 60L -> count(seconds / 604_800L, "أسبوع")
            seconds < 60L * 24L * 60L * 60L -> "من شهر"
            seconds < 365L * 24L * 60L * 60L -> count(seconds / 2_592_000L, "شهر")
            seconds < 730L * 24L * 60L * 60L -> "من سنة"
            else -> count(seconds / 31_536_000L, "سنة")
        }
    }
    return when {
        seconds < 45L -> "Just now"
        seconds < 90L -> "1 minute ago"
        seconds < 45L * 60L -> "${seconds / 60L} minutes ago"
        seconds < 90L * 60L -> "1 hour ago"
        seconds < 22L * 60L * 60L -> "${seconds / 3_600L} hours ago"
        seconds < 36L * 60L * 60L -> "1 day ago"
        seconds < 7L * 24L * 60L * 60L -> "${seconds / 86_400L} days ago"
        seconds < 14L * 24L * 60L * 60L -> "1 week ago"
        seconds < 30L * 24L * 60L * 60L -> "${seconds / 604_800L} weeks ago"
        seconds < 60L * 24L * 60L * 60L -> "1 month ago"
        seconds < 365L * 24L * 60L * 60L -> "${seconds / 2_592_000L} months ago"
        seconds < 730L * 24L * 60L * 60L -> "1 year ago"
        else -> "${seconds / 31_536_000L} years ago"
    }
}
private fun parseTimestampMillis(raw: String): Long? {
    raw.toLongOrNull()?.let { value ->
        return when {
            value >= 100_000_000_000L -> value
            value >= 1_000_000_000L -> value * 1_000L
            else -> null
        }
    }

    val fractionMatch = Regex("(\\.\\d{3})\\d+(?=Z$|[+-]\\d{2}:?\\d{2}$)").find(raw)
    val normalized = if (fractionMatch != null) {
        raw.replaceRange(fractionMatch.range, fractionMatch.groupValues[1])
    } else raw

    return try {
        java.time.Instant.parse(normalized).toEpochMilli()
    } catch (_: Exception) {
        try {
            java.time.OffsetDateTime.parse(normalized).toInstant().toEpochMilli()
        } catch (_: Exception) {
            null
        }
    }
}

private val backgroundEffectIds = setOf("mesh", "dust", "rain", "orbs", "off")
private val quotaGaugeStyleIds = setOf("needle", "digital", "horizon")

private data class AppPalette(
    val id: String,
    val name: String,
    val description: String,
    val canvasDark: Color,
    val surfaceDark: Color,
    val surfaceAltDark: Color,
    val heroDark: Color,
    val iconDark: Color,
    val buttonDark: Color,
    val dividerDark: Color,
    val trackDark: Color,
    val primaryDark: Color,
    val secondaryDark: Color,
    val surfaceAltLight: Color,
    val iconLight: Color,
    val primaryLight: Color,
    val secondaryLight: Color
)

private val appPalettes = listOf(
    AppPalette(
        "cobalt", "Cobalt Obsidian", "Default midnight and sky blue",
        Color(0xFF0B1120), Color(0xFF151E30), Color(0xFF1D2940), Color(0xFF1A2740),
        Color(0xFF253557), Color(0xFF263651), Color(0xFF2B3850), Color(0xFF2C3850),
        Color(0xFF315CE8), Color(0xFF6CDEB7), Color(0xFFF8FAFE), Color(0xFFE9EEFF),
        Color(0xFF315CE8), Color(0xFF1C9A74)
    ),
    AppPalette(
        "emerald", "Cyber Emerald", "Matrix green with deep mint glow",
        Color(0xFF071510), Color(0xFF10251F), Color(0xFF16352C), Color(0xFF14372D),
        Color(0xFF1D4035), Color(0xFF20483A), Color(0xFF265244), Color(0xFF214638),
        Color(0xFF00B887), Color(0xFF62E6BE), Color(0xFFF1FBF6), Color(0xFFDDF8ED),
        Color(0xFF009B70), Color(0xFF16865F)
    ),
    AppPalette(
        "violet", "Tokyo Violet", "Neon purple and synthwave violet",
        Color(0xFF100A1F), Color(0xFF1D1530), Color(0xFF291D40), Color(0xFF241638),
        Color(0xFF34204B), Color(0xFF3B2856), Color(0xFF433154), Color(0xFF38284D),
        Color(0xFF9B5CFA), Color(0xFFD78CFF), Color(0xFFF8F2FF), Color(0xFFEFE3FF),
        Color(0xFF7E3FD8), Color(0xFF9B55C9)
    ),
    AppPalette(
        "crimson", "Sunset Crimson", "Vibrant rose and scarlet",
        Color(0xFF190B13), Color(0xFF2A1420), Color(0xFF391A2A), Color(0xFF351827),
        Color(0xFF482033), Color(0xFF53263A), Color(0xFF5D2B40), Color(0xFF4A2639),
        Color(0xFFFF4568), Color(0xFFFF91A4), Color(0xFFFFF3F6), Color(0xFFFFE1E8),
        Color(0xFFD92C50), Color(0xFFC83E63)
    ),
    AppPalette(
        "amber", "Solar Amber", "Warm honey and gold",
        Color(0xFF191106), Color(0xFF281D0E), Color(0xFF382713), Color(0xFF352510),
        Color(0xFF493217), Color(0xFF544020), Color(0xFF5D4624), Color(0xFF4A381C),
        Color(0xFFF5A623), Color(0xFFFFD166), Color(0xFFFFFAEF), Color(0xFFFFEEC7),
        Color(0xFFB7791F), Color(0xFF9C6A12)
    ),
    AppPalette(
        "nord", "Nord Cyan", "Arctic teal and cool cyan",
        Color(0xFF07141A), Color(0xFF13242C), Color(0xFF1A303A), Color(0xFF17303B),
        Color(0xFF21404A), Color(0xFF284853), Color(0xFF2E4D58), Color(0xFF24404A),
        Color(0xFF28C6D7), Color(0xFF7BE1D1), Color(0xFFF0FCFD), Color(0xFFDFF7F8),
        Color(0xFF078FA6), Color(0xFF168F83)
    )
)

private fun currentAppPalette(): AppPalette =
    appPalettes.firstOrNull { it.id == appPaletteIdState.value } ?: appPalettes.first()

private val Ink: Color get() = if (appDarkModeState.value) Color(0xFFE8EEF9) else Color(0xFF16213A)
private val Blue: Color get() = if (appDarkModeState.value) currentAppPalette().primaryDark else currentAppPalette().primaryLight
private val Canvas: Color get() = if (appDarkModeState.value) currentAppPalette().canvasDark else Color(0xFFF4F7FC)
private val AppSurface: Color get() = if (appDarkModeState.value) currentAppPalette().surfaceDark else Color.White
private val AppSurfaceAlt: Color get() = if (appDarkModeState.value) currentAppPalette().surfaceAltDark else currentAppPalette().surfaceAltLight
private val HeroSurface: Color get() = if (appDarkModeState.value) currentAppPalette().heroDark else Color(0xFF16213A)
private val AppButtonSurface: Color get() = if (appDarkModeState.value) currentAppPalette().buttonDark else Color(0xFF16213A)
private val AppDivider: Color get() = if (appDarkModeState.value) currentAppPalette().dividerDark else Color(0xFFE7EBF2)
private val AppTrack: Color get() = if (appDarkModeState.value) currentAppPalette().trackDark else Color(0xFFE7EBF2)
private val IconSurface: Color get() = if (appDarkModeState.value) currentAppPalette().iconDark else currentAppPalette().iconLight
private val OnlineSurface: Color get() = if (appDarkModeState.value) Color(0xFF18372F) else Color(0xFFE4F7EF)
private val ErrorSurface: Color get() = if (appDarkModeState.value) Color(0xFF3B222C) else Color(0xFFFFECEC)
private val SuccessSurface: Color get() = if (appDarkModeState.value) Color(0xFF18382F) else Color(0xFFE8F7EF)
private val MessageErrorText: Color get() = if (appDarkModeState.value) Color(0xFFFFB8C0) else Color(0xFFB93838)
private val MessageSuccessText: Color get() = if (appDarkModeState.value) Color(0xFF9CE6C7) else Color(0xFF176B4E)
private val Muted: Color get() = if (appDarkModeState.value) Color(0xFF9AAAC2) else Color(0xFF64748B)
private val Mint: Color get() = if (appDarkModeState.value) currentAppPalette().secondaryDark else currentAppPalette().secondaryLight
private val Amber: Color get() = if (appDarkModeState.value) Color(0xFFFFD184) else Color(0xFFB7791F)
private val Danger: Color get() = if (appDarkModeState.value) Color(0xFFFF9399) else Color(0xFFB93838)
private val ThrottleRed = Color(0xFFFF4D5F)
private val JsonMediaType = "application/json; charset=utf-8".toMediaType()
private const val DEFAULT_SERVER_URL = "http://192.168.1.100:8080"
private const val LIVE_POLL_INTERVAL_MS = 2_000L
// Keep client-side conversion aligned with the companion server's 2s counter sampling.
private const val SERVER_COUNTER_SAMPLE_SECONDS = 2.0

private data class LiveTrafficMetrics(
    val downloadMbps: Double = 0.0,
    val uploadMbps: Double = 0.0,
    // Sum of each user's server-computed usage for the current server-local date.
    // The API changes this value naturally at midnight without deleting history.
    val todayUsageGb: Double = 0.0,
    val topConsumerUserName: String = "Waiting for traffic",
    val topConsumerDeviceName: String = "No active device yet",
    val topConsumerIp: String = "",
    val topConsumerDownloadMbps: Double = 0.0,
    val topConsumerUploadMbps: Double = 0.0,
    val topConsumerSharePercent: Double = 0.0,
    val activeAppName: String = "Waiting for activity",
    val activeAppCategory: String = "Network activity",
    val activeAppIcon: String = "activity",
    val activeAppColorHex: String = "#64748B",
    val activeAppDomain: String = "",
    val activeAppRecentDomains: List<String> = emptyList(),
    val lanDownloadMbps: Double = 0.0,
    val lanUploadMbps: Double = 0.0,
    val lanTopConsumerUserName: String = "Waiting for traffic",
    val lanTopConsumerDeviceName: String = "No active device yet",
    val lanTopConsumerIp: String = "",
    val lanTopConsumerDownloadMbps: Double = 0.0,
    val lanTopConsumerUploadMbps: Double = 0.0,
    val lanTopConsumerSharePercent: Double = 0.0
)

private data class LiveUserMetrics(
    val usedGb: Double,
    val downloadMbps: Double,
    val uploadMbps: Double
)

class MainActivity : ComponentActivity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var sessionStore: SessionStore
    private lateinit var api: ApiClient

    private var serverUrl by mutableStateOf(DEFAULT_SERVER_URL)
    private var isArabic by mutableStateOf(false)
    private var checkingSession by mutableStateOf(true)
    private var authenticated by mutableStateOf(false)
    private var busy by mutableStateOf(false)
    private var requiresTotp by mutableStateOf(false)
    private var errorMessage by mutableStateOf<String?>(null)
    private var infoMessage by mutableStateOf<String?>(null)
    private var selectedScreen by mutableStateOf(AppScreen.Overview)
    private var selectedUserId by mutableStateOf<Int?>(null)
    private var selectedDeviceId by mutableStateOf<Int?>(null)
    private var dashboard by mutableStateOf(JSONObject())
    private var devices by mutableStateOf(emptyList<JSONObject>())
    private var users by mutableStateOf(emptyList<JSONObject>())
    private var portalAccounts by mutableStateOf(emptyList<JSONObject>())
    private var dnsRules by mutableStateOf(emptyList<JSONObject>())
    private var network by mutableStateOf(JSONObject())
    private var firewall by mutableStateOf(JSONObject())
    private var firewallLog by mutableStateOf(JSONObject())
    private var systemLogs by mutableStateOf(emptyList<String>())
    private var wanStatus by mutableStateOf(JSONObject())
    private var wanPeak by mutableStateOf(JSONObject())
    private var routerDslStatus by mutableStateOf(JSONObject())
    private var autoRebootStatus by mutableStateOf(JSONObject())
    private var wanLoading by mutableStateOf(false)
    private var wanBusy by mutableStateOf(false)
    private var wanMessage by mutableStateOf<String?>(null)
    private var wanMessageIsError by mutableStateOf(false)
    private var wanPppoeTest by mutableStateOf<JSONObject?>(null)
    private var networkQualityStatus by mutableStateOf(JSONObject())
    private var networkQualitySettings by mutableStateOf(JSONObject())
    private var networkQualityHistory by mutableStateOf(emptyList<JSONObject>())
    private var networkQualityResult by mutableStateOf<JSONObject?>(null)
    private var networkQualityLoading by mutableStateOf(false)
    private var networkQualityBusy by mutableStateOf(false)
    private var networkQualityMessage by mutableStateOf<String?>(null)
    private var networkQualityMessageIsError by mutableStateOf(false)
    private var liveTraffic by mutableStateOf(LiveTrafficMetrics())
    // Daily totals from /api/usage/daily are the canonical GB source for every screen.
    private var canonicalTodayUsageGb: Double? = null
    private var analyticsDailyUsage by mutableStateOf(emptyList<JSONObject>())
    private var analyticsDailySince by mutableStateOf("")
    private var analyticsDailyLoading by mutableStateOf(false)
    private var analyticsDailyError by mutableStateOf<String?>(null)
    private var monitoringPayload by mutableStateOf(JSONObject())
    private var dailyUsageHistory by mutableStateOf(emptyList<JSONObject>())
    private var dailyLanUsageHistory by mutableStateOf(emptyList<JSONObject>())
    private var dailyUsageScopeLan by mutableStateOf(false)
    private var dailyHistoryLoading by mutableStateOf(false)
    private var selectedHistoryDate by mutableStateOf<String?>(null)
    private var dailyUserDetails by mutableStateOf(emptyList<JSONObject>())
    private var dailyUserDetailsLoading by mutableStateOf(false)
    private var dailyUserDetailsError by mutableStateOf<String?>(null)
    private var liveUserMetrics by mutableStateOf<Map<Int, LiveUserMetrics>>(emptyMap())
    private var historyDays by mutableStateOf(30)
    private var historyOverview by mutableStateOf<JSONObject?>(null)
    private var historyLoading by mutableStateOf(false)
    private var historyError by mutableStateOf<String?>(null)
    private var livePollingJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("quota_manager_native", Context.MODE_PRIVATE)
        isArabic = prefs.getBoolean("language_ar", false)
        dailyUsageScopeLan = prefs.getBoolean("usage_history_scope_lan", false)
        appArabicLanguageState.value = isArabic
        appDarkModeState.value = prefs.getBoolean("dark_mode", true)
        appPaletteIdState.value = prefs.getString("theme_palette", "cobalt")
            ?.takeIf { id -> appPalettes.any { it.id == id } } ?: "cobalt"
        appBackgroundEffectIdState.value = prefs.getString("background_effect", "mesh")
            ?.takeIf { it in backgroundEffectIds } ?: "mesh"
        appQuotaGaugeStyleState.value = prefs.getString("quota_gauge_style", "digital")
            ?.takeIf { it in quotaGaugeStyleIds } ?: "digital"
        prefs.edit().remove("traffic_chart_style").apply()
        applySystemBarTheme(appDarkModeState.value)
        sessionStore = SessionStore(prefs)
        serverUrl = prefs.getString("server_url", DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
        api = ApiClient(sessionStore, serverUrl)
        activeApiForComposable = api
        setContent {
            NativeTheme(darkMode = appDarkModeState.value) {
                CompositionLocalProvider(LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                if (checkingSession) {
                    StartupScreen()
                } else if (!authenticated) {
                    LoginScreen(
                        initialUrl = serverUrl,
                        initialPassword = sessionStore.savedPassword().orEmpty(),
                        initialRememberPassword = sessionStore.shouldRememberPassword(),
                        busy = busy,
                        requiresTotp = requiresTotp,
                        errorMessage = errorMessage,
                        infoMessage = infoMessage,
                        onLogin = ::login,
                        onClearMessage = { errorMessage = null; infoMessage = null }
                    )
                } else {
                    MainShell(
                        selected = selectedScreen,
                        dashboard = dashboard,
                        devices = devices,
                        users = users,
                        portalAccounts = portalAccounts,
                        liveTraffic = liveTraffic,
                        analyticsDailyUsage = analyticsDailyUsage,
                        analyticsDailySince = analyticsDailySince,
                        analyticsDailyLoading = analyticsDailyLoading,
                        analyticsDailyError = analyticsDailyError,
                        monitoringPayload = monitoringPayload,
                        onRefreshAnalytics = ::loadAnalytics,
                        dailyUsageHistory = dailyUsageHistory,
                        dailyLanUsageHistory = dailyLanUsageHistory,
                        dailyUsageScopeLan = dailyUsageScopeLan,
                        onDailyUsageScopeChange = { enabled ->
                            if (dailyUsageScopeLan != enabled) {
                                dailyUsageScopeLan = enabled
                                prefs.edit().putBoolean("usage_history_scope_lan", enabled).apply()
                                selectedHistoryDate?.let { loadDailyUsageDetails(it, enabled) }
                            }
                        },
                        dailyHistoryLoading = dailyHistoryLoading,
                        historyOverview = historyOverview,
                        historyLoading = historyLoading,
                        historyError = historyError,
                        historyDays = historyDays,
                        onHistoryDaysChange = ::changeHistoryDays,
                        onRefreshHistory = ::loadUserHistory,
                        selectedHistoryDate = selectedHistoryDate,
                        dailyUserDetails = dailyUserDetails,
                        dailyUserDetailsLoading = dailyUserDetailsLoading,
                        dailyUserDetailsError = dailyUserDetailsError,
                        liveUserMetrics = liveUserMetrics,
                        selectedUserId = selectedUserId,
                        selectedDeviceId = selectedDeviceId,
                        darkMode = appDarkModeState.value,
                        isArabic = isArabic,
                        onLanguageChange = { enabled ->
                            isArabic = enabled
                            appArabicLanguageState.value = enabled
                            prefs.edit().putBoolean("language_ar", enabled).apply()
                        },
                        themeId = appPaletteIdState.value,
                        onThemeChange = { id ->
                            if (appPalettes.any { it.id == id }) {
                                appPaletteIdState.value = id
                                prefs.edit().putString("theme_palette", id).apply()
                            }
                        },
                        backgroundEffectId = appBackgroundEffectIdState.value,
                        onBackgroundEffectChange = { id ->
                            if (id in backgroundEffectIds) {
                                appBackgroundEffectIdState.value = id
                                prefs.edit().putString("background_effect", id).apply()
                            }
                        },
                        quotaGaugeStyle = appQuotaGaugeStyleState.value,
                        onQuotaGaugeStyleChange = { id ->
                            if (id in quotaGaugeStyleIds) {
                                appQuotaGaugeStyleState.value = id
                                prefs.edit().putString("quota_gauge_style", id).apply()
                            }
                        },
                        dnsRules = dnsRules,
                        network = network,
                        firewall = firewall,
                        firewallLog = firewallLog,
                        systemLogs = systemLogs,
                        serverUrl = serverUrl,
                        wanStatus = wanStatus,
                        autoRebootStatus = autoRebootStatus,
                        routerDslStatus = routerDslStatus,
                        wanLoading = wanLoading,
                        wanBusy = wanBusy,
                        wanMessage = wanMessage,
                        wanMessageIsError = wanMessageIsError,
                        wanPppoeTest = wanPppoeTest,
                        onRefreshWan = ::loadWan,
                        onApplyWan = ::applyWan,
                        onTestPppoe = ::testPppoe,
                        onRenewWan = ::renewWanIp,
                        onSaveWanRenew = ::saveWanRenew,
                        wanPeak = wanPeak,
                        onSaveWanPeak = ::saveWanPeak,
                        onSaveWanAutoReboot = ::saveWanAutoReboot,
                        onApplyWanMtu = ::applyWanMtu,
                        onRebootRouter = ::rebootPhysicalRouter,
                        onSaveRouterDsl = ::saveRouterDsl,
                        onRefreshRouterDsl = ::refreshRouterDsl,
                        networkQualityStatus = networkQualityStatus,
                        networkQualitySettings = networkQualitySettings,
                        networkQualityHistory = networkQualityHistory,
                        networkQualityResult = networkQualityResult,
                        networkQualityLoading = networkQualityLoading,
                        networkQualityBusy = networkQualityBusy,
                        networkQualityMessage = networkQualityMessage,
                        networkQualityMessageIsError = networkQualityMessageIsError,
                        onRefreshNetworkQuality = ::loadNetworkQuality,
                        onRunNetworkQualityTest = ::runNetworkQualityTest,
                        onSaveNetworkQualitySettings = ::saveNetworkQualitySettings,
                        busy = busy,
                        errorMessage = errorMessage,
                        infoMessage = infoMessage,
                        onNavigate = ::navigate,
                        onOpenUserSettings = ::openUserSettings,
                        onOpenDeviceSettings = ::openDeviceSettings,
                        onSelectUsageDate = { date -> loadDailyUsageDetails(date, dailyUsageScopeLan) },
                        onDismissUsageDetails = ::dismissDailyUsageDetails,
                        onDarkModeChange = { enabled ->
                            appDarkModeState.value = enabled
                            prefs.edit().putBoolean("dark_mode", enabled).apply()
                            applySystemBarTheme(enabled)
                        },
                        onRefresh = ::refreshCurrent,
                        onAction = ::runAction,
                        onSaveNetwork = ::saveNetwork,
                        onSaveServer = ::saveServerUrl,
                        onLogout = ::logout,
                        onClearMessage = { errorMessage = null; infoMessage = null }
                    )
                }
                }
            }
        }
        restoreSession()
    }

    override fun onStart() {
        super.onStart()
        startLiveMetricsPolling()
    }

    override fun onStop() {
        livePollingJob?.cancel()
        livePollingJob = null
        super.onStop()
    }

    private fun startLiveMetricsPolling() {
        if (livePollingJob?.isActive == true) return
        livePollingJob = lifecycleScope.launch {
            while (isActive) {
                delay(LIVE_POLL_INTERVAL_MS)
                // Keep telemetry polling lightweight: only refresh while a screen
                // that displays live traffic is visible, and never toggle the
                // full-screen busy state or replace the whole dashboard model.
                if (!authenticated || selectedScreen !in setOf(AppScreen.Overview, AppScreen.Users)) continue
                try {
                    val snapshot = api.getObject("/api/dashboard")
                    updateLiveMetrics(snapshot)
                    // Refresh live activity metrics used by Overview and Monitoring.
                    try {
                        val liveSnapshot = api.getObject("/api/history/live")
                        updateLiveTrafficAnalytics(liveSnapshot)
                    } catch (liveError: Exception) {
                        if (liveError is ApiException && liveError.statusCode == 401) {
                            handleAuthError(liveError)
                        }
                        // Keep the last known activity tile if analytics is temporarily unavailable.
                    }
                } catch (e: Exception) {
                    // Normal transient failures should not disrupt the visible screen.
                    // ApiClient retries once after automatic re-authentication; if that
                    // still ends in 401, return to the login flow.
                    if (e is ApiException && e.statusCode == 401) handleAuthError(e)
                }
            }
        }
    }

    private fun updateLiveMetrics(snapshot: JSONObject) {
        val devicesNow = snapshot.optJSONArray("devices").toObjectList()
        val usersNow = snapshot.optJSONArray("users").toObjectList()

        val downBytes = devicesNow.sumOf { it.optLong("live_down").coerceAtLeast(0L) }
        val upBytes = devicesNow.sumOf { it.optLong("live_up").coerceAtLeast(0L) }
        val downloadMbps = sampleBytesToMbps(downBytes)
        val uploadMbps = sampleBytesToMbps(upBytes)
        val totalMbps = downloadMbps + uploadMbps
        val todayUsageGb = usersNow.sumOf { user ->
            user.optDouble("today_usage_gb", 0.0).coerceAtLeast(0.0)
        }

        // Identify the highest-throughput managed device and its owning user.
        // The relationship comes from the authenticated dashboard payload.
        var topDeviceName = "No active device yet"
        var topUserName = "Waiting for traffic"
        var topIp = ""
        var topDownloadMbps = 0.0
        var topUploadMbps = 0.0
        var topRateMbps = 0.0

        usersNow.forEach { user ->
            val userName = user.optString("name")
                .ifBlank { user.optString("user_name").ifBlank { "Unassigned user" } }
            user.optJSONArray("devices").toObjectList().forEach { device ->
                val deviceDown = sampleBytesToMbps(device.optLong("live_down").coerceAtLeast(0L))
                val deviceUp = sampleBytesToMbps(device.optLong("live_up").coerceAtLeast(0L))
                val deviceRate = deviceDown + deviceUp
                if (deviceRate > topRateMbps) {
                    topRateMbps = deviceRate
                    topDeviceName = device.optString("name")
                        .ifBlank { device.optString("vendor").ifBlank { "Unnamed device" } }
                    topUserName = userName
                    topIp = device.optString("ip").ifBlank { device.optString("current_ip") }
                    topDownloadMbps = deviceDown
                    topUploadMbps = deviceUp
                }
            }
        }

        liveTraffic = LiveTrafficMetrics(
            downloadMbps = downloadMbps,
            uploadMbps = uploadMbps,
            todayUsageGb = canonicalTodayUsageGb ?: todayUsageGb,
            topConsumerUserName = topUserName,
            topConsumerDeviceName = topDeviceName,
            topConsumerIp = topIp,
            topConsumerDownloadMbps = topDownloadMbps,
            topConsumerUploadMbps = topUploadMbps,
            topConsumerSharePercent = if (totalMbps > 0.0) {
                (topRateMbps / totalMbps * 100.0).coerceIn(0.0, 100.0)
            } else 0.0,
            activeAppName = liveTraffic.activeAppName,
            activeAppCategory = liveTraffic.activeAppCategory,
            activeAppIcon = liveTraffic.activeAppIcon,
            activeAppColorHex = liveTraffic.activeAppColorHex,
            activeAppDomain = liveTraffic.activeAppDomain,
            activeAppRecentDomains = liveTraffic.activeAppRecentDomains,
            lanDownloadMbps = liveTraffic.lanDownloadMbps,
            lanUploadMbps = liveTraffic.lanUploadMbps,
            lanTopConsumerUserName = liveTraffic.lanTopConsumerUserName,
            lanTopConsumerDeviceName = liveTraffic.lanTopConsumerDeviceName,
            lanTopConsumerIp = liveTraffic.lanTopConsumerIp,
            lanTopConsumerDownloadMbps = liveTraffic.lanTopConsumerDownloadMbps,
            lanTopConsumerUploadMbps = liveTraffic.lanTopConsumerUploadMbps,
            lanTopConsumerSharePercent = liveTraffic.lanTopConsumerSharePercent
        )

        liveUserMetrics = usersNow.associate { user ->
            val userDevices = user.optJSONArray("devices").toObjectList()
            val userDown = userDevices.sumOf { it.optLong("live_down").coerceAtLeast(0L) }
            val userUp = userDevices.sumOf { it.optLong("live_up").coerceAtLeast(0L) }
            user.optInt("id") to LiveUserMetrics(
                usedGb = user.optDouble("used_gb", 0.0),
                downloadMbps = sampleBytesToMbps(userDown),
                uploadMbps = sampleBytesToMbps(userUp)
            )
        }
    }

    private fun updateLiveTrafficAnalytics(snapshot: JSONObject) {
        // The server returns WAN and LAN rates separately in the same live snapshot.
        val downloadMbps = snapshot.optLong("total_down_bps", 0L).coerceAtLeast(0L).toDouble() / 1_000_000.0
        val uploadMbps = snapshot.optLong("total_up_bps", 0L).coerceAtLeast(0L).toDouble() / 1_000_000.0
        val liveDevices = snapshot.optJSONArray("devices").toObjectList()
        val lanDeviceDownBps = liveDevices.sumOf { it.optLong("lan_down_bps", 0L).coerceAtLeast(0L) }
        val lanDeviceUpBps = liveDevices.sumOf { it.optLong("lan_up_bps", 0L).coerceAtLeast(0L) }
        val lanDownBps = snapshot.optLong("total_lan_down_bps", 0L).coerceAtLeast(0L)
            .takeIf { it > 0L } ?: lanDeviceDownBps
        val lanUpBps = snapshot.optLong("total_lan_up_bps", 0L).coerceAtLeast(0L)
            .takeIf { it > 0L } ?: lanDeviceUpBps
        val lanTop = liveDevices.maxByOrNull {
            it.optLong("lan_down_bps", 0L).coerceAtLeast(0L) +
                it.optLong("lan_up_bps", 0L).coerceAtLeast(0L)
        } ?: JSONObject()
        val lanTopDownBps = lanTop.optLong("lan_down_bps", 0L).coerceAtLeast(0L)
        val lanTopUpBps = lanTop.optLong("lan_up_bps", 0L).coerceAtLeast(0L)
        val lanTotalBps = lanDownBps + lanUpBps
        val lanTopTotalBps = lanTopDownBps + lanTopUpBps
        val top = snapshot.optJSONObject("top_consumer") ?: JSONObject()
        val app = top.optJSONObject("active_app") ?: JSONObject()
        val appName = app.optString("name").ifBlank {
            if (top.optString("name").isNotBlank()) "General Traffic" else "Waiting for activity"
        }
        val recentDomains = mutableListOf<String>()
        top.optJSONArray("recent_domains")?.let { domains ->
            for (i in 0 until domains.length()) {
                val value = domains.optString(i).trim()
                if (value.isNotBlank()) recentDomains.add(value)
            }
        }
        liveTraffic = liveTraffic.copy(
            downloadMbps = downloadMbps,
            uploadMbps = uploadMbps,
            topConsumerDeviceName = top.optString("name").ifBlank { liveTraffic.topConsumerDeviceName },
            topConsumerUserName = top.optString("user_name").ifBlank { "Unassigned user" },
            topConsumerIp = top.optString("ip"),
            topConsumerDownloadMbps = top.optLong("down_bps", 0L).coerceAtLeast(0L).toDouble() / 1_000_000.0,
            topConsumerUploadMbps = top.optLong("up_bps", 0L).coerceAtLeast(0L).toDouble() / 1_000_000.0,
            topConsumerSharePercent = top.optDouble("share_pct", 0.0).coerceIn(0.0, 100.0),
            activeAppName = appName,
            activeAppCategory = app.optString("category").ifBlank { "Network activity" },
            activeAppIcon = app.optString("icon").ifBlank { "activity" },
            activeAppColorHex = app.optString("color").ifBlank { "#64748B" },
            activeAppDomain = app.optString("domain"),
            activeAppRecentDomains = recentDomains,
            lanDownloadMbps = lanDownBps.toDouble() / 1_000_000.0,
            lanUploadMbps = lanUpBps.toDouble() / 1_000_000.0,
            lanTopConsumerDeviceName = lanTop.optString("name").ifBlank { "No active device yet" },
            lanTopConsumerUserName = lanTop.optString("user_name").ifBlank { "Unassigned user" },
            lanTopConsumerIp = lanTop.optString("ip"),
            lanTopConsumerDownloadMbps = lanTopDownBps.toDouble() / 1_000_000.0,
            lanTopConsumerUploadMbps = lanTopUpBps.toDouble() / 1_000_000.0,
            lanTopConsumerSharePercent = if (lanTotalBps > 0L) {
                (lanTopTotalBps.toDouble() / lanTotalBps.toDouble() * 100.0).coerceIn(0.0, 100.0)
            } else 0.0
        )
    }

    private fun sampleBytesToMbps(bytes: Long): Double =
        bytes.coerceAtLeast(0L).toDouble() * 8.0 / SERVER_COUNTER_SAMPLE_SECONDS / 1_000_000.0

    @Suppress("DEPRECATION")
    private fun applySystemBarTheme(dark: Boolean) {
        window.statusBarColor = if (dark) android.graphics.Color.rgb(11, 17, 32) else android.graphics.Color.rgb(244, 247, 252)
        window.navigationBarColor = if (dark) android.graphics.Color.rgb(11, 17, 32) else android.graphics.Color.WHITE
        window.decorView.systemUiVisibility = if (dark) 0 else
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
    }

    private fun restoreSession() {
        lifecycleScope.launch {
            try {
                var validSession = false
                val token = sessionStore.sessionToken()
                if (!token.isNullOrBlank()) {
                    try {
                        val result = api.getObject("/api/me")
                        validSession = result.optBoolean("authenticated", false)
                        if (!validSession) sessionStore.clearSession()
                    } catch (e: Exception) {
                        if (e is ApiException && e.statusCode == 401) {
                            sessionStore.clearSession()
                        } else {
                            // Keep the saved session/credentials during temporary network failures.
                            errorMessage = e.message ?: "Could not connect to the server. Check the server URL and network."
                        }
                    }
                }

                if (!validSession) {
                    validSession = trySavedPasswordLogin()
                }

                authenticated = validSession
                if (validSession) {
                    errorMessage = null
                    refreshData()
                } else if (requiresTotp) {
                    infoMessage = "Your password is saved. Enter a current two-factor code to finish signing in."
                }
            } finally {
                checkingSession = false
            }
        }
    }

    private suspend fun trySavedPasswordLogin(): Boolean {
        val savedPassword = sessionStore.savedPassword() ?: return false
        return try {
            val response = api.postObject("/api/login", JSONObject().put("password", savedPassword))
            when {
                response.optBoolean("totp", false) -> {
                    requiresTotp = true
                    sessionStore.setNeedsTotpCode(true)
                    errorMessage = null
                    infoMessage = "Your password is saved. Enter the current code from your authenticator app."
                    false
                }
                response.optBoolean("ok", false) -> {
                    requiresTotp = false
                    sessionStore.setNeedsTotpCode(false)
                    errorMessage = null
                    infoMessage = "Signed in automatically."
                    true
                }
                else -> {
                    errorMessage = "Automatic sign-in was not accepted. Please check your saved password."
                    false
                }
            }
        } catch (e: Exception) {
            if (e is ApiException && e.statusCode == 401) {
                requiresTotp = false
                sessionStore.setNeedsTotpCode(false)
                errorMessage = "The saved password was rejected. Please sign in again."
            } else {
                errorMessage = "Could not sign in automatically. Check the server connection and try again."
            }
            false
        }
    }

    private fun login(url: String, password: String, code: String, rememberPassword: Boolean) {
        lifecycleScope.launch {
            busy = true
            errorMessage = null
            infoMessage = null
            try {
                val normalized = normalizeServerUrl(url)
                if (normalized != serverUrl) {
                    sessionStore.clearSession()
                    sessionStore.clearSavedPassword()
                    canonicalTodayUsageGb = null
                    dailyUsageHistory = emptyList()
                    analyticsDailyUsage = emptyList()
                }
                sessionStore.setRememberPassword(rememberPassword)
                serverUrl = normalized
                prefs.edit().putString("server_url", normalized).apply()
                api.baseUrl = normalized
                val body = JSONObject().put("password", password)
                if (code.isNotBlank()) body.put("code", code.trim())
                val response = api.postObject("/api/login", body)
                if (response.optBoolean("totp", false)) {
                    requiresTotp = true
                    sessionStore.setNeedsTotpCode(true)
                    if (rememberPassword) sessionStore.savePassword(password) else sessionStore.clearSavedPassword()
                    infoMessage = "Two-factor authentication is enabled. Enter the current code from your authenticator app."
                } else if (response.optBoolean("ok", false)) {
                    requiresTotp = false
                    sessionStore.setNeedsTotpCode(false)
                    if (rememberPassword) sessionStore.savePassword(password) else sessionStore.clearSavedPassword()
                    authenticated = true
                    selectedScreen = AppScreen.Overview
                    selectedUserId = null
                    refreshData()
                    infoMessage = "Connected successfully."
                } else {
                    errorMessage = "The server did not confirm the login."
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Login failed. Check the server address and credentials."
            } finally {
                busy = false
                checkingSession = false
            }
        }
    }

    private fun refreshData() {
        lifecycleScope.launch {
            busy = true
            errorMessage = null
            try {
                val d = api.getObject("/api/dashboard")
                updateLiveMetrics(d)
                dashboard = d
                devices = d.optJSONArray("devices").toObjectList()
                users = d.optJSONArray("users").toObjectList()
                dnsRules = api.getArray("/api/dns/rules?include_presets=false").toObjectList()
                network = api.getObject("/api/network")
                // Use the same metered daily rows in Overview, History and Analytics.
                try {
                    applyDailyUsagePayload(api.getObject("/api/usage/daily?days=30"))
                } catch (usageError: Exception) {
                    if (usageError is ApiException && usageError.statusCode == 401) handleAuthError(usageError)
                }
                if (selectedScreen == AppScreen.Users) {
                    portalAccounts = api.getArray("/api/portal/accounts").toObjectList()
                }
                if (selectedScreen == AppScreen.Analytics) {
                    loadAnalytics()
                }
            } catch (e: Exception) {
                handleAuthError(e)
                if (!(e is ApiException && e.statusCode == 401)) {
                    errorMessage = e.message ?: "Could not refresh the dashboard."
                }
            } finally {
                busy = false
            }
        }
    }

    private fun loadPortalAccounts() {
        lifecycleScope.launch {
            busy = true
            errorMessage = null
            try {
                portalAccounts = api.getArray("/api/portal/accounts").toObjectList()
            } catch (e: Exception) {
                handleAuthError(e)
                errorMessage = e.message ?: "Could not load Quota login accounts."
            } finally {
                busy = false
            }
        }
    }

    private fun refreshCurrent() {
        when (selectedScreen) {
            AppScreen.Firewall -> loadFirewall()
            AppScreen.Logs -> loadSystemLogs()
            AppScreen.DailyUsageHistory -> loadDailyUsageHistory()
            AppScreen.UserHistory -> loadUserHistory()
            AppScreen.Analytics -> loadAnalytics()
            AppScreen.PortalAccounts -> loadPortalAccounts()
            AppScreen.WAN -> loadWan()
            AppScreen.NetworkQuality -> loadNetworkQuality()
            AppScreen.Overview, AppScreen.Devices, AppScreen.Users, AppScreen.UserSettings, AppScreen.DeviceSettings, AppScreen.DNS, AppScreen.Network, AppScreen.More, AppScreen.Settings -> refreshData()
            AppScreen.Themes -> Unit
        }
    }

    private fun navigate(screen: AppScreen) {
        selectedScreen = screen
        if (screen != AppScreen.UserSettings) selectedUserId = null
        if (screen != AppScreen.DeviceSettings) selectedDeviceId = null
        errorMessage = null
        infoMessage = null
        when (screen) {
            AppScreen.Firewall -> loadFirewall()
            AppScreen.Logs -> loadSystemLogs()
            AppScreen.DailyUsageHistory -> loadDailyUsageHistory()
            AppScreen.PortalAccounts -> loadPortalAccounts()
            AppScreen.Users -> loadPortalAccounts()
            AppScreen.UserHistory -> loadUserHistory()
            AppScreen.Analytics -> loadAnalytics()
            AppScreen.WAN -> loadWan()
            AppScreen.NetworkQuality -> loadNetworkQuality()
            AppScreen.Overview, AppScreen.Devices, AppScreen.UserSettings, AppScreen.DeviceSettings, AppScreen.DNS, AppScreen.Network, AppScreen.More, AppScreen.Settings, AppScreen.Themes -> Unit
        }
    }

    private fun openUserSettings(userId: Int) {
        selectedUserId = userId
        selectedScreen = AppScreen.UserSettings
        errorMessage = null
        infoMessage = null
    }

    private fun openDeviceSettings(deviceId: Int) {
        selectedDeviceId = deviceId
        selectedUserId = null
        selectedScreen = AppScreen.DeviceSettings
        errorMessage = null
        infoMessage = null
    }

    private fun applyDailyUsagePayload(payload: JSONObject) {
        val rows = (payload.optJSONArray("items") ?: payload.optJSONArray("rows")).toObjectList()
        dailyUsageHistory = rows
        val lanByDate = payload.optJSONArray("lan_rows").toObjectList().associateBy { it.optString("date") }
        dailyLanUsageHistory = rows.map { wanRow ->
            val day = wanRow.optString("date")
            lanByDate[day] ?: JSONObject()
                .put("date", day)
                .put("upload_gb", 0.0)
                .put("download_gb", 0.0)
                .put("total_gb", 0.0)
                .put("up_bytes", 0L)
                .put("down_bytes", 0L)
                .put("total_bytes", 0L)
        }
        analyticsDailyUsage = rows
        analyticsDailySince = payload.optString("since").ifBlank { payload.optString("start_date") }

        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        // A missing row means no metered usage for today, matching the history's zero-day behavior.
        val todayGb = rows.firstOrNull { it.optString("date") == today }?.dailyUsageGb() ?: 0.0
        canonicalTodayUsageGb = todayGb
        liveTraffic = liveTraffic.copy(todayUsageGb = todayGb)
    }

    private fun loadDailyUsageHistory() {
        lifecycleScope.launch {
            dailyHistoryLoading = dailyUsageHistory.isEmpty() && dailyLanUsageHistory.isEmpty()
            try {
                val payload = api.getObject("/api/usage/daily?days=30")
                applyDailyUsagePayload(payload)
                errorMessage = null
            } catch (e: Exception) {
                handleAuthError(e)
                errorMessage = e.message ?: "Could not load daily usage history."
            } finally {
                dailyHistoryLoading = false
            }
        }
    }

    private fun loadDailyUsageDetails(date: String, lan: Boolean = dailyUsageScopeLan) {
        lifecycleScope.launch {
            selectedHistoryDate = date
            dailyUserDetails = emptyList()
            dailyUserDetailsError = null
            dailyUserDetailsLoading = true
            try {
                val payload = if (lan) {
                    api.getObject("/api/usage/daily/$date/devices?scope=lan")
                } else {
                    api.getObject("/api/usage/daily/$date/users")
                }
                dailyUserDetails = if (lan) buildLanDailyUserDetails(payload)
                    else payload.optJSONArray("items").toObjectList()
                errorMessage = null
            } catch (e: Exception) {
                handleAuthError(e)
                dailyUserDetailsError = e.message ?: "Could not load user details for this date."
            } finally {
                dailyUserDetailsLoading = false
            }
        }
    }

    private fun buildLanDailyUserDetails(payload: JSONObject): List<JSONObject> {
        val deviceRows = (payload.optJSONArray("items")
            ?: payload.optJSONArray("devices")
            ?: payload.optJSONArray("rows")).toObjectList()
        val grouped = linkedMapOf<String, JSONObject>()

        fun amountGb(row: JSONObject, gbKeys: List<String>, byteKeys: List<String>): Double {
            for (key in gbKeys) {
                if (row.has(key) && !row.isNull(key)) {
                    return row.optDouble(key, 0.0).coerceAtLeast(0.0)
                }
            }
            for (key in byteKeys) {
                if (row.has(key) && !row.isNull(key)) {
                    return row.optDouble(key, 0.0).coerceAtLeast(0.0) / 1_073_741_824.0
                }
            }
            return 0.0
        }

        deviceRows.forEach { device ->
            val userId = device.optInt("user_id", 0)
            val userName = device.optString("user_name")
                .ifBlank { device.optString("owner_name").ifBlank { "Unassigned" } }
            val key = if (userId > 0) "id:$userId" else "name:${userName.lowercase()}"
            val upGb = amountGb(device, listOf("upload_gb", "up_gb"), listOf("upload_bytes", "up_bytes"))
            val downGb = amountGb(device, listOf("download_gb", "down_gb"), listOf("download_bytes", "down_bytes"))
            val user = grouped.getOrPut(key) {
                JSONObject()
                    .put("user_id", userId)
                    .put("user_name", userName)
                    .put("upload_gb", 0.0)
                    .put("download_gb", 0.0)
                    .put("total_gb", 0.0)
            }
            val totalUp = user.optDouble("upload_gb", 0.0) + upGb
            val totalDown = user.optDouble("download_gb", 0.0) + downGb
            user.put("upload_gb", totalUp)
                .put("download_gb", totalDown)
                .put("total_gb", totalUp + totalDown)
        }
        return grouped.values.toList()
    }

    private fun dismissDailyUsageDetails() {
        selectedHistoryDate = null
        dailyUserDetails = emptyList()
        dailyUserDetailsError = null
        dailyUserDetailsLoading = false
    }

    private fun loadAnalytics() {
        lifecycleScope.launch {
            analyticsDailyLoading = analyticsDailyUsage.isEmpty()
            analyticsDailyError = null
            try {
                // Server-owned forecast is the source of truth. The app only renders it.
                val payload = api.getObject("/api/analytics/monitoring?lang=" + if (isArabic) "ar" else "en")
                monitoringPayload = payload
                analyticsDailySince = payload.optString("daily_since")
                val rows = payload.optJSONArray("daily_usage")?.toObjectList().orEmpty()
                analyticsDailyUsage = rows
                dailyUsageHistory = rows
                val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                val todayGb = rows.firstOrNull { it.optString("date") == today }?.dailyUsageGb() ?: 0.0
                canonicalTodayUsageGb = todayGb
                liveTraffic = liveTraffic.copy(todayUsageGb = todayGb)
                val snapshot = api.getObject("/api/dashboard")
                dashboard = snapshot
                devices = snapshot.optJSONArray("devices").toObjectList()
                users = snapshot.optJSONArray("users").toObjectList()
                updateLiveMetrics(snapshot)
            } catch (e: Exception) {
                handleAuthError(e)
                analyticsDailyError = when {
                    e is ApiException && e.statusCode == 404 ->
                        if (isArabic) "خادم Redfield يحتاج تحديث واجهة Monitoring API. ثبّت تحديث الخادم المرفق ثم أعد تحميل الصفحة."
                        else "The Redfield server needs the Monitoring API update. Install the server hotfix, then refresh this screen."
                    else -> e.message ?: if (isArabic) "تعذر تحميل بيانات المراقبة من الخادم." else "Could not load monitoring data from the server."
                }
            } finally {
                analyticsDailyLoading = false
            }
        }
    }

    private fun loadFirewall() {
        lifecycleScope.launch {
            busy = true
            errorMessage = null
            try {
                firewall = api.getObject("/api/firewall")
                firewallLog = api.getObject("/api/firewall/log")
            } catch (e: Exception) {
                handleAuthError(e)
                errorMessage = e.message ?: "Could not load firewall status."
            } finally { busy = false }
        }
    }

    private fun loadSystemLogs() {
        lifecycleScope.launch {
            busy = true
            errorMessage = null
            try {
                systemLogs = api.getObject("/api/logs?limit=120").optJSONArray("lines").toStringList()
            } catch (e: Exception) {
                handleAuthError(e)
                errorMessage = e.message ?: "Could not load system logs."
            } finally { busy = false }
        }
    }

    private fun runAction(successMessage: String, reload: Boolean = true, action: suspend () -> Unit) {
        lifecycleScope.launch {
            busy = true
            errorMessage = null
            infoMessage = null
            try {
                action()
                if (reload) refreshDataForCurrentScreen()
                infoMessage = successMessage
            } catch (e: Exception) {
                handleAuthError(e)
                errorMessage = e.message ?: "The action failed."
            } finally { busy = false }
        }
    }

    private suspend fun refreshDataForCurrentScreen() {
        when (selectedScreen) {
            AppScreen.UserHistory -> loadUserHistorySuspending()
            AppScreen.DailyUsageHistory -> {
                val payload = api.getObject("/api/usage/daily?days=30")
                applyDailyUsagePayload(payload)
            }
            AppScreen.Firewall -> {
                firewall = api.getObject("/api/firewall")
                firewallLog = api.getObject("/api/firewall/log")
            }
            AppScreen.Logs -> {
                systemLogs = api.getObject("/api/logs?limit=120").optJSONArray("lines").toStringList()
            }
            AppScreen.DNS -> {
                dnsRules = api.getArray("/api/dns/rules?include_presets=false").toObjectList()
            }
            AppScreen.Network -> {
                network = api.getObject("/api/network")
            }
            AppScreen.PortalAccounts -> {
                portalAccounts = api.getArray("/api/portal/accounts").toObjectList()
            }
            AppScreen.Overview, AppScreen.Devices, AppScreen.DeviceSettings,
            AppScreen.Users, AppScreen.UserSettings -> {
                val d = api.getObject("/api/dashboard")
                updateLiveMetrics(d)
                dashboard = d
                devices = d.optJSONArray("devices").toObjectList()
                users = d.optJSONArray("users").toObjectList()
                applyDailyUsagePayload(api.getObject("/api/usage/daily?days=30"))
            }
            AppScreen.NetworkQuality -> {
                refreshNetworkQualityData()
            }
            AppScreen.WAN -> {
                wanStatus = api.getObject("/api/wan")
                routerDslStatus = try {
                    api.getObject("/api/wan/router-dsl")
                } catch (e: Exception) {
                    if (e is ApiException && e.statusCode == 401) throw e
                    JSONObject().put("enabled", false).put("configured", false).put("state", "unavailable")
                }
            }
            AppScreen.NetworkQuality -> refreshNetworkQualityData()
            AppScreen.More, AppScreen.Settings, AppScreen.Themes, AppScreen.Analytics -> Unit
        }
    }

    private suspend fun refreshNetworkQualityData() {
        networkQualityStatus = api.getObject("/api/network-quality/admin/status")
        networkQualitySettings = api.getObject("/api/network-quality/settings")
        val historyPayload = api.getObject("/api/network-quality/history?hours=24")
        networkQualityHistory = historyPayload.optJSONArray("items").toObjectList()
    }

    private fun loadNetworkQuality() {
        lifecycleScope.launch {
            networkQualityLoading = true
            networkQualityMessage = null
            networkQualityMessageIsError = false
            try {
                refreshNetworkQualityData()
                networkQualityResult = null
            } catch (e: Exception) {
                handleAuthError(e)
                networkQualityMessage = e.message ?: "Could not load Network Quality data."
                networkQualityMessageIsError = true
            } finally {
                networkQualityLoading = false
            }
        }
    }

    private fun runNetworkQualityTest(mode: String, gameId: String = "pubg_mobile") {
        if (networkQualityBusy) return
        lifecycleScope.launch {
            networkQualityBusy = true
            networkQualityMessage = null
            networkQualityMessageIsError = false
            try {
                val body = JSONObject().put("mode", mode)
                if (mode == "gaming") body.put("game_id", gameId)
                networkQualityResult = api.postObject(
                    "/api/network-quality/test", body, mapOf("X-QM-CSRF" to "1")
                )
                networkQualityStatus = api.getObject("/api/network-quality/admin/status")
                if (mode == "general") {
                    val payload = api.getObject("/api/network-quality/history?hours=24")
                    networkQualityHistory = payload.optJSONArray("items").toObjectList()
                }
                networkQualityMessage = if (mode == "general") {
                    "General diagnostics completed and saved to history."
                } else {
                    "Game connectivity test completed."
                }
            } catch (e: Exception) {
                handleAuthError(e)
                networkQualityMessage = e.message ?: "Network Quality test failed."
                networkQualityMessageIsError = true
            } finally {
                networkQualityBusy = false
            }
        }
    }

    private fun saveNetworkQualitySettings(body: JSONObject) {
        if (networkQualityBusy) return
        lifecycleScope.launch {
            networkQualityBusy = true
            networkQualityMessage = null
            networkQualityMessageIsError = false
            try {
                networkQualitySettings = api.postObject(
                    "/api/network-quality/settings", body, mapOf("X-QM-CSRF" to "1")
                )
                networkQualityStatus = api.getObject("/api/network-quality/admin/status")
                networkQualityMessage = "Network Quality settings saved."
            } catch (e: Exception) {
                handleAuthError(e)
                networkQualityMessage = e.message ?: "Could not save Network Quality settings."
                networkQualityMessageIsError = true
            } finally {
                networkQualityBusy = false
            }
        }
    }

    private fun saveNetwork(body: JSONObject) {
        runAction("Network settings saved.") { api.postObject("/api/network", body) }
    }

    private fun loadWan() {
        lifecycleScope.launch {
            wanLoading = true
            wanMessage = null
            wanMessageIsError = false
            try {
                wanStatus = api.getObject("/api/wan")
                wanPeak = try {
                    api.getObject("/api/network")
                } catch (e: Exception) {
                    if (e is ApiException && e.statusCode == 401) throw e
                    JSONObject()
                }
                autoRebootStatus = try {
                    JSONObject(api.getObject("/api/wan/router/auto-reboot").toString())
                        .put("available", true)
                } catch (e: Exception) {
                    if (e is ApiException && e.statusCode == 401) throw e
                    JSONObject().put("enabled", false).put("available", false)
                        .put("state", "unavailable").put("detail", e.message ?: "Auto reboot status unavailable")
                }
                routerDslStatus = try {
                    api.getObject("/api/wan/router-dsl")
                } catch (e: Exception) {
                    if (e is ApiException && e.statusCode == 401) throw e
                    JSONObject().put("enabled", false).put("configured", false).put("state", "unavailable")
                }
            } catch (e: Exception) {
                handleAuthError(e)
                wanMessage = e.message ?: "Could not load WAN status."
                wanMessageIsError = true
            } finally {
                wanLoading = false
            }
        }
    }

    private fun runWanAction(action: suspend () -> String) {
        lifecycleScope.launch {
            wanBusy = true
            wanMessage = null
            wanMessageIsError = false
            try {
                wanMessage = action()
            } catch (e: Exception) {
                handleAuthError(e)
                wanMessage = e.message ?: "WAN action failed."
                wanMessageIsError = true
            } finally {
                wanBusy = false
            }
        }
    }

    private fun applyWan(body: JSONObject) {
        runWanAction {
            val result = api.postObject("/api/wan", body)
            wanStatus = result
            wanPppoeTest = null
            if (result.optBoolean("restart_scheduled")) {
                "WAN topology submitted. The gateway is scheduling its restart; access returns when the new topology is active."
            } else {
                "WAN configuration saved. " + result.optString("script_output")
            }
        }
    }

    private fun testPppoe(body: JSONObject) {
        runWanAction {
            val result = api.postObject("/api/wan/test", body)
            wanPppoeTest = result
            if (result.optBoolean("ok")) {
                "PPPoE test succeeded. Local IP: " + result.optString("local_ip", "—") +
                    " · Peer: " + result.optString("peer_ip", "—") +
                    " · Internet: " + if (result.optBoolean("internet")) "reachable" else "not reachable"
            } else {
                "PPPoE test failed (" + result.optString("status", "error") + "): " +
                    result.optString("detail", "No further details.")
            }
        }
    }

    private fun renewWanIp() {
        runWanAction {
            val result = api.postObject("/api/wan/renew", JSONObject())
            delay(3500)
            try { wanStatus = api.getObject("/api/wan") } catch (_: Exception) { }
            if (result.optBoolean("restarted")) {
                "PPPoE redial requested. The public IP will update after reconnection. " + result.optString("detail")
            } else {
                "PPPoE renewal was not confirmed: " + result.optString("detail", "Unknown status.")
            }
        }
    }

    private fun saveWanAutoReboot(enabled: Boolean, minutes: Int) {
        runWanAction {
            val result = api.postObject(
                "/api/wan/router/auto-reboot",
                JSONObject().put("enabled", enabled).put("interval_minutes", minutes)
            )
            autoRebootStatus = JSONObject(result.toString()).put("available", true)
            if (result.optBoolean("enabled")) {
                "Auto reboot saved: router will restart every " + result.optInt("interval_minutes") +
                    " minutes. Internet and Wi-Fi will be interrupted during each reboot."
            } else {
                "Automatic router reboot disabled."
            }
        }
    }

    private fun saveWanRenew(enabled: Boolean, minutes: Int, mode: String, time: String) {
        runWanAction {
            val result = api.postObject(
                "/api/wan/renew-config",
                JSONObject().put("enabled", enabled).put("minutes", minutes).put("mode", mode).put("time", time)
            )
            val savedMode = result.optString("mode", "interval")
            wanStatus = JSONObject(wanStatus.toString())
                .put("renew_enabled", result.optBoolean("enabled"))
                .put("renew_minutes", result.optInt("minutes"))
                .put("renew_last", result.optString("last"))
                .put("renew_mode", savedMode)
                .put("renew_time", result.optString("time", time))
                .put("renew_next", "")
            when {
                !result.optBoolean("enabled") -> "Automatic public-IP renewal disabled."
                savedMode == "daily" -> "Auto-renew saved: daily at " + result.optString("time") + ". Each redial briefly interrupts Internet."
                mode == "daily" -> "The gateway does not support a set renewal time yet. Update the gateway first."
                else -> "Auto-renew saved: every " + result.optInt("minutes") + " minutes. Each redial briefly interrupts Internet."
            }
        }
    }

    private fun saveWanPeak(body: JSONObject) {
        runWanAction {
            wanPeak = api.postObject("/api/network", body)
            "Peak-hour limits saved."
        }
    }

    private fun applyWanMtu(mtu: Int) {
        runWanAction {
            val result = api.postObject("/api/wan/mtu", JSONObject().put("mtu", mtu))
            delay(3500)
            try { wanStatus = api.getObject("/api/wan") } catch (_: Exception) { }
            result.optString("detail").ifBlank {
                "PPPoE MTU/MRU " + mtu + " applied. PPPoE was restarted to activate it."
            }
        }
    }

    private fun rebootPhysicalRouter() {
        runWanAction {
            val result = api.postObject("/api/wan/router/reboot", JSONObject())
            if (result.optBoolean("submitted")) {
                "Physical ZTE router reboot request submitted. DSL, Wi-Fi and Internet will be unavailable for several minutes."
            } else {
                result.optString("detail").ifBlank { "The router did not confirm the reboot request." }
            }
        }
    }

    private fun saveRouterDsl(enabled: Boolean, host: String, username: String, password: String) {
        runWanAction {
            val body = JSONObject()
                .put("enabled", enabled)
                .put("host", host.trim())
                .put("username", username.trim())
                .put("password", if (password.isBlank()) JSONObject.NULL else password)
            routerDslStatus = api.postObject("/api/wan/router-dsl/config", body)
            if (enabled) {
                routerDslStatus = api.postObject("/api/wan/router-dsl/refresh", JSONObject())
                "Router connection settings saved. DSL line statistics refreshed."
            } else {
                "DSL monitoring disabled. Stored router credentials remain on the gateway."
            }
        }
    }

    private fun refreshRouterDsl() {
        runWanAction {
            routerDslStatus = api.postObject("/api/wan/router-dsl/refresh", JSONObject())
            if (routerDslStatus.optString("state") == "connected") {
                "DSL line statistics refreshed."
            } else {
                "DSL state: " + routerDslStatus.optString("state") + " · " + routerDslStatus.optString("error")
            }
        }
    }

    private fun saveServerUrl(value: String) {
        val normalized = try { normalizeServerUrl(value) } catch (e: Exception) {
            errorMessage = e.message ?: "Invalid server URL."
            return
        }
        if (normalized == serverUrl) {
            infoMessage = "Server address is unchanged."
            return
        }
        canonicalTodayUsageGb = null
        dailyUsageHistory = emptyList()
        analyticsDailyUsage = emptyList()
        serverUrl = normalized
        api.baseUrl = normalized
        prefs.edit().putString("server_url", normalized).apply()
        sessionStore.clearSession()
        sessionStore.clearSavedPassword()
        authenticated = false
        selectedScreen = AppScreen.Overview
        infoMessage = "Server address saved. Sign in to the new server."
    }

    private fun logout() {
        lifecycleScope.launch {
            busy = true
            try { api.postObject("/api/logout", JSONObject()) } catch (_: Exception) { }
            sessionStore.clearSession()
            sessionStore.clearSavedPassword()
            sessionStore.setNeedsTotpCode(false)
            authenticated = false
            requiresTotp = false
            canonicalTodayUsageGb = null
            dailyUsageHistory = emptyList()
            analyticsDailyUsage = emptyList()
            passwordResetNotice()
            busy = false
        }
    }

    private fun loadUserHistory() {
        lifecycleScope.launch {
            historyLoading = true
            historyError = null
            try {
                loadUserHistorySuspending()
            } catch (e: Exception) {
                handleAuthError(e)
                historyError = e.message ?: "Could not load browsing history."
            } finally {
                historyLoading = false
            }
        }
    }

    private suspend fun loadUserHistorySuspending() {
        val list = api.getObject("/api/history/users?days=$historyDays&limit=100")
        historyOverview = list
        // The list endpoint already returns each user's top_apps and top_websites.
        // Avoid an extra request per user; the detail view derives percentages from that same payload.
        historyError = null
    }
    private fun changeHistoryDays(days: Int) {
        if (days !in setOf(1, 3, 7, 14, 30) || days == historyDays) return
        historyDays = days
        loadUserHistory()
    }

    private fun passwordResetNotice() {
        infoMessage = "You have been signed out."
        errorMessage = null
    }

    private fun handleAuthError(e: Exception) {
        if (e is ApiException && e.statusCode == 401) {
            sessionStore.clearSession()
            authenticated = false
            requiresTotp = sessionStore.needsTotpCode()
            if (requiresTotp) {
                infoMessage = "Your saved password is available. Enter a current two-factor code to renew the session."
            } else if (!sessionStore.savedPassword().isNullOrBlank()) {
                infoMessage = "The session expired. Automatic sign-in was attempted; please verify the saved password if needed."
            } else {
                infoMessage = "The session expired. Sign in again to continue."
            }
        }
    }
}
private enum class AppScreen {
    Overview, UserHistory, DailyUsageHistory, Devices, DeviceSettings, Users, UserSettings,
    DNS, PortalAccounts, More, Analytics, Themes, Network, WAN, Firewall, Logs, Settings, NetworkQuality;

    val label: String
        get() = if (appArabicLanguageState.value) when (this) {
            Overview -> "الرئيسية"
            UserHistory -> "السجل"
            DailyUsageHistory -> "سجل الاستهلاك"
            Devices -> "الأجهزة"
            DeviceSettings -> "إعدادات الجهاز"
            Users -> "المستخدمون"
            UserSettings -> "إعدادات المستخدم"
            DNS -> "DNS"
            PortalAccounts -> "حسابات Quota"
            More -> "المزيد"
            Analytics -> "المراقبة والتحليلات"
            Themes -> "المظهر والألوان"
            Network -> "الشبكة"
            WAN -> "WAN"
            Firewall -> "جدار الحماية"
            Logs -> "سجلات النظام"
            Settings -> "الإعدادات"
            NetworkQuality -> "جودة الإنترنت"
        } else when (this) {
            Overview -> "Overview"
            UserHistory -> "History"
            DailyUsageHistory -> "Usage History"
            Devices -> "Devices"
            DeviceSettings -> "Device Settings"
            Users -> "Users"
            UserSettings -> "User Settings"
            DNS -> "DNS"
            PortalAccounts -> "Quota Accounts"
            More -> "More"
            Analytics -> "Monitoring & Analytics"
            Themes -> "Themes & Appearance"
            Network -> "Network"
            WAN -> "WAN"
            Firewall -> "Firewall"
            Logs -> "System Logs"
            Settings -> "Settings"
            NetworkQuality -> "Network Quality"
        }
}

private class ApiException(val statusCode: Int, message: String) : IOException(message)

private class SessionStore(private val prefs: SharedPreferences) {
    private val alias = "qm_native_session_aes_key"

    fun sessionToken(): String? {
        val expiry = prefs.getLong("session_expiry", 0L)
        if (expiry != 0L && System.currentTimeMillis() >= expiry) {
            clearSession()
            return null
        }
        val encrypted = prefs.getString("session_token_cipher", null) ?: return null
        return try { decrypt(encrypted) } catch (_: Exception) { clearSession(); null }
    }

    fun saveSession(token: String, maxAgeSeconds: Long) {
        val encrypted = encrypt(token)
        val ttl = (maxAgeSeconds.coerceAtLeast(60L)).coerceAtMost(604800L)
        prefs.edit().putString("session_token_cipher", encrypted)
            .putLong("session_expiry", System.currentTimeMillis() + ttl * 1000L).apply()
    }

    fun clearSession() {
        prefs.edit().remove("session_token_cipher").remove("session_expiry").apply()
    }

    fun shouldRememberPassword(): Boolean = prefs.getBoolean("remember_password", true)

    fun setRememberPassword(enabled: Boolean) {
        val editor = prefs.edit().putBoolean("remember_password", enabled)
        if (!enabled) editor.remove("admin_password_cipher")
        editor.apply()
    }

    fun savePassword(password: String) {
        if (password.isBlank()) return
        val encrypted = encrypt(password)
        prefs.edit().putBoolean("remember_password", true)
            .putString("admin_password_cipher", encrypted).apply()
    }

    fun savedPassword(): String? {
        if (!shouldRememberPassword()) return null
        val encrypted = prefs.getString("admin_password_cipher", null) ?: return null
        return try {
            decrypt(encrypted)
        } catch (_: Exception) {
            clearSavedPassword()
            null
        }
    }

    fun clearSavedPassword() {
        prefs.edit().remove("admin_password_cipher").putBoolean("remember_password", false).apply()
    }

    fun setNeedsTotpCode(required: Boolean) {
        prefs.edit().putBoolean("needs_totp_code", required).apply()
    }

    fun needsTotpCode(): Boolean = prefs.getBoolean("needs_totp_code", false)

    fun serverUrl(): String = prefs.getString("server_url", DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(alias, null) as? SecretKey
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val combined = cipher.iv + encrypted
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String {
        val combined = Base64.decode(value, Base64.NO_WRAP)
        val iv = combined.copyOfRange(0, 12)
        val encrypted = combined.copyOfRange(12, combined.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }
}

private class ApiClient(private val sessionStore: SessionStore, base: String) {
    @Volatile var baseUrl: String = base
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(25, java.util.concurrent.TimeUnit.SECONDS)
        .callTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val token = sessionStore.sessionToken()
            val request = chain.request().newBuilder().apply {
                header("Accept", "application/json")
                if (!token.isNullOrBlank()) header("Cookie", "qmsession=$token")
            }.build()
            val response = chain.proceed(request)
            response.headers("Set-Cookie").forEach { header ->
                if (header.substringBefore(";").startsWith("qmsession=")) {
                    val raw = header.substringAfter("qmsession=", "").substringBefore(";").trim().trim('"')
                    val expired = header.contains("max-age=0", ignoreCase = true) || raw.isBlank()
                    if (expired) sessionStore.clearSession() else {
                        val age = Regex("max-age=(\\d+)", RegexOption.IGNORE_CASE).find(header)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 604800L
                        sessionStore.saveSession(raw, age)
                    }
                }
            }
            response
        }
        .build()

    suspend fun getObject(path: String): JSONObject = JSONObject(request("GET", path, null))
    suspend fun getArray(path: String): JSONArray = JSONArray(request("GET", path, null))
    suspend fun postObject(path: String, body: JSONObject, headers: Map<String, String> = emptyMap()): JSONObject = JSONObject(request("POST", path, body.toString(), headers))
    suspend fun patchObject(path: String, body: JSONObject): JSONObject = JSONObject(request("PATCH", path, body.toString()))
    suspend fun deleteObject(path: String): JSONObject = JSONObject(request("DELETE", path, null))

    private val reauthLock = Any()

    private suspend fun request(method: String, path: String, body: String?, headers: Map<String, String> = emptyMap()): String = withContext(Dispatchers.IO) {
        val tokenBefore = sessionStore.sessionToken()
        try {
            requestOnce(method, path, body, headers)
        } catch (e: ApiException) {
            if (e.statusCode != 401 || path.substringBefore('?') == "/api/login") throw e
            if (silentlyReauthenticate(tokenBefore)) {
                requestOnce(method, path, body, headers)
            } else {
                throw e
            }
        }
    }

    private fun silentlyReauthenticate(tokenBefore: String?): Boolean = synchronized(reauthLock) {
        // If another concurrent request already renewed the session, reuse it.
        val currentToken = sessionStore.sessionToken()
        if (!currentToken.isNullOrBlank() && currentToken != tokenBefore) {
            sessionStore.setNeedsTotpCode(false)
            return@synchronized true
        }
        val password = sessionStore.savedPassword() ?: return@synchronized false
        try {
            val response = JSONObject(requestOnce("POST", "/api/login", JSONObject().put("password", password).toString()))
            when {
                response.optBoolean("totp", false) -> {
                    sessionStore.setNeedsTotpCode(true)
                    false
                }
                response.optBoolean("ok", false) -> {
                    sessionStore.setNeedsTotpCode(false)
                    true
                }
                else -> false
            }
        } catch (e: Exception) {
            if (e is ApiException && e.statusCode == 401) sessionStore.setNeedsTotpCode(false)
            false
        }
    }

    private fun requestOnce(method: String, path: String, body: String?, headers: Map<String, String> = emptyMap()): String {
        val normalizedBase = normalizeServerUrl(baseUrl)
        val url = normalizedBase.trimEnd('/') + path
        val builder = Request.Builder().url(url)
        headers.forEach { (name, value) -> builder.header(name, value) }
        when (method) {
            "GET" -> builder.get()
            "POST" -> builder.post((body ?: "{}").toRequestBody(JsonMediaType))
            "PATCH" -> builder.patch((body ?: "{}").toRequestBody(JsonMediaType))
            "DELETE" -> builder.delete()
            else -> throw IOException("Unsupported HTTP method: $method")
        }
        return client.newCall(builder.build()).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val message = try { JSONObject(text).optString("detail", "HTTP ${response.code}") } catch (_: Exception) { "HTTP ${response.code}" }
                throw ApiException(response.code, message)
            }
            text
        }
    }
}

@Composable
private fun NativeTheme(darkMode: Boolean, content: @Composable () -> Unit) {
    val scheme = if (darkMode) darkColorScheme(
        primary = Blue,
        onPrimary = Color(0xFF101A32),
        secondary = Mint,
        background = Canvas,
        surface = AppSurface,
        surfaceVariant = AppSurfaceAlt,
        onBackground = Ink,
        onSurface = Ink,
        onSurfaceVariant = Muted,
        outline = AppDivider,
        error = Color(0xFFFF8D8D)
    ) else lightColorScheme(
        primary = Blue,
        onPrimary = Color.White,
        secondary = Mint,
        background = Canvas,
        surface = AppSurface,
        surfaceVariant = AppSurfaceAlt,
        onBackground = Ink,
        onSurface = Ink,
        onSurfaceVariant = Muted,
        outline = AppDivider,
        error = Danger
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
private fun StartupScreen() {
    Surface(Modifier.fillMaxSize(), color = Canvas) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            BrandMark(Modifier.size(72.dp))
            Spacer(Modifier.height(18.dp))
            Text(uiText("Redfield"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(16.dp))
            CircularProgressIndicator(color = Blue)
            Spacer(Modifier.height(8.dp))
            Text(uiText("Connecting to your server"), color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    Surface(modifier.border(2.dp, Color(0xFF7B1D2D), CircleShape), shape = CircleShape, color = AppSurface, shadowElevation = 6.dp) {
        Box(contentAlignment = Alignment.Center) {
            Image(painter = painterResource(id = R.drawable.ic_launcher_custom), contentDescription = "Redfield", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
        }
    }
}

@Composable
private fun LoginScreen(
    initialUrl: String,
    initialPassword: String,
    initialRememberPassword: Boolean,
    busy: Boolean,
    requiresTotp: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onLogin: (String, String, String, Boolean) -> Unit,
    onClearMessage: () -> Unit
) {
    var url by remember(initialUrl) { mutableStateOf(initialUrl) }
    var password by remember(initialUrl) { mutableStateOf(initialPassword) }
    var rememberPassword by remember(initialUrl) { mutableStateOf(initialRememberPassword) }
    var code by remember { mutableStateOf("") }
    Surface(Modifier.fillMaxSize(), color = Canvas) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(28.dp))
            BrandMark(Modifier.size(72.dp))
            Spacer(Modifier.height(18.dp))
            Text(uiText("Redfield"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Ink)
            Text(uiText("Native network administration"), color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(28.dp))
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = AppSurface), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(uiText("Sign in"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = url, onValueChange = { url = it; onClearMessage() }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Server URL")) }, placeholder = { Text(DEFAULT_SERVER_URL) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
                    OutlinedTextField(value = password, onValueChange = { password = it; onClearMessage() }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Admin password")) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(checked = rememberPassword, onCheckedChange = { rememberPassword = it; onClearMessage() })
                        Text(uiText("Remember password and sign in automatically"),
                            modifier = Modifier.weight(1f).clickable { rememberPassword = !rememberPassword; onClearMessage() },
                            color = Muted,
                            fontSize = 13.sp
                        )
                    }
                    if (requiresTotp) {
                        OutlinedTextField(value = code, onValueChange = { code = it.filter(Char::isDigit).take(8); onClearMessage() }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Two-factor code")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
                    }
                    if (!errorMessage.isNullOrBlank()) MessagePanel(errorMessage, isError = true)
                    if (!infoMessage.isNullOrBlank()) MessagePanel(infoMessage, isError = false)
                    Button(onClick = { onLogin(url, password, code, rememberPassword) }, enabled = !busy && url.isNotBlank() && password.isNotBlank() && (!requiresTotp || code.length >= 6), modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                        if (busy) CircularProgressIndicator(Modifier.size(19.dp), strokeWidth = 2.dp, color = Color.White) else Text(uiText(if (requiresTotp) "Verify and sign in" else "Sign in"), fontWeight = FontWeight.SemiBold)
                    }
                    Text(uiText("Connect over your trusted LAN, or use HTTPS for remote access. Plain HTTP does not encrypt credentials in transit."), color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(uiText("Your server and its API remain the source of truth."), color = Muted, fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShell(
    selected: AppScreen,
    dashboard: JSONObject,
    devices: List<JSONObject>,
    users: List<JSONObject>,
    liveTraffic: LiveTrafficMetrics,
    analyticsDailyUsage: List<JSONObject>,
    analyticsDailySince: String,
    analyticsDailyLoading: Boolean,
    analyticsDailyError: String?,
    monitoringPayload: JSONObject,
    onRefreshAnalytics: () -> Unit,
    portalAccounts: List<JSONObject>,
    dailyUsageHistory: List<JSONObject>,
    dailyLanUsageHistory: List<JSONObject>,
    dailyUsageScopeLan: Boolean,
    onDailyUsageScopeChange: (Boolean) -> Unit,
    dailyHistoryLoading: Boolean,
    historyOverview: JSONObject?,
    historyLoading: Boolean,
    historyError: String?,
    historyDays: Int,
    onHistoryDaysChange: (Int) -> Unit,
    onRefreshHistory: () -> Unit,
    selectedHistoryDate: String?,
    dailyUserDetails: List<JSONObject>,
    dailyUserDetailsLoading: Boolean,
    dailyUserDetailsError: String?,
    liveUserMetrics: Map<Int, LiveUserMetrics>,
    selectedUserId: Int?,
    selectedDeviceId: Int?,
    darkMode: Boolean,
    isArabic: Boolean,
    onLanguageChange: (Boolean) -> Unit,
    themeId: String,
    onThemeChange: (String) -> Unit,
    backgroundEffectId: String,
    onBackgroundEffectChange: (String) -> Unit,
    quotaGaugeStyle: String,
    onQuotaGaugeStyleChange: (String) -> Unit,
    dnsRules: List<JSONObject>,
    network: JSONObject,
    firewall: JSONObject,
    firewallLog: JSONObject,
    systemLogs: List<String>,
    serverUrl: String,
    wanStatus: JSONObject,
    autoRebootStatus: JSONObject,
    routerDslStatus: JSONObject,
    wanLoading: Boolean,
    wanBusy: Boolean,
    wanMessage: String?,
    wanMessageIsError: Boolean,
    wanPppoeTest: JSONObject?,
    networkQualityStatus: JSONObject,
    networkQualitySettings: JSONObject,
    networkQualityHistory: List<JSONObject>,
    networkQualityResult: JSONObject?,
    networkQualityLoading: Boolean,
    networkQualityBusy: Boolean,
    networkQualityMessage: String?,
    networkQualityMessageIsError: Boolean,
    onRefreshNetworkQuality: () -> Unit,
    onRunNetworkQualityTest: (String, String) -> Unit,
    onSaveNetworkQualitySettings: (JSONObject) -> Unit,
    onRefreshWan: () -> Unit,
    onApplyWan: (JSONObject) -> Unit,
    onTestPppoe: (JSONObject) -> Unit,
    onRenewWan: () -> Unit,
    onSaveWanRenew: (Boolean, Int, String, String) -> Unit,
    wanPeak: JSONObject,
    onSaveWanPeak: (JSONObject) -> Unit,
    onSaveWanAutoReboot: (Boolean, Int) -> Unit,
    onApplyWanMtu: (Int) -> Unit,
    onRebootRouter: () -> Unit,
    onSaveRouterDsl: (Boolean, String, String, String) -> Unit,
    onRefreshRouterDsl: () -> Unit,
    busy: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onNavigate: (AppScreen) -> Unit,
    onOpenUserSettings: (Int) -> Unit,
    onOpenDeviceSettings: (Int) -> Unit,
    onSelectUsageDate: (String) -> Unit,
    onDismissUsageDetails: () -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onAction: (String, Boolean, suspend () -> Unit) -> Unit,
    onSaveNetwork: (JSONObject) -> Unit,
    onSaveServer: (String) -> Unit,
    onLogout: () -> Unit,
    onClearMessage: () -> Unit
) {
    val selectedUser = users.firstOrNull { it.optInt("id") == selectedUserId }
    val selectedDevice = devices.firstOrNull { it.optInt("id") == selectedDeviceId }
    BackHandler(enabled = selected in setOf(AppScreen.UserHistory, AppScreen.DailyUsageHistory, AppScreen.Analytics, AppScreen.DNS, AppScreen.Network, AppScreen.NetworkQuality, AppScreen.WAN, AppScreen.Firewall, AppScreen.Logs, AppScreen.Settings, AppScreen.UserSettings, AppScreen.DeviceSettings, AppScreen.PortalAccounts, AppScreen.Themes)) {
        onNavigate(when (selected) {
            AppScreen.UserHistory -> AppScreen.More
            AppScreen.DailyUsageHistory -> AppScreen.Overview
            AppScreen.UserSettings -> AppScreen.Users
            AppScreen.DeviceSettings -> AppScreen.Devices
            else -> AppScreen.More
        })
    }
    Scaffold(
        containerColor = Canvas,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_custom),
                            contentDescription = "Redfield app icon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color(0xFF7B1D2D), CircleShape)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text("Redfield", fontWeight = FontWeight.ExtraBold, color = Ink, fontSize = 17.sp, lineHeight = 19.sp)
                            Text(
                                if (selected == AppScreen.Overview) {
                                    if (isArabic) "مركز التحكم بالشبكة" else "Network command center"
                                } else selected.label,
                                color = Muted, fontSize = 11.sp, lineHeight = 14.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (selected in setOf(AppScreen.UserHistory, AppScreen.DailyUsageHistory, AppScreen.Analytics, AppScreen.DNS, AppScreen.Network, AppScreen.NetworkQuality, AppScreen.WAN, AppScreen.Firewall, AppScreen.Logs, AppScreen.Settings, AppScreen.UserSettings, AppScreen.DeviceSettings, AppScreen.PortalAccounts, AppScreen.Themes)) {
                        IconButton(onClick = { onNavigate(when (selected) {
                            AppScreen.UserHistory -> AppScreen.More
                            AppScreen.DailyUsageHistory -> AppScreen.Overview
                            AppScreen.UserSettings -> AppScreen.Users
                            AppScreen.DeviceSettings -> AppScreen.Devices
                            else -> AppScreen.More
                        }) }) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
                    }
                },
                actions = {
                    if (busy) CircularProgressIndicator(Modifier.padding(14.dp).size(18.dp), strokeWidth = 2.dp)
                    else IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = uiText("Refresh")) }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = AppSurface,
                    scrolledContainerColor = AppSurface,
                    titleContentColor = Ink,
                    navigationIconContentColor = Ink,
                    actionIconContentColor = Muted
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, AppDivider.copy(alpha = .7f), RoundedCornerShape(22.dp)),
                containerColor = AppSurface,
                tonalElevation = 0.dp
            ) {
                listOf(AppScreen.Overview, AppScreen.Users, AppScreen.Devices, AppScreen.WAN, AppScreen.More).forEach { destination ->
                    NavigationBarItem(
                        selected = selected == destination || (selected == AppScreen.DailyUsageHistory && destination == AppScreen.Overview) || (selected == AppScreen.UserSettings && destination == AppScreen.Users) || (selected == AppScreen.DeviceSettings && destination == AppScreen.Devices) || (selected in setOf(AppScreen.DNS, AppScreen.Network, AppScreen.NetworkQuality, AppScreen.UserHistory, AppScreen.Firewall, AppScreen.Logs, AppScreen.Settings, AppScreen.PortalAccounts, AppScreen.Themes, AppScreen.Analytics) && destination == AppScreen.More),
                        onClick = { onNavigate(destination) },
                        icon = { Icon(destination.icon(), contentDescription = destination.label) },
                        label = { Text(destination.label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        alwaysShowLabel = true,
                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            selectedIconColor = Blue,
                            selectedTextColor = Ink,
                            indicatorColor = Blue.copy(alpha = .13f),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().background(Canvas)) {
            AppBackgroundEffects(backgroundEffectId, Modifier.matchParentSize())
            Column(Modifier.fillMaxSize().padding(padding)) {
            if (!errorMessage.isNullOrBlank()) {
                MessagePanel(errorMessage, true, Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            }
            if (!infoMessage.isNullOrBlank()) {
                MessagePanel(infoMessage, false, Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            }
            AnimatedContent(
                targetState = selected,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    (fadeIn(animationSpec = tween(110)) + slideInHorizontally(animationSpec = tween(135)) { it / 24 }) togetherWith (fadeOut(animationSpec = tween(80)) + slideOutHorizontally(animationSpec = tween(105)) { -it / 28 })
                },
                label = "screen-transition"
            ) { screen ->
                when (screen) {
                    AppScreen.Analytics -> AnalyticsScreen(
                        dashboard = dashboard,
                        monitoringPayload = monitoringPayload,
                        dailyUsageRows = analyticsDailyUsage,
                        dailyUsageSince = analyticsDailySince,
                        dailyUsageLoading = analyticsDailyLoading,
                        dailyUsageError = analyticsDailyError,
                        onRefresh = onRefreshAnalytics,
                        isArabic = isArabic
                    )
                    AppScreen.UserHistory -> UserHistoryScreen(
                        usersPayload = historyOverview,
                        isArabic = isArabic,
                        loading = historyLoading,
                        error = historyError,
                        selectedDays = historyDays,
                        onDaysChange = onHistoryDaysChange,
                        onRefresh = onRefreshHistory
                    )
                    AppScreen.Overview -> OverviewScreen(dashboard, devices, users, liveTraffic, quotaGaugeStyle, busy, onNavigate)
                    AppScreen.DailyUsageHistory -> DailyUsageHistoryScreen(
                        dailyItems = if (dailyUsageScopeLan) dailyLanUsageHistory else dailyUsageHistory,
                        isLan = dailyUsageScopeLan,
                        onScopeChange = onDailyUsageScopeChange,
                        loading = dailyHistoryLoading,
                        selectedDate = selectedHistoryDate,
                        userDetails = dailyUserDetails,
                        detailsLoading = dailyUserDetailsLoading,
                        detailsError = dailyUserDetailsError,
                        onSelectDate = onSelectUsageDate,
                        onDismissDetails = onDismissUsageDetails
                    )
                    AppScreen.Devices -> DevicesScreen(devices, users, busy, onAction, onOpenDeviceSettings)
                    AppScreen.DeviceSettings -> if (selectedDevice != null) DeviceSettingsScreen(selectedDevice, users, busy, onAction, onNavigate) else EmptyState("Device not found", "Refresh the device list and try again.")
                    AppScreen.Users -> UsersScreen(users, portalAccounts, liveUserMetrics, busy, onAction, onOpenUserSettings)
                    AppScreen.UserSettings -> if (selectedUser != null) UserSettingsScreen(selectedUser, busy, onAction, onNavigate, onOpenDeviceSettings) else EmptyState("User not found", "Refresh the user list and try again.")
                    AppScreen.DNS -> DnsScreen(dnsRules, busy, onAction)
                    AppScreen.Network -> NetworkScreen(network, busy, onSaveNetwork)
                    AppScreen.NetworkQuality -> NetworkQualityScreen(
                        status = networkQualityStatus,
                        settings = networkQualitySettings,
                        history = networkQualityHistory,
                        result = networkQualityResult,
                        loading = networkQualityLoading,
                        busy = networkQualityBusy,
                        message = networkQualityMessage,
                        messageIsError = networkQualityMessageIsError,
                        isArabic = isArabic,
                        onRefresh = onRefreshNetworkQuality,
                        onRunTest = onRunNetworkQualityTest,
                        onSaveSettings = onSaveNetworkQualitySettings
                    )
                    AppScreen.WAN -> WanScreen(
                        wanStatus = wanStatus,
                        isArabic = isArabic,
                        routerDslStatus = routerDslStatus,
                        loading = wanLoading,
                        busy = wanBusy,
                        message = wanMessage,
                        messageIsError = wanMessageIsError,
                        pppoeTest = wanPppoeTest,
                        onRefresh = onRefreshWan,
                        onApplyWan = onApplyWan,
                        onTestPppoe = onTestPppoe,
                        onRenewWan = onRenewWan,
                        onSaveRenew = onSaveWanRenew,
                        peak = wanPeak,
                        onSavePeak = onSaveWanPeak,
                        autoRebootStatus = autoRebootStatus,
                        onSaveAutoReboot = onSaveWanAutoReboot,
                        onApplyMtu = onApplyWanMtu,
                        onRebootRouter = onRebootRouter,
                        onSaveRouterDsl = onSaveRouterDsl,
                        onRefreshRouterDsl = onRefreshRouterDsl
                    )
                    AppScreen.More -> MoreScreen(onNavigate, onLogout)
                    AppScreen.Themes -> ThemesScreen(themeId, onThemeChange, backgroundEffectId, onBackgroundEffectChange, quotaGaugeStyle, onQuotaGaugeStyleChange)
                    AppScreen.PortalAccounts -> PortalAccountsScreen(portalAccounts, users, busy, onAction)
                    AppScreen.Firewall -> FirewallScreen(firewall, firewallLog, busy, onAction)
                    AppScreen.Logs -> LogsScreen(systemLogs)
                    AppScreen.Settings -> SettingsScreen(serverUrl, busy, onSaveServer, darkMode, onDarkModeChange, isArabic, onLanguageChange, onLogout)
                }
            }
            }
        }
    }
}

private fun AppScreen.icon() = when (this) {
    AppScreen.Overview -> Icons.Filled.Dashboard
    AppScreen.UserHistory -> Icons.Filled.History
    AppScreen.Analytics -> Icons.Filled.History
    AppScreen.DailyUsageHistory -> Icons.Filled.History
    AppScreen.Devices, AppScreen.DeviceSettings -> Icons.Filled.Devices
    AppScreen.Users, AppScreen.UserSettings, AppScreen.PortalAccounts -> Icons.Filled.People
    AppScreen.DNS -> Icons.Filled.Dns
    AppScreen.More -> Icons.Filled.MoreHoriz
    AppScreen.Themes -> Icons.Filled.Palette
    AppScreen.Network -> Icons.Filled.Speed
    AppScreen.NetworkQuality -> Icons.Filled.Speed
    AppScreen.WAN -> Icons.Filled.Router
    AppScreen.Firewall -> Icons.Filled.Shield
    AppScreen.Logs -> Icons.Filled.History
    AppScreen.Settings -> Icons.Filled.Settings
}

@Composable
private fun OverviewScreen(dashboard: JSONObject, devices: List<JSONObject>, users: List<JSONObject>, liveTraffic: LiveTrafficMetrics, quotaGaugeStyle: String, busy: Boolean, onNavigate: (AppScreen) -> Unit) {
    val bundle = dashboard.optJSONObject("bundle") ?: JSONObject()
    val used = bundle.optDouble("used_gb", 0.0)
    val remaining = bundle.optDouble("remaining_gb", 0.0)
    val total = bundle.optDouble("total_gb", 0.0)
    val progress = if (total > 0) (used / total).toFloat().coerceIn(0f, 1f) else 0f
    val renewalDays = bundle.optString("days_left", "").trim()
    val renewalCountdown = if (renewalDays.isBlank() || renewalDays == "—") {
        if (appArabicLanguageState.value) "موعد التجديد غير متاح" else "Renewal date unavailable"
    } else {
        val days = renewalDays.toIntOrNull()
        if (appArabicLanguageState.value) {
            when (days) {
                0 -> "التجديد اليوم"
                1 -> "متبقي يوم واحد على التجديد"
                2 -> "متبقي يومين على التجديد"
                else -> "متبقي " + ltrText(renewalDays) +
                    (if (days != null && days in 3..10) " أيام على التجديد" else " يومًا على التجديد")
            }
        } else {
            renewalDays + if (days == 1) " day until renewal" else " days until renewal"
        }
    }
    val connected = devices.count { it.optBoolean("connected", false) }
    val blocked = devices.count { it.optBoolean("blocked", false) }
    val internet = if (dashboard.isNull("internet")) null else dashboard.optBoolean("internet")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Blue.copy(alpha = .24f), RoundedCornerShape(26.dp)),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = HeroSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(HeroSurface, HeroSurface.copy(alpha = .78f), AppSurfaceAlt.copy(alpha = .35f)))).padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(uiText("Network overview"), color = Color(0xFFB8C5E2), fontSize = 13.sp)
                        Text(uiText(if (internet == true) "Internet online" else if (internet == false) "Internet offline" else "Checking connectivity"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    StatusPill(if (internet == true) "ONLINE" else if (internet == false) "OFFLINE" else "UNKNOWN", if (internet == true) Mint else Amber)
                }
                HorizontalDivider(color = Color(0xFF33415E))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(uiText("Monthly data used"), color = Color(0xFFB8C5E2), fontSize = 12.sp)
                    Text(
                        renewalCountdown,
                        color = Color(0xFFB8C5E2),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(Modifier.fillMaxWidth().height(132.dp)) {
                    QuotaUsageGauge(
                        progress = progress,
                        style = quotaGaugeStyle,
                        modifier = Modifier.fillMaxSize(),
                        primary = currentAppPalette().primaryDark,
                        secondary = currentAppPalette().secondaryDark,
                        track = Color(0xFF33415E)
                    )
                    Column(
                        Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(ltrText("${used.fmt()} GB"), color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(if (appArabicLanguageState.value) "من " + ltrText("${total.fmt()} GB") else "of " + ltrText("${total.fmt()} GB"), color = Color(0xFFCBD5E1), fontSize = 11.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (appArabicLanguageState.value) "فاضل " + ltrText("${remaining.fmt()} GB") else ltrText("${remaining.fmt()} GB remaining"), color = Color(0xFFB8C5E2), fontSize = 12.sp)
                    Text(if (appArabicLanguageState.value) ltrText("${(progress * 100).toInt()}%") + " مستخدم" else ltrText("${(progress * 100).toInt()}% used"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        LiveTrafficCard(liveTraffic)
        DailyUsageCard(liveTraffic.todayUsageGb) { onNavigate(AppScreen.DailyUsageHistory) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Connected", connected.toString(), if (appArabicLanguageState.value) "من " + ltrText(devices.size.toString()) + " جهاز" else "of " + devices.size + " devices", Mint, Modifier.weight(1f))
            MetricCard("Blocked", blocked.toString(), "devices", Danger, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Users", users.size.toString(), "managed accounts", Blue, Modifier.weight(1f))
            MetricCard("Days left", bundle.optString("days_left", "—"), "in billing period", Amber, Modifier.weight(1f))
        }
        SectionHeader("Quick access", "Open a management section")
        QuickAction("Manage devices", "View clients, usage and access", Icons.Filled.Devices) { onNavigate(AppScreen.Devices) }
        QuickAction("Manage users", "Quotas, blocks and top-ups", Icons.Filled.People) { onNavigate(AppScreen.Users) }
        if (busy) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) }
    }
}

@Composable
private fun LiveTrafficCard(metrics: LiveTrafficMetrics) {
    var lanSelected by remember { mutableStateOf(false) }
    val shown = if (lanSelected) metrics.copy(
        downloadMbps = metrics.lanDownloadMbps,
        uploadMbps = metrics.lanUploadMbps,
        topConsumerUserName = metrics.lanTopConsumerUserName,
        topConsumerDeviceName = metrics.lanTopConsumerDeviceName,
        topConsumerIp = metrics.lanTopConsumerIp,
        topConsumerDownloadMbps = metrics.lanTopConsumerDownloadMbps,
        topConsumerUploadMbps = metrics.lanTopConsumerUploadMbps,
        topConsumerSharePercent = metrics.lanTopConsumerSharePercent,
        activeAppName = uiText("Local network traffic"),
        activeAppCategory = uiText("LAN device traffic"),
        activeAppIcon = "activity",
        activeAppColorHex = "#64748B",
        activeAppDomain = uiText("Local network traffic"),
        activeAppRecentDomains = emptyList()
    ) else metrics

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(11.dp), color = IconSurface, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Speed, contentDescription = null, tint = Mint, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(uiText("Real-Time Bandwidth Monitor"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(uiText(if (lanSelected) "LAN managed devices" else "All managed devices"), color = Muted, fontSize = 10.sp)
                }
                Surface(color = OnlineSurface, shape = RoundedCornerShape(8.dp)) {
                    Row(
                        Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(Modifier.size(6.dp).background(Mint, CircleShape))
                        Text(uiText("LIVE"), color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            InterfaceScopeSwitch(isLan = lanSelected, onScopeChange = { lanSelected = it })

            // Match the web dashboard's "Top consumer right now" information hierarchy.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = AppSurfaceAlt)
            ) {
                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(Mint, CircleShape))
                        Spacer(Modifier.width(7.dp))
                        Text(uiText("TOP CONSUMER RIGHT NOW"), color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        shown.topConsumerDeviceName,
                        color = Ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        buildString {
                            append(shown.topConsumerUserName)
                            if (shown.topConsumerIp.isNotBlank()) append(" · ").append(shown.topConsumerIp)
                        },
                        color = Muted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LiveAppActivityTile(
                        appName = shown.activeAppName,
                        category = shown.activeAppCategory,
                        icon = shown.activeAppIcon,
                        colorHex = shown.activeAppColorHex,
                        domain = shown.activeAppDomain,
                        recentDomains = shown.activeAppRecentDomains
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(
                            Modifier.weight(1f).background(AppSurface, RoundedCornerShape(11.dp)).padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = Mint, modifier = Modifier.size(13.dp))
                                Text(uiText("DOWNLOAD"), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(ltrText("${shown.topConsumerDownloadMbps.fmtMbps()} Mbps"), color = Mint, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Column(
                            Modifier.weight(1f).background(AppSurface, RoundedCornerShape(11.dp)).padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = Blue, modifier = Modifier.size(13.dp))
                                Text(uiText("UPLOAD"), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(ltrText("${shown.topConsumerUploadMbps.fmtMbps()} Mbps"), color = Blue, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Column(
                            Modifier.weight(1f).background(AppSurface, RoundedCornerShape(11.dp)).padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(uiText("SHARE"), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                            Text(ltrText(String.format(java.util.Locale.US, "%.1f%%", shown.topConsumerSharePercent)),
                                color = Ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f).background(AppSurfaceAlt, RoundedCornerShape(14.dp)).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = Mint, modifier = Modifier.size(14.dp))
                        Text(uiText("DOWNLOAD"), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(ltrText("${shown.downloadMbps.fmtMbps()} Mbps"), color = Mint, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Column(Modifier.weight(1f).background(AppSurfaceAlt, RoundedCornerShape(14.dp)).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = Blue, modifier = Modifier.size(14.dp))
                        Text(uiText("UPLOAD"), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(ltrText("${shown.uploadMbps.fmtMbps()} Mbps"), color = Blue, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Text(uiText("Speed values use the server's latest measured counter sample."),
                color = Muted,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun LiveAppActivityTile(
    appName: String, category: String, icon: String, colorHex: String,
    domain: String, recentDomains: List<String>
) {
    val brandColor = runCatching { Color(android.graphics.Color.parseColor(colorHex)) }.getOrDefault(Mint)
    val domainLine = recentDomains.take(3).joinToString(" · ")
        .ifBlank { domain.ifBlank { "Waiting for a recent domain" } }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface)
    ) {
        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LiveServiceIcon(icon = icon, name = appName, brandColor = brandColor, domain = domain, recentDomains = recentDomains)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(uiText("CURRENT ACTIVITY"), color = brandColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text(appName, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(category, color = Muted, fontSize = 10.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
                Text(domainLine, color = Muted, fontSize = 9.sp, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
            }
            Surface(color = brandColor.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                Row(Modifier.padding(horizontal = 7.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(5.dp).background(brandColor, CircleShape))
                    Text(uiText("LIVE"), color = brandColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LiveServiceIcon(
    icon: String,
    name: String,
    brandColor: Color,
    domain: String,
    recentDomains: List<String>
) {
    val context = LocalContext.current
    val brand = resolveServiceIconName(icon, name, listOf(domain) + recentDomains)
    val color = when (brand) {
        "openai" -> Color(0xFF10A37F)
        "google", "microsoft", "chrome" -> Color.White
        "capcut" -> Color(0xFF121212)
        "instagram" -> Color(0xFF833AB4)
        "facebook" -> Color(0xFF1877F2)
        "tiktok" -> Color(0xFF111111)
        "whatsapp" -> Color(0xFF128C7E)
        "snapchat" -> Color(0xFFFFFC00)
        "spotify" -> Color(0xFF1DB954)
        "youtube" -> Color(0xFFFF0033)
        "netflix", "github", "apple", "steam", "epicgames" -> Color(0xFF171717)
        "discord" -> Color(0xFF5865F2)
        "telegram" -> Color(0xFF229ED9)
        "twitch" -> Color(0xFF9146FF)
        "amazon" -> Color(0xFF232F3E)
        "cloudflare" -> Color(0xFFF48120)
        "reddit" -> Color(0xFFFF4500)
        "pinterest" -> Color(0xFFBD081C)
        "roblox" -> Color(0xFF171717)
        "playstation" -> Color(0xFF003791)
        "twitter" -> Color(0xFF1DA1F2)
        "zoom" -> Color(0xFF2D8CFF)
        "linkedin" -> Color(0xFF0A66C2)
        "others" -> Color(0xFF64748B)
        else -> brandColor
    }
    val iconRes = remember(brand, context) {
        context.resources.getIdentifier("ic_brand_$brand", "drawable", context.packageName)
    }
    val tileShape = RoundedCornerShape(13.dp)
    val tileModifier = Modifier.size(48.dp).clip(tileShape).then(
        if (brand == "instagram") {
            Modifier.background(
                Brush.linearGradient(
                    listOf(Color(0xFFFEDA75), Color(0xFFFA7E1E), Color(0xFFD62976), Color(0xFF962FBF), Color(0xFF4F5BD5))
                ),
                tileShape
            )
        } else {
            Modifier.background(color, tileShape)
        }
    )

    Box(tileModifier, contentAlignment = Alignment.Center) {
        if (iconRes != 0) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = "$name logo",
                modifier = Modifier.size(29.dp).padding(1.dp),
                contentScale = ContentScale.Fit,
                colorFilter = if (brand == "snapchat") androidx.compose.ui.graphics.ColorFilter.tint(Color(0xFF141414)) else null
            )
        } else {
            val initials = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                .take(2).map { it.first().uppercase() }.joinToString("").ifBlank { "•" }
            Text(initials, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun DailyUsageCard(todayUsageGb: Double, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Mint.copy(alpha = .13f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = Mint, modifier = Modifier.size(23.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(uiText("Today's total usage"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(uiText("Tap to view the last 30 days"), color = Muted, fontSize = 11.sp)
            }
            Text(ltrText("${todayUsageGb.fmt()} GB"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 21.sp, maxLines = 1)
        }
    }
}


@Composable
private fun InterfaceScopeSwitch(isLan: Boolean, onScopeChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(AppSurfaceAlt, RoundedCornerShape(11.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        listOf(false, true).forEach { lan ->
            val selected = isLan == lan
            Surface(
                modifier = Modifier.weight(1f).clickable { onScopeChange(lan) },
                shape = RoundedCornerShape(8.dp),
                color = if (selected) IconSurface else Color.Transparent
            ) {
                Box(Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Text(
                        uiText(if (lan) "LAN" else "WAN"),
                        color = if (selected) Ink else Muted,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyUsageHistoryScreen(
    dailyItems: List<JSONObject>,
    isLan: Boolean,
    onScopeChange: (Boolean) -> Unit,
    loading: Boolean,
    selectedDate: String?,
    userDetails: List<JSONObject>,
    detailsLoading: Boolean,
    detailsError: String?,
    onSelectDate: (String) -> Unit,
    onDismissDetails: () -> Unit
) {
    val total30 = dailyItems.sumOf { it.dailyUsageGb() }
    val highest = dailyItems.maxOfOrNull { it.dailyUsageGb() }?.coerceAtLeast(0.01) ?: 0.01
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp)) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = HeroSurface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(uiText("Last 30 days"), color = Color(0xFFB8C5E2), fontSize = 13.sp)
                Text(ltrText("${total30.fmt()} GB"), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(uiText(if (isLan) "Total local traffic across all managed devices" else "Total traffic across all managed devices"), color = Color(0xFFB8C5E2), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        InterfaceScopeSwitch(isLan = isLan, onScopeChange = onScopeChange)
        Spacer(Modifier.height(10.dp))
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(uiText("Daily usage"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                if (dailyItems.isEmpty() && loading) {
                    Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else if (dailyItems.isEmpty()) {
                    Text(uiText("No history is available yet. Check the server connection and try again."), color = Muted, fontSize = 12.sp)
                } else {
                    Row(Modifier.fillMaxWidth().height(118.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
                        dailyItems.forEach { item ->
                            val value = item.dailyUsageGb()
                            val date = item.optString("date", "")
                            val barHeight = if (value <= 0.0) 2.dp else (8f + 92f * (value / highest).toFloat()).dp
                            Box(
                                Modifier.weight(1f).fillMaxHeight().clickable { if (date.isNotBlank()) onSelectDate(date) },
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    Modifier.fillMaxWidth(0.72f).height(barHeight)
                                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                        .background(if (value == 0.0) AppTrack else Mint)
                                )
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(dailyItems.firstOrNull()?.optString("date", "")?.let(::shortUsageDate).orEmpty(), color = Muted, fontSize = 9.sp)
                        Text(dailyItems.getOrNull(dailyItems.size / 2)?.optString("date", "")?.let(::shortUsageDate).orEmpty(), color = Muted, fontSize = 9.sp)
                        Text(dailyItems.lastOrNull()?.optString("date", "")?.let(::shortUsageDate).orEmpty(), color = Muted, fontSize = 9.sp)
                    }
                    Text(uiText("Tap a bar or date to see usage by user"), color = Muted, fontSize = 10.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(uiText("DAY BY DAY"), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(uiText(if (isLan) "Local network download + upload · Tap a day" else "Download + upload · Tap a day"), color = Muted, fontSize = 10.sp)
        }
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
            dailyItems.asReversed().forEach { item ->
                val date = item.optString("date", "")
                val down = item.optDouble("download_gb", 0.0)
                val up = item.optDouble("upload_gb", 0.0)
                val total = item.dailyUsageGb()
                Card(
                    Modifier.fillMaxWidth().clickable { if (date.isNotBlank()) onSelectDate(date) },
                    shape = RoundedCornerShape(13.dp),
                    colors = CardDefaults.cardColors(containerColor = AppSurface)
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(ltrText(shortUsageDate(date)), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = Mint, modifier = Modifier.size(13.dp))
                                    Text(ltrText("${down.fmt()} GB"), color = Muted, fontSize = 10.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = Blue, modifier = Modifier.size(13.dp))
                                    Text(ltrText("${up.fmt()} GB"), color = Muted, fontSize = 10.sp)
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(ltrText("${total.fmt()} GB"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Icon(Icons.Filled.People, contentDescription = "View user breakdown", tint = Muted, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }

    selectedDate?.let { date ->
        AlertDialog(
            onDismissRequest = onDismissDetails,
            title = { Text(if (appArabicLanguageState.value) "الاستهلاك حسب المستخدم · " + ltrText(shortUsageDate(date)) else "Usage by user · " + ltrText(shortUsageDate(date)), color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(uiText(if (isLan) "Each user's local network download, upload and total for this day." else "Each user's download, upload and total for this day."), color = Muted, fontSize = 12.sp)
                    when {
                        detailsLoading -> Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        detailsError != null -> Text(detailsError, color = Danger, fontSize = 13.sp)
                        userDetails.isEmpty() -> Text(uiText("No user-level usage was recorded for this day."), color = Muted, fontSize = 13.sp)
                        else -> userDetails.sortedByDescending { it.optDouble("total_gb", 0.0) }.forEach { user ->
                            val name = user.optString("user_name").ifBlank { user.optString("name").ifBlank { "Unknown user" } }
                            val down = user.optDouble("download_gb", 0.0).coerceAtLeast(0.0)
                            val up = user.optDouble("upload_gb", 0.0).coerceAtLeast(0.0)
                            val total = user.dailyUsageGb()
                            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = AppSurfaceAlt)) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.People, contentDescription = null, tint = Blue, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(7.dp))
                                        Text(name, modifier = Modifier.weight(1f), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        Text(uiText("${total.fmt()} GB"), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Filled.ArrowDownward, contentDescription = "Download", tint = Mint, modifier = Modifier.size(14.dp))
                                            Text(uiText("${down.fmt()} GB"), color = Muted, fontSize = 12.sp)
                                        }
                                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Filled.ArrowUpward, contentDescription = "Upload", tint = Blue, modifier = Modifier.size(14.dp))
                                            Text(uiText("${up.fmt()} GB"), color = Muted, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissDetails) { Text(uiText("Close")) }
            },
            containerColor = AppSurface
        )
    }
}

private fun shortUsageDate(date: String): String {
    if (date.length < 10) return date
    val month = date.substring(5, 7)
    val day = date.substring(8, 10)
    return "$month/$day"
}

@Composable
private fun DevicesScreen(devices: List<JSONObject>, users: List<JSONObject>, busy: Boolean, onAction: (String, Boolean, suspend () -> Unit) -> Unit, onOpenDeviceSettings: (Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    var topUpDevice by remember { mutableStateOf<JSONObject?>(null) }
    var addDevice by remember { mutableStateOf(false) }
    var removeDevice by remember { mutableStateOf<JSONObject?>(null) }
    val filtered = remember(devices, query) {
        devices.filter {
            val haystack = listOf("name", "mac", "ip", "vendor", "user_name").joinToString(" ") { key -> it.optString(key, "") }
            haystack.contains(query, ignoreCase = true)
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(query, { query = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Search devices")) }, singleLine = true)
            IconButton(onClick = { addDevice = true }) { Icon(Icons.Filled.Add, contentDescription = "Add device", tint = Blue) }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (appArabicLanguageState.value) ltrText(filtered.size.toString()) + " أجهزة" else "${filtered.size} devices", color = Muted, fontSize = 12.sp)
            if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
            items(filtered, key = { it.optInt("id") }, contentType = { "device" }) { device ->
                DeviceCard(
                    device = device,
                    onBlock = { block -> onAction(if (block) "Device access blocked." else "Device admin block cleared.", true) { apiPatchCompat("/api/devices/${device.optInt("id")}", JSONObject().put("block", block)) } },
                    onTopUp = { topUpDevice = device },
                    onRemove = { removeDevice = device },
                    onOpenSettings = { onOpenDeviceSettings(device.optInt("id")) }
                )
            }
            if (filtered.isEmpty()) item { EmptyState("No devices found", "Try a different search or refresh the dashboard.") }
        }
    }
    if (addDevice) AddDeviceDialog(onDismiss = { addDevice = false }) { name, mac ->
        onAction("Device created.", true) { apiPostCompat("/api/devices", JSONObject().put("name", name).put("mac", mac).put("quota_mode", "auto")) }
        addDevice = false
    }
    topUpDevice?.let { device ->
        TopUpDialog(title = "Top up ${device.optString("name", "device")}", onDismiss = { topUpDevice = null }) { amount ->
            val id = device.optInt("id")
            onAction("Device quota topped up.", true) { apiPostCompat("/api/devices/$id/topup", JSONObject().put("extra_gb", amount)) }
            topUpDevice = null
        }
    }
    removeDevice?.let { device ->
        ConfirmDialog("Remove device?", "Removing this device permanently blacklists its MAC address until it is removed from the server deny list.", onDismiss = { removeDevice = null }) {
            val id = device.optInt("id")
            onAction("Device removed and MAC blacklisted.", true) { apiDeleteCompat("/api/devices/$id") }
            removeDevice = null
        }
    }
}

@Composable
private fun QuotaProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = Blue,
    trackColor: Color = AppTrack
) {
    val safeProgress = progress.coerceIn(0f, 1f)
    androidx.compose.foundation.Canvas(modifier = modifier.clip(RoundedCornerShape(percent = 50))) {
        val barRadius = androidx.compose.ui.geometry.CornerRadius(
            x = size.height / 2f,
            y = size.height / 2f
        )
        drawRoundRect(color = trackColor, cornerRadius = barRadius)
        val fillWidth = size.width * safeProgress
        if (fillWidth > 0f) {
            drawRoundRect(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset.Zero,
                size = androidx.compose.ui.geometry.Size(fillWidth, size.height),
                cornerRadius = barRadius
            )
        }
    }
}

@Composable
private fun DeviceCard(device: JSONObject, onBlock: (Boolean) -> Unit, onTopUp: () -> Unit, onRemove: () -> Unit, onOpenSettings: () -> Unit) {
    val name = device.optString("name").ifBlank { device.optString("vendor").ifBlank { "Unnamed device" } }
    val online = device.optBoolean("connected", false)
    val adminBlocked = device.optString("block_state") == "admin_off"
    val used = device.optDouble("device_used_gb", 0.0)
    val allowance = device.optDouble("allowance_gb", 0.0)
    val percent = if (allowance > 0) (used / allowance).toFloat().coerceIn(0f, 1f) else 0f
    Card(
        Modifier.fillMaxWidth()
            .clickable(onClick = onOpenSettings)
            .border(1.dp, AppDivider.copy(alpha = .62f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Surface(shape = RoundedCornerShape(12.dp), color = if (online) OnlineSurface else AppSurfaceAlt, modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.Devices, null, tint = if (online) Mint else Muted) }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink, maxLines = 1)
                    Text(ltrText(device.optString("ip").ifBlank { uiText("No current IP") }), color = Muted, fontSize = 12.sp)
                    Text(device.optString("mac"), color = Muted, fontSize = 11.sp)
                    Text(uiText("Tap card to edit settings"), color = Blue, fontSize = 10.sp)
                }
                StatusPill(if (online) "ONLINE" else "OFFLINE", if (online) Mint else Muted)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(ltrText("${used.fmt()} GB") + " " + (if (appArabicLanguageState.value) "مستخدمة" else "used"), fontSize = 12.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(if (allowance > 0) ltrText("${allowance.fmt()} GB") + " " + uiText("quota") else uiText("No quota limit"), fontSize = 12.sp, color = Muted)
            }
            QuotaProgressBar(percent, modifier = Modifier.fillMaxWidth().height(5.dp), color = if (percent > .9f) Danger else Blue, trackColor = AppTrack)
            val state = device.optString("block_state")
            if (state.isNotBlank() && state != "ok" && state != "admin_off") Text(if (appArabicLanguageState.value) "الحالة: " + uiText(state.replace('_', ' ').uppercase()) else "Status: " + state.replace('_', ' ').uppercase(), color = Amber, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onTopUp, modifier = Modifier.weight(1f)) { Text(uiText("Top up")) }
                Button(
                    onClick = { onBlock(!adminBlocked) },
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = if (adminBlocked) Mint else Color(0xFFDC2626),
                        contentColor = if (adminBlocked) Color(0xFF0B1120) else Color.White,
                        disabledContainerColor = AppButtonSurface,
                        disabledContentColor = Muted
                    )
                ) { Text(uiText(if (adminBlocked) "Unblock" else "Block")) }
                IconButton(onClick = onRemove) { Icon(Icons.Filled.Delete, contentDescription = "Remove device", tint = Danger) }
            }
        }
    }
}

@Composable
private fun DeviceSettingsScreen(
    device: JSONObject,
    users: List<JSONObject>,
    busy: Boolean,
    onAction: (String, Boolean, suspend () -> Unit) -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    val deviceId = device.optInt("id")
    val gateway = device.optBoolean("gateway", false)
    var name by remember(deviceId) { mutableStateOf(device.optString("name").ifBlank { device.optString("vendor") }) }
    var ownerId by remember(deviceId) { mutableStateOf(device.optInt("user_id", 0)) }
    var ownerMenuExpanded by remember(deviceId) { mutableStateOf(false) }
    var bypassQuota by remember(deviceId) { mutableStateOf(device.optBoolean("bypass", false)) }
    var vpnBypass by remember(deviceId) { mutableStateOf(device.optBoolean("vpn_bypass", false)) }
    var adminBlocked by remember(deviceId) { mutableStateOf(device.optString("block_state") == "admin_off") }
    var downLimit by remember(deviceId) { mutableStateOf(device.optDouble("limit_down_mbps", 0.0).toEditable()) }
    var upLimit by remember(deviceId) { mutableStateOf(device.optDouble("limit_up_mbps", 0.0).toEditable()) }
    var dnsServer by remember(deviceId) { mutableStateOf(device.optString("dns_server", "")) }
    val parsedDown = downLimit.toDoubleOrNull()
    val parsedUp = upLimit.toDoubleOrNull()
    val currentOwner = users.firstOrNull { it.optInt("id") == ownerId }
    val used = device.optDouble("device_used_gb", 0.0)
    val valid = name.isNotBlank() && parsedDown != null && parsedDown >= 0 && parsedUp != null && parsedUp >= 0 && (gateway || ownerId > 0)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = IconSurface, modifier = Modifier.size(50.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.Devices, null, tint = Blue, modifier = Modifier.size(25.dp)) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name.ifBlank { "Unnamed device" }, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text((if (appArabicLanguageState.value) "الجهاز #" else "Device #") + ltrText(deviceId.toString()) + " · " + uiText(if (device.optBoolean("connected")) "ONLINE" else "OFFLINE"), color = Muted, fontSize = 12.sp)
                    }
                    StatusPill(if (device.optBoolean("connected")) "ONLINE" else "OFFLINE", if (device.optBoolean("connected")) Mint else Muted)
                }
                HorizontalDivider(color = AppDivider)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text(uiText("IP address"), color = Muted, fontSize = 11.sp); Text(device.optString("ip").ifBlank { "Not available" }, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                    Column(horizontalAlignment = Alignment.End) { Text(uiText("MAC address"), color = Muted, fontSize = 11.sp); Text(device.optString("mac", "—"), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                }
                Text(ltrText("${used.fmt()} GB") + " " + uiText("GB used by this device"), color = Muted, fontSize = 12.sp)
            }
        }

        SettingsCard("Device identity", "Rename this device or assign it to a different user. Device-level settings remain separate from user settings.") {
            OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Device name")) }, singleLine = true, enabled = !busy)
            if (!gateway) {
                Box {
                    OutlinedButton(onClick = { ownerMenuExpanded = true }, modifier = Modifier.fillMaxWidth(), enabled = !busy) {
                        Text((if (appArabicLanguageState.value) "المستخدم المعيّن: " else "Assigned user: ") + (currentOwner?.optString("name") ?: "User #$ownerId"), modifier = Modifier.weight(1f))
                        Text(uiText("▾"))
                    }
                    DropdownMenu(expanded = ownerMenuExpanded, onDismissRequest = { ownerMenuExpanded = false }) {
                        users.forEach { user ->
                            DropdownMenuItem(
                                text = { Text(user.optString("name").ifBlank { "User #${user.optInt("id")}" }) },
                                onClick = { ownerId = user.optInt("id"); ownerMenuExpanded = false }
                            )
                        }
                    }
                }
                Text(uiText("Changing the assigned user moves this device and makes it inherit the new user's quota policy."), color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
            } else {
                Text(uiText("This is the gateway device. The server does not allow it to be reassigned."), color = Amber, fontSize = 12.sp)
            }
        }

        SettingsCard("Access controls", "These switches apply to this device only.") {
            SwitchRow("Manual admin block", "Disconnect internet access for this device.", adminBlocked, { adminBlocked = it })
            HorizontalDivider(color = AppDivider)
            SwitchRow("Bypass quota block", "Prevent quota-based blocking for this device only.", bypassQuota, { bypassQuota = it })
            HorizontalDivider(color = AppDivider)
            SwitchRow("Bypass shared VPN", "Route this device directly instead of through the shared VPN.", vpnBypass, { vpnBypass = it })
        }

        SettingsCard("Device speed limits", "Limits are independent of the owning user's aggregate speed policy. Set 0 for unlimited.") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(downLimit, { downLimit = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Download (Mbps)")) }, singleLine = true, enabled = !busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(upLimit, { upLimit = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Upload (Mbps)")) }, singleLine = true, enabled = !busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        }

        SettingsCard("Device DNS", "Optional DNS override. Leave blank to inherit the default or the assigned user's DNS.") {
            OutlinedTextField(dnsServer, { dnsServer = it }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Upstream DNS server")) }, placeholder = { Text(uiText("e.g. 1.1.1.1")) }, singleLine = true, enabled = !busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
        }

        Button(
            onClick = {
                val body = JSONObject()
                    .put("name", name.trim())
                    .put("block", adminBlocked)
                    .put("bypass", bypassQuota)
                    .put("vpn_bypass", vpnBypass)
                    .put("limit_down_mbps", parsedDown)
                    .put("limit_up_mbps", parsedUp)
                if (!gateway) body.put("user_id", ownerId)
                onAction("Device settings saved.", true) {
                    apiPatchCompat("/api/devices/$deviceId", body)
                    apiPatchCompat("/api/devices/$deviceId/dns", JSONObject().put("dns_server", dnsServer.trim()))
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = !busy && valid,
            shape = RoundedCornerShape(14.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            else Text(uiText("Save device settings"), fontWeight = FontWeight.SemiBold)
        }
        OutlinedButton(onClick = { onNavigate(AppScreen.Devices) }, modifier = Modifier.fillMaxWidth().height(46.dp), enabled = !busy, shape = RoundedCornerShape(14.dp)) {
            Text(uiText("Back to devices"))
        }
    }
}

@Composable
private fun UsersScreen(
    users: List<JSONObject>,
    portalAccounts: List<JSONObject>,
    liveUserMetrics: Map<Int, LiveUserMetrics>,
    busy: Boolean,
    onAction: (String, Boolean, suspend () -> Unit) -> Unit,
    onOpenUserSettings: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var topUpUser by remember { mutableStateOf<JSONObject?>(null) }
    var resetRescueAccount by remember { mutableStateOf<JSONObject?>(null) }
    var addUser by remember { mutableStateOf(false) }
    val filtered = remember(users, query) {
        users.filter { it.optString("name", "").contains(query, true) || it.optInt("id").toString().contains(query) }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(query, { query = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Search users")) }, singleLine = true)
            IconButton(onClick = { addUser = true }) { Icon(Icons.Filled.Add, contentDescription = "Add user", tint = Blue) }
        }
        Text(if (appArabicLanguageState.value) ltrText(filtered.size.toString()) + " مستخدمون" else "${filtered.size} users", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
            items(filtered, key = { it.optInt("id") }, contentType = { "user" }) { user ->
                val linkedPortalAccount = portalAccounts.firstOrNull { it.optInt("user_id") == user.optInt("id") }
                UserCard(user, liveUserMetrics[user.optInt("id")], linkedPortalAccount, onResetRescue = {
                    if (linkedPortalAccount != null) resetRescueAccount = linkedPortalAccount
                }, onBlock = { block ->
                    val id = user.optInt("id")
                    onAction(if (block) "User access blocked." else "User admin block cleared.", true) { apiPatchCompat("/api/users/$id", JSONObject().put("block", block)) }
                }, onTopUp = { topUpUser = user }, onOpenSettings = { onOpenUserSettings(user.optInt("id")) })
            }
            if (filtered.isEmpty()) item { EmptyState("No users found", "Try a different search or refresh the dashboard.") }
        }
    }
    topUpUser?.let { user ->
        TopUpDialog("Top up ${user.optString("name", "user")}", { topUpUser = null }) { amount ->
            val id = user.optInt("id")
            onAction("User quota topped up.", true) { apiPostCompat("/api/users/$id/topup", JSONObject().put("extra_gb", amount)) }
            topUpUser = null
        }
    }
    if (addUser) AddUserDialog(onDismiss = { addUser = false }) { name ->
        onAction("User created.", true) { apiPostCompat("/api/users", JSONObject().put("name", name).put("quota_mode", "auto")) }
        addUser = false
    }
    resetRescueAccount?.let { account ->
        AlertDialog(
            onDismissRequest = { resetRescueAccount = null },
            title = { Text(uiText("Reset emergency-data request?")) },
            text = {
                Text(if (appArabicLanguageState.value)
                    "إعادة تعيين أهلية البيانات الطارئة للمستخدم " + account.optString("username") + "؟ لن تتم إضافة أو إزالة بيانات الآن. يمكن للمستخدم طلب حصة طارئة أخرى فقط بعد نفاد حصته الحالية."
                else
                    "Reset emergency-data eligibility for " + account.optString("username") + "? This does not add or remove data. The user can request another grant only after their current allowance is exhausted."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val accountId = account.optInt("id")
                    val username = account.optString("username")
                    resetRescueAccount = null
                    onAction("Emergency-data eligibility reset for $username.", true) {
                        apiPostCompat("/api/portal/accounts/$accountId/reset-rescue", JSONObject())
                    }
                }) { Text(uiText("Reset rescue"), color = Color(0xFFDC2626)) }
            },
            dismissButton = {
                TextButton(onClick = { resetRescueAccount = null }) { Text(uiText("Cancel")) }
            }
        )
    }
}

@Composable
private fun UserCard(
    user: JSONObject,
    liveMetrics: LiveUserMetrics?,
    portalAccount: JSONObject?,
    onResetRescue: () -> Unit,
    onBlock: (Boolean) -> Unit,
    onTopUp: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val name = user.optString("name").ifBlank { "Unnamed user" }
    val allowance = user.optDouble("allowance_gb", 0.0)
    val used = liveMetrics?.usedGb ?: user.optDouble("used_gb", 0.0)
    val progress = if (allowance > 0) (used / allowance).toFloat().coerceIn(0f, 1f) else 0f
    val adminBlocked = user.optString("block_state") == "admin_off"
    val linkedDevices = user.optJSONArray("devices").toObjectList()
    val onlineDevices = linkedDevices.count { it.optBoolean("connected", false) }
    Card(
        Modifier.fillMaxWidth().border(1.dp, AppDivider.copy(alpha = .62f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = IconSurface, modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.People, null, tint = Blue) }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            name,
                            modifier = Modifier.weight(1f).clickable(onClick = onOpenSettings),
                            fontWeight = FontWeight.Bold,
                            color = Blue,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (user.optBoolean("today_throttled", false)) StatusPill("THROTTLED", ThrottleRed)
                    }
                    Text(if (appArabicLanguageState.value)
                        "المستخدم #" + ltrText(user.optInt("id").toString()) + " · " + ltrText(user.optInt("devicesCount", user.optJSONArray("devices")?.length() ?: 0).toString()) + " أجهزة · اضغط على الاسم للإعدادات"
                    else
                        "User #" + user.optInt("id") + " · " + user.optInt("devicesCount", user.optJSONArray("devices")?.length() ?: 0) + " devices · Tap name for settings",
                    color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (user.optBoolean("protected", false)) StatusPill("SYSTEM", Blue)
                else if (user.optBoolean("guest", false)) StatusPill("GUEST", Amber)
            }
            if (linkedDevices.isNotEmpty()) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(AppSurfaceAlt.copy(alpha = 0.72f)).padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(uiText(if (appArabicLanguageState.value) "حالة الأجهزة" else "DEVICE STATUS"), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        Spacer(Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(20.dp), color = if (onlineDevices > 0) OnlineSurface else AppTrack) {
                            Text(
                                if (appArabicLanguageState.value) "$onlineDevices / ${linkedDevices.size} متصل" else "$onlineDevices / ${linkedDevices.size} online",
                                Modifier.padding(horizontal = 9.dp, vertical = 4.dp), color = if (onlineDevices > 0) Mint else Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    linkedDevices.forEach { device ->
                        val isOnline = device.optBoolean("connected", false)
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onOpenSettings() }.padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(if (isOnline) OnlineSurface else AppTrack), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Devices, contentDescription = null, tint = if (isOnline) Mint else Muted, modifier = Modifier.size(16.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(device.optString("name").ifBlank { device.optString("vendor").ifBlank { if (appArabicLanguageState.value) "جهاز" else "Unnamed device" } }, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(ltrText(device.optString("ip").ifBlank { if (appArabicLanguageState.value) "لا يوجد IP" else "No current IP" }), color = Muted, fontSize = 9.sp, maxLines = 1)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(if (isOnline) Color(0xFF22C55E) else Muted))
                                Text(uiText(if (isOnline) "ONLINE" else "OFFLINE"), color = if (isOnline) Color(0xFF22C55E) else Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(ltrText("${used.fmt()} GB") + " " + (if (appArabicLanguageState.value) "مستخدمة" else "used"), fontSize = 12.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(if (allowance > 0) ltrText("${allowance.fmt()} GB") + " " + uiText("quota") else uiText(if (user.optBoolean("exempt_quota")) "Quota exempt" else "Auto quota"), fontSize = 12.sp, color = Muted)
            }
            if (liveMetrics != null) {
                // Use native Material icons rather than Unicode arrows: some fonts/encodings
                // rendered the old glyphs as stray characters (for example "ij").
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Download speed", tint = Mint, modifier = Modifier.size(15.dp))
                        Text(ltrText(liveMetrics.downloadMbps.fmtMbps()), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Text(uiText("Mbps"), color = Muted, fontSize = 9.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Upload speed", tint = Blue, modifier = Modifier.size(15.dp))
                        Text(ltrText(liveMetrics.uploadMbps.fmtMbps()), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Text(uiText("Mbps"), color = Muted, fontSize = 9.sp)
                    }
                }
            }
            QuotaProgressBar(progress, modifier = Modifier.fillMaxWidth().height(5.dp), color = if (progress > .9f) Danger else Blue, trackColor = AppTrack)
            if (user.optBoolean("blocked", false)) Text(uiText(if (user.optBoolean("quota_blocked", false)) "Quota limit reached" else "Access is blocked"), color = Amber, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onTopUp, modifier = Modifier.weight(1f), enabled = !user.optBoolean("protected", false)) { Text(uiText("Top up")) }
                Button(
                    onClick = { onBlock(!adminBlocked) },
                    modifier = Modifier.weight(1f),
                    enabled = !user.optBoolean("protected", false),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = if (adminBlocked) Mint else Color(0xFFDC2626),
                        contentColor = if (adminBlocked) Color(0xFF0B1120) else Color.White,
                        disabledContainerColor = AppButtonSurface,
                        disabledContentColor = Muted
                    )
                ) { Text(uiText(if (adminBlocked) "Unblock" else "Block")) }
            }
            if (portalAccount != null) {
                OutlinedButton(
                    onClick = onResetRescue,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !user.optBoolean("protected", false)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(uiText("Reset rescue"))
                }
            }
        }
    }
}

@Composable
private fun UserSettingsScreen(
    user: JSONObject,
    busy: Boolean,
    onAction: (String, Boolean, suspend () -> Unit) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onOpenDeviceSettings: (Int) -> Unit
) {
    val userId = user.optInt("id")
    var name by remember(userId) { mutableStateOf(user.optString("name")) }
    var quotaMode by remember(userId) { mutableStateOf(user.optString("quota_mode", "auto").ifBlank { "auto" }) }
    var fixedGb by remember(userId) { mutableStateOf(user.optDouble("fixed_gb", 10.0).toEditable()) }
    var limitDown by remember(userId) { mutableStateOf(user.optDouble("limit_down_mbps", 0.0).toEditable()) }
    var limitUp by remember(userId) { mutableStateOf(user.optDouble("limit_up_mbps", 0.0).toEditable()) }
    var historyDays by remember(userId) { mutableStateOf(if (user.isNull("history_days")) "" else user.optInt("history_days").toString()) }
    var dnsServer by remember(userId) { mutableStateOf(user.optString("dns_server", "")) }
    var exemptQuota by remember(userId) { mutableStateOf(user.optBoolean("exempt_quota", false)) }
    var vpnBypass by remember(userId) { mutableStateOf(user.optBoolean("vpn_bypass", false)) }
    var throttleEnabled by remember(userId) { mutableStateOf(user.optBoolean("daily_throttle_enabled", false)) }
    var dailyLimit by remember(userId) { mutableStateOf(user.optDouble("daily_throttle_limit_gb", 5.0).toEditable()) }
    var throttleDown by remember(userId) { mutableStateOf(user.optDouble("throttle_download_speed_mbps", 10.0).toEditable()) }
    var throttleUp by remember(userId) { mutableStateOf(user.optDouble("throttle_upload_speed_mbps", 2.0).toEditable()) }
    val devices = user.optJSONArray("devices").toObjectList()
    val used = user.optDouble("used_gb", 0.0)
    val allowance = user.optDouble("allowance_gb", 0.0)
    val todayUsed = user.optDouble("today_usage_gb", 0.0)
    val quotaPercent = if (allowance > 0) (used / allowance).toFloat().coerceIn(0f, 1f) else 0f
    val parsedFixed = fixedGb.trim().toDoubleOrNull()
    val parsedDown = limitDown.trim().toDoubleOrNull()
    val parsedUp = limitUp.trim().toDoubleOrNull()
    val parsedDailyLimit = dailyLimit.trim().toDoubleOrNull()
    val parsedThrottleDown = throttleDown.trim().toDoubleOrNull()
    val parsedThrottleUp = throttleUp.trim().toDoubleOrNull()
    val parsedHistory = historyDays.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
    val inputsValid = name.isNotBlank() &&
        (quotaMode != "fixed" || (parsedFixed != null && parsedFixed > 0)) &&
        parsedDown != null && parsedDown >= 0 && parsedUp != null && parsedUp >= 0 &&
        (historyDays.isBlank() || (parsedHistory != null && parsedHistory in 0..365)) &&
        parsedDailyLimit != null && parsedDailyLimit >= 0 &&
        parsedThrottleDown != null && parsedThrottleDown >= 0 &&
        parsedThrottleUp != null && parsedThrottleUp >= 0

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = IconSurface, modifier = Modifier.size(48.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.People, null, tint = Blue, modifier = Modifier.size(25.dp)) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name.ifBlank { "Unnamed user" }, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text(uiText("User #$userId · ${devices.size} device(s)"), fontSize = 12.sp, color = Muted)
                    }
                    if (user.optBoolean("protected", false)) StatusPill("SYSTEM", Blue)
                    else if (user.optBoolean("guest", false)) StatusPill("GUEST", Amber)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(ltrText("${used.fmt()} GB") + " " + (if (appArabicLanguageState.value) "مستخدمة" else "used"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Text(if (allowance > 0) ltrText("${allowance.fmt()} GB") + " " + uiText("quota") else uiText(if (exemptQuota) "Unlimited quota" else "No quota assigned"), fontSize = 12.sp, color = Muted)
                }
                QuotaProgressBar(
                    quotaPercent, modifier = Modifier.fillMaxWidth().height(5.dp),
                    color = if (quotaPercent > .9f) Danger else Blue, trackColor = AppTrack
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (appArabicLanguageState.value) "استهلاك النهارده: " + ltrText("${todayUsed.fmt()} GB") else "Today: " + ltrText("${todayUsed.fmt()} GB"), color = Muted, fontSize = 11.sp)
                    Text(uiText(if (user.optBoolean("today_throttled", false)) "Daily throttle active" else if (throttleEnabled) "Daily throttle enabled" else "Daily throttle off"), color = if (user.optBoolean("today_throttled", false)) Amber else Muted, fontSize = 11.sp)
                }
            }
        }

        SettingsCard("General", "Edit this user's account and quota policy.") {
            OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("User name")) }, singleLine = true)
            Text(uiText("Quota mode"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Ink)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = quotaMode == "disabled", onClick = { quotaMode = "disabled" }, label = { Text(uiText("Disabled")) })
                FilterChip(selected = quotaMode == "auto", onClick = { quotaMode = "auto" }, label = { Text(uiText("Auto")) })
                FilterChip(selected = quotaMode == "fixed", onClick = { quotaMode = "fixed" }, label = { Text(uiText("Fixed quota")) })
            }
            if (quotaMode == "fixed") {
                OutlinedTextField(fixedGb, { fixedGb = it }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Fixed allowance (GB)")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(limitDown, { limitDown = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Max download (Mbps)")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(limitUp, { limitUp = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Max upload (Mbps)")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
            Text(uiText("Set a speed limit to 0 for unlimited speed. These limits apply to all devices owned by this user."), color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
        }

        SettingsCard("Daily throttle", "Apply reduced speeds after this user's total daily usage reaches the allowance.") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(uiText("Enable daily throttle"), fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 14.sp)
                    Text(if (appArabicLanguageState.value)
                    "استهلاك النهارده: " + ltrText("${todayUsed.fmt()} GB") + " · " + (if (user.optBoolean("today_throttled", false)) "السرعة متقللة" else "السرعة كاملة")
                else
                    "Today: " + ltrText("${todayUsed.fmt()} GB") + " · " + (if (user.optBoolean("today_throttled", false)) "Throttled" else "Full speed"),
                    color = Muted, fontSize = 11.sp)
                }
                Switch(checked = throttleEnabled, onCheckedChange = { throttleEnabled = it }, enabled = !busy)
            }
            if (throttleEnabled) {
                OutlinedTextField(dailyLimit, { dailyLimit = it }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Daily allowance (GB)")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(throttleDown, { throttleDown = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Throttled download")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(throttleUp, { throttleUp = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Throttled upload")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
                Text(uiText("Throttle speeds are in Mbps."), color = Muted, fontSize = 11.sp)
            }
        }

        SettingsCard("DNS and history", "Customize this user's DNS resolver and history retention.") {
            OutlinedTextField(dnsServer, { dnsServer = it }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Upstream DNS server")) }, placeholder = { Text(uiText("Blank = inherit default")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
            OutlinedTextField(historyDays, { historyDays = it.filter(Char::isDigit).take(3) }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("History retention (days)")) }, placeholder = { Text(uiText("Blank = server default; 0 = off")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Text(uiText("History retention must be between 0 and 365 days, or blank to use the server default."), color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
        }

        SettingsCard("Quota and routing", "Optional exceptions that apply to this user and all of their devices.") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(uiText("Exempt from quota"), fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 14.sp)
                    Text(uiText("Never quota-block this user; manual admin blocks still apply."), color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                }
                Switch(checked = exemptQuota, onCheckedChange = { exemptQuota = it }, enabled = !busy)
            }
            HorizontalDivider(color = AppDivider)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(uiText("Bypass shared VPN tunnel"), fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 14.sp)
                    Text(uiText("Route this user's devices directly instead of through the shared VPN."), color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                }
                Switch(checked = vpnBypass, onCheckedChange = { vpnBypass = it }, enabled = !busy)
            }
        }

        SettingsCard("Assigned devices", "These devices inherit the user's quota, routing and aggregate speed policy.") {
            if (devices.isEmpty()) {
                Text(uiText("No devices are assigned to this user."), color = Muted, fontSize = 12.sp)
            } else {
                devices.forEach { device ->
                    Row(Modifier.fillMaxWidth().clickable { onOpenDeviceSettings(device.optInt("id")) }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(9.dp), color = IconSurface, modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.Devices, null, tint = Blue, modifier = Modifier.size(19.dp)) }
                        }
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(uiText(device.optString("name").ifBlank { "Unnamed device" }), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Ink)
                            Text(ltrText(device.optString("ip").ifBlank { uiText("No IP") } + " · " + device.optString("mac")), color = Muted, fontSize = 10.sp)
                        }
                        StatusPill(if (device.optBoolean("connected", false)) "ONLINE" else "OFFLINE", if (device.optBoolean("connected", false)) Mint else Muted)
                    }
                }
            }
        }

        Button(
            onClick = {
                val body = JSONObject()
                    .put("name", name.trim())
                    .put("quota_mode", quotaMode)
                    .put("fixed_gb", if (quotaMode == "fixed") parsedFixed else JSONObject.NULL)
                    .put("limit_down_mbps", parsedDown)
                    .put("limit_up_mbps", parsedUp)
                    .put("history_days", parsedHistory ?: JSONObject.NULL)
                    .put("exempt_quota", exemptQuota)
                    .put("vpn_bypass", vpnBypass)
                    .put("daily_throttle_enabled", throttleEnabled)
                    .put("daily_throttle_limit_gb", parsedDailyLimit)
                    .put("throttle_download_speed_mbps", parsedThrottleDown)
                    .put("throttle_upload_speed_mbps", parsedThrottleUp)
                onAction("User settings saved.", true) {
                    apiPatchCompat("/api/users/$userId", body)
                    apiPatchCompat("/api/users/$userId/dns", JSONObject().put("dns_server", dnsServer.trim()))
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = !busy && inputsValid,
            shape = RoundedCornerShape(14.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            else Text(uiText("Save user settings"), fontWeight = FontWeight.SemiBold)
        }
        OutlinedButton(onClick = { onNavigate(AppScreen.Users) }, modifier = Modifier.fillMaxWidth().height(46.dp), enabled = !busy, shape = RoundedCornerShape(14.dp)) {
            Text(uiText("Back to users"))
        }
        if (user.optBoolean("protected", false)) {
            Text(uiText("This is a protected system user. Deletion is not allowed by the server."), color = Amber, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun DnsScreen(rules: List<JSONObject>, busy: Boolean, onAction: (String, Boolean, suspend () -> Unit) -> Unit) {
    var addRule by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val filtered = remember(rules, query) {
        rules.filter { it.optString("domain").contains(query, true) || it.optString("action").contains(query, true) }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(query, { query = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Search DNS rules")) }, singleLine = true)
            IconButton(onClick = { addRule = true }) { Icon(Icons.Filled.Add, contentDescription = "Add DNS rule", tint = Blue) }
        }
        Text(if (appArabicLanguageState.value) ltrText(filtered.size.toString()) + " قواعد مخصصة" else "${filtered.size} custom rules", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
            items(filtered, key = { it.optInt("id") }, contentType = { "dns-rule" }) { rule ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(rule.optString("domain"), fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                                Text(uiText(rule.optString("action").uppercase()) + " · " + uiText(rule.optString("scope").replaceFirstChar { it.uppercase() }), color = Muted, fontSize = 11.sp)
                            }
                            Switch(checked = rule.optBoolean("enabled", true), onCheckedChange = { enabled ->
                                val id = rule.optInt("id")
                                onAction(if (enabled) "DNS rule enabled." else "DNS rule disabled.", true) { apiPatchCompat("/api/dns/rules/$id", JSONObject().put("enabled", enabled)) }
                            }, enabled = !busy)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(uiText(if (rule.optString("source").startsWith("preset:")) "Preset managed" else "Manual rule"), color = Muted, fontSize = 11.sp)
                            TextButton(onClick = {
                                val id = rule.optInt("id")
                                onAction("DNS rule deleted.", true) { apiDeleteCompat("/api/dns/rules/$id") }
                            }, enabled = !busy && !rule.optString("source").startsWith("preset:")) {
                                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = Danger)
                                Spacer(Modifier.width(4.dp)); Text(uiText("Delete"), color = Danger)
                            }
                        }
                    }
                }
            }
            if (filtered.isEmpty()) item { EmptyState("No DNS rules", "Create a custom rule with the plus button.") }
        }
    }
    if (addRule) AddDnsRuleDialog(onDismiss = { addRule = false }) { domain, action, scope, scopeId ->
        val body = JSONObject().put("domain", domain).put("action", action).put("scope", scope).put("enabled", true)
        if (scope != "global") body.put("scope_id", scopeId)
        onAction("DNS rule created.", true) { apiPostCompat("/api/dns/rules", body) }
        addRule = false
    }
}

@Composable
private fun NetworkScreen(network: JSONObject, busy: Boolean, onSave: (JSONObject) -> Unit) {
    var shapingEnabled by remember(network) { mutableStateOf(network.optBoolean("enabled", true)) }
    var vpnShare by remember(network) { mutableStateOf(network.optJSONObject("vpn_share")?.optBoolean("enabled", false) ?: network.optBoolean("vpn_share", false)) }
    var declineRandom by remember(network) { mutableStateOf(network.optBoolean("decline_random_macs", false)) }
    var download by remember(network) { mutableStateOf(network.optDouble("total_down_mbps", 0.0).toEditable()) }
    var upload by remember(network) { mutableStateOf(network.optDouble("total_up_mbps", 0.0).toEditable()) }
    var lan by remember(network) { mutableStateOf(network.optDouble("lan_rate_mbps", 1000.0).toEditable()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        SettingsCard("Traffic shaping", "Set total WAN rates and LAN pass-through.") {
            SwitchRow("Enable traffic shaping", "Apply rate limits to client traffic", shapingEnabled, { shapingEnabled = it })
            HorizontalDivider(color = AppDivider)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(download, { download = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Download Mbps")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(upload, { upload = it }, modifier = Modifier.weight(1f), label = { Text(uiText("Upload Mbps")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
            OutlinedTextField(lan, { lan = it }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("LAN rate Mbps")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        SettingsCard("Network behavior", "These switches change gateway enforcement.") {
            SwitchRow("VPN sharing", "Route eligible client traffic through the configured tunnel", vpnShare, { vpnShare = it })
            HorizontalDivider(color = AppDivider)
            SwitchRow("Decline randomized MACs", "Block new devices using randomized MAC addresses", declineRandom, { declineRandom = it })
        }
        Button(onClick = {
            val down = download.toDoubleOrNull(); val up = upload.toDoubleOrNull(); val lanRate = lan.toDoubleOrNull()
            if (down == null || up == null || lanRate == null || down < 0 || up < 0 || lanRate < 0) return@Button
            onSave(JSONObject().put("enabled", shapingEnabled).put("total_down_mbps", down).put("total_up_mbps", up).put("lan_rate_mbps", lanRate).put("vpn_share", vpnShare).put("decline_random_macs", declineRandom))
        }, modifier = Modifier.fillMaxWidth().height(50.dp), enabled = !busy, shape = RoundedCornerShape(14.dp)) { Text(uiText(if (busy) "Saving…" else "Save network settings")) }
        Text(uiText("Rate limits are applied by the server. Changes can affect all connected devices."), color = Muted, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PortalAccountsScreen(
    accounts: List<JSONObject>,
    users: List<JSONObject>,
    busy: Boolean,
    onAction: (String, Boolean, suspend () -> Unit) -> Unit
) {
    var createAccount by remember { mutableStateOf(false) }
    var editAccount by remember { mutableStateOf<JSONObject?>(null) }
    var deleteAccount by remember { mutableStateOf<JSONObject?>(null) }
    var resetRescueAccount by remember { mutableStateOf<JSONObject?>(null) }
    val linkedUserIds = remember(accounts) { accounts.map { it.optInt("user_id") }.toSet() }
    val availableUsers = users.filter { !it.optBoolean("protected", false) && it.optInt("id") !in linkedUserIds }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionHeader(
            "Quota login accounts",
            "Create restricted app logins. Each account belongs to one existing internet user."
        )
        Button(
            onClick = { createAccount = true },
            enabled = availableUsers.isNotEmpty() && !busy,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(uiText("Create account"))
        }
        if (users.isEmpty() && !busy) {
            EmptyState("No internet users found", "Create an internet user in the Users tab first.")
        } else if (accounts.isEmpty() && busy) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (accounts.isEmpty()) {
            EmptyState("No Quota accounts yet", "Create an account to let someone view their own quota.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(accounts, key = { it.optInt("id") }) { account ->
                    val enabled = account.optBoolean("enabled", true)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AppSurface)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    account.optString("username"),
                                    color = Ink,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(
                                    if (enabled) "ENABLED" else "DISABLED",
                                    if (enabled) Color(0xFF48C99A) else Muted
                                )
                            }
                            Text((if (appArabicLanguageState.value) "مرتبط بـ: " else "Linked to: ") +
                                account.optString("user_name", if (appArabicLanguageState.value) "مستخدم إنترنت" else "Internet user") +
                                " · " + (if (appArabicLanguageState.value) "المستخدم #" else "User #") + account.optInt("user_id"),
                                color = Muted,
                                fontSize = 12.sp
                            )
                            Text((if (appArabicLanguageState.value) "البيانات الطارئة: " else "Emergency data: ") +
                                ltrText("${account.optDouble("rescue_gb", 0.0).coerceAtLeast(0.0).fmt()} GB") +
                                (if (appArabicLanguageState.value) " لكل فترة" else " per period"),
                                color = if (account.optDouble("rescue_gb", 0.0) > 0.0) Color(0xFFD97706) else Muted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { editAccount = account }, enabled = !busy) { Text(uiText("Edit")) }
                                TextButton(onClick = {
                                    val id = account.optInt("id")
                                    onAction(if (enabled) "Quota account disabled." else "Quota account enabled.", true) {
                                        apiPatchCompat("/api/portal/accounts/$id", JSONObject().put("enabled", !enabled))
                                    }
                                }, enabled = !busy) {
                                    Text(uiText(if (enabled) "Disable" else "Enable"))
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { deleteAccount = account }, enabled = !busy) {
                                    Text(uiText("Delete"), color = Danger)
                                }
                            }
                            OutlinedButton(
                                onClick = { resetRescueAccount = account },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !busy,
                                shape = RoundedCornerShape(12.dp),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color(0xFFD97706)
                                )
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(uiText("Reset emergency-data request"))
                            }
                        }
                    }
                }
            }
        }
    }

    if (createAccount) {
        PortalAccountDialog(
            account = null,
            selectableUsers = availableUsers,
            onDismiss = { createAccount = false }
        ) { username, password, userId, enabled, rescueGb ->
            createAccount = false
            onAction("Quota login account created.", true) {
                apiPostCompat(
                    "/api/portal/accounts",
                    JSONObject().put("username", username).put("password", password)
                        .put("user_id", userId).put("enabled", enabled)
                        .put("rescue_gb", rescueGb)
                )
            }
        }
    }

    editAccount?.let { account ->
        val occupiedByOthers = accounts
            .filter { it.optInt("id") != account.optInt("id") }
            .map { it.optInt("user_id") }
            .toSet()
        val selectableUsers = users.filter {
            !it.optBoolean("protected", false) &&
                (it.optInt("id") !in occupiedByOthers || it.optInt("id") == account.optInt("user_id"))
        }
        PortalAccountDialog(
            account = account,
            selectableUsers = selectableUsers,
            onDismiss = { editAccount = null }
        ) { username, password, userId, enabled, rescueGb ->
            editAccount = null
            onAction("Quota account updated.", true) {
                val body = JSONObject().put("username", username)
                    .put("user_id", userId).put("enabled", enabled)
                    .put("rescue_gb", rescueGb)
                if (password.isNotBlank()) body.put("password", password)
                apiPatchCompat("/api/portal/accounts/${account.optInt("id")}", body)
            }
        }
    }

    deleteAccount?.let { account ->
        ConfirmDialog(
            "Delete Quota account?",
            "This removes the login account for ${account.optString("username")}. The internet user and their usage data will not be deleted.",
            onDismiss = { deleteAccount = null }
        ) {
            val id = account.optInt("id")
            deleteAccount = null
            onAction("Quota account deleted.", true) { apiDeleteCompat("/api/portal/accounts/$id") }
        }
    }

    resetRescueAccount?.let { account ->
        AlertDialog(
            onDismissRequest = { resetRescueAccount = null },
            title = { Text(uiText("Reset emergency-data request?")) },
            text = {
                Text(if (appArabicLanguageState.value)
                    "السماح للحساب " + account.optString("username") + " بطلب البيانات الطارئة مرة أخرى خلال فترة الحصة الحالية؟ لن تتم إضافة بيانات الآن، ولا يمكن المطالبة بها إلا بعد نفاد الحصة."
                else
                    "Allow " + account.optString("username") + " to request emergency data again during this quota period? This does not add data now. The account can claim it only after its quota is exhausted."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val accountId = account.optInt("id")
                        val username = account.optString("username")
                        resetRescueAccount = null
                        onAction("Emergency-data request reset for $username.", true) {
                            apiPostCompat("/api/portal/accounts/$accountId/reset-rescue", JSONObject())
                        }
                    },
                    enabled = !busy
                ) { Text(uiText("Reset rescue"), color = Color(0xFFD97706)) }
            },
            dismissButton = {
                TextButton(onClick = { resetRescueAccount = null }) { Text(uiText("Cancel")) }
            }
        )
    }
}

@Composable
private fun PortalAccountDialog(
    account: JSONObject?,
    selectableUsers: List<JSONObject>,
    onDismiss: () -> Unit,
    onSave: (username: String, password: String, userId: Int, enabled: Boolean, rescueGb: Double) -> Unit
) {
    val accountId = account?.optInt("id") ?: 0
    var username by remember(accountId) { mutableStateOf(account?.optString("username").orEmpty()) }
    var password by remember(accountId) { mutableStateOf("") }
    var selectedUserId by remember(accountId, selectableUsers) {
        mutableStateOf(
            account?.optInt("user_id")?.takeIf { id -> selectableUsers.any { it.optInt("id") == id } }
                ?: selectableUsers.firstOrNull()?.optInt("id") ?: 0
        )
    }
    var enabled by remember(accountId) { mutableStateOf(account?.optBoolean("enabled", true) ?: true) }
    var rescueGbText by remember(accountId) {
        mutableStateOf(
            String.format(java.util.Locale.US, "%.3f", account?.optDouble("rescue_gb", 0.0)?.coerceAtLeast(0.0) ?: 0.0)
                .trimEnd('0').trimEnd('.').ifBlank { "0" }
        )
    }
    var userMenuExpanded by remember { mutableStateOf(false) }
    val usernameValid = username.trim().length in 3..64 &&
        username.trim().all { it.isLetterOrDigit() || it in "._-" }
    val passwordValid = if (account == null) password.length >= 12 else password.isBlank() || password.length >= 12
    val rescueGb = rescueGbText.trim().replace(',', '.').toDoubleOrNull()
    val rescueGbValid = rescueGb != null && rescueGb.isFinite() && rescueGb >= 0.0 && rescueGb <= 1000.0
    val selectedUser = selectableUsers.firstOrNull { it.optInt("id") == selectedUserId }
    val canSave = usernameValid && passwordValid && rescueGbValid && selectedUserId > 0 && selectedUser != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(uiText(if (account == null) "Create Quota account" else "Edit Quota account")) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(uiText("Login username")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(uiText(if (account == null) "Initial password (12+ characters)" else "New password (optional)")) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                Text(
                    if (account == null) "Give this username and password to the internet user. The password is never shown again."
                    else "Leave the password empty to keep the current password.",
                    color = Muted,
                    fontSize = 11.sp
                )
                OutlinedTextField(
                    value = rescueGbText,
                    onValueChange = { input ->
                        if (input.length <= 12 && input.all { it.isDigit() || it == '.' || it == ',' }) {
                            rescueGbText = input
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(uiText("Emergency data allowance (GB per period)")) },
                    singleLine = true,
                    isError = !rescueGbValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = {
                        Text(
                            if (!rescueGbValid) "Enter a value from 0 to 1000 GB."
                            else if (rescueGb == 0.0) "0 GB disables emergency data for this account."
                            else "The user may claim this amount once per quota period after the quota is exhausted."
                        )
                    }
                )
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { userMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            selectedUser?.let { "${it.optString("name", "Internet user")} · User #${it.optInt("id")}" }
                                ?: "Select an internet user",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    DropdownMenu(
                        expanded = userMenuExpanded,
                        onDismissRequest = { userMenuExpanded = false }
                    ) {
                        selectableUsers.forEach { user ->
                            DropdownMenuItem(
                                text = { Text((user.optString("name", if (appArabicLanguageState.value) "مستخدم إنترنت" else "Internet user")) + " · " + (if (appArabicLanguageState.value) "المستخدم #" else "User #") + ltrText(user.optInt("id").toString())) },
                                onClick = {
                                    selectedUserId = user.optInt("id")
                                    userMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                if (account != null) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(uiText("Account enabled"), color = Ink, fontSize = 13.sp)
                        Switch(checked = enabled, onCheckedChange = { enabled = it })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (canSave) onSave(username.trim(), password, selectedUserId, enabled, rescueGb!!) },
                enabled = canSave
            ) { Text(uiText(if (account == null) "Create" else "Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiText("Cancel")) } }
    )
}

@Composable
private fun ThemesScreen(
    themeId: String,
    onThemeChange: (String) -> Unit,
    backgroundEffectId: String,
    onBackgroundEffectChange: (String) -> Unit,
    quotaGaugeStyle: String,
    onQuotaGaugeStyleChange: (String) -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 15.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = HeroSurface)
        ) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = currentAppPalette().primaryDark.copy(alpha = 0.18f)) {
                        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Palette, contentDescription = null, tint = currentAppPalette().primaryDark, modifier = Modifier.size(24.dp))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(uiText("Themes & Appearance"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(uiText("Customize Redfield's colours"), color = Color(0xFFB8C5E2), fontSize = 12.sp)
                    }
                }
                Text(uiText("Choose a palette below. The change applies immediately to the app and is saved on this device."),
                    color = Color(0xFFB8C5E2),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        SectionHeader("Color palette", "Six palettes inspired by the web dashboard.")
        appPalettes.forEach { palette ->
            val selected = themeId == palette.id
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onThemeChange(palette.id) },
                shape = RoundedCornerShape(17.dp),
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) palette.primaryDark else AppDivider
                ),
                colors = CardDefaults.cardColors(containerColor = AppSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 2.dp else 0.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        Modifier.width(49.dp).height(45.dp).clip(RoundedCornerShape(12.dp)).background(palette.canvasDark).padding(6.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.size(13.dp).clip(CircleShape).background(palette.primaryDark))
                            Box(Modifier.size(13.dp).clip(CircleShape).background(palette.secondaryDark))
                        }
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.fillMaxWidth(0.78f).height(4.dp).clip(CircleShape).background(palette.primaryDark.copy(alpha = 0.85f)))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(uiText(palette.name), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(uiText(palette.description), color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                    if (selected) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Selected theme", tint = Blue, modifier = Modifier.size(23.dp))
                    }
                }
            }
        }
        SectionHeader("Background Particle FX", "Choose a subtle background pattern.")
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("mesh", "Network Mesh", "Connected points"),
                Triple("dust", "Cosmic Dust", "Scattered particles"),
                Triple("rain", "Digital Rain", "Vertical data streaks"),
                Triple("orbs", "Floating Orbs", "Soft ambient circles"),
                Triple("off", "Disabled", "Clean background")
            ).forEach { option ->
                val selected = backgroundEffectId == option.first
                Card(
                    modifier = Modifier.width(158.dp).clickable { onBackgroundEffectChange(option.first) },
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Blue else AppDivider),
                    colors = CardDefaults.cardColors(containerColor = AppSurface)
                ) {
                    Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(currentAppPalette().primaryDark))
                            Box(Modifier.size(8.dp).clip(CircleShape).background(currentAppPalette().secondaryDark))
                            Spacer(Modifier.weight(1f))
                            if (selected) Icon(Icons.Filled.CheckCircle, contentDescription = "Selected effect", tint = Blue, modifier = Modifier.size(16.dp))
                        }
                        Text(uiText(option.second), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(uiText(option.third), color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        SectionHeader("Monthly quota gauge", "These styles change the actual GB meter on Overview.")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                Triple("needle", "Sports Needle", "Semicircle with scale and a moving needle"),
                Triple("digital", "Digital Segment", "Segmented semicircle like the web dashboard"),
                Triple("horizon", "Electric Horizon", "Smooth neon arc with a gradient")
            ).forEach { option ->
                val selected = quotaGaugeStyle == option.first
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onQuotaGaugeStyleChange(option.first) },
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Blue else AppDivider),
                    colors = CardDefaults.cardColors(containerColor = AppSurface)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Box(
                            Modifier.size(width = 70.dp, height = 45.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(currentAppPalette().canvasDark)
                        ) {
                            QuotaUsageGauge(
                                progress = 0.46f,
                                style = option.first,
                                modifier = Modifier.fillMaxSize().padding(4.dp),
                                primary = currentAppPalette().primaryDark,
                                secondary = currentAppPalette().secondaryDark,
                                track = Color(0xFF33415E)
                            )
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(uiText(option.second), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(uiText(option.third), color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
                        }
                        if (selected) Icon(Icons.Filled.CheckCircle, contentDescription = "Selected gauge style", tint = Blue, modifier = Modifier.size(21.dp))
                    }
                }
            }
        }
        Text(uiText("Your palette, background effect and GB gauge style are saved on this device."), color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun QuotaUsageGauge(
    progress: Float,
    style: String,
    modifier: Modifier = Modifier,
    primary: Color,
    secondary: Color,
    track: Color
) {
    val safeProgress = progress.coerceIn(0f, 1f)
    ComposeCanvas(modifier) {
        if (size.width > 0f && size.height > 0f) {
            val stroke = 10.dp.toPx().coerceAtMost(size.height * 0.14f)
            val radius = minOf(size.width / 2f - stroke, size.height * 0.78f).coerceAtLeast(stroke * 2f)
            val cx = size.width / 2f
            val cy = size.height * 0.82f
            val topLeft = Offset(cx - radius, cy - radius)
            val arcSize = Size(radius * 2f, radius * 2f)
            drawArc(
                color = track,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )

            when (style) {
                "needle" -> {
                    for (i in 0..24) {
                        val angle = Math.PI + Math.PI * i / 24.0
                        val inner = radius - stroke * 0.9f
                        val outer = radius + stroke * 0.15f
                        val a = Offset(cx + kotlin.math.cos(angle).toFloat() * inner, cy + kotlin.math.sin(angle).toFloat() * inner)
                        val b = Offset(cx + kotlin.math.cos(angle).toFloat() * outer, cy + kotlin.math.sin(angle).toFloat() * outer)
                        drawLine(
                            color = if (i % 3 == 0) secondary.copy(alpha = 0.8f) else primary.copy(alpha = 0.65f),
                            start = a, end = b, strokeWidth = 1.2.dp.toPx()
                        )
                    }
                    if (safeProgress > 0f) {
                        drawArc(
                            color = primary,
                            startAngle = 180f,
                            sweepAngle = 180f * safeProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke * 0.48f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        )
                    }
                    val angle = Math.PI + Math.PI * safeProgress
                    val needleEnd = Offset(
                        cx + kotlin.math.cos(angle).toFloat() * radius * 0.73f,
                        cy + kotlin.math.sin(angle).toFloat() * radius * 0.73f
                    )
                    drawLine(primary, Offset(cx, cy), needleEnd, strokeWidth = 2.6.dp.toPx())
                    drawCircle(secondary, radius = 4.dp.toPx(), center = Offset(cx, cy))
                    drawCircle(primary, radius = 1.7.dp.toPx(), center = Offset(cx, cy))
                }
                "digital" -> {
                    val segments = 32
                    val gapDegrees = 2.5f
                    val segmentSweep = (180f - gapDegrees * (segments - 1)) / segments
                    val activeSegments = kotlin.math.ceil(safeProgress * segments).toInt()
                    for (i in 0 until segments) {
                        val segmentColor = if (i < activeSegments) {
                            androidx.compose.ui.graphics.lerp(secondary, primary, i.toFloat() / (segments - 1))
                        } else track.copy(alpha = 0.9f)
                        drawArc(
                            color = segmentColor,
                            startAngle = 180f + i * (segmentSweep + gapDegrees),
                            sweepAngle = segmentSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Butt)
                        )
                    }
                }
                else -> {
                    drawArc(
                        brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )
                    if (safeProgress > 0f) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
                            startAngle = 180f,
                            sweepAngle = 180f * safeProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        )
                    }
                    val angle = Math.PI + Math.PI * safeProgress
                    val dot = Offset(cx + kotlin.math.cos(angle).toFloat() * radius, cy + kotlin.math.sin(angle).toFloat() * radius)
                    drawCircle(secondary.copy(alpha = 0.20f), radius = stroke * 1.4f, center = dot)
                    drawCircle(secondary, radius = stroke * 0.50f, center = dot)
                }
            }
        }
    }
}

@Composable
private fun AppBackgroundEffects(styleId: String, modifier: Modifier = Modifier) {
    if (styleId == "off") return
    val palette = currentAppPalette()
    ComposeCanvas(modifier) {
        val primary = palette.primaryDark
        val secondary = palette.secondaryDark
        val nodes = listOf(
            Offset(size.width * 0.06f, size.height * 0.12f),
            Offset(size.width * 0.31f, size.height * 0.23f),
            Offset(size.width * 0.55f, size.height * 0.10f),
            Offset(size.width * 0.83f, size.height * 0.26f),
            Offset(size.width * 0.17f, size.height * 0.55f),
            Offset(size.width * 0.48f, size.height * 0.61f),
            Offset(size.width * 0.78f, size.height * 0.53f),
            Offset(size.width * 0.37f, size.height * 0.89f),
            Offset(size.width * 0.91f, size.height * 0.84f)
        )
        when (styleId) {
            "mesh" -> {
                val links = listOf(0 to 1, 0 to 4, 1 to 2, 1 to 4, 1 to 5, 2 to 3, 2 to 5, 3 to 6, 4 to 5, 5 to 6, 5 to 7, 6 to 8, 7 to 8)
                links.forEachIndexed { index, link ->
                    drawLine(
                        color = if (index % 2 == 0) primary.copy(alpha = 0.11f) else secondary.copy(alpha = 0.09f),
                        start = nodes[link.first],
                        end = nodes[link.second],
                        strokeWidth = 1.dp.toPx()
                    )
                }
                nodes.forEachIndexed { index, point ->
                    drawCircle(
                        color = if (index % 2 == 0) secondary.copy(alpha = 0.20f) else primary.copy(alpha = 0.20f),
                        radius = 2.2.dp.toPx(),
                        center = point
                    )
                }
            }
            "dust" -> {
                for (i in 0..56) {
                    val x = size.width * ((i * 37 % 101) / 100f)
                    val y = size.height * ((i * 61 % 97) / 100f)
                    val radius = (1 + i % 3) * 0.65f * density
                    drawCircle(
                        color = if (i % 2 == 0) primary.copy(alpha = 0.17f) else secondary.copy(alpha = 0.14f),
                        radius = radius,
                        center = Offset(x, y)
                    )
                }
            }
            "rain" -> {
                for (i in 0..22) {
                    val x = size.width * (i / 22f)
                    val y = size.height * ((i * 29 % 71) / 100f)
                    val length = size.height * (0.025f + (i % 4) * 0.012f)
                    drawLine(
                        color = if (i % 2 == 0) primary.copy(alpha = 0.13f) else secondary.copy(alpha = 0.12f),
                        start = Offset(x, y),
                        end = Offset(x, (y + length).coerceAtMost(size.height)),
                        strokeWidth = (1.2f + i % 2) * density
                    )
                }
            }
            "orbs" -> {
                drawCircle(primary.copy(alpha = 0.045f), size.minDimension * 0.17f, Offset(size.width * 0.12f, size.height * 0.22f))
                drawCircle(secondary.copy(alpha = 0.035f), size.minDimension * 0.22f, Offset(size.width * 0.88f, size.height * 0.40f))
                drawCircle(primary.copy(alpha = 0.035f), size.minDimension * 0.14f, Offset(size.width * 0.42f, size.height * 0.89f))
            }
        }
    }
}

@Composable
private fun MoreScreen(onNavigate: (AppScreen) -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(uiText("Administration"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
        Text(uiText("Advanced tools and application settings"), color = Muted, fontSize = 13.sp)
        QuickAction("User history", "View browsing and app activity by user", Icons.Filled.History) { onNavigate(AppScreen.UserHistory) }
        QuickAction("DNS rules", "Review and manage domain filters", Icons.Filled.Dns) { onNavigate(AppScreen.DNS) }
        QuickAction("Network configuration", "Bandwidth shaping and routing", Icons.Filled.Speed) { onNavigate(AppScreen.Network) }
        QuickAction("Network quality", "Ping, stability, diagnostics and history", Icons.Filled.Speed) { onNavigate(AppScreen.NetworkQuality) }
        QuickAction("Firewall", "Status, recent events and temporary IP bans", Icons.Filled.Shield) { onNavigate(AppScreen.Firewall) }
        QuickAction("System logs", "Review recent server events", Icons.Filled.History) { onNavigate(AppScreen.Logs) }
        QuickAction("Quota accounts", "Create and manage read-only customer app logins", Icons.Filled.People) { onNavigate(AppScreen.PortalAccounts) }
        QuickAction("Monitoring & Analytics", "Quota forecasts and device usage insights", Icons.Filled.History) { onNavigate(AppScreen.Analytics) }
        QuickAction("Themes & Appearance", "Choose the colours used across the whole app", Icons.Filled.Palette) { onNavigate(AppScreen.Themes) }
        QuickAction("Settings", "Server URL and sign-in session", Icons.Filled.Settings) { onNavigate(AppScreen.Settings) }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
            Icon(Icons.Filled.Logout, contentDescription = null); Spacer(Modifier.width(8.dp)); Text(uiText("Sign out"))
        }
    }
}

@Composable
private fun FirewallScreen(firewall: JSONObject, firewallLog: JSONObject, busy: Boolean, onAction: (String, Boolean, suspend () -> Unit) -> Unit) {
    var ip by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("manual") }
    val status = firewall.optJSONObject("status") ?: JSONObject()
    val bans = (firewallLog.optJSONArray("bans") ?: status.optJSONArray("bans")).toObjectList()
    val available = firewall.optBoolean("available", false)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(uiText("Firewall status"), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    StatusPill(if (available) "AVAILABLE" else "UNAVAILABLE", if (available) Mint else Amber)
                }
                Text((if (appArabicLanguageState.value) "الوضع: " else "Mode: ") + uiText(firewall.optString("mode", status.optString("mode", "unknown"))), color = Muted)
                Text(if (appArabicLanguageState.value) "مفعّل: " + (if (firewall.optBoolean("enabled", false)) "نعم" else "لا") else "Enabled: " + (if (firewall.optBoolean("enabled", false)) "Yes" else "No"), color = Muted)
                if (!available) Text(uiText(firewall.optString("reason", "Firewall is not enabled or not available on the server.")), color = Amber, fontSize = 12.sp)
            }
        }
        SettingsCard("Temporary IP ban", "Bans expire automatically. Do not ban the gateway or the client subnet.") {
            OutlinedTextField(ip, { ip = it }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("IPv4 or IPv6 address")) }, singleLine = true, enabled = available)
            OutlinedTextField(reason, { reason = it }, modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Reason")) }, singleLine = true, enabled = available)
            Button(onClick = {
                val cleanIp = ip.trim()
                if (cleanIp.isNotEmpty()) onAction("IP ban requested.", true) { apiPostCompat("/api/firewall/ban", JSONObject().put("ip", cleanIp).put("seconds", 1800).put("reason", reason.ifBlank { "manual" })) }
                ip = ""
            }, enabled = available && !busy && ip.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(uiText("Ban for 30 minutes")) }
        }
        SectionHeader("Active bans", if (appArabicLanguageState.value) "${bans.size} حظر مؤقت" else "${bans.size} entries")
        if (bans.isEmpty()) EmptyState("No active bans shown", "The server may not currently have any temporary IP bans.")
        bans.forEach { ban ->
            val address = ban.optString("ip", ban.optString("address", ""))
            if (address.isNotBlank()) Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(address, fontWeight = FontWeight.SemiBold, color = Ink)
                        Text(uiText(ban.optString("reason", "Temporary block")), color = Muted, fontSize = 11.sp)
                    }
                    TextButton(onClick = { onAction("IP unbanned.", true) { apiPostCompat("/api/firewall/unban", JSONObject().put("ip", address)) } }, enabled = !busy) { Text(uiText("Unban")) }
                }
            }
        }
        val logs = firewallLog.optJSONArray("log").toObjectList()
        if (logs.isNotEmpty()) {
            SectionHeader("Recent firewall events", "Latest entries")
            logs.take(12).forEach { entry -> Text(entry.optString("message", entry.toString()), fontSize = 12.sp, color = Muted, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) }
        }
    }
}

@Composable
private fun LogsScreen(lines: List<String>) {
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text(uiText("Latest server log entries"), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(start = 2.dp, bottom = 8.dp))
        if (lines.isEmpty()) EmptyState("No log entries", "The server has not returned any log lines.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(bottom = 14.dp)) {
            items(lines, contentType = { "log-line" }) { line ->
                Surface(shape = RoundedCornerShape(10.dp), color = AppSurface) {
                    Text(line, Modifier.fillMaxWidth().padding(10.dp), color = Ink, fontSize = 11.sp, lineHeight = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    serverUrl: String,
    busy: Boolean,
    onSaveServer: (String) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    isArabic: Boolean,
    onLanguageChange: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    var url by remember(serverUrl) { mutableStateOf(serverUrl) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        SettingsCard(if (isArabic) "المظهر واللغة" else "Appearance & language",
            if (isArabic) "خصص طريقة عرض Redfield." else "Personalize the Redfield interface.") {
            SwitchRow(if (isArabic) "الوضع الداكن" else "Dark mode",
                if (isArabic) "استخدم الواجهة الداكنة في جميع الصفحات." else "Use a dark interface across the entire app.",
                darkMode, onDarkModeChange)
            HorizontalDivider(color = AppDivider.copy(alpha = .6f))
            SwitchRow(if (isArabic) "اللغة العربية" else "Arabic language",
                if (isArabic) "تفعيل العربية واتجاه العرض من اليمين إلى اليسار." else "Enable Arabic labels and right-to-left layout.",
                isArabic, onLanguageChange)
        }
        SettingsCard(if (isArabic) "اتصال الخادم" else "Server connection",
            if (isArabic) "غيّر عنوان API المستخدم في هذا التطبيق." else "Change the API address used by this native app.") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(url, { url = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isArabic) "عنوان الخادم" else "Server URL") },
                    placeholder = { Text(DEFAULT_SERVER_URL) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
            }
            Button(onClick = { onSaveServer(url) }, modifier = Modifier.fillMaxWidth(),
                enabled = !busy && url.isNotBlank()) {
                Text(if (isArabic) "حفظ عنوان الخادم" else "Save server address")
            }
        }
        SettingsCard(if (isArabic) "أمان الجلسة" else "Session security",
            if (isArabic) "يتم تشفير رمز الجلسة باستخدام Android Keystore." else "The session token is encrypted with the Android Keystore and expires locally after the server cookie lifetime.") {
            Text(
                if (isArabic) "يحتفظ الخادم حاليًا برمز جلسة مسؤول نشط واحد. قد يؤدي تسجيل الدخول من عميل آخر إلى إنهاء جلسة هذا التطبيق." else "The backend currently maintains one active administrator session token. A new login from another client may invalidate this app's session.",
                color = Muted, fontSize = 12.sp, lineHeight = 17.sp
            )
        }
        SettingsCard(if (isArabic) "أمان الاتصال" else "Connection security",
            if (isArabic) "استخدم شبكة محلية موثوقة أو HTTPS عند الاتصال عن بُعد." else "For LAN access, use a trusted private network. Use HTTPS when accessing the server remotely.") {
            Text(
                if (isArabic) "اتصالات HTTP لا تشفّر كلمات المرور أو ملفات تعريف الارتباط الخاصة بالجلسة أثناء النقل." else "HTTP connections do not encrypt passwords or session cookies in transit.",
                color = Muted, fontSize = 12.sp, lineHeight = 17.sp
            )
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
            Icon(Icons.Filled.Logout, contentDescription = null); Spacer(Modifier.width(8.dp))
            Text(if (isArabic) "تسجيل الخروج" else "Sign out")
        }
        Text(uiText("Redfield · Version 3.1.0"), color = Muted, fontSize = 11.sp)
    }
}



@Composable
private fun WanScreen(
    wanStatus: JSONObject,
    routerDslStatus: JSONObject,
    isArabic: Boolean,
    loading: Boolean,
    busy: Boolean,
    message: String?,
    messageIsError: Boolean,
    pppoeTest: JSONObject?,
    onRefresh: () -> Unit,
    onApplyWan: (JSONObject) -> Unit,
    onTestPppoe: (JSONObject) -> Unit,
    onRenewWan: () -> Unit,
    onSaveRenew: (Boolean, Int, String, String) -> Unit,
    peak: JSONObject,
    onSavePeak: (JSONObject) -> Unit,
    autoRebootStatus: JSONObject,
    onSaveAutoReboot: (Boolean, Int) -> Unit,
    onApplyMtu: (Int) -> Unit,
    onRebootRouter: () -> Unit,
    onSaveRouterDsl: (Boolean, String, String, String) -> Unit,
    onRefreshRouterDsl: () -> Unit
) {
    val topology = wanStatus.optString("topology", "lan")
    val configured = wanStatus.optString("configured").ifBlank { topology }
    var wanEnabled by remember(topology, configured) { mutableStateOf(configured == "wan") }
    var pppoeUser by remember(wanStatus.optString("pppoe_user")) { mutableStateOf(wanStatus.optString("pppoe_user")) }
    var pppoePassword by remember { mutableStateOf("") }
    var wanIf by remember(wanStatus.optString("wan_if")) { mutableStateOf(wanStatus.optString("wan_if")) }
    var renewEnabled by remember(wanStatus.optBoolean("renew_enabled")) { mutableStateOf(wanStatus.optBoolean("renew_enabled")) }
    var renewMinutes by remember(wanStatus.optInt("renew_minutes")) { mutableStateOf(wanStatus.optInt("renew_minutes", 480).toString()) }
    val serverMode = wanStatus.optString("renew_mode").ifBlank { "interval" }
    val serverTime = wanStatus.optString("renew_time").ifBlank { "05:00" }
    var renewMode by remember(serverMode) { mutableStateOf(serverMode) }
    var renewTime by remember(serverTime) { mutableStateOf(serverTime) }
    var autoRebootEnabled by remember(autoRebootStatus.optBoolean("enabled")) { mutableStateOf(autoRebootStatus.optBoolean("enabled")) }
    var autoRebootMinutes by remember(autoRebootStatus.optInt("interval_minutes")) { mutableStateOf(autoRebootStatus.optInt("interval_minutes", 480).toString()) }
    val mtu = wanStatus.optJSONObject("mtu") ?: JSONObject()
    var mtuValue by remember(mtu.optInt("current_mtu"), mtu.optInt("configured_mtu")) {
        mutableStateOf(mtu.optInt("current_mtu", mtu.optInt("configured_mtu", 1492)).toString())
    }
    var dslEnabled by remember(routerDslStatus.optBoolean("enabled")) { mutableStateOf(routerDslStatus.optBoolean("enabled")) }
    var routerHost by remember(routerDslStatus.optString("host")) {
        mutableStateOf(routerDslStatus.optString("host").ifBlank { "192.168.1.1" })
    }
    var routerUser by remember(routerDslStatus.optString("username")) { mutableStateOf(routerDslStatus.optString("username")) }
    var routerPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showWanModeDetails by remember { mutableStateOf(false) }
    var showDslDetails by remember { mutableStateOf(false) }

    val pppUp = wanStatus.optString("ppp0") == "up"
    val activeWan = topology == "wan"
    // Display-only clock based on the gateway renewal schedule; it never initiates a PPPoE redial.
    var countdownNow by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeWan, renewEnabled, autoRebootEnabled, wanStatus.optString("renew_last"),
        wanStatus.optInt("renew_minutes"), serverMode, serverTime, autoRebootStatus.optString("next_run")) {
        while (isActive) {
            countdownNow = System.currentTimeMillis()
            delay(1_000L)
        }
    }
    val dslState = routerDslStatus.optString("state", "not_configured")
    val dslData = routerDslStatus.optJSONObject("data")

    fun pppoePayload() = JSONObject()
        .put("pppoe_user", pppoeUser.trim())
        .put("pppoe_password", pppoePassword)
        .put("wan_if", wanIf.trim())

    fun pair(data: JSONObject?, key: String, unit: String = ""): String {
        val p = data?.optJSONObject(key) ?: return "—"
        val up = p.opt("upstream")?.toString()?.takeIf { it != "null" } ?: "—"
        val down = p.opt("downstream")?.toString()?.takeIf { it != "null" } ?: "—"
        return (if (isArabic) "رفع " else "Up ") + up + unit + " · " + (if (isArabic) "تنزيل " else "Down ") + down + unit
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(uiText("WAN controls"), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(uiText("Gateway WAN, PPPoE and DSL line management"), color = Muted, fontSize = 12.sp)
            }
            IconButton(onClick = onRefresh, enabled = !loading && !busy) {
                Icon(Icons.Filled.Refresh, contentDescription = uiText("Refresh"))
            }
        }
        if (loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        if (!message.isNullOrBlank()) MessagePanel(message, messageIsError)

        WanSectionCard("WAN status", "Live information from the gateway.") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WanMetric("TOPOLOGY", topology.uppercase(), Modifier.weight(1f))
                WanMetric("SOURCE", wanStatus.optString("source").ifBlank { "—" }, Modifier.weight(1f))
                WanMetric("PPPOE", wanStatus.optString("ppp0").ifBlank { "—" }.uppercase(), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WanMetric("PUBLIC IP", wanStatus.optString("ppp_ip").ifBlank { "—" }, Modifier.weight(1f))
                WanMetric("PEER IP", wanStatus.optString("ppp_peer").ifBlank { "—" }, Modifier.weight(1f))
                WanMetric("INTERNET", if (wanStatus.optBoolean("internet")) "Online" else "Offline", Modifier.weight(1f), valueColor = if (wanStatus.optBoolean("internet")) Color(0xFF22C55E) else Danger)
            }
            WanPairRow("Last renewed", relativeTime(wanStatus.optString("renew_last"), isArabic = isArabic))
            WanRenewCountdown(
                enabled = renewEnabled && activeWan,
                linkUp = pppUp,
                lastRenewed = wanStatus.optString("renew_last"),
                intervalMinutes = wanStatus.optInt("renew_minutes", 480),
                dailyTime = if (serverMode == "daily") serverTime else null,
                dailyNext = wanStatus.optString("renew_next"),
                nowMillis = countdownNow
            )
            WanAutoRebootCountdown(
                enabled = autoRebootEnabled && activeWan,
                linkUp = pppUp,
                nextAtSeconds = autoRebootStatus.optDouble("next_at", Double.NaN),
                nowMillis = countdownNow,
                available = autoRebootStatus.optBoolean("available", false)
            )
            OutlinedButton(
                onClick = { confirm = "renew" },
                modifier = Modifier.fillMaxWidth(),
                enabled = activeWan && pppUp && !busy
            ) { Text(uiText("Restart PPPoE — renew public IP")) }
            Button(
                onClick = { confirm = "router" },
                modifier = Modifier.fillMaxWidth(),
                enabled = routerDslStatus.optBoolean("configured") && !busy
            ) { Text(uiText("Reboot router")) }
            if (!routerDslStatus.optBoolean("configured")) {
                Text(uiText("Configure router admin credentials in DSL settings below to enable router reboot."), color = Muted, fontSize = 11.sp)
            }
        }

        WanSectionCard("Automatic router reboot", "Repeatedly restarts the physical router. DSL, Wi-Fi and Internet will be unavailable during each reboot.") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(uiText("Auto reboot"), color = Ink, modifier = Modifier.weight(1f))
                Switch(autoRebootEnabled, { autoRebootEnabled = it }, enabled = activeWan && !busy && autoRebootStatus.optBoolean("available", false))
            }
            OutlinedTextField(
                value = autoRebootMinutes,
                onValueChange = { autoRebootMinutes = it.filter(Char::isDigit).take(6) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(uiText("Reboot every (minutes · min 5)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Button(
                onClick = { onSaveAutoReboot(autoRebootEnabled, autoRebootMinutes.toIntOrNull()?.coerceAtLeast(5) ?: 480) },
                modifier = Modifier.fillMaxWidth(),
                enabled = activeWan && !busy && autoRebootStatus.optBoolean("available", false) &&
                    autoRebootMinutes.toIntOrNull()?.let { it >= 5 } == true
            ) { Text(uiText("Save auto reboot")) }
            if (!autoRebootStatus.optBoolean("available", false)) {
                Text(uiText("The gateway does not expose the recurring auto-reboot API yet. Update the server before enabling this option."),
                    color = Amber, fontSize = 11.sp)
            }
        }

        WanSectionCard("Automatic public IP renewal", "Each scheduled PPPoE redial briefly interrupts Internet.") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(uiText("Auto-renew"), color = Ink, modifier = Modifier.weight(1f))
                Switch(renewEnabled, { renewEnabled = it }, enabled = activeWan && !busy)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = renewMode != "daily", onClick = { renewMode = "interval" }, enabled = activeWan && !busy, label = { Text(uiText("Every N minutes")) })
                FilterChip(selected = renewMode == "daily", onClick = { renewMode = "daily" }, enabled = activeWan && !busy, label = { Text(uiText("Daily at a set time")) })
            }
            if (renewMode == "daily") {
                WanTimeButton("Renewal time", renewTime, activeWan && !busy, Modifier.fillMaxWidth()) { renewTime = it }
            } else {
                OutlinedTextField(
                    value = renewMinutes,
                    onValueChange = { renewMinutes = it.filter(Char::isDigit).take(6) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(uiText("Renew every (minutes · min 5)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            Button(
                onClick = { onSaveRenew(renewEnabled, renewMinutes.toIntOrNull()?.coerceAtLeast(5) ?: 480, renewMode, renewTime) },
                modifier = Modifier.fillMaxWidth(),
                enabled = activeWan && !busy && (renewMode == "daily" || renewMinutes.toIntOrNull() != null)
            ) { Text(uiText("Save auto-renew")) }
        }

        if (peak.has("peak_periods")) {
            WanPeakCard(peak, busy, onSavePeak)
        }

        WanSectionCard("PPPoE MTU / MRU", "MTU and MRU are changed together. Applying the value restarts quota-wan-ppp and briefly disconnects Internet.") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WanMetric("CURRENT MTU", mtu.opt("current_mtu")?.toString() ?: "—", Modifier.weight(1f))
                WanMetric("SAVED MTU", mtu.opt("configured_mtu")?.toString() ?: "—", Modifier.weight(1f))
                WanMetric("SAVED MRU", mtu.opt("configured_mru")?.toString() ?: "—", Modifier.weight(1f))
            }
            OutlinedTextField(
                value = mtuValue,
                onValueChange = { mtuValue = it.filter(Char::isDigit).take(4) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(uiText("New MTU (1280–1492)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Button(
                onClick = { confirm = "mtu" },
                modifier = Modifier.fillMaxWidth(),
                enabled = activeWan && pppUp && !busy && (mtuValue.toIntOrNull()?.let { it in 1280..1492 } == true) && mtu.optBoolean("available", pppUp)
            ) { Text(uiText("Apply MTU")) }
        }

        WanSectionCard("DSL line statistics", "Read-only sync and line-health data from the bridged ZTE router.") {
            val stateLabel = when (dslState) {
                "connected" -> "Router reachable"
                "stale" -> "Stale · last successful reading"
                "disabled" -> "Monitoring disabled"
                "not_configured" -> "Not configured"
                "unavailable" -> "Monitor unavailable"
                else -> dslState
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(uiText(stateLabel), color = if (dslState == "connected") Mint else Amber, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = onRefreshRouterDsl, enabled = dslEnabled && !busy) { Text(uiText("Refresh data")) }
            }
            if (dslData != null) {
                val sync = dslData.optJSONObject("sync_rate_mbps") ?: JSONObject()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WanMetric("DOWNLOAD RATE", sync.opt("downstream")?.toString() ?: "—", Modifier.weight(1f), " Mbps")
                    WanMetric("UPLOAD RATE", sync.opt("upstream")?.toString() ?: "—", Modifier.weight(1f), " Mbps")
                }
            } else {
                Text(
                    uiText(if (dslState == "disabled") "Enable DSL monitoring to retrieve sync rates, SNR, attenuation and line errors."
                    else "Configure the ZTE router admin account below and enable monitoring to retrieve DSL statistics."),
                    color = Muted, fontSize = 11.sp
                )
            }
            Row(
                Modifier.fillMaxWidth().clickable { showDslDetails = !showDslDetails }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(uiText(if (showDslDetails) "Hide details" else "Show line details"), color = Blue, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Icon(if (showDslDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = Blue)
            }
            if (showDslDetails) {
                if (dslData != null) {
                    Text(
                        uiText(dslData.optString("status", "Unknown")) + " · " + dslData.optString("modulation", "DSL") +
                            " · " + uiText("Profile") + " " + dslData.optString("profile", "—"),
                        color = Muted, fontSize = 11.sp
                    )
                    WanPairRow("Attainable rate", pair(dslData, "attainable_rate_mbps", " Mbps"))
                    WanPairRow("Noise margin", pair(dslData, "noise_margin_db", " dB"))
                    WanPairRow("Line attenuation", pair(dslData, "attenuation_db", " dB"))
                    WanPairRow("Output power", pair(dslData, "output_power_dbm", " dBm"))
                    WanPairRow("INP", pair(dslData, "inp_symbols", " symbols"))
                    WanPairRow("Interleave depth", pair(dslData, "interleave_depth"))
                    WanPairRow("Interleave delay", pair(dslData, "interleave_delay_ms", " ms"))
                    WanPairRow("CRC errors", pair(dslData, "crc_errors"))
                    WanPairRow("FEC errors", pair(dslData, "fec_errors"))
                    WanPairRow("Data path", dslData.optString("data_path").ifBlank { "—" })
                    WanPairRow("Showtime", dslData.optString("showtime").ifBlank { "—" })
                    WanPairRow("Encapsulation", dslData.optString("link_encapsulation").ifBlank { "—" })
                    WanPairRow("Last updated", relativeTime(routerDslStatus.optString("last_success"), isArabic = isArabic))
                    if (dslState == "stale") MessagePanel("The router is unreachable. Values shown are the last successful DSL sample.", true)
                }
                HorizontalDivider(color = AppDivider)
                Text(uiText("Router connection settings"), color = Ink, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(uiText("Enable DSL monitoring"), color = Ink, modifier = Modifier.weight(1f))
                    Switch(dslEnabled, { dslEnabled = it }, enabled = !busy)
                }
                OutlinedTextField(routerHost, { routerHost = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(uiText("Router IP address")) })
                OutlinedTextField(routerUser, { routerUser = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(uiText("Router username")) })
                OutlinedTextField(
                    routerPass, { routerPass = it }, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text(uiText("Router password")) },
                    placeholder = { Text(uiText(if (routerDslStatus.optBoolean("has_password")) "Stored — leave blank to keep" else "Enter router admin password")) },
                    visualTransformation = PasswordVisualTransformation()
                )
                Button(
                    onClick = {
                        onSaveRouterDsl(dslEnabled, routerHost, routerUser, routerPass)
                        routerPass = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy && routerHost.isNotBlank() && (!dslEnabled || routerUser.isNotBlank())
                ) { Text(uiText("Save router settings")) }
                Text(uiText("Router credentials stay on the Redfield gateway; the app receives only status and line readings."), color = Muted, fontSize = 11.sp)
            }
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(uiText("WAN mode"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(uiText(if (wanEnabled) "WAN (strong) mode enabled" else "LAN mode enabled"), color = Muted, fontSize = 11.sp)
                    }
                    Switch(checked = wanEnabled, onCheckedChange = { wanEnabled = it }, enabled = !busy)
                    IconButton(onClick = { showWanModeDetails = !showWanModeDetails }) {
                        Icon(if (showWanModeDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = uiText(if (showWanModeDetails) "Hide WAN settings" else "Show WAN settings"), tint = Muted)
                    }
                }
                if (showWanModeDetails) {
                    Text(uiText("In strong WAN mode the gateway dials PPPoE itself. The ZTE router must be in Bridge/AP mode."), color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            if (wanEnabled) {
                OutlinedTextField(pppoeUser, { pppoeUser = it }, Modifier.fillMaxWidth(), label = { Text(uiText("PPPoE username")) }, singleLine = true)
                OutlinedTextField(
                    pppoePassword, { pppoePassword = it }, Modifier.fillMaxWidth(),
                    label = { Text(uiText("PPPoE password")) },
                    placeholder = { Text(uiText(if (wanStatus.optBoolean("pppoe_has_password")) "Stored — leave blank to keep" else "Enter ISP password")) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    wanIf, { wanIf = it }, Modifier.fillMaxWidth(),
                    label = { Text(uiText("WAN interface (optional · two-NIC only)")) },
                    placeholder = { Text(uiText("e.g. eth1")) },
                    singleLine = true
                )
                OutlinedButton(
                    onClick = { onTestPppoe(pppoePayload()) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy && pppoeUser.isNotBlank() && pppoePassword.isNotBlank()
                ) { Text(uiText("Test PPPoE connection")) }
                if (pppoeTest != null) {
                    val ok = pppoeTest.optBoolean("ok")
                    MessagePanel(
                        if (ok) {
                            if (isArabic) {
                                "الاختبار نجح · IP المحلي " + pppoeTest.optString("local_ip", "—") +
                                    " · IP الطرف الآخر " + pppoeTest.optString("peer_ip", "—") +
                                    " · الإنترنت " + if (pppoeTest.optBoolean("internet")) "شغال" else "مش واصل"
                            } else {
                                "Test passed · local " + pppoeTest.optString("local_ip", "—") +
                                    " · peer " + pppoeTest.optString("peer_ip", "—") +
                                    " · Internet " + if (pppoeTest.optBoolean("internet")) "reachable" else "unreachable"
                            }
                        } else {
                            if (isArabic) "الاختبار فشل: " + pppoeTest.optString("detail", "مفيش تفاصيل")
                            else "Test " + pppoeTest.optString("status", "failed") + ": " + pppoeTest.optString("detail", "No details")
                        },
                        !ok
                    )
                }
                Button(onClick = { confirm = "apply-wan" }, modifier = Modifier.fillMaxWidth(), enabled = !busy && pppoeUser.isNotBlank()) {
                    Text(uiText("Apply now"))
                }
            } else {
                Button(onClick = { confirm = "apply-lan" }, modifier = Modifier.fillMaxWidth(), enabled = activeWan && !busy) {
                    Text(uiText("Revert to LAN"))
                }
                Text(uiText("Return the router to routed/NAT mode before applying LAN mode."), color = Muted, fontSize = 11.sp)
            }
            Text(uiText("A topology change rewires the gateway and schedules a gateway restart. Internet may be interrupted until it reconnects."), color = Muted, fontSize = 11.sp)
                }
            }
        }

    }

    if (confirm.isNotBlank()) {
        val title = when (confirm) {
            "apply-wan" -> "Apply WAN (strong) mode?"
            "apply-lan" -> "Revert to LAN mode?"
            "mtu" -> "Apply PPPoE MTU/MRU?"
            "renew" -> "Renew the public IP?"
            else -> "Reboot router?"
        }
        val warning = when (confirm) {
            "apply-wan" -> "The gateway will reconfigure interfaces and DNS/DHCP, dial PPPoE and schedule its own restart. The router must already be in Bridge/AP mode."
            "apply-lan" -> "The gateway will restore LAN topology and schedule a restart. Put the router back into routed/NAT mode first."
            "mtu" -> if (isArabic) "هيتم ضبط MTU وMRU على " + mtuValue + ". خدمة PPPoE بس هتتعاد، والنت ممكن يفصل لحظات." else "MTU and MRU will both be set to " + mtuValue + ". Only the PPPoE service will restart; Internet may pause briefly."
            "renew" -> "The gateway will restart the PPPoE dial to request a new public IP. Internet will pause briefly during reconnection."
            else -> "This restarts the router. DSL, Wi-Fi and Internet will be unavailable for several minutes."
        }
        AlertDialog(
            onDismissRequest = { confirm = "" },
            title = { Text(uiText(title)) },
            text = { Text(uiText(warning)) },
            confirmButton = {
                TextButton(onClick = {
                    val action = confirm
                    confirm = ""
                    when (action) {
                        "apply-wan" -> onApplyWan(pppoePayload().put("topology", "wan"))
                        "apply-lan" -> onApplyWan(JSONObject().put("topology", "lan"))
                        "mtu" -> mtuValue.toIntOrNull()?.let(onApplyMtu)
                        "renew" -> onRenewWan()
                        "router" -> onRebootRouter()
                    }
                }) { Text(uiText("Confirm"), color = if (confirm == "router") Danger else MaterialTheme.colorScheme.primary) }
            },
            dismissButton = { TextButton(onClick = { confirm = "" }) { Text(uiText("Cancel")) } }
        )
    }
}

@Composable
private fun WanSectionCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = AppSurface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(uiText(title), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(uiText(subtitle), color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            content()
        }
    }
}

@Composable
private fun WanMetric(label: String, value: String, modifier: Modifier = Modifier, suffix: String = "", valueColor: Color = Ink) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(uiText(label), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
        Text(uiText(value) + suffix, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}


private fun nextDailyMillis(time: String, nowMillis: Long): Long? {
    val parts = time.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: return null
    val calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Africa/Cairo"))
    calendar.timeInMillis = nowMillis
    calendar.set(java.util.Calendar.HOUR_OF_DAY, hour)
    calendar.set(java.util.Calendar.MINUTE, minute)
    calendar.set(java.util.Calendar.SECOND, 0)
    calendar.set(java.util.Calendar.MILLISECOND, 0)
    if (calendar.timeInMillis <= nowMillis) calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
    return calendar.timeInMillis
}

@Composable
private fun WanTimeButton(label: String, value: String, enabled: Boolean, modifier: Modifier = Modifier, onPick: (String) -> Unit) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            val parts = value.split(":")
            android.app.TimePickerDialog(
                context,
                { _, hour, minute -> onPick(String.format(java.util.Locale.US, "%02d:%02d", hour, minute)) },
                parts.getOrNull(0)?.toIntOrNull() ?: 0,
                parts.getOrNull(1)?.toIntOrNull() ?: 0,
                true
            ).show()
        },
        modifier = modifier,
        enabled = enabled
    ) { Text(uiText(label) + ": " + value) }
}

private data class PeakRow(val start: String, val end: String, val down: String, val up: String)

@Composable
private fun WanPeakCard(peak: JSONObject, busy: Boolean, onSave: (JSONObject) -> Unit) {
    var enabled by remember(peak) { mutableStateOf(peak.optBoolean("peak_enabled")) }
    var rows by remember(peak) {
        val items = peak.optJSONArray("peak_periods")
        mutableStateOf((0 until (items?.length() ?: 0)).mapNotNull { index ->
            items?.optJSONObject(index)?.let {
                PeakRow(it.optString("start"), it.optString("end"), it.optDouble("down", 0.0).toEditable(), it.optDouble("up", 0.0).toEditable())
            }
        })
    }
    fun update(index: Int, row: PeakRow) {
        rows = rows.mapIndexed { i, old -> if (i == index) row else old }
    }
    val valid = rows.all {
        it.start != it.end &&
            (it.down.ifBlank { "0" }.toDoubleOrNull() ?: -1.0) >= 0.0 &&
            (it.up.ifBlank { "0" }.toDoubleOrNull() ?: -1.0) >= 0.0
    }

    WanSectionCard("Peak-hour limits", "These speeds replace the line totals during the set times. 0 = unchanged.") {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(uiText("Enable peak-hour limits"), color = Ink, modifier = Modifier.weight(1f))
            Switch(enabled, { enabled = it }, enabled = !busy)
        }
        if (peak.optJSONObject("peak_active") != null) {
            Text(uiText("Peak limits are active now"), color = Amber, fontSize = 12.sp)
        }
        if (rows.isEmpty()) Text(uiText("No periods yet"), color = Muted, fontSize = 12.sp)
        rows.forEachIndexed { index, row ->
            HorizontalDivider(color = AppDivider)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WanTimeButton("From", row.start, !busy, Modifier.weight(1f)) { update(index, row.copy(start = it)) }
                WanTimeButton("To", row.end, !busy, Modifier.weight(1f)) { update(index, row.copy(end = it)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(row.down, { update(index, row.copy(down = it)) }, modifier = Modifier.weight(1f), singleLine = true, label = { Text(uiText("Download Mbps")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(row.up, { update(index, row.copy(up = it)) }, modifier = Modifier.weight(1f), singleLine = true, label = { Text(uiText("Upload Mbps")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
            TextButton(onClick = { rows = rows.filterIndexed { i, _ -> i != index } }, enabled = !busy) { Text(uiText("Remove period")) }
        }
        OutlinedButton(onClick = { rows = rows + PeakRow("18:00", "00:00", "0", "0") }, modifier = Modifier.fillMaxWidth(), enabled = !busy && rows.size < 12) {
            Text(uiText("Add period"))
        }
        Button(
            onClick = {
                val periods = org.json.JSONArray()
                rows.forEach {
                    periods.put(JSONObject().put("start", it.start).put("end", it.end)
                        .put("down", it.down.ifBlank { "0" }.toDouble()).put("up", it.up.ifBlank { "0" }.toDouble()))
                }
                onSave(JSONObject().put("peak_enabled", enabled).put("peak_periods", periods))
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy && valid
        ) { Text(uiText("Save peak limits")) }
    }
}

@Composable
private fun WanRenewCountdown(
    enabled: Boolean,
    linkUp: Boolean,
    lastRenewed: String,
    intervalMinutes: Int,
    dailyTime: String?,
    dailyNext: String,
    nowMillis: Long
) {
    val lastMillis = remember(lastRenewed) { parseTimestampMillis(lastRenewed) }
    val intervalMs = intervalMinutes.coerceAtLeast(5).toLong() * 60_000L
    // Daily mode counts to the gateway's next run; the interval mode counts from the last renewal.
    val dailyTarget = dailyTime?.let { time ->
        parseTimestampMillis(dailyNext)?.takeIf { it > nowMillis } ?: nextDailyMillis(time, nowMillis)
    }
    val remainingMs = if (dailyTime != null) {
        dailyTarget?.let { (it - nowMillis).coerceAtLeast(0L) }
    } else {
        lastMillis?.let { (it + intervalMs - nowMillis).coerceAtLeast(0L) }
    }
    val isDue = enabled && linkUp && remainingMs == 0L
    val label = when {
        !enabled -> "Auto-renew disabled"
        !linkUp -> "Paused · PPPoE offline"
        remainingMs == null -> "Waiting for first renewal timestamp"
        isDue -> "Renewal due · waiting for gateway"
        else -> "Next automatic renewal"
    }
    val value = when {
        !enabled -> "OFF"
        !linkUp -> "PAUSED"
        remainingMs == null -> "—"
        else -> {
            val totalSeconds = (remainingMs ?: 0L) / 1_000L
            val hours = totalSeconds / 3_600L
            val minutes = (totalSeconds % 3_600L) / 60L
            val seconds = totalSeconds % 60L
            String.format(java.util.Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        }
    }
    val tint = when {
        !enabled || !linkUp -> Muted
        isDue -> Color(0xFFF59E0B)
        else -> Color(0xFF22C55E)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isDue) Color(0x1AF59E0B) else AppSurfaceAlt.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.28f))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(uiText("AUTO-RENEW COUNTDOWN"), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                Text(uiText(label), color = Muted, fontSize = 10.sp)
            }
            Text(uiText(value), color = tint, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

@Composable
private fun WanAutoRebootCountdown(
    enabled: Boolean,
    linkUp: Boolean,
    nextAtSeconds: Double,
    nowMillis: Long,
    available: Boolean
) {
    val nextMillis = if (nextAtSeconds.isFinite() && nextAtSeconds > 0.0)
        (nextAtSeconds * 1_000.0).toLong() else null
    val remaining = nextMillis?.let { (it - nowMillis).coerceAtLeast(0L) }
    val due = enabled && linkUp && remaining == 0L
    val label = when {
        !available -> "Auto reboot API unavailable"
        !enabled -> "Auto reboot disabled"
        !linkUp -> "Paused · PPPoE offline"
        nextMillis == null -> "Waiting for next reboot time"
        due -> "Reboot due · waiting for gateway"
        else -> "Next automatic router reboot"
    }
    val value = when {
        !available -> "N/A"
        !enabled -> "OFF"
        !linkUp -> "PAUSED"
        remaining == null -> "—"
        else -> {
            val totalSeconds = remaining / 1_000L
            String.format(java.util.Locale.US, "%02d:%02d:%02d",
                totalSeconds / 3_600L, (totalSeconds % 3_600L) / 60L, totalSeconds % 60L)
        }
    }
    val tint = when {
        !available || !enabled || !linkUp -> Muted
        due -> Color(0xFFF59E0B)
        else -> Color(0xFF22C55E)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (due) Color(0x1AF59E0B) else AppSurfaceAlt.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.28f))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(uiText("AUTO REBOOT IN"), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                Text(uiText(label), color = Muted, fontSize = 10.sp)
            }
            Text(uiText(value), color = tint, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

@Composable
private fun WanPairRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(uiText(label), color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text(uiText(value), color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.35f))
    }
}

@Composable
private fun AddUserDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(uiText("Add user")) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text(uiText("User name")) }, singleLine = true)
            Text(uiText("A new user will use the server's automatic quota policy. You can adjust details from the server dashboard."), color = Muted, fontSize = 12.sp)
        }
    }, confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onAdd(name.trim()) }, enabled = name.isNotBlank()) { Text(uiText("Create")) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(uiText("Cancel")) } })
}


@Composable
private fun AddDeviceDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var mac by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(uiText("Add device")) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text(uiText("Device name")) }, singleLine = true)
            OutlinedTextField(mac, { mac = it }, label = { Text(uiText("MAC address")) }, placeholder = { Text(uiText("aa:bb:cc:dd:ee:ff")) }, singleLine = true)
            Text(uiText("The server creates an automatic user account for the new device."), color = Muted, fontSize = 12.sp)
        }
    }, confirmButton = { TextButton(onClick = { if (mac.isNotBlank()) onAdd(name.trim(), mac.trim()) }, enabled = mac.contains(":") && mac.length >= 11) { Text(uiText("Create")) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(uiText("Cancel")) } })
}

@Composable
private fun TopUpDialog(title: String, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amount by remember { mutableStateOf("5") }
    val parsed = amount.toDoubleOrNull()
    AlertDialog(onDismissRequest = onDismiss, title = { Text(uiText(title)) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(amount, { amount = it }, label = { Text(uiText("Additional GB")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            Text(uiText("The extra allowance is added immediately by the server."), color = Muted, fontSize = 12.sp)
        }
    }, confirmButton = { TextButton(onClick = { parsed?.let(onConfirm) }, enabled = parsed != null && parsed > 0) { Text(uiText("Top up")) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(uiText("Cancel")) } })
}

@Composable
private fun AddDnsRuleDialog(onDismiss: () -> Unit, onAdd: (String, String, String, Int?) -> Unit) {
    var domain by remember { mutableStateOf("") }
    var action by remember { mutableStateOf("block") }
    var scope by remember { mutableStateOf("global") }
    var scopeId by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(uiText("Add DNS rule")) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(domain, { domain = it }, label = { Text(uiText("Domain")) }, placeholder = { Text(uiText("example.com")) }, singleLine = true)
            Text(uiText("Action"), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = action == "block", onClick = { action = "block" }, label = { Text(uiText("Block")) })
                FilterChip(selected = action == "allow", onClick = { action = "allow" }, label = { Text(uiText("Allow")) })
            }
            Text(uiText("Scope"), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("global", "user", "device").forEach { value -> FilterChip(selected = scope == value, onClick = { scope = value }, label = { Text(value.replaceFirstChar { it.uppercase() }) }) }
            }
            if (scope != "global") OutlinedTextField(scopeId, { scopeId = it.filter(Char::isDigit) }, label = { Text(uiText(if (scope == "user") "User ID" else "Device ID")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
    }, confirmButton = {
        TextButton(onClick = { onAdd(domain.trim(), action, scope, if (scope == "global") null else scopeId.toIntOrNull()) }, enabled = domain.isNotBlank() && (scope == "global" || scopeId.toIntOrNull() != null)) { Text(uiText("Add rule")) }
    }, dismissButton = { TextButton(onClick = onDismiss) { Text(uiText("Cancel")) } })
}

@Composable
private fun ConfirmDialog(title: String, message: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(uiText(title)) }, text = { Text(uiText(message)) }, confirmButton = { TextButton(onClick = onConfirm) { Text(uiText("Confirm"), color = Danger) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(uiText("Cancel")) } })
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(uiText(title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
        Text(uiText(subtitle), color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun MetricCard(title: String, value: String, subtitle: String, accent: Color, modifier: Modifier = Modifier) {
    Card(modifier.border(1.dp, AppDivider.copy(alpha = .55f), RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = AppSurface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(color = accent.copy(alpha = .12f), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(32.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.CheckCircle, null, tint = accent, modifier = Modifier.size(18.dp)) }
            }
            Text(ltrText(value), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(uiText(title), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Text(uiText(subtitle), fontSize = 11.sp, color = Muted)
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(shape = RoundedCornerShape(50), color = color.copy(alpha = .12f)) {
        Text(uiText(text), modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .4.sp)
    }
}

@Composable
private fun QuickAction(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick).border(1.dp, AppDivider.copy(alpha = .58f), RoundedCornerShape(20.dp)), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = AppSurface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(14.dp), color = Blue.copy(alpha = .12f), modifier = Modifier.size(46.dp)) { Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = Blue, modifier = Modifier.size(22.dp)) } }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(uiText(title), fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 14.sp)
                Text(uiText(subtitle), color = Muted, fontSize = 11.sp)
            }
            Text(uiText("›"), color = Muted, fontSize = 24.sp)
        }
    }
}

@Composable
private fun SettingsCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth().border(1.dp, AppDivider.copy(alpha = .58f), RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = AppSurface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(uiText(title), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
            Text(uiText(subtitle), color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
            content()
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(uiText(title), fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Ink)
            Text(uiText(subtitle), fontSize = 11.sp, color = Muted)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun MessagePanel(message: String, isError: Boolean, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = if (isError) ErrorSurface else SuccessSurface) {
        Text(uiText(message), Modifier.padding(11.dp), color = if (isError) MessageErrorText else MessageSuccessText, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Icon(Icons.Filled.Dashboard, contentDescription = null, tint = Color(0xFF9AA7BD), modifier = Modifier.size(32.dp))
        Text(uiText(title), fontWeight = FontWeight.SemiBold, color = Ink)
        Text(uiText(subtitle), color = Muted, fontSize = 12.sp)
    }
}

// All API fields ending in _gb use decimal gigabytes (1 GB = 1,000,000,000 bytes).
// Prefer the server's explicit GB totals; only convert raw byte counters as a fallback.
internal fun JSONObject.dailyUsageGb(): Double {
    val explicitTotal = optDouble("total_gb", Double.NaN)
    if (explicitTotal.isFinite() && explicitTotal >= 0.0) return explicitTotal

    val downloadGb = optDouble("download_gb", Double.NaN)
    val uploadGb = optDouble("upload_gb", Double.NaN)
    if (downloadGb.isFinite() || uploadGb.isFinite()) {
        return downloadGb.takeIf { it.isFinite() && it >= 0.0 }.orZeroGb() +
            uploadGb.takeIf { it.isFinite() && it >= 0.0 }.orZeroGb()
    }

    val totalBytes = optLong("total_bytes", -1L)
    if (totalBytes >= 0L) return totalBytes.toDouble() / 1_000_000_000.0

    val downBytes = optLong("down_bytes", -1L)
    val upBytes = optLong("up_bytes", -1L)
    if (downBytes >= 0L || upBytes >= 0L) {
        return (downBytes.coerceAtLeast(0L).toDouble() + upBytes.coerceAtLeast(0L).toDouble()) / 1_000_000_000.0
    }

    return optDouble("used_gb", optDouble("usage_gb", 0.0)).coerceAtLeast(0.0)
}

private fun Double?.orZeroGb(): Double = this ?: 0.0

private fun Double.fmt(): String = if (this.isFinite()) String.format(java.util.Locale.US, "%.1f", this) else "0.0"
private fun Double.fmtMbps(): String = if (this.isFinite()) String.format(java.util.Locale.US, "%.2f", this.coerceAtLeast(0.0)) else "0.00"
private fun Double.toEditable(): String = if (this.isFinite()) this.toString().trimEnd('0').trimEnd('.').ifBlank { "0" } else "0"
private fun JSONArray?.toObjectList(): List<JSONObject> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optJSONObject(it) }
}
private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optString(it, null)?.takeIf(String::isNotBlank) }
}

private fun normalizeServerUrl(value: String): String {
    val clean = value.trim().trimEnd('/')
    val uri = Uri.parse(clean)
    require(uri.host != null && (uri.scheme == "http" || uri.scheme == "https")) { "Enter a valid server URL beginning with http:// or https://." }
    require(uri.userInfo.isNullOrBlank()) { "Do not include a username or password in the server URL." }
    return clean
}

private lateinit var activeApiForComposable: ApiClient

/* API bridge for compact composable callbacks. It is set from each screen action before use. */
private suspend fun apiPostCompat(path: String, body: JSONObject) { activeApiForComposable.postObject(path, body) }
private suspend fun apiPatchCompat(path: String, body: JSONObject) { activeApiForComposable.patchObject(path, body) }
private suspend fun apiDeleteCompat(path: String) { activeApiForComposable.deleteObject(path) }
