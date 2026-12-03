# Rusor

<p align="center">
  <img src="assets/icon.png" alt="Rusor logo" width="140">
</p>

<p align="center">
  <strong>A lightweight, wildly customizable browser written in Rust + Kotlin.</strong><br>
  Real web rendering. Native OS web engine. No Electron. Mods and themes built in.
</p>

<p align="center">
  <a href="https://github.com/alialhkmmm-cell/rusor/releases/latest"><img src="https://img.shields.io/github/v/release/alialhkmmm-cell/rusor?display_name=tag&style=for-the-badge&color=dc2626" alt="Release"></a>
  <a href="https://github.com/alialhkmmm-cell/rusor/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/alialhkmmm-cell/rusor/ci.yml?branch=main&style=for-the-badge&label=CI" alt="CI"></a>
  <img src="https://img.shields.io/badge/Rust-1.92%2B-black?style=for-the-badge&logo=rust&logoColor=white" alt="Rust">
  <img src="https://img.shields.io/badge/Android-WebView-dc2626?style=for-the-badge&logo=android&logoColor=white" alt="Android">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-black?style=for-the-badge" alt="License"></a>
</p>

<p align="center">
  <a href="https://github.com/alialhkmmm-cell/rusor/releases/latest"><strong>Download</strong></a> ·
  <a href="#android-customization">Android Customization</a> ·
  <a href="#mods">Mods</a> ·
  <a href="#build">Build</a>
</p>

<p align="center">
  <img src="assets/screenshot.png" alt="Rusor screenshot" width="900">
</p>

## Android Customization

Open **Settings** in the app to customize almost everything:

| Setting | What it does |
| --- | --- |
| Home/Search URL | Set your own home page and search engine (`%s` query placeholder) |
| Theme colors | Background, toolbar, accent, text, URL bar (hex colors) |
| User agent | Custom UA string, or Desktop mode toggle |
| Toggles | JavaScript, DOM storage, force dark, progress bar, cookies, file/mixed content, show/hide buttons |
| Text zoom | 50-200% WebView text zoom |
| Blocked hosts | One host per line; matching requests are blocked |
| Global CSS | Inject your own CSS into every page |
| Mods | JS/CSS mods with URL match patterns, enable/disable, run at start/end |
| Custom buttons | Add toolbar buttons with actions: `js`, `url`, `home`, `reload`, `back`, `forward`, `settings` |
| Import/Export | Save/load full config as JSON for sharing or backup |

### Mods

Mods are small JS or CSS snippets injected into matching pages.

- **Type**: `js` or `css`
- **Run at**: `start` (page start) or `end` (page finished)
- **Match**: `*` for all pages, or patterns like `https://example.com/*`
- **Enable/disable**: toggle mods without deleting them
- **Import/Export**: config JSON includes all mods/buttons/settings, so mod packs can be shared as files

## Why Rusor

Rusor is a small, honest browser: a clean native shell on top of the operating system's web engine. It starts fast, has a readable codebase, and is built to be hacked on.

- **Native** - Rust/wry on desktop, Kotlin/WebView on Android. No Electron.
- **Real web compatibility** - uses WebView2/WebKit/WKWebView/WebView.
- **Customizable** - theme colors, UA, home/search, global CSS, and mods.
- **Open** - mod/config format is plain JSON; code is MIT.

## Desktop Features

| Feature | Details |
| --- | --- |
| Navigation | Back, forward, reload, home |
| Address bar | URL entry, domain normalization, Google search fallback |
| Page state | Live title, loading indicator, back/forward state |
| Controls | Zoom in/out/reset, fullscreen, print, DevTools |
| Shortcuts | Ctrl+L, Ctrl+R, F5, Alt+Left/Right, F12, Ctrl+P, Ctrl+=/-/0, F11 |

## Build

### Windows

`powershell
cargo build --release
.\target\release\rusor.exe
`

Requires Rust 1.92+, WebView2 Runtime, and Visual Studio Build Tools (C++ workload).

### Android

`ash
cd android-app
./gradlew assembleDebug
`

Requires JDK 17 and Android SDK (platform 34, build-tools 34.0.0). APK output: pp/build/outputs/apk/debug/app-debug.apk. CI builds and attaches usor-android.apk to releases.

### Linux/macOS

`ash
cargo build --release
./target/release/rusor
`

## Project layout

`	ext
assets/        icon and screenshot
src/           desktop Rust browser (tao + wry)
android-app/   Android WebView browser, settings, mods
.github/       CI and release workflows
`

## License

MIT. See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).