# Contributing to Rusor

Thanks for helping build Rusor.

## Quick start

```powershell
cargo fmt --check
cargo clippy --all-targets -- -D warnings
cargo build --release
```

## Good first contributions

- Tab support
- Bookmark bar / bookmark storage
- Download manager
- History and clear-browsing-data
- Settings page (home page, search engine)
- Linux/macOS packaging and testing

## Pull requests

- Keep changes focused.
- Run fmt/clippy/build before opening a PR.
- Include screenshots for UI changes.
- Don't commit secrets or machine-specific build artifacts.
