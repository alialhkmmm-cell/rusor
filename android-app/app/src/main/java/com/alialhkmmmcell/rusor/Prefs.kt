package com.alialhkmmmcell.rusor

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class Mod(
    val id: String,
    val name: String,
    val type: String, // "css" or "js"
    val code: String,
    val enabled: Boolean = true,
    val match: String = "*"
)

data class BrowserConfig(
    var homeUrl: String = "https://www.google.com",
    var searchUrl: String = "https://www.google.com/search?q=%s",
    var bgColor: String = "#111111",
    var toolbarColor: String = "#1B1B1B",
    var accentColor: String = "#DC2626",
    var textColor: String = "#FFFFFF",
    var urlBarColor: String = "#2A2A2A",
    var userAgent: String = "",
    var desktopMode: Boolean = false,
    var javaScriptEnabled: Boolean = true,
    var domStorageEnabled: Boolean = true,
    var forceDark: Boolean = false,
    var showProgress: Boolean = true,
    var customCss: String = "",
    var mods: MutableList<Mod> = mutableListOf()
)

object Prefs {
    private const val FILE = "rusor_config.json"

    fun load(ctx: Context): BrowserConfig {
        val f = File(ctx.filesDir, FILE)
        if (!f.exists()) return BrowserConfig().also { save(ctx, it) }
        return try { fromJson(JSONObject(f.readText())) } catch (_: Exception) { BrowserConfig() }
    }

    fun save(ctx: Context, cfg: BrowserConfig) {
        File(ctx.filesDir, FILE).writeText(toJson(cfg).toString(2))
    }

    fun exportJson(cfg: BrowserConfig): String = toJson(cfg).toString(2)

    fun importJson(ctx: Context, text: String): BrowserConfig {
        val cfg = fromJson(JSONObject(text))
        save(ctx, cfg)
        return cfg
    }

    private fun toJson(c: BrowserConfig): JSONObject = JSONObject().apply {
        put("homeUrl", c.homeUrl)
        put("searchUrl", c.searchUrl)
        put("bgColor", c.bgColor)
        put("toolbarColor", c.toolbarColor)
        put("accentColor", c.accentColor)
        put("textColor", c.textColor)
        put("urlBarColor", c.urlBarColor)
        put("userAgent", c.userAgent)
        put("desktopMode", c.desktopMode)
        put("javaScriptEnabled", c.javaScriptEnabled)
        put("domStorageEnabled", c.domStorageEnabled)
        put("forceDark", c.forceDark)
        put("showProgress", c.showProgress)
        put("customCss", c.customCss)
        put("mods", JSONArray().apply {
            c.mods.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id); put("name", m.name); put("type", m.type)
                    put("code", m.code); put("enabled", m.enabled); put("match", m.match)
                })
            }
        })
    }

    private fun fromJson(o: JSONObject): BrowserConfig = BrowserConfig(
        homeUrl = o.optString("homeUrl", "https://www.google.com"),
        searchUrl = o.optString("searchUrl", "https://www.google.com/search?q=%s"),
        bgColor = o.optString("bgColor", "#111111"),
        toolbarColor = o.optString("toolbarColor", "#1B1B1B"),
        accentColor = o.optString("accentColor", "#DC2626"),
        textColor = o.optString("textColor", "#FFFFFF"),
        urlBarColor = o.optString("urlBarColor", "#2A2A2A"),
        userAgent = o.optString("userAgent", ""),
        desktopMode = o.optBoolean("desktopMode", false),
        javaScriptEnabled = o.optBoolean("javaScriptEnabled", true),
        domStorageEnabled = o.optBoolean("domStorageEnabled", true),
        forceDark = o.optBoolean("forceDark", false),
        showProgress = o.optBoolean("showProgress", true),
        customCss = o.optString("customCss", ""),
        mods = mutableListOf<Mod>().apply {
            val arr = o.optJSONArray("mods") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i) ?: continue
                add(Mod(
                    id = m.optString("id", "mod-$i"),
                    name = m.optString("name", "Mod $i"),
                    type = m.optString("type", "js"),
                    code = m.optString("code", ""),
                    enabled = m.optBoolean("enabled", true),
                    match = m.optString("match", "*")
                ))
            }
        }
    )
}