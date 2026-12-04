package com.badfactory.dcshare

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle

class ShareToDiscordActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rawUrl = intent?.getStringExtra(Intent.EXTRA_TEXT)
        if (rawUrl.isNullOrEmpty()) {
            finish()
            return
        }

        val configManager = ConfigManager(applicationContext)
        val config = configManager.getCachedConfig()
        val targetUrl = resolveUrl(rawUrl, config)

        if (targetUrl != null) {
            sendToDiscord(targetUrl)
        }

        // 다음 공유를 위해 백그라운드에서 config.json 갱신
        configManager.refreshInBackground()
        finish()
    }

    private fun resolveUrl(rawUrl: String, config: ProxyConfig): String? {
        val uri = Uri.parse(rawUrl)
        val host = uri.host
        val proxyHost = host?.let { config.proxies[it]?.firstOrNull() }

        if (proxyHost != null) {
            return uri.buildUpon()
                .encodedAuthority(proxyHost)
                .build()
                .toString()
        }

        return if (config.fallbackToOriginal) rawUrl else null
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