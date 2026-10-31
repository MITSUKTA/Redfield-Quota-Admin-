package com.ahmed.quotamanager

import java.util.Locale

/**
 * Resolves app/service IDs, labels and observed domains to bundled brand drawables.
 * Name and explicit icon labels win over domains so unrelated recent domains do not
 * replace the service currently shown in the activity tile.
 */
internal fun resolveServiceIconName(
    iconId: String,
    serviceName: String,
    domains: List<String> = emptyList()
): String {
    val key = iconId.trim().lowercase(Locale.US)
    val name = serviceName.trim().lowercase(Locale.US)

    fun fromText(text: String): String? {
        val value = text.lowercase(Locale.US)
        return when {
            value.contains("capcut") || value.contains("cap cut") -> "capcut"
            value.contains("chatgpt") || value.contains("openai") || value.contains("gpt") -> "openai"
            value.contains("youtube") || value.contains("youtu.be") || value.contains("ytimg") ||
                value.contains("googlevideo") || value.contains("youtubei") -> "youtube"
            value.contains("instagram") || value.contains("cdninstagram") || value.contains("ig.me") -> "instagram"
            value.contains("facebook") || value.contains("fbcdn") || value.contains("messenger.com") -> "facebook"
            value.contains("whatsapp") || value.contains("wa.me") -> "whatsapp"
            value.contains("tiktok") || value.contains("bytedance") || value.contains("musical.ly") -> "tiktok"
            value.contains("snapchat") || value.contains("sc-cdn") -> "snapchat"
            value.contains("spotify") || value.contains("scdn.co") -> "spotify"
            value.contains("cloudflare") -> "cloudflare"
            value.contains("amazon") || value.contains("aws") || value.contains("cloudfront.net") -> "amazon"
            value.contains("netflix") || value.contains("nflx") -> "netflix"
            value.contains("discord") -> "discord"
            value.contains("telegram") || value.contains("t.me") -> "telegram"
            value.contains("twitch") || value.contains("ttvnw") -> "twitch"
            value.contains("github") -> "github"
            value.contains("reddit") || value.contains("redd.it") -> "reddit"
            value.contains("pinterest") || value.contains("pinimg") -> "pinterest"
            value.contains("roblox") || value.contains("rbxcdn") -> "roblox"
            value.contains("steam") || value.contains("steampowered") -> "steam"
            value.contains("playstation") || value.contains("sonyentertainmentnetwork") -> "playstation"
            value.contains("epicgames") || value.contains("epic games") -> "epicgames"
            value.contains("twitter") || value.contains("twimg") || value == "x" || value.contains("x.com") -> "twitter"
            value.contains("zoom") -> "zoom"
            value.contains("apple") || value.contains("icloud") -> "apple"
            value.contains("chrome") -> "chrome"
            value.contains("microsoft") || value.contains("outlook") || value.contains("office365") ||
                value.contains("office.com") || value.contains("onedrive") || value.contains("teams.microsoft") ||
                value.contains("bing.com") -> "microsoft"
            value.contains("linkedin") || value.contains("licdn") -> "linkedin"
            value.contains("google") || value.contains("gmail") || value.contains("gstatic") ||
                value.contains("googleapis") || value.contains("googleusercontent") -> "google"
            value == "website" || value.contains("website") -> "website"
            else -> null
        }
    }

    if (key == "ai" || key == "openai" || key == "chatgpt") return "openai"
    fromText("$key $name")?.let { return it }

    for (domain in domains) {
        fromText(domain)?.let { return it }
    }

    val knownDrawableIds = setOf(
        "amazon", "apple", "capcut", "chrome", "cloudflare", "discord", "epicgames",
        "facebook", "github", "google", "instagram", "linkedin", "microsoft", "netflix",
        "openai", "others", "pinterest", "playstation", "reddit", "roblox", "snapchat",
        "spotify", "steam", "telegram", "tiktok", "twitch", "twitter", "website",
        "whatsapp", "youtube", "zoom"
    )
    return key.takeIf { it in knownDrawableIds } ?: "others"
}
