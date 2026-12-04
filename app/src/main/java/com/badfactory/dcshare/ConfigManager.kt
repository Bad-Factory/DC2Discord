package com.badfactory.dcshare

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ProxyConfig(
    val fallbackToOriginal: Boolean,
    val proxies: Map<String, List<String>>
)

class ConfigManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("dc_share_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val CONFIG_URL =
            "https://raw.githubusercontent.com/Bad-Factory/dc_discord_share_link_redirect/refs/heads/main/config.json"
        private const val KEY_CACHED_JSON = "cached_config_json"
        private const val ASSET_CONFIG_FILE = "config.json"
        private const val REFRESH_TIMEOUT_MS = 1500
    }

    /**
     * 1순위: SharedPreferences 캐시
     * 2순위: APK 내 assets/config.json
     * 3순위: 빈 설정(원본 폴백 기준)
     */
    fun getCachedConfig(): ProxyConfig {
        val cachedJson = prefs.getString(KEY_CACHED_JSON, null)
        if (!cachedJson.isNullOrBlank()) {
            try {
                return parseJson(cachedJson)
            } catch (_: Exception) {
                // 손상된 캐시 무시
            }
        }

        val assetJson = loadAssetConfigJson()
        if (!assetJson.isNullOrBlank()) {
            try {
                return parseJson(assetJson)
            } catch (_: Exception) {
                // 손상된 에셋 무시
            }
        }

        return emptyConfig()
    }

    private fun loadAssetConfigJson(): String? {
        return try {
            appContext.assets.open(ASSET_CONFIG_FILE).bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * 액티비티 종료 후에도 안전하게 실행되도록 백그라운드 스레드에서 설정 갱신
     */
    fun refreshInBackground() {
        Thread {
            try {
                val url = URL("$CONFIG_URL?t=${System.currentTimeMillis()}")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = REFRESH_TIMEOUT_MS
                    readTimeout = REFRESH_TIMEOUT_MS
                    useCaches = false
                }

                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    parseJson(body) // 유효한 JSON인지 확인
                    prefs.edit().putString(KEY_CACHED_JSON, body).apply()
                }
                conn.disconnect()
            } catch (_: Exception) {
                // 백그라운드 갱신 실패 시 기존 캐시/에셋 유지
            }
        }.apply {
            isDaemon = false
            start()
        }
    }

    private fun parseJson(jsonString: String): ProxyConfig {
        val root = JSONObject(jsonString)
        val fallbackToOriginal = root.optBoolean("fallback_to_original", true)

        val proxyMap = mutableMapOf<String, List<String>>()
        val proxiesObj = root.optJSONObject("proxies")
        if (proxiesObj != null) {
            val keys = proxiesObj.keys()
            while (keys.hasNext()) {
                val originalHost = keys.next()
                val arr = proxiesObj.optJSONArray(originalHost) ?: continue
                val list = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val host = arr.optString(i)
                    if (host.isNotEmpty()) list.add(host)
                }
                if (list.isNotEmpty()) {
                    proxyMap[originalHost] = list
                }
            }
        }

        return ProxyConfig(
            fallbackToOriginal = fallbackToOriginal,
            proxies = proxyMap
        )
    }

    private fun emptyConfig() = ProxyConfig(
        fallbackToOriginal = true,
        proxies = emptyMap()
    )
}