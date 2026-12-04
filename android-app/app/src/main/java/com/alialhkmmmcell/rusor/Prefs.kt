package com.alialhkmmmcell.rusor

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class Mod(
    val id: String, val name: String, val type: String, val code: String,
    val enabled: Boolean = true, val match: String = "*", val runAt: String = "end",
    val permissions: MutableList<String> = mutableListOf("dom")
)
data class CustomButton(val id: String, val label: String, val action: String, val value: String = "")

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
    var mods: MutableList<Mod> = mutableListOf(),
    var customButtons: MutableList<CustomButton> = mutableListOf(),
    var blockedHosts: MutableList<String> = mutableListOf(),
    var textZoom: Int = 100,
    var allowPopupsSameWindow: Boolean = true,
    var thirdPartyCookies: Boolean = true,
    var allowFileAccess: Boolean = false,
    var allowMixedContent: Boolean = true,
    var showHomeBtn: Boolean = true,
    var showReloadBtn: Boolean = true,
    var showForwardBtn: Boolean = true,
    var showBackBtn: Boolean = true,
    var showSettingsBtn: Boolean = true,
    var toolbarPosition: String = "top", // top|bottom
    var allowDownloads: Boolean = true,
    var allowCamera: Boolean = false,
    var allowMic: Boolean = false,
    var allowLocation: Boolean = false,
    var appDisplayName: String = "Rusor",
    var layoutJson: String = "[]",
    var extensionApiEnabled: Boolean = true,
    var modSandboxWarnings: Boolean = true,
    var backgroundImageUri: String = "",
    var backgroundImageOpacity: Int = 20
)

object Prefs {
    private const val FILE = "rusor_config.json"
    fun load(ctx: Context): BrowserConfig {
        val f = File(ctx.filesDir, FILE)
        if (!f.exists()) return BrowserConfig().also { save(ctx, it) }
        return try { fromJson(JSONObject(f.readText())) } catch (_: Exception) { BrowserConfig() }
    }
    fun save(ctx: Context, cfg: BrowserConfig) { File(ctx.filesDir, FILE).writeText(toJson(cfg).toString(2)) }
    fun exportJson(cfg: BrowserConfig): String = toJson(cfg).toString(2)
    fun importJson(ctx: Context, text: String): BrowserConfig = fromJson(JSONObject(text)).also { save(ctx, it) }

    private fun jarr(list: List<String>) = JSONArray().apply { list.forEach { put(it) } }
    private fun slist(arr: JSONArray?): MutableList<String> = mutableListOf<String>().apply {
        if (arr != null) for (i in 0 until arr.length()) arr.optString(i)?.let { if (it.isNotBlank()) add(it) }
    }

    private fun toJson(c: BrowserConfig): JSONObject = JSONObject().apply {
        put("homeUrl", c.homeUrl); put("searchUrl", c.searchUrl)
        put("bgColor", c.bgColor); put("toolbarColor", c.toolbarColor); put("accentColor", c.accentColor)
        put("textColor", c.textColor); put("urlBarColor", c.urlBarColor); put("userAgent", c.userAgent)
        put("desktopMode", c.desktopMode); put("javaScriptEnabled", c.javaScriptEnabled)
        put("domStorageEnabled", c.domStorageEnabled); put("forceDark", c.forceDark)
        put("showProgress", c.showProgress); put("customCss", c.customCss)
        put("textZoom", c.textZoom)
        put("allowPopupsSameWindow", c.allowPopupsSameWindow); put("thirdPartyCookies", c.thirdPartyCookies)
        put("allowFileAccess", c.allowFileAccess); put("allowMixedContent", c.allowMixedContent)
        put("showHomeBtn", c.showHomeBtn); put("showReloadBtn", c.showReloadBtn); put("showForwardBtn", c.showForwardBtn)
        put("showBackBtn", c.showBackBtn); put("showSettingsBtn", c.showSettingsBtn)
        put("toolbarPosition", c.toolbarPosition); put("allowDownloads", c.allowDownloads)
        put("allowCamera", c.allowCamera); put("allowMic", c.allowMic); put("allowLocation", c.allowLocation)
        put("appDisplayName", c.appDisplayName); put("layoutJson", c.layoutJson)
        put("extensionApiEnabled", c.extensionApiEnabled); put("modSandboxWarnings", c.modSandboxWarnings)
        put("backgroundImageUri", c.backgroundImageUri); put("backgroundImageOpacity", c.backgroundImageOpacity)
        put("mods", JSONArray().apply { c.mods.forEach { m -> put(JSONObject().apply {
            put("id", m.id); put("name", m.name); put("type", m.type); put("code", m.code)
            put("enabled", m.enabled); put("match", m.match); put("runAt", m.runAt)
            put("permissions", jarr(m.permissions))
        }) } })
        put("customButtons", JSONArray().apply { c.customButtons.forEach { b -> put(JSONObject().apply {
            put("id", b.id); put("label", b.label); put("action", b.action); put("value", b.value)
        }) } })
        put("blockedHosts", jarr(c.blockedHosts))
    }

    private fun fromJson(o: JSONObject): BrowserConfig = BrowserConfig(
        homeUrl = o.optString("homeUrl", "https://www.google.com"),
        searchUrl = o.optString("searchUrl", "https://www.google.com/search?q=%s"),
        bgColor = o.optString("bgColor", "#111111"), toolbarColor = o.optString("toolbarColor", "#1B1B1B"),
        accentColor = o.optString("accentColor", "#DC2626"), textColor = o.optString("textColor", "#FFFFFF"),
        urlBarColor = o.optString("urlBarColor", "#2A2A2A"), userAgent = o.optString("userAgent", ""),
        desktopMode = o.optBoolean("desktopMode", false), javaScriptEnabled = o.optBoolean("javaScriptEnabled", true),
        domStorageEnabled = o.optBoolean("domStorageEnabled", true), forceDark = o.optBoolean("forceDark", false),
        showProgress = o.optBoolean("showProgress", true), customCss = o.optString("customCss", ""),
        textZoom = o.optInt("textZoom", 100),
        allowPopupsSameWindow = o.optBoolean("allowPopupsSameWindow", true),
        thirdPartyCookies = o.optBoolean("thirdPartyCookies", true),
        allowFileAccess = o.optBoolean("allowFileAccess", false),
        allowMixedContent = o.optBoolean("allowMixedContent", true),
        showHomeBtn = o.optBoolean("showHomeBtn", true), showReloadBtn = o.optBoolean("showReloadBtn", true),
        showForwardBtn = o.optBoolean("showForwardBtn", true), showBackBtn = o.optBoolean("showBackBtn", true),
        showSettingsBtn = o.optBoolean("showSettingsBtn", true), toolbarPosition = o.optString("toolbarPosition", "top"),
        allowDownloads = o.optBoolean("allowDownloads", true), allowCamera = o.optBoolean("allowCamera", false),
        allowMic = o.optBoolean("allowMic", false), allowLocation = o.optBoolean("allowLocation", false),
        appDisplayName = o.optString("appDisplayName", "Rusor"), layoutJson = o.optString("layoutJson", "[]"),
        extensionApiEnabled = o.optBoolean("extensionApiEnabled", true), modSandboxWarnings = o.optBoolean("modSandboxWarnings", true),
        backgroundImageUri = o.optString("backgroundImageUri", ""), backgroundImageOpacity = o.optInt("backgroundImageOpacity", 20),
        mods = mutableListOf<Mod>().apply {
            val arr = o.optJSONArray("mods") ?: JSONArray()
            for (i in 0 until arr.length()) { val m = arr.optJSONObject(i) ?: continue
                add(Mod(m.optString("id","mod-$i"), m.optString("name","Mod $i"), m.optString("type","js"),
                    m.optString("code",""), m.optBoolean("enabled",true), m.optString("match","*"), m.optString("runAt","end"),
                    slist(m.optJSONArray("permissions")).ifEmpty { mutableListOf("dom") }))
            }
        },
        customButtons = mutableListOf<CustomButton>().apply {
            val arr = o.optJSONArray("customButtons") ?: JSONArray()
            for (i in 0 until arr.length()) { val b = arr.optJSONObject(i) ?: continue
                add(CustomButton(b.optString("id","btn-$i"), b.optString("label","B"), b.optString("action","js"), b.optString("value","")))
            }
        },
        blockedHosts = slist(o.optJSONArray("blockedHosts"))
    )
}