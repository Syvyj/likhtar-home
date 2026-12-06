#!/usr/bin/env python3
"""Real numbers for the README and the site, run at every release: python3 web/stats.py
Downloads (all files of all releases) and the launcher APK size come from the GitHub API, the
number of interface languages from the app's own resources. Writes docs/stats/<lang>.svg (big
numbers on top of each README) and web/src/stats.json (read by build.py). Numbers round down."""
import json
import os
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
API = "https://api.github.com/repos/Syvyj/likhtar-home/releases?per_page=100"
# Languages we name in public texts (English is the default `values`).
PUBLIC_LANGS = ["uk", "de", "es", "fr", "zh-rCN", "hi"]

LABELS = {  # downloads, interface languages, launcher size, no ads
    "en": ("downloads", "interface languages", "MB launcher", "ads or trackers"),
    "uk": ("завантажень", "мов інтерфейсу", "МБ лаунчер", "реклами й стеження"),
    "de": ("Downloads", "Sprachen", "MB Launcher", "Werbung und Tracker"),
    "es": ("descargas", "idiomas", "MB el launcher", "anuncios y rastreadores"),
    "fr": ("téléchargements", "langues", "Mo le lanceur", "pub et traqueurs"),
    "zh-CN": ("次下载", "种界面语言", "MB 启动器", "广告与追踪"),
    "hi": ("डाउनलोड", "इंटरफ़ेस भाषाएँ", "MB लॉन्चर", "विज्ञापन और ट्रैकर"),
}


def fetch():
    req = urllib.request.Request(API, headers={"Accept": "application/vnd.github+json", "User-Agent": "likhtar-stats"})
    with urllib.request.urlopen(req, timeout=20) as r:
        releases = json.load(r)
    downloads = sum(a["download_count"] for rel in releases for a in rel["assets"])
    latest = next(rel for rel in releases if not rel["draft"] and not rel["prerelease"])
    apk = next(a["size"] for a in latest["assets"] if a["name"] == "likhtar-home.apk")
    return downloads, apk


def languages():
    res = os.path.join(ROOT, "app/src/main/res")
    return 1 + sum(os.path.isdir(os.path.join(res, f"values-{l}")) for l in PUBLIC_LANGS)


def svg(cells):
    """One quiet line on a transparent background: readable in GitHub's light and dark themes."""
    font = 'font-family="Manrope, -apple-system, BlinkMacSystemFont, Segoe UI, Noto Sans, Helvetica, Arial, sans-serif" font-size="14"'
    parts = []
    for i, (big, label) in enumerate(cells):
        if i:
            parts.append('<tspan fill="#8B8478" dx="10">·</tspan>')
        parts.append(f'<tspan fill="#C9962E" font-weight="700"{" dx=\"10\"" if i else ""}>{big}</tspan><tspan fill="#8B8478" dx="5">{label}</tspan>')
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="720" height="24" viewBox="0 0 720 24">'
            f'<text x="0" y="17" {font}>{"".join(parts)}</text></svg>\n')


if __name__ == "__main__":
    downloads, apk = fetch()
    floor = downloads // 100 * 100 if downloads >= 1000 else downloads // 10 * 10
    stats = {"downloads": f"{floor}+", "languages": languages(), "apk_mb": max(1, apk // 1_000_000)}
    os.makedirs(os.path.join(ROOT, "docs/stats"), exist_ok=True)
    for lang, (d, l, mb, ads) in LABELS.items():
        cells = [(stats["downloads"], d), (stats["languages"], l), (stats["apk_mb"], mb), ("0", ads)]
        open(os.path.join(ROOT, f"docs/stats/{lang}.svg"), "w", encoding="utf-8").write(svg(cells))
    json.dump(stats, open(os.path.join(ROOT, "web/src/stats.json"), "w"), indent=1)
    print(stats, "from", downloads, "downloads,", apk, "bytes")
