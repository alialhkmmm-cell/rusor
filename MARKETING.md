# Rasor Launch Kit

Free, honest promotion. No spam, no fake claims, no bots, no paid engagement, no misleading claims. Focus on usefulness: a small, readable Rust desktop browser people can try and contribute to.

## Ready-to-post copy

### Short post (X/LinkedIn/Reddit comment)

I built **Rasor**, a lightweight desktop browser written in Rust. It uses the OS web engine (WebView2/WebKit/WKWebView) through `wry` + `tao`, so it stays small and real websites work. Free, MIT licensed, Windows release available.

Repo: https://github.com/alialhkmmm-cell/rasor  
Release: https://github.com/alialhkmmm-cell/rasor/releases/latest

Feedback and PRs welcome, especially tabs/bookmarks/downloads.

### Hacker News "Show HN"

Title: `Show HN: Rasor – a small desktop browser written in Rust (wry/tao + OS webview)`

Text:
Hi HN, I built Rasor, a small desktop browser in Rust. It uses tao for windowing and wry for webviews, so rendering comes from the OS web engine (WebView2/WebKit/WKWebView) instead of bundling Chromium.

I wanted a readable browser shell I could understand and extend: address bar, navigation, zoom, fullscreen, print, DevTools, shortcuts, and a clean Windows release build (no console window).

It’s free and MIT licensed. I’d appreciate feedback on the architecture and what to prioritize next: tabs, bookmarks, downloads, or history.

### Reddit r/rust

Title: `I built Rasor: a lightweight desktop browser in Rust (wry + tao, OS webview)`

Body:
I’ve been building Rasor, a small desktop browser written in Rust. It’s not a from-scratch rendering engine; it uses the system webview through `wry` and `tao`, which keeps it lightweight and compatible with real sites.

Current features: address/search bar, back/forward/reload/home, loading state, title updates, zoom/fullscreen/print/DevTools, keyboard shortcuts, and Windows release artifacts.

Repo: https://github.com/alialhkmmm-cell/rasor

I’d love Rust-focused feedback on code structure, packaging, and the best next step for tabs/bookmarks/downloads.

## Where to share (free)

- Reddit: `r/rust`, `r/opensource`, `r/coolgithubprojects` (follow each sub’s self-promo rules; be active in comments).
- Hacker News: Show HN.
- GitHub: pin repo, add social preview image, ask friends/users to star if they genuinely find it useful.
- Dev.to / Hashnode: write a short build log “How I built a small Rust browser with wry/tao”.
- Discord/Matrix Rust communities: share in project/showcase channels only where allowed.

## 7-day plan

1. **Day 1**: Post build log (Dev.to/Hashnode) with screenshot, architecture, and honest limitations.
2. **Day 2**: Share in `r/rust` asking for technical feedback.
3. **Day 3**: Show HN post; respond calmly to every comment.
4. **Day 4**: Make a 30-60s demo video (no music you don’t have rights to) showing launch, navigation, shortcuts, DevTools.
5. **Day 5**: Open "good first issue" labels for tabs/bookmarks/downloads.
6. **Day 6**: Post progress update: what feedback you got and what you changed.
7. **Day 7**: Release v0.1.2 with one requested improvement.

## Rules

- Be truthful: say “uses OS webview”, not “built a full engine like Chrome”.
- No fake stars/downloads/reviews, no spam DMs, no bots.
- Respect community rules; disclose it’s your project.
- Credit dependencies and authors (Tauri/wry/tao, Rust community).
- Keep it free: MIT license, no dark patterns.
