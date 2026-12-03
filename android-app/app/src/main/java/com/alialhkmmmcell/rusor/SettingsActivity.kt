package com.alialhkmmmcell.rusor

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID

class SettingsActivity : Activity() {
    private lateinit var cfg: BrowserConfig
    private lateinit var modsContainer: LinearLayout
    private val modViews = mutableListOf<ModRow>()

    data class ModRow(val enabled: CheckBox, val name: EditText, val type: Spinner, val match: EditText, val code: EditText, val id: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        cfg = Prefs.load(this)
        modsContainer = findViewById(R.id.modsContainer)

        bind()
        findViewById<Button>(R.id.addModBtn).setOnClickListener { addModRow(Mod(UUID.randomUUID().toString(), "New mod", "js", "", true, "*")) }
        findViewById<Button>(R.id.saveBtn).setOnClickListener { saveAndClose() }
        findViewById<Button>(R.id.resetBtn).setOnClickListener {
            AlertDialog.Builder(this).setTitle("Reset?").setMessage("Reset all settings and mods?")
                .setPositiveButton("Reset") { _, _ -> cfg = BrowserConfig(); Prefs.save(this, cfg); bind() }
                .setNegativeButton("Cancel", null).show()
        }
        findViewById<Button>(R.id.exportBtn).setOnClickListener { exportConfig() }
        findViewById<Button>(R.id.importBtn).setOnClickListener { importConfig() }
        findViewById<TextView>(R.id.configPath).text = "Config: ${filesDir}/rusor_config.json"
    }

    private fun bind() {
        fun set(id: Int, v: String) { findViewById<EditText>(id).setText(v) }
        set(R.id.homeUrl, cfg.homeUrl); set(R.id.searchUrl, cfg.searchUrl); set(R.id.userAgent, cfg.userAgent)
        set(R.id.bgColor, cfg.bgColor); set(R.id.toolbarColor, cfg.toolbarColor); set(R.id.accentColor, cfg.accentColor)
        set(R.id.textColor, cfg.textColor); set(R.id.urlBarColor, cfg.urlBarColor); set(R.id.customCss, cfg.customCss)
        findViewById<CheckBox>(R.id.jsEnabled).isChecked = cfg.javaScriptEnabled
        findViewById<CheckBox>(R.id.domStorage).isChecked = cfg.domStorageEnabled
        findViewById<CheckBox>(R.id.desktopMode).isChecked = cfg.desktopMode
        findViewById<CheckBox>(R.id.forceDark).isChecked = cfg.forceDark
        findViewById<CheckBox>(R.id.showProgress).isChecked = cfg.showProgress
        modsContainer.removeAllViews(); modViews.clear()
        cfg.mods.forEach { addModRow(it) }
    }

    private fun addModRow(m: Mod) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 12, 0, 12) }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val enabled = CheckBox(this).apply { isChecked = m.enabled; text = ""; buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#DC2626")) }
        val name = EditText(this).apply { setText(m.name); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); hint = "Mod name"; layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        val del = Button(this).apply { text = "X" }
        top.addView(enabled); top.addView(name); top.addView(del)
        val type = Spinner(this).apply {
            adapter = ArrayAdapter(this@SettingsActivity, android.R.layout.simple_spinner_dropdown_item, listOf("js", "css"))
            setSelection(if (m.type == "css") 1 else 0)
        }
        val match = EditText(this).apply { setText(m.match); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); hint = "Match pattern, e.g. * or https://example.com/*"; setSingleLine(true) }
        val code = EditText(this).apply { setText(m.code); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); hint = "JS or CSS code"; minLines = 3; gravity = android.view.Gravity.TOP }
        listOf(name, match, code).forEach { it.setBackgroundColor(Color.parseColor("#2A2A2A")); it.setPadding(16,16,16,16) }
        box.addView(top); box.addView(type); box.addView(match); box.addView(code)
        val row = ModRow(enabled, name, type, match, code, m.id)
        del.setOnClickListener { modsContainer.removeView(box); modViews.remove(row) }
        modsContainer.addView(box); modViews.add(row)
    }

    private fun collect(): BrowserConfig {
        fun g(id: Int) = findViewById<EditText>(id).text.toString().trim()
        return BrowserConfig(
            homeUrl = g(R.id.homeUrl).ifEmpty { "https://www.google.com" },
            searchUrl = g(R.id.searchUrl).ifEmpty { "https://www.google.com/search?q=%s" },
            bgColor = g(R.id.bgColor).ifEmpty { "#111111" },
            toolbarColor = g(R.id.toolbarColor).ifEmpty { "#1B1B1B" },
            accentColor = g(R.id.accentColor).ifEmpty { "#DC2626" },
            textColor = g(R.id.textColor).ifEmpty { "#FFFFFF" },
            urlBarColor = g(R.id.urlBarColor).ifEmpty { "#2A2A2A" },
            userAgent = g(R.id.userAgent),
            desktopMode = findViewById<CheckBox>(R.id.desktopMode).isChecked,
            javaScriptEnabled = findViewById<CheckBox>(R.id.jsEnabled).isChecked,
            domStorageEnabled = findViewById<CheckBox>(R.id.domStorage).isChecked,
            forceDark = findViewById<CheckBox>(R.id.forceDark).isChecked,
            showProgress = findViewById<CheckBox>(R.id.showProgress).isChecked,
            customCss = findViewById<EditText>(R.id.customCss).text.toString(),
            mods = modViews.map { r -> Mod(r.id, r.name.text.toString().ifEmpty { "Mod" }, r.type.selectedItem.toString(), r.code.text.toString(), r.enabled.isChecked, r.match.text.toString().ifEmpty { "*" }) }.toMutableList()
        )
    }

    private fun saveAndClose() {
        try { val c = collect(); Prefs.save(this, c); setResult(RESULT_OK); finish() }
        catch (e: Exception) { Toast.makeText(this, "Save failed: ${e.message}", Toast.LENGTH_LONG).show() }
    }

    private fun exportConfig() {
        try {
            val i = Intent(Intent.ACTION_CREATE_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "application/json"; putExtra(Intent.EXTRA_TITLE, "rusor-config.json") }
            startActivityForResult(i, 1001)
        } catch (e: Exception) { Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_LONG).show() }
    }

    private fun importConfig() {
        try {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }
            startActivityForResult(i, 1002)
        } catch (e: Exception) { Toast.makeText(this, "Import failed: ${e.message}", Toast.LENGTH_LONG).show() }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data ?: return
        if (resultCode != RESULT_OK) return
        try {
            if (requestCode == 1001) {
                contentResolver.openOutputStream(uri)?.use { it.write(Prefs.exportJson(collect()).toByteArray()) }
                Toast.makeText(this, "Exported", Toast.LENGTH_SHORT).show()
            } else if (requestCode == 1002) {
                val text = contentResolver.openInputStream(uri)?.use { BufferedReader(InputStreamReader(it)).readText() } ?: return
                cfg = Prefs.importJson(this, text); bind(); Toast.makeText(this, "Imported", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) { Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_LONG).show() }
    }
}