# Rusor

<p align="center">
  <img src="assets/icon.png" alt="Rusor logo" width="140">
</p>

<p align="center">
  <strong>A lightweight desktop browser written in Rust.</strong><br>
  Real web rendering. Native OS web engine. No Electron.
</p>

<p align="center">
  <a href="https://github.com/alialhkmmm-cell/rusor/releases/latest"><img src="https://img.shields.io/github/v/release/alialhkmmm-cell/rusor?display_name=tag&style=for-the-badge&color=dc2626" alt="Release"></a>
  <a href="https://github.com/alialhkmmm-cell/rusor/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/alialhkmmm-cell/rusor/ci.yml?branch=main&style=for-the-badge&label=CI" alt="CI"></a>
  <img src="https://img.shields.io/badge/Rust-1.92%2B-black?style=for-the-badge&logo=rust&logoColor=white" alt="Rust">
  <img src="https://img.shields.io/badge/Windows-WebView2-dc2626?style=for-the-badge" alt="Windows WebView2">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-black?style=for-the-badge" alt="License"></a>
</p>

<p align="center">
  <a href="https://github.com/alialhkmmm-cell/rusor/releases/latest"><strong>Download</strong></a> ·
  <a href="#features">Features</a> ·
  <a href="#build">Build</a> ·
  <a href="#why-rusor">Why Rusor</a>
</p>

<p align="center">
  <img src="assets/screenshot.png" alt="Rusor screenshot" width="900">
</p>

## Android

An Android WebView version is in ndroid-app/ and released as usor-android.apk on GitHub Releases.

## Why Rusor

Rusor is a small, honest browser: a clean Rust shell on top of the operating system's web engine. It starts fast, has a tiny codebase, and gives you a real browser UI you can read, hack, and ship.

- **Rust-native** — built with `tao` + `wry`, no Electron, no bundled Chromium.
- **Real web compatibility** — uses WebView2/WebKit/WKWebView, so modern sites work.
- **Small and readable** — the whole browser is plain Rust + a tiny HTML toolbar.
- **Clean launch** — release builds open as a browser window only, no console window.

## Features

| Feature | Details |
| --- | --- |
| Navigation | Back, forward, reload, home |
| Address bar | URL entry, domain normalization, Google search fallback |
| Tabs-lite flow | Popups open in the current window |
| Page state | Live title, loading indicator, back/forward state |
| Controls | Zoom in/out/reset, fullscreen, print, DevTools |
| Shortcuts | `Ctrl+L`, `Ctrl+R`, `F5`, `Alt+Left/Right`, `F12`, `Ctrl+P`, `Ctrl+=/-/0`, `F11` |

## Build

### Windows

```powershell
cargo build --release
.\target\release\rusor.exe
```

Requires Rust 1.92+, WebView2 Runtime, and Visual Studio Build Tools (C++ workload).

### Linux

```bash
sudo apt install libwebkit2gtk-4.1-dev  # Debian/Ubuntu
cargo build --release
./target/release/rusor
```

### macOS

```bash
cargo build --release
./target/release/rusor
```

## Project layout

```text
assets/        icon and screenshot
src/main.rs    browser window, navigation, shortcuts, webview wiring
src/chrome.html toolbar UI
build.rs       Windows exe icon/resource
```

## Roadmap

- [ ] Tabs
- [ ] Bookmarks
- [ ] History
- [ ] Downloads
- [ ] Private mode
- [ ] Custom search engine/settings

## Contributing

Issues and PRs are welcome. If you want Rusor to grow, the highest-impact contributions are tabs, bookmarks, downloads, and cross-platform polish.

## License

MIT. See [`LICENSE`](LICENSE) and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
