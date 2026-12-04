package com.alialhkmmmcell.rusor

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID

class SettingsActivity : Activity() {
    private lateinit var cfg: BrowserConfig
    private lateinit var modsContainer: LinearLayout
    private lateinit var btnsContainer: LinearLayout
    private val modViews = mutableListOf<ModRow>()
    private val btnViews = mutableListOf<BtnRow>()

    data class ModRow(val enabled: CheckBox, val name: EditText, val type: Spinner, val runAt: Spinner, val match: EditText, val code: EditText, val perms: EditText, val id: String)
    data class BtnRow(val label: EditText, val action: Spinner, val value: EditText, val id: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        cfg = Prefs.load(this)
        modsContainer = findViewById(R.id.modsContainer)
        btnsContainer = findViewById(R.id.btnsContainer)
        bind()
        findViewById<Button>(R.id.addModBtn).setOnClickListener { addModRow(Mod(UUID.randomUUID().toString(), "New mod", "js", "", true, "*", "end", mutableListOf("dom"))) }
        findViewById<Button>(R.id.addBtnBtn).setOnClickListener { addBtnRow(CustomButton(UUID.randomUUID().toString(), "Btn", "js", "")) }
        findViewById<Button>(R.id.saveBtn).setOnClickListener { saveAndClose() }
        findViewById<Button>(R.id.resetBtn).setOnClickListener {
            AlertDialog.Builder(this).setTitle("Reset?").setMessage("Reset all settings, mods, and buttons?")
                .setPositiveButton("Reset") { _, _ -> cfg = BrowserConfig(); Prefs.save(this, cfg); bind() }
                .setNegativeButton("Cancel", null).show()
        }
        findViewById<Button>(R.id.exportBtn).setOnClickListener { exportConfig() }
        findViewById<Button>(R.id.importBtn).setOnClickListener { importConfig() }
        findViewById<Button>(R.id.pickBgBtn).setOnClickListener { pickBackground() }
        findViewById<Button>(R.id.clearBgBtn).setOnClickListener { cfg.backgroundImageUri = ""; Toast.makeText(this, "Background cleared (save to apply)", Toast.LENGTH_SHORT).show() }
        findViewById<TextView>(R.id.configPath).text = "Config: ${filesDir}/rusor_config.json"
    }

    private fun bind() {
        fun set(id: Int, v: String) { findViewById<EditText>(id).setText(v) }
        set(R.id.appDisplayName, cfg.appDisplayName); set(R.id.homeUrl, cfg.homeUrl); set(R.id.searchUrl, cfg.searchUrl); set(R.id.userAgent, cfg.userAgent)
        set(R.id.bgColor, cfg.bgColor); set(R.id.toolbarColor, cfg.toolbarColor); set(R.id.accentColor, cfg.accentColor)
        set(R.id.textColor, cfg.textColor); set(R.id.urlBarColor, cfg.urlBarColor); set(R.id.customCss, cfg.customCss)
        set(R.id.blockedHosts, cfg.blockedHosts.joinToString("\n")); set(R.id.textZoom, cfg.textZoom.toString()); set(R.id.toolbarPosition, cfg.toolbarPosition)
        set(R.id.backgroundImageOpacity, cfg.backgroundImageOpacity.toString())
        fun cb(id:Int, v:Boolean){ findViewById<CheckBox>(id).isChecked=v }
        cb(R.id.jsEnabled,cfg.javaScriptEnabled); cb(R.id.domStorage,cfg.domStorageEnabled); cb(R.id.desktopMode,cfg.desktopMode); cb(R.id.forceDark,cfg.forceDark)
        cb(R.id.showProgress,cfg.showProgress); cb(R.id.thirdPartyCookies,cfg.thirdPartyCookies); cb(R.id.allowFileAccess,cfg.allowFileAccess); cb(R.id.allowMixedContent,cfg.allowMixedContent)
        cb(R.id.allowDownloads,cfg.allowDownloads); cb(R.id.allowCamera,cfg.allowCamera); cb(R.id.allowMic,cfg.allowMic); cb(R.id.allowLocation,cfg.allowLocation)
        cb(R.id.showBackBtn,cfg.showBackBtn); cb(R.id.showForwardBtn,cfg.showForwardBtn); cb(R.id.showReloadBtn,cfg.showReloadBtn); cb(R.id.showHomeBtn,cfg.showHomeBtn); cb(R.id.showSettingsBtn,cfg.showSettingsBtn)
        cb(R.id.extensionApiEnabled,cfg.extensionApiEnabled); cb(R.id.modSandboxWarnings,cfg.modSandboxWarnings)
        modsContainer.removeAllViews(); modViews.clear(); cfg.mods.forEach { addModRow(it) }
        btnsContainer.removeAllViews(); btnViews.clear(); cfg.customButtons.forEach { addBtnRow(it) }
    }

    private fun styledEdit(hint: String, value: String, single: Boolean = true): EditText = EditText(this).apply {
        setText(value); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); this.hint = hint
        setBackgroundColor(Color.parseColor("#2A2A2A")); setPadding(16,16,16,16); isSingleLine = single
    }

    private fun addModRow(m: Mod) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0,12,0,12) }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val enabled = CheckBox(this).apply { isChecked = m.enabled }
        val name = styledEdit("Mod name", m.name).apply { layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        val del = Button(this).apply { text = "X" }
        top.addView(enabled); top.addView(name); top.addView(del)
        val type = Spinner(this).apply { adapter = ArrayAdapter(this@SettingsActivity, android.R.layout.simple_spinner_dropdown_item, listOf("js","css")); setSelection(if (m.type=="css") 1 else 0) }
        val runAt = Spinner(this).apply { adapter = ArrayAdapter(this@SettingsActivity, android.R.layout.simple_spinner_dropdown_item, listOf("end","start")); setSelection(if (m.runAt=="start") 1 else 0) }
        val match = styledEdit("Match pattern (* or https://.../*)", m.match)
        val perms = styledEdit("Permissions (comma): dom,storage,network", m.permissions.joinToString(","))
        val code = styledEdit("JS/CSS code", m.code, false).apply { minLines = 3; gravity = android.view.Gravity.TOP }
        box.addView(top); box.addView(type); box.addView(runAt); box.addView(match); box.addView(perms); box.addView(code)
        val row = ModRow(enabled, name, type, runAt, match, code, perms, m.id)
        del.setOnClickListener { modsContainer.removeView(box); modViews.remove(row) }
        modsContainer.addView(box); modViews.add(row)
    }

    private fun addBtnRow(b: CustomButton) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0,8,0,8) }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val label = styledEdit("Label", b.label).apply { layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        val del = Button(this).apply { text = "X" }
        top.addView(label); top.addView(del)
        val actions = listOf("js","url","home","reload","back","forward","settings")
        val action = Spinner(this).apply { adapter = ArrayAdapter(this@SettingsActivity, android.R.layout.simple_spinner_dropdown_item, actions); setSelection(actions.indexOf(b.action).coerceAtLeast(0)) }
        val value = styledEdit("Value (JS code or URL)", b.value, false).apply { minLines = 2; gravity = android.view.Gravity.TOP }
        box.addView(top); box.addView(action); box.addView(value)
        val row = BtnRow(label, action, value, b.id)
        del.setOnClickListener { btnsContainer.removeView(box); btnViews.remove(row) }
        btnsContainer.addView(box); btnViews.add(row)
    }

    private fun collect(): BrowserConfig {
        fun g(id: Int) = findViewById<EditText>(id).text.toString().trim()
        fun cb(id:Int)=findViewById<CheckBox>(id).isChecked
        return BrowserConfig(
            appDisplayName = g(R.id.appDisplayName).ifEmpty { "Rusor" },
            homeUrl = g(R.id.homeUrl).ifEmpty { "https://www.google.com" },
            searchUrl = g(R.id.searchUrl).ifEmpty { "https://www.google.com/search?q=%s" },
            bgColor = g(R.id.bgColor).ifEmpty { "#111111" }, toolbarColor = g(R.id.toolbarColor).ifEmpty { "#1B1B1B" },
            accentColor = g(R.id.accentColor).ifEmpty { "#DC2626" }, textColor = g(R.id.textColor).ifEmpty { "#FFFFFF" },
            urlBarColor = g(R.id.urlBarColor).ifEmpty { "#2A2A2A" }, userAgent = g(R.id.userAgent),
            desktopMode = cb(R.id.desktopMode), javaScriptEnabled = cb(R.id.jsEnabled), domStorageEnabled = cb(R.id.domStorage),
            forceDark = cb(R.id.forceDark), showProgress = cb(R.id.showProgress), thirdPartyCookies = cb(R.id.thirdPartyCookies),
            allowFileAccess = cb(R.id.allowFileAccess), allowMixedContent = cb(R.id.allowMixedContent), allowDownloads = cb(R.id.allowDownloads),
            allowCamera = cb(R.id.allowCamera), allowMic = cb(R.id.allowMic), allowLocation = cb(R.id.allowLocation),
            showBackBtn = cb(R.id.showBackBtn), showForwardBtn = cb(R.id.showForwardBtn), showReloadBtn = cb(R.id.showReloadBtn),
            showHomeBtn = cb(R.id.showHomeBtn), showSettingsBtn = cb(R.id.showSettingsBtn),
            extensionApiEnabled = cb(R.id.extensionApiEnabled), modSandboxWarnings = cb(R.id.modSandboxWarnings),
            textZoom = g(R.id.textZoom).toIntOrNull()?.coerceIn(50,200) ?: 100,
            toolbarPosition = g(R.id.toolbarPosition).ifEmpty { "top" },
            backgroundImageUri = cfg.backgroundImageUri,
            backgroundImageOpacity = g(R.id.backgroundImageOpacity).toIntOrNull()?.coerceIn(0,100) ?: 20,
            customCss = findViewById<EditText>(R.id.customCss).text.toString(),
            blockedHosts = g(R.id.blockedHosts).lines().map { it.trim() }.filter { it.isNotEmpty() }.toMutableList(),
            mods = modViews.map { r -> Mod(r.id, r.name.text.toString().ifEmpty{"Mod"}, r.type.selectedItem.toString(), r.code.text.toString(), r.enabled.isChecked, r.match.text.toString().ifEmpty{"*"}, r.runAt.selectedItem.toString(), r.perms.text.toString().split(',').map{it.trim()}.filter{it.isNotEmpty()}.toMutableList().ifEmpty{mutableListOf("dom")}) }.toMutableList(),
            customButtons = btnViews.map { r -> CustomButton(r.id, r.label.text.toString().ifEmpty{"Btn"}, r.action.selectedItem.toString(), r.value.text.toString()) }.toMutableList()
        )
    }

    private fun saveAndClose() { try { Prefs.save(this, collect()); setResult(RESULT_OK); finish() } catch (e: Exception) { Toast.makeText(this, "Save failed: ${e.message}", Toast.LENGTH_LONG).show() } }
    private fun pickBackground() { try { startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type="image/*"; addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) }, 1003) } catch (e: Exception) { Toast.makeText(this, e.message, Toast.LENGTH_LONG).show() } }
    private fun exportConfig() { try { startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type="application/json"; putExtra(Intent.EXTRA_TITLE,"rusor-config.json") }, 1001) } catch (e: Exception) { Toast.makeText(this, e.message, Toast.LENGTH_LONG).show() } }
    private fun importConfig() { try { startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type="*/*" }, 1002) } catch (e: Exception) { Toast.makeText(this, e.message, Toast.LENGTH_LONG).show() } }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data ?: return; if (resultCode != RESULT_OK) return
        try {
            if (requestCode == 1001) { contentResolver.openOutputStream(uri)?.use { it.write(Prefs.exportJson(collect()).toByteArray()) }; Toast.makeText(this,"Exported",Toast.LENGTH_SHORT).show() }
            else if (requestCode == 1002) { val text = contentResolver.openInputStream(uri)?.use { BufferedReader(InputStreamReader(it)).readText() } ?: return; cfg = Prefs.importJson(this, text); bind(); Toast.makeText(this,"Imported",Toast.LENGTH_SHORT).show() }
            else if (requestCode == 1003) { try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}; cfg.backgroundImageUri = uri.toString(); Toast.makeText(this,"Background selected (save to apply)",Toast.LENGTH_SHORT).show() }
        } catch (e: Exception) { Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_LONG).show() }
    }
}