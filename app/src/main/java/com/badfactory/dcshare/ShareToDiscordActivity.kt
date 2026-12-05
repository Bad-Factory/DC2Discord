package com.badfactory.dcshare

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import java.util.regex.Pattern

class ShareToDiscordActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rawText = intent?.getStringExtra(Intent.EXTRA_TEXT)
        if (rawText.isNullOrBlank()) {
            finish()
            return
        }

        val configManager = ConfigManager(applicationContext)
        val config = configManager.getCachedConfig()
        val targetText = resolveText(rawText, config)

        if (targetText != null) {
            sendToDiscord(targetText)
        }

        // 다음 공유를 위해 백그라운드에서 config.json 갱신
        configManager.refreshInBackground()
        finish()
    }

    private fun resolveText(rawText: String, config: ProxyConfig): String? {
        val urlPattern = Pattern.compile("https?://\\S+")
        val matcher = urlPattern.matcher(rawText)

        if (!matcher.find()) {
            return if (config.fallbackToOriginal) stripQueryAndFragment(rawText.trim()) else null
        }

        matcher.reset()
        val sb = StringBuffer()
        var anyResolved = false

        while (matcher.find()) {
            val matchedUrl = matcher.group()
            val resolvedUrl = resolveSingleUrl(matchedUrl, config)
            if (resolvedUrl != null) {
                anyResolved = true
                matcher.appendReplacement(sb, Matcher.quoteReplacement(resolvedUrl))
            } else {
                val cleanedFallback = stripQueryAndFragment(matchedUrl)
                matcher.appendReplacement(sb, Matcher.quoteReplacement(cleanedFallback))
            }
        }
        matcher.appendTail(sb)

        val result = sb.toString()
        return if (anyResolved || config.fallbackToOriginal) {
            result
        } else {
            null
        }
    }

    private fun resolveSingleUrl(rawUrl: String, config: ProxyConfig): String? {
        val cleanInput = stripQueryAndFragment(rawUrl)
        val uri = try {
            Uri.parse(cleanInput)
        } catch (_: Exception) {
            return cleanInput
        }

        val host = uri.host?.lowercase() ?: return cleanInput
        val normalizedPath = normalizePathForHost(host, uri.encodedPath ?: "")
        val proxyHost = findProxyHost(host, config)

        if (proxyHost != null) {
            return buildCleanUrl(
                scheme = uri.scheme ?: "https",
                host = proxyHost,
                encodedPath = normalizedPath
            )
        }

        return if (config.fallbackToOriginal) {
            buildCleanUrl(
                scheme = uri.scheme ?: "https",
                host = uri.host ?: host,
                encodedPath = normalizedPath
            )
        } else {
            null
        }
    }

    private fun findProxyHost(host: String, config: ProxyConfig): String? {
        config.proxies[host]?.firstOrNull()?.let { return it }

        val withoutWww = host.removePrefix("www.")
        config.proxies[withoutWww]?.firstOrNull()?.let { return it }

        if (host == "mobile.x.com") {
            config.proxies["x.com"]?.firstOrNull()?.let { return it }
        }
        if (host == "mobile.twitter.com") {
            config.proxies["twitter.com"]?.firstOrNull()?.let { return it }
        }

        return null
    }

    private fun normalizePathForHost(host: String, encodedPath: String): String {
        val cleanHost = host.removePrefix("www.").removePrefix("mobile.")
        if (cleanHost == "x.com" || cleanHost == "twitter.com") {
            // 예: /ken803s/status/2128428690220708235/video/1 -> /ken803s/status/2128428690220708235
            val statusMatch = Regex("^(/[^/]+/status/\\d+)(?:/.*)?$").find(encodedPath)
            if (statusMatch != null) {
                return statusMatch.groupValues[1]
            }
        }
        return encodedPath
    }

    private fun buildCleanUrl(scheme: String, host: String, encodedPath: String): String {
        val safePath = if (encodedPath.isEmpty() || encodedPath.startsWith("/")) {
            encodedPath
        } else {
            "/$encodedPath"
        }
        return "$scheme://$host$safePath"
    }

    private fun stripQueryAndFragment(value: String): String {
        val qIdx = value.indexOf('?')
        val hIdx = value.indexOf('#')
        val cutIdx = when {
            qIdx >= 0 && hIdx >= 0 -> minOf(qIdx, hIdx)
            qIdx >= 0 -> qIdx
            hIdx >= 0 -> hIdx
            else -> -1
        }
        return if (cutIdx >= 0) value.substring(0, cutIdx) else value
    }

    private fun sendToDiscord(urlToShare: String) {
        val discordIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, urlToShare)
            setPackage("com.discord")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            startActivity(discordIntent)
        } catch (_: ActivityNotFoundException) {
            startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, urlToShare)
                    },
                    null
                )
            )
        }
    }

    companion object {
        fun openInDcApp(context: Context, url: String) {
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                setPackage("com.dcinside.app")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(viewIntent)
            } catch (_: ActivityNotFoundException) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
    }
}
