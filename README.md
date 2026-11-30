# Rasor

![Rasor icon](assets/icon.png)

A small desktop browser written in Rust. It uses [`wry`](https://crates.io/crates/wry) and [`tao`](https://crates.io/crates/tao) for the window and toolbar, and renders pages with the operating system's web engine (WebView2 on Windows, WebKitGTK on Linux, WKWebView on macOS).

This is a real browser shell, not a from-scratch rendering engine. It can load normal websites, run JavaScript, and use the web APIs provided by the OS webview.

## Features

- Address bar with URL normalization and web search
- Back, forward, reload, and home controls
- Page title in the window title bar
- Zoom in/out/reset and fullscreen
- Developer tools and print
- Keyboard shortcuts
- Popups are redirected into the current window

## Requirements

- Rust 1.92 or newer
- Windows 10/11 with the WebView2 Runtime (preinstalled on most Windows 11 systems), plus Visual Studio Build Tools with the C++ workload
- Linux: `libwebkit2gtk-4.1-dev` (Debian/Ubuntu), `webkit2gtk-4.1` (Arch), or `gtk3-devel webkit2gtk4.1-devel` (Fedora)
- macOS: Xcode command line tools

## Build and run

```powershell
cargo build --release
.\target\release\rasor.exe
```

On Linux or macOS:

```bash
cargo build --release
./target/release/rasor
```

## Controls

| Action | Control |
| --- | --- |
| Focus address bar | `Ctrl+L` |
| Reload | `Ctrl+R` / `F5` |
| Back / Forward | `Alt+Left` / `Alt+Right` |
| DevTools | `F12` |
| Print | `Ctrl+P` |
| Zoom in / out / reset | `Ctrl+=` / `Ctrl+-` / `Ctrl+0` |
| Fullscreen | `F11` |

The toolbar also has clickable buttons for all of these except fullscreen.

## Checks

```powershell
cargo fmt --check
cargo clippy --all-targets -- -D warnings
cargo build --release
```

GitHub Actions runs the same checks on Windows, and a tagged release builds a Windows executable artifact.

## Publish to GitHub

This folder is already initialized as a Git repository on the `main` branch. Review the license holder in `LICENSE`, then:

```powershell
git add .
git commit -m "Initial browser release"
gh repo create githyb --public --source=. --remote=origin --push
```

If you already created the remote repository:

```powershell
git remote add origin https://github.com/<your-user>/<your-repo>.git
git push -u origin main
```

## License

Project source is MIT licensed. See `LICENSE` and `THIRD_PARTY_NOTICES.md` for dependency and runtime notices. Website content remains the property of its respective owners.
