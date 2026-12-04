use serde::{Deserialize, Serialize};
use std::{fs, path::PathBuf};

#[derive(Clone, Debug, Serialize, Deserialize)]
pub struct ModEntry {
    pub id: String,
    pub name: String,
    pub r#type: String,
    pub code: String,
    pub enabled: bool,
    pub match_pat: String,
    pub run_at: String,
}

#[derive(Clone, Debug, Serialize, Deserialize)]
pub struct CustomButton {
    pub id: String,
    pub label: String,
    pub action: String,
    pub value: String,
}

#[derive(Clone, Debug, Serialize, Deserialize)]
pub struct Config {
    pub home_url: String,
    pub search_url: String,
    pub bg_color: String,
    pub toolbar_color: String,
    pub accent_color: String,
    pub text_color: String,
    pub urlbar_color: String,
    pub user_agent: String,
    pub desktop_mode: bool,
    pub js_enabled: bool,
    pub force_dark: bool,
    pub custom_css: String,
    pub mods: Vec<ModEntry>,
    pub custom_buttons: Vec<CustomButton>,
    pub blocked_hosts: Vec<String>,
    pub zoom: f64,
}

impl Default for Config {
    fn default() -> Self {
        Self {
            home_url: "https://www.google.com".into(),
            search_url: "https://www.google.com/search?q=%s".into(),
            bg_color: "#202124".into(),
            toolbar_color: "#202124".into(),
            accent_color: "#dc2626".into(),
            text_color: "#e8eaed".into(),
            urlbar_color: "#303134".into(),
            user_agent: String::new(),
            desktop_mode: false,
            js_enabled: true,
            force_dark: false,
            custom_css: String::new(),
            mods: vec![],
            custom_buttons: vec![],
            blocked_hosts: vec![],
            zoom: 1.0,
        }
    }
}

pub fn config_path() -> PathBuf {
    dirs::config_dir()
        .unwrap_or_else(|| PathBuf::from("."))
        .join("Rusor")
        .join("config.json")
}

pub fn load() -> Config {
    let p = config_path();
    let mut cfg: Config = fs::read_to_string(&p)
        .ok()
        .and_then(|s| serde_json::from_str(&s).ok())
        .unwrap_or_default();
    if cfg.zoom < 0.5 {
        cfg.zoom = 0.5;
    }
    if cfg.zoom > 3.0 {
        cfg.zoom = 3.0;
    }
    if cfg.home_url.trim().is_empty() {
        cfg.home_url = "https://www.google.com".into();
    }
    if cfg.search_url.trim().is_empty() {
        cfg.search_url = "https://www.google.com/search?q=%s".into();
    }
    cfg
}

pub fn save(cfg: &Config) -> Result<(), String> {
    let p = config_path();
    if let Some(parent) = p.parent() {
        fs::create_dir_all(parent).map_err(|e| e.to_string())?;
    }
    fs::write(
        &p,
        serde_json::to_string_pretty(cfg).map_err(|e| e.to_string())?,
    )
    .map_err(|e| e.to_string())
}
