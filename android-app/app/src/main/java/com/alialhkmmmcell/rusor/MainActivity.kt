package com.alialhkmmmcell.rusor

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Bitmap
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import android.net.Uri`nimport org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var urlBar: EditText
    private lateinit var progress: ProgressBar
    private lateinit var toolbar: LinearLayout
    private lateinit var root: LinearLayout
    private lateinit var customBtnRow: LinearLayout
    private lateinit var cfg: BrowserConfig
    private var defaultUA: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        root = findViewById(R.id.rootLayout)
        toolbar = findViewById(R.id.toolbar)
        customBtnRow = findViewById(R.id.customBtnRow)
        webView = findViewById(R.id.webview)
        urlBar = findViewById(R.id.urlBar)
        progress = findViewById(R.id.progress)

        cfg = Prefs.load(this)
        defaultUA = webView.settings.userAgentString ?: ""
        setupWebView()
        applyConfig()

        findViewById<ImageButton>(R.id.backBtn).setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        findViewById<ImageButton>(R.id.forwardBtn).setOnClickListener { if (webView.canGoForward()) webView.goForward() }
        findViewById<ImageButton>(R.id.reloadBtn).setOnClickListener { webView.reload() }
        findViewById<ImageButton>(R.id.homeBtn).setOnClickListener { webView.loadUrl(cfg.homeUrl) }
        findViewById<ImageButton>(R.id.settingsBtn).setOnClickListener {
            startActivityForResult(Intent(this, SettingsActivity::class.java), 2001)
        }

        urlBar.setOnEditorActionListener { _, actionId, event ->
            val go = actionId == EditorInfo.IME_ACTION_GO || (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            if (go) { navigate(urlBar.text.toString()); true } else false
        }

        if (savedInstanceState == null) webView.loadUrl(cfg.homeUrl) else webView.restoreState(savedInstanceState)
    }

    private fun setupWebView() {
        CookieManager.getInstance().setAcceptCookie(true)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                val host = request?.url?.host?.lowercase() ?: return null
                if (cfg.blockedHosts.any { h -> host == h.lowercase() || host.endsWith("." + h.lowercase()) }) {
                    return WebResourceResponse("text/plain", "utf-8", "".byteInputStream())
                }
                return null
            }
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                if (cfg.showProgress) progress.visibility = View.VISIBLE
                if (url != null) urlBar.setText(url)
                injectAll(url ?: "", "start")
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                progress.visibility = View.GONE
                injectAll(url ?: "", "end")
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (cfg.showProgress && newProgress in 1..99) View.VISIBLE else View.GONE
            }
        }
        webView.settings.builtInZoomControls = true
        webView.settings.displayZoomControls = false
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
    }

    private fun applyConfig() {
        fun c(hex: String, def: Int) = try { Color.parseColor(hex) } catch (_: Exception) { def }
        root.setBackgroundColor(c(cfg.bgColor, Color.BLACK))
        toolbar.setBackgroundColor(c(cfg.toolbarColor, Color.DKGRAY))
        customBtnRow.setBackgroundColor(c(cfg.toolbarColor, Color.DKGRAY))
        urlBar.setBackgroundColor(c(cfg.urlBarColor, 0xFF2A2A2A.toInt()))
        urlBar.setTextColor(c(cfg.textColor, Color.WHITE))
        progress.progressTintList = android.content.res.ColorStateList.valueOf(c(cfg.accentColor, 0xFFDC2626.toInt()))

        findViewById<ImageButton>(R.id.homeBtn).visibility = if (cfg.showHomeBtn) View.VISIBLE else View.GONE
        findViewById<ImageButton>(R.id.reloadBtn).visibility = if (cfg.showReloadBtn) View.VISIBLE else View.GONE
        findViewById<ImageButton>(R.id.forwardBtn).visibility = if (cfg.showForwardBtn) View.VISIBLE else View.GONE

        webView.settings.javaScriptEnabled = cfg.javaScriptEnabled
        webView.settings.domStorageEnabled = cfg.domStorageEnabled
        webView.settings.textZoom = cfg.textZoom.coerceIn(50, 200)
        webView.settings.allowFileAccess = cfg.allowFileAccess
        webView.settings.mixedContentMode = if (cfg.allowMixedContent) WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE else WebSettings.MIXED_CONTENT_NEVER_ALLOW
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, cfg.thirdPartyCookies)
        webView.settings.userAgentString = when {
            cfg.userAgent.isNotBlank() -> cfg.userAgent
            cfg.desktopMode -> defaultUA.replace("Mobile", "Desktop").replace("Android", "X11") + " RusorDesktop"
            else -> defaultUA
        }
        if (android.os.Build.VERSION.SDK_INT >= 33) webView.settings.isAlgorithmicDarkeningAllowed = cfg.forceDark
        else if (android.os.Build.VERSION.SDK_INT >= 29) { @Suppress("DEPRECATION") webView.settings.forceDark = if (cfg.forceDark) WebSettings.FORCE_DARK_ON else WebSettings.FORCE_DARK_OFF }

        renderCustomButtons()
    }

    private fun renderCustomButtons() {
        customBtnRow.removeAllViews()
        customBtnRow.visibility = if (cfg.customButtons.isEmpty()) View.GONE else View.VISIBLE
        cfg.customButtons.forEach { b ->
            val btn = Button(this).apply {
                text = b.label; textSize = 12f; minWidth = 0; minimumWidth = 0
                setTextColor(try { Color.parseColor(cfg.textColor) } catch (_: Exception) { Color.WHITE })
                setBackgroundColor(try { Color.parseColor(cfg.accentColor) } catch (_: Exception) { 0xFFDC2626.toInt() })
                setPadding(24, 8, 24, 8)
                setOnClickListener { runAction(b.action, b.value) }
            }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.marginEnd = 8; customBtnRow.addView(btn, lp)
        }
    }

    private fun runAction(action: String, value: String) {
        when (action) {
            "url" -> if (value.isNotBlank()) webView.loadUrl(value)
            "js" -> if (value.isNotBlank() && cfg.javaScriptEnabled) webView.evaluateJavascript("(function(){try{${value}\n}catch(e){console.error(e);}})();", null)
            "home" -> webView.loadUrl(cfg.homeUrl)
            "reload" -> webView.reload()
            "back" -> if (webView.canGoBack()) webView.goBack()
            "forward" -> if (webView.canGoForward()) webView.goForward()
            "settings" -> startActivityForResult(Intent(this, SettingsActivity::class.java), 2001)
        }
    }

    private fun matches(pattern: String, url: String): Boolean {
        if (pattern == "*" || pattern.isBlank()) return true
        return Regex("^" + Regex.escape(pattern).replace("\\*", ".*") + "$").matches(url)
    }

    private fun injectAll(url: String, phase: String) {
        if (!cfg.javaScriptEnabled) return
        if (phase == "end") {
            val css = buildString {
                if (cfg.customCss.isNotBlank()) append(cfg.customCss).append("\n")
                cfg.mods.filter { it.enabled && it.type == "css" && matches(it.match, url) }.forEach { append(it.code).append("\n") }
            }
            if (css.isNotBlank()) {
                val js = "(function(){var s=document.getElementById('__rusor_css'); if(!s){s=document.createElement('style');s.id='__rusor_css';(document.head||document.documentElement).appendChild(s);} s.textContent=" + JSONObject.quote(css) + ";})();"
                webView.evaluateJavascript(js, null)
            }
        }
        cfg.mods.filter { it.enabled && it.type == "js" && it.runAt == phase && matches(it.match, url) }.forEach { mod ->
            webView.evaluateJavascript("(function(){try{${mod.code}\n}catch(e){console.error('Rusor mod ${mod.name}',e);}})();", null)
        }
    }

    private fun navigate(input: String) {
        val t = input.trim()
        val url = when {
            t.isEmpty() -> cfg.homeUrl
            t.contains("://") -> t
            t.contains(".") && !t.contains(" ") -> "https://$t"
            else -> cfg.searchUrl.replace("%s", Uri.encode(t))
        }
        webView.loadUrl(url)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 2001) { cfg = Prefs.load(this); applyConfig(); webView.reload() }
    }

    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); webView.saveState(outState) }
    override fun onBackPressed() { if (webView.canGoBack()) webView.goBack() else super.onBackPressed() }
}