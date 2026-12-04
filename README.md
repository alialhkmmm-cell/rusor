<div align="center">

<img src="assets/icon.png" alt="Rusor" width="120">

# Rusor

**A fast, customizable browser for Windows, Linux, and Android.**

*No tracking. No bloat. Your browser, your rules.*

<br>

<img src="https://img.shields.io/badge/Windows-WebView2-dc2626?style=for-the-badge&logo=windows&logoColor=white" alt="Windows">
<img src="https://img.shields.io/badge/Linux-WebKitGTK-dc2626?style=for-the-badge&logo=linux&logoColor=white" alt="Linux">
<img src="https://img.shields.io/badge/Android-WebView-dc2626?style=for-the-badge&logo=android&logoColor=white" alt="Android">
<img src="https://img.shields.io/badge/License-MIT-222222?style=for-the-badge" alt="License">

<br>
<br>

<a href="https://github.com/alialhkmmm-cell/rusor/releases/latest"><strong>Download</strong></a> ·
<a href="#features">Features</a> ·
<a href="#customization">Customization</a> ·
<a href="#building">Build</a>

</div>

<br>

## Features

- **Customizable** - Themes, colors, zoom, toolbar position/buttons, home/search, user agent, and custom background.
- **Mods / extensions-style scripts** - Add JS/CSS mods with URL match patterns, run-at control, and enable/disable toggles.
- **Privacy controls** - Host blocking, JavaScript/DOM storage/cookie/mixed-content/file-access toggles.
- **Config portability** - Export/import full JSON config; reset to defaults.
- **Native** - Rust + system webview on desktop, Kotlin WebView on Android. No Electron.

<br>

## Customization

Desktop settings are available from the toolbar **Settings** button. Android settings are available from the in-app settings screen.

Supported config includes:
- Home/search URL, custom UA, desktop mode
- Theme colors, zoom/text size, toolbar options
- Host blocklist and global CSS
- JS/CSS mods (match pattern, run at start/end)
- Custom toolbar buttons (actions like JS/URL/home/reload/back/forward/settings/devtools)
- JSON import/export/reset

Config locations:
- Windows: `%APPDATA%\Rusor\config.json`
- Android: app private storage (`rusor_config.json`, export/import supported)

<br>

## Building

### Windows

```powershell
cargo build --release
```

Output: `target\release\rusor.exe` (requires WebView2, built into Windows 10/11).

### Linux

```bash
sudo apt install libwebkit2gtk-4.1-dev libgtk-3-dev libayatana-appindicator3-dev librsvg2-dev
cargo build --release
```

### Android

```bash
cd android-app
./gradlew assembleDebug
```

Requires JDK 17 and Android SDK (platform 34, build-tools 34.0.0). APK output: `app/build/outputs/apk/debug/app-debug.apk`. CI also attaches `rusor-android.apk` to releases.

<br>

## Project Structure

```
src/           Rust desktop browser (wry/tao)
android-app/   Android WebView browser, settings, mods
assets/        App icon
.github/       CI and release workflows
```

<br>

## License

[MIT](LICENSE)