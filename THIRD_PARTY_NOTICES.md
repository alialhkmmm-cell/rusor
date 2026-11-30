# Third-party notices

Rust Browser depends on third-party crates and OS webview runtimes. Before publishing binary releases, verify the notices for the exact dependency versions in `Cargo.lock` and include required license texts in your release.

## Direct Rust dependencies

- **wry** — Apache-2.0 OR MIT. https://github.com/tauri-apps/wry
- **tao** — Apache-2.0. https://github.com/tauri-apps/tao
- **serde_json** — MIT OR Apache-2.0. https://github.com/serde-rs/json

## Runtime/platform components

- **Microsoft Edge WebView2 Runtime** (Windows) — distributed by Microsoft under its own license terms. Users must have the WebView2 Runtime installed.
- **WebKitGTK** (Linux) — provided by the OS distribution.
- **WKWebView/WebKit** (macOS) — provided by Apple.

## Content and trademarks

- Web content displayed in the browser is owned by its respective publishers.
- "Rust" and other names may be trademarks of their respective owners.
- This project is not affiliated with Google, Microsoft, Apple, Tauri, or the Rust Foundation.
