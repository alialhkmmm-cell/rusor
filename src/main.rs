#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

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

const HOME: &str = "https://www.google.com";
const TOOLBAR_HEIGHT: u32 = 56;
const MIN_ZOOM: f64 = 0.5;
const MAX_ZOOM: f64 = 3.0;

enum Command {
    Navigate(String),
    Back,
    Forward,
    Reload,
    Home,
    FocusUrl,
    DevTools,
    Print,
    ZoomIn,
    ZoomOut,
    ZoomReset,
    Fullscreen,
    Loading(bool),
    PageFinished(String),
    Title(String),
}

struct Browser {
    window: Window,
    chrome: WebView,
    content: WebView,
    modifiers: ModifiersState,
    zoom: f64,
}

fn rect(x: f64, y: f64, width: u32, height: u32) -> Rect {
    Rect {
        position: LogicalPosition::new(x, y).into(),
        size: LogicalSize::new(width as f64, height as f64).into(),
    }
}

fn js_quote(value: &str) -> String {
    let mut out = String::with_capacity(value.len() + 2);
    out.push('"');
    for ch in value.chars() {
        match ch {
            '"' => out.push_str("\\\""),
            '\\' => out.push_str("\\\\"),
            '\n' => out.push_str("\\n"),
            '\r' => out.push_str("\\r"),
            _ => out.push(ch),
        }
    }
    out.push('"');
    out
}

fn percent_encode(value: &str) -> String {
    let mut out = String::with_capacity(value.len());
    for byte in value.as_bytes() {
        if byte.is_ascii_alphanumeric() || matches!(byte, b'-' | b'_' | b'.' | b'~') {
            out.push(*byte as char);
        } else {
            out.push_str(&format!("%{:02X}", byte));
        }
    }
    out
}

fn normalize_url(input: &str) -> String {
    let value = input.trim();
    if value.is_empty() {
        return HOME.to_string();
    }
    if value.contains("://") {
        return value.to_string();
    }
    if value.contains('.') && !value.contains(' ') {
        return format!("https://{}", value);
    }
    format!("https://www.google.com/search?q={}", percent_encode(value))
}

fn ipc_handler(proxy: EventLoopProxy<Command>) -> impl Fn(Request<String>) + 'static {
    move |request| {
        let Ok(message) = serde_json::from_str::<Value>(request.body()) else {
            return;
        };
        let Some(action) = message.get("action").and_then(Value::as_str) else {
            return;
        };
        let command = match action {
            "navigate" => message
                .get("value")
                .and_then(Value::as_str)
                .map(|value| Command::Navigate(value.to_string())),
            "back" => Some(Command::Back),
            "forward" => Some(Command::Forward),
            "reload" => Some(Command::Reload),
            "home" => Some(Command::Home),
            "focus-url" => Some(Command::FocusUrl),
            "devtools" => Some(Command::DevTools),
            "print" => Some(Command::Print),
            "zoom-in" => Some(Command::ZoomIn),
            "zoom-out" => Some(Command::ZoomOut),
            "zoom-reset" => Some(Command::ZoomReset),
            "fullscreen" => Some(Command::Fullscreen),
            _ => None,
        };
        if let Some(command) = command {
            let _ = proxy.send_event(command);
        }
    }
}

const KEY_SCRIPT: &str = r#"
(function () {
  document.addEventListener('keydown', function (event) {
    var key = event.key.toLowerCase();
    var ctrl = event.ctrlKey || event.metaKey;
    var action = null;

    if (ctrl && key === 'l') action = 'focus-url';
    else if (ctrl && key === 'r') action = 'reload';
    else if (event.key === 'F5') action = 'reload';
    else if (event.altKey && event.key === 'ArrowLeft') action = 'back';
    else if (event.altKey && event.key === 'ArrowRight') action = 'forward';
    else if (event.key === 'F12') action = 'devtools';
    else if (ctrl && key === 'p') action = 'print';
    else if (ctrl && (event.key === '=' || event.key === '+')) action = 'zoom-in';
    else if (ctrl && event.key === '-') action = 'zoom-out';
    else if (ctrl && event.key === '0') action = 'zoom-reset';
    else if (event.key === 'F11') action = 'fullscreen';

    if (action && window.ipc) {
      event.preventDefault();
      window.ipc.postMessage(JSON.stringify({ action: action }));
    }
  }, true);
})();
"#;

fn apply_command(browser: &mut Browser, command: Command) {
    let Browser {
        window,
        chrome,
        content,
        zoom,
        ..
    } = browser;

    match command {
        Command::Navigate(raw) => {
            let url = normalize_url(&raw);
            if let Err(error) = content.load_url(&url) {
                eprintln!("navigation failed: {error}");
            }
            let _ = chrome.evaluate_script(&format!("window.setUrl({});", js_quote(&url)));
        }
        Command::Back => {
            let _ = content.go_back();
        }
        Command::Forward => {
            let _ = content.go_forward();
        }
        Command::Reload => {
            let _ = content.reload();
        }
        Command::Home => {
            let _ = content.load_url(HOME);
            let _ = chrome.evaluate_script(&format!("window.setUrl({});", js_quote(HOME)));
        }
        Command::FocusUrl => {
            let _ = chrome.evaluate_script(
                "document.getElementById('url').focus(); document.getElementById('url').select();",
            );
        }
        Command::DevTools => content.open_devtools(),
        Command::Print => {
            let _ = content.print();
        }
        Command::ZoomIn => {
            *zoom = (*zoom + 0.1).min(MAX_ZOOM);
            let _ = content.zoom(*zoom);
        }
        Command::ZoomOut => {
            *zoom = (*zoom - 0.1).max(MIN_ZOOM);
            let _ = content.zoom(*zoom);
        }
        Command::ZoomReset => {
            *zoom = 1.0;
            let _ = content.zoom(*zoom);
        }
        Command::Fullscreen => {
            if window.fullscreen().is_some() {
                window.set_fullscreen(None);
            } else {
                window.set_fullscreen(Some(Fullscreen::Borderless(None)));
            }
        }
        Command::Loading(loading) => {
            let _ = chrome.evaluate_script(&format!("window.setLoading({loading});"));
        }
        Command::PageFinished(url) => {
            let _ = chrome.evaluate_script(&format!("window.setUrl({});", js_quote(&url)));
            let can_back = content.can_go_back().unwrap_or(false);
            let can_forward = content.can_go_forward().unwrap_or(false);
            let _ =
                chrome.evaluate_script(&format!("window.setNavState({can_back}, {can_forward});"));
        }
        Command::Title(title) => {
            if title.is_empty() {
                window.set_title("Rasor");
            } else {
                window.set_title(&format!("{title} - Rasor"));
            }
        }
    }
}

fn handle_keyboard(browser: &mut Browser, key: KeyCode, state: tao::event::ElementState) {
    if state != tao::event::ElementState::Pressed {
        return;
    }
    let ctrl = browser.modifiers.contains(ModifiersState::CONTROL)
        || browser.modifiers.contains(ModifiersState::SUPER);
    let alt = browser.modifiers.contains(ModifiersState::ALT);
    let command = match key {
        KeyCode::KeyL if ctrl => Some(Command::FocusUrl),
        KeyCode::KeyR if ctrl => Some(Command::Reload),
        KeyCode::KeyW if ctrl => Some(Command::Home),
        KeyCode::KeyT if ctrl => Some(Command::Home),
        KeyCode::KeyP if ctrl => Some(Command::Print),
        KeyCode::KeyF if ctrl => Some(Command::FocusUrl),
        KeyCode::F5 => Some(Command::Reload),
        KeyCode::F11 => Some(Command::Fullscreen),
        KeyCode::F12 => Some(Command::DevTools),
        KeyCode::ArrowLeft if alt => Some(Command::Back),
        KeyCode::ArrowRight if alt => Some(Command::Forward),
        KeyCode::Equal if ctrl => Some(Command::ZoomIn),
        KeyCode::Minus if ctrl => Some(Command::ZoomOut),
        KeyCode::Digit0 if ctrl => Some(Command::ZoomReset),
        _ => None,
    };
    if let Some(command) = command {
        apply_command(browser, command);
    }
}

fn load_icon() -> Option<Icon> {
    let bytes = include_bytes!("../assets/icon.png");
    let image = image::load_from_memory(bytes).ok()?.into_rgba8();
    let (width, height) = image.dimensions();
    Icon::from_rgba(image.into_raw(), width, height).ok()
}

fn main() {
    let event_loop = EventLoopBuilder::<Command>::with_user_event().build();
    let proxy = event_loop.create_proxy();

    let mut window_builder = WindowBuilder::new()
        .with_title("Rasor")
        .with_inner_size(LogicalSize::new(1280.0, 800.0));
    if let Some(icon) = load_icon() {
        window_builder = window_builder.with_window_icon(Some(icon));
    }
    let window = window_builder
        .build(&event_loop)
        .expect("failed to create window");

    let physical = window.inner_size();
    let logical = physical.to_logical::<u32>(window.scale_factor());
    let width = logical.width.max(1);
    let height = logical.height.max(TOOLBAR_HEIGHT + 1);

    let chrome = WebViewBuilder::new()
        .with_html(include_str!("chrome.html"))
        .with_initialization_script(format!("window.__initialUrl = {};", js_quote(HOME)))
        .with_bounds(rect(0.0, 0.0, width, TOOLBAR_HEIGHT))
        .with_background_color((32, 33, 36, 255))
        .with_ipc_handler(ipc_handler(proxy.clone()))
        .build_as_child(&window)
        .expect("failed to create toolbar webview");

    let load_proxy = proxy.clone();
    let title_proxy = proxy.clone();
    let popup_proxy = proxy.clone();

    let content = WebViewBuilder::new()
        .with_url(HOME)
        .with_bounds(rect(
            0.0,
            TOOLBAR_HEIGHT as f64,
            width,
            height - TOOLBAR_HEIGHT,
        ))
        .with_initialization_script(KEY_SCRIPT)
        .with_ipc_handler(ipc_handler(proxy))
        .with_autoplay(true)
        .with_clipboard(true)
        .with_back_forward_navigation_gestures(true)
        .with_devtools(true)
        .with_on_page_load_handler(move |event, url| match event {
            PageLoadEvent::Started => {
                let _ = load_proxy.send_event(Command::Loading(true));
            }
            PageLoadEvent::Finished => {
                let _ = load_proxy.send_event(Command::Loading(false));
                let _ = load_proxy.send_event(Command::PageFinished(url));
            }
        })
        .with_document_title_changed_handler(move |title| {
            let _ = title_proxy.send_event(Command::Title(title));
        })
        .with_new_window_req_handler(move |url, _| {
            let _ = popup_proxy.send_event(Command::Navigate(url));
            NewWindowResponse::Deny
        })
        .build_as_child(&window)
        .expect("failed to create content webview");

    let mut browser = Some(Browser {
        window,
        chrome,
        content,
        modifiers: ModifiersState::empty(),
        zoom: 1.0,
    });

    let _ = browser
        .as_ref()
        .unwrap()
        .chrome
        .evaluate_script("window.setNavState(false, false);");

    event_loop.run(move |event, _, control_flow| {
        *control_flow = ControlFlow::Wait;
        let Some(state) = browser.as_mut() else {
            *control_flow = ControlFlow::Exit;
            return;
        };

        match event {
            Event::UserEvent(command) => apply_command(state, command),
            Event::WindowEvent { event, .. } => match event {
                WindowEvent::CloseRequested => *control_flow = ControlFlow::Exit,
                WindowEvent::ModifiersChanged(modifiers) => state.modifiers = modifiers,
                WindowEvent::KeyboardInput { event, .. } => {
                    handle_keyboard(state, event.physical_key, event.state);
                }
                WindowEvent::Resized(size) => {
                    let scale = state.window.scale_factor();
                    let logical = size.to_logical::<u32>(scale);
                    let width = logical.width.max(1);
                    let height = logical.height.max(TOOLBAR_HEIGHT + 1);
                    let _ = state
                        .chrome
                        .set_bounds(rect(0.0, 0.0, width, TOOLBAR_HEIGHT));
                    let _ = state.content.set_bounds(rect(
                        0.0,
                        TOOLBAR_HEIGHT as f64,
                        width,
                        height - TOOLBAR_HEIGHT,
                    ));
                }
                _ => {}
            },
            _ => {}
        }
    });
}
