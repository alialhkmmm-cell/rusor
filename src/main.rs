#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

mod config;

use config::Config;
use serde_json::Value;
use tao::{
    event::{Event, WindowEvent},
    event_loop::{ControlFlow, EventLoopBuilder, EventLoopProxy},
    keyboard::{KeyCode, ModifiersState},
    window::{Fullscreen, Icon, Window, WindowBuilder},
};
use wry::{
    dpi::{LogicalPosition, LogicalSize},
    http::Request,
    NewWindowResponse, PageLoadEvent, Rect, WebView, WebViewBuilder,
};

const TOOLBAR_HEIGHT: u32 = 56;
const MIN_ZOOM: f64 = 0.5;
const MAX_ZOOM: f64 = 3.0;

enum Command {
    Navigate(String), Back, Forward, Reload, Home, FocusUrl, DevTools, Print,
    ZoomIn, ZoomOut, ZoomReset, Fullscreen, Loading(bool), PageFinished(String), Title(String),
    SaveConfig(String), ImportConfig(String), ResetConfig, CustomBtn(String),
}

struct Browser { window: Window, chrome: WebView, content: WebView, modifiers: ModifiersState, zoom: f64, cfg: Config }

fn rect(x: f64, y: f64, width: u32, height: u32) -> Rect {
    Rect { position: LogicalPosition::new(x, y).into(), size: LogicalSize::new(width as f64, height as f64).into() }
}

fn js_quote(value: &str) -> String {
    let mut out = String::with_capacity(value.len() + 2);
    out.push('"');
    for ch in value.chars() {
        match ch { '"' => out.push_str("\\\""), '\\' => out.push_str("\\\\"), '\n' => out.push_str("\\n"), '\r' => out.push_str("\\r"), _ => out.push(ch) }
    }
    out.push('"'); out
}

fn percent_encode(value: &str) -> String {
    let mut out = String::new();
    for b in value.as_bytes() {
        if b.is_ascii_alphanumeric() || matches!(b, b'-'|b'_'|b'.'|b'~') { out.push(*b as char); }
        else { out.push_str(&format!("%{:02X}", b)); }
    }
    out
}

fn normalize_url(input: &str, cfg: &Config) -> String {
    let value = input.trim();
    if value.is_empty() { return cfg.home_url.clone(); }
    if value.contains("://") { return value.to_string(); }
    if value.contains('.') && !value.contains(' ') { return format!("https://{}", value); }
    cfg.search_url.replace("%s", &percent_encode(value))
}

fn ipc_handler(proxy: EventLoopProxy<Command>) -> impl Fn(Request<String>) + 'static {
    move |request| {
        let Ok(message) = serde_json::from_str::<Value>(request.body()) else { return; };
        let Some(action) = message.get("action").and_then(Value::as_str) else { return; };
        let value = message.get("value").and_then(Value::as_str).unwrap_or("").to_string();
        let command = match action {
            "navigate" => Some(Command::Navigate(value)),
            "back" => Some(Command::Back), "forward" => Some(Command::Forward),
            "reload" => Some(Command::Reload), "home" => Some(Command::Home),
            "focus-url" => Some(Command::FocusUrl), "devtools" => Some(Command::DevTools),
            "print" => Some(Command::Print), "zoom-in" => Some(Command::ZoomIn),
            "zoom-out" => Some(Command::ZoomOut), "zoom-reset" => Some(Command::ZoomReset),
            "fullscreen" => Some(Command::Fullscreen), "settings" => Some(Command::FocusUrl), // handled in chrome
            "save-config" => Some(Command::SaveConfig(value)),
            "import-config" => Some(Command::ImportConfig(value)),
            "reset-config" => Some(Command::ResetConfig),
            "custom-btn" => Some(Command::CustomBtn(value)),
            _ => None,
        };
        if let Some(command) = command { let _ = proxy.send_event(command); }
    }
}

fn push_config_to_chrome(chrome: &WebView, cfg: &Config) {
    let mut v = serde_json::to_value(cfg).unwrap_or(Value::Null);
    if let Some(o) = v.as_object_mut() { o.insert("_path".into(), Value::String(config::config_path().display().to_string())); }
    let _ = chrome.evaluate_script(&format!("window.applyConfig({});", v));
}

fn inject_mods(content: &WebView, cfg: &Config, url: &str, phase: &str) {
    if !cfg.js_enabled { return; }
    if phase == "end" {
        let mut css = String::new();
        if !cfg.custom_css.trim().is_empty() { css.push_str(&cfg.custom_css); css.push('\n'); }
        for m in &cfg.mods { if m.enabled && m.r#type == "css" && pat_match(&m.match_pat, url) { css.push_str(&m.code); css.push('\n'); } }
        if !css.is_empty() {
            let js = format!("(function(){{var s=document.getElementById('__rusor_css');if(!s){{s=document.createElement('style');s.id='__rusor_css';(document.head||document.documentElement).appendChild(s);}}s.textContent={};}})();", js_quote(&css));
            let _ = content.evaluate_script(&js);
        }
    }
    for m in &cfg.mods {
        if m.enabled && m.r#type == "js" && m.run_at == phase && pat_match(&m.match_pat, url) {
            let js = format!("(function(){{try{{{}\n}}catch(e){{console.error('Rusor mod',e);}}}})();", m.code);
            let _ = content.evaluate_script(&js);
        }
    }
}

fn pat_match(pat: &str, url: &str) -> bool {
    if pat == "*" || pat.is_empty() { return true; }
    let mut rx = String::from("^");
    for ch in pat.chars() { match ch { '*' => rx.push_str(".*"), '.'|'+'|'?'|'|'|'(' |')'|'['|']'|'{'|'}'|'^'|'$'|'\\' => { rx.push('\\'); rx.push(ch); }, _ => rx.push(ch) } }
    rx.push('$');
    // simple glob via regex not in deps; fallback: prefix/suffix
    if pat.ends_with('*') { return url.starts_with(&pat[..pat.len()-1]); }
    url == pat
}

fn apply_command(browser: &mut Browser, command: Command) {
    let Browser { window, chrome, content, zoom, cfg, .. } = browser;
    match command {
        Command::Navigate(raw) => {
            let url = normalize_url(&raw, cfg);
            let _ = content.load_url(&url);
            let _ = chrome.evaluate_script(&format!("window.setUrl({});", js_quote(&url)));
        }
        Command::Back => { let _ = content.go_back(); }
        Command::Forward => { let _ = content.go_forward(); }
        Command::Reload => { let _ = content.reload(); }
        Command::Home => { let _ = content.load_url(&cfg.home_url); let _ = chrome.evaluate_script(&format!("window.setUrl({});", js_quote(&cfg.home_url))); }
        Command::FocusUrl => { let _ = chrome.evaluate_script("document.getElementById('url').focus(); document.getElementById('url').select();"); }
        Command::DevTools => content.open_devtools(),
        Command::Print => { let _ = content.print(); }
        Command::ZoomIn => { *zoom = (*zoom + 0.1).min(MAX_ZOOM); cfg.zoom = *zoom; let _ = content.zoom(*zoom); }
        Command::ZoomOut => { *zoom = (*zoom - 0.1).max(MIN_ZOOM); cfg.zoom = *zoom; let _ = content.zoom(*zoom); }
        Command::ZoomReset => { *zoom = 1.0; cfg.zoom = 1.0; let _ = content.zoom(*zoom); }
        Command::Fullscreen => { if window.fullscreen().is_some() { window.set_fullscreen(None); } else { window.set_fullscreen(Some(Fullscreen::Borderless(None))); } }
        Command::Loading(loading) => { let _ = chrome.evaluate_script(&format!("window.setLoading({loading});")); }
        Command::PageFinished(url) => {
            inject_mods(content, cfg, &url, "end");
            let _ = chrome.evaluate_script(&format!("window.setUrl({});", js_quote(&url)));
            let can_back = content.can_go_back().unwrap_or(false);
            let can_forward = content.can_go_forward().unwrap_or(false);
            let _ = chrome.evaluate_script(&format!("window.setNavState({can_back}, {can_forward});"));
        }
        Command::Title(title) => { if title.is_empty() { window.set_title("Rusor"); } else { window.set_title(&format!("{title} - Rusor")); } }
        Command::SaveConfig(json) => {
            if let Ok(new_cfg) = serde_json::from_str::<Config>(&json) { *cfg = new_cfg; let _ = config::save(cfg); *zoom = cfg.zoom; let _ = content.zoom(*zoom); push_config_to_chrome(chrome, cfg); let _ = content.reload(); }
        }
        Command::ImportConfig(json) => {
            if let Ok(new_cfg) = serde_json::from_str::<Config>(&json) { *cfg = new_cfg; let _ = config::save(cfg); *zoom = cfg.zoom; let _ = content.zoom(*zoom); push_config_to_chrome(chrome, cfg); let _ = content.load_url(&cfg.home_url); }
        }
        Command::ResetConfig => { *cfg = Config::default(); let _ = config::save(cfg); *zoom = cfg.zoom; push_config_to_chrome(chrome, cfg); let _ = content.load_url(&cfg.home_url); }
        Command::CustomBtn(json) => {
            if let Ok(b) = serde_json::from_str::<config::CustomButton>(&json) {
                match b.action.as_str() {
                    "js" => { let js = format!("(function(){{try{{{}\n}}catch(e){{console.error(e);}}}})();", b.value); let _ = content.evaluate_script(&js); }
                    "url" => { let _ = content.load_url(&b.value); }
                    "home" => { let _ = content.load_url(&cfg.home_url); }
                    "reload" => { let _ = content.reload(); }
                    "back" => { let _ = content.go_back(); }
                    "forward" => { let _ = content.go_forward(); }
                    "devtools" => content.open_devtools(),
                    "settings" => { let _ = chrome.evaluate_script("openSettings()"); }
                    _ => {}
                }
            }
        }
    }
}

fn handle_keyboard(browser: &mut Browser, key: KeyCode, state: tao::event::ElementState) {
    if state != tao::event::ElementState::Pressed { return; }
    let ctrl = browser.modifiers.contains(ModifiersState::CONTROL) || browser.modifiers.contains(ModifiersState::SUPER);
    let alt = browser.modifiers.contains(ModifiersState::ALT);
    let command = match key {
        KeyCode::KeyL if ctrl => Some(Command::FocusUrl),
        KeyCode::KeyR if ctrl => Some(Command::Reload),
        KeyCode::KeyP if ctrl => Some(Command::Print),
        KeyCode::F5 => Some(Command::Reload), KeyCode::F11 => Some(Command::Fullscreen), KeyCode::F12 => Some(Command::DevTools),
        KeyCode::ArrowLeft if alt => Some(Command::Back), KeyCode::ArrowRight if alt => Some(Command::Forward),
        KeyCode::Equal if ctrl => Some(Command::ZoomIn), KeyCode::Minus if ctrl => Some(Command::ZoomOut), KeyCode::Digit0 if ctrl => Some(Command::ZoomReset),
        _ => None,
    };
    if let Some(command) = command { apply_command(browser, command); }
}

fn load_icon() -> Option<Icon> {
    let bytes = include_bytes!("../assets/icon.png");
    let image = image::load_from_memory(bytes).ok()?.into_rgba8();
    let (width, height) = image.dimensions();
    Icon::from_rgba(image.into_raw(), width, height).ok()
}

fn main() {
    let cfg = config::load();
    let event_loop = EventLoopBuilder::<Command>::with_user_event().build();
    let proxy = event_loop.create_proxy();

    let mut window_builder = WindowBuilder::new().with_title("Rusor").with_inner_size(LogicalSize::new(1280.0, 800.0));
    if let Some(icon) = load_icon() { window_builder = window_builder.with_window_icon(Some(icon)); }
    let window = window_builder.build(&event_loop).expect("failed to create window");

    let physical = window.inner_size();
    let logical = physical.to_logical::<u32>(window.scale_factor());
    let width = logical.width.max(1); let height = logical.height.max(TOOLBAR_HEIGHT + 1);

    let chrome = WebViewBuilder::new()
        .with_html(include_str!("chrome.html"))
        .with_initialization_script(format!("window.__initialUrl = {};", js_quote(&cfg.home_url)))
        .with_bounds(rect(0.0, 0.0, width, TOOLBAR_HEIGHT))
        .with_background_color((32, 33, 36, 255))
        .with_ipc_handler(ipc_handler(proxy.clone()))
        .build_as_child(&window)
        .expect("failed to create toolbar webview");

    let load_proxy = proxy.clone();
    let title_proxy = proxy.clone();
    let popup_proxy = proxy.clone();
    let home = cfg.home_url.clone();

    let content = WebViewBuilder::new()
        .with_url(&home)
        .with_bounds(rect(0.0, TOOLBAR_HEIGHT as f64, width, height - TOOLBAR_HEIGHT))
        .with_initialization_script("window.addEventListener('keydown',e=>{let c=e.ctrlKey||e.metaKey,a=null,k=e.key.toLowerCase();if(c&&k==='l')a='focus-url';else if(c&&k==='r')a='reload';else if(e.key==='F5')a='reload';else if(e.altKey&&e.key==='ArrowLeft')a='back';else if(e.altKey&&e.key==='ArrowRight')a='forward';else if(e.key==='F12')a='devtools';else if(c&&k==='p')a='print';else if(c&&(e.key==='='||e.key==='+'))a='zoom-in';else if(c&&e.key==='-')a='zoom-out';else if(c&&e.key==='0')a='zoom-reset';else if(e.key==='F11')a='fullscreen';if(a&&window.ipc){e.preventDefault();window.ipc.postMessage(JSON.stringify({action:a}));}},true);")
        .with_ipc_handler(ipc_handler(proxy))
        .with_autoplay(true)
        .with_clipboard(true)
        .with_back_forward_navigation_gestures(true)
        .with_devtools(true)
        .with_on_page_load_handler(move |event, url| match event {
            PageLoadEvent::Started => { let _ = load_proxy.send_event(Command::Loading(true)); }
            PageLoadEvent::Finished => { let _ = load_proxy.send_event(Command::Loading(false)); let _ = load_proxy.send_event(Command::PageFinished(url)); }
        })
        .with_document_title_changed_handler(move |title| { let _ = title_proxy.send_event(Command::Title(title)); })
        .with_new_window_req_handler(move |url, _| { let _ = popup_proxy.send_event(Command::Navigate(url)); NewWindowResponse::Deny })
        .build_as_child(&window)
        .expect("failed to create content webview");

    let mut browser = Some(Browser { window, chrome, content, modifiers: ModifiersState::empty(), zoom: cfg.zoom, cfg });
    if let Some(b) = browser.as_ref() { push_config_to_chrome(&b.chrome, &b.cfg); let _ = b.content.zoom(b.zoom); let _ = b.chrome.evaluate_script("window.setNavState(false,false);"); }

    event_loop.run(move |event, _, control_flow| {
        *control_flow = ControlFlow::Wait;
        let Some(state) = browser.as_mut() else { *control_flow = ControlFlow::Exit; return; };
        match event {
            Event::UserEvent(command) => apply_command(state, command),
            Event::WindowEvent { event, .. } => match event {
                WindowEvent::CloseRequested => *control_flow = ControlFlow::Exit,
                WindowEvent::ModifiersChanged(m) => state.modifiers = m,
                WindowEvent::KeyboardInput { event, .. } => handle_keyboard(state, event.physical_key, event.state),
                WindowEvent::Resized(size) => {
                    let scale = state.window.scale_factor();
                    let logical = size.to_logical::<u32>(scale);
                    let width = logical.width.max(1); let height = logical.height.max(TOOLBAR_HEIGHT + 1);
                    let _ = state.chrome.set_bounds(rect(0.0, 0.0, width, TOOLBAR_HEIGHT));
                    let _ = state.content.set_bounds(rect(0.0, TOOLBAR_HEIGHT as f64, width, height - TOOLBAR_HEIGHT));
                }
                _ => {}
            },
            _ => {}
        }
    });
}