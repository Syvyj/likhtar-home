#!/usr/bin/env python3
"""Real numbers for the README and the site, run at every release: python3 web/stats.py
Downloads (all files of all releases), stars, the latest tag and the launcher APK size come from the GitHub API, the
number of interface languages from the app's own resources. Writes docs/stats/<lang>.svg (big
numbers on top of each README) and web/src/stats.json (read by build.py). Numbers round down."""
import json
import os
import unicodedata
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
REPO_LABELS = {  # stars, release
    "en": ("stars", "release"), "uk": ("зірки", "випуск"), "de": ("Sterne", "Version"),
    "es": ("estrellas", "versión"), "fr": ("étoiles", "version"), "zh-CN": ("星标", "版本"), "hi": ("स्टार", "रिलीज़"),
}


def fetch():
    req = urllib.request.Request(API, headers={"Accept": "application/vnd.github+json", "User-Agent": "likhtar-stats"})
    with urllib.request.urlopen(req, timeout=20) as r:
        releases = json.load(r)
    req = urllib.request.Request(API.split("/releases")[0], headers=req.headers)
    with urllib.request.urlopen(req, timeout=20) as r:
        stars = json.load(r)["stargazers_count"]
    downloads = sum(a["download_count"] for rel in releases for a in rel["assets"])
    latest = next(rel for rel in releases if not rel["draft"] and not rel["prerelease"])
    apk = next(a["size"] for a in latest["assets"] if a["name"] == "likhtar-home.apk")
    return downloads, apk, stars, latest["tag_name"]


def languages():
    res = os.path.join(ROOT, "app/src/main/res")
    return 1 + sum(os.path.isdir(os.path.join(res, f"values-{l}")) for l in PUBLIC_LANGS)


def text_width(s, size):
    # ponytail: average advance per script, measured in a browser with the system UI font (no font
    # metrics here), plus 6% for wider fonts (Segoe on Windows); a pill comes out a few px loose.
    w = 0.0
    for c in s:
        if unicodedata.category(c) == "Mn":  # virama, nukta, anusvara: drawn on the previous letter
            continue
        if "一" <= c <= "鿿":
            w += 0.96
        elif "ऀ" <= c <= "ॿ":
            w += 0.47
        elif "Ѐ" <= c <= "ӿ":
            w += 0.57
        elif c.isdigit() or c == "+":
            w += 0.56
        else:
            w += 0.52
    return w * size * 1.06


def svg(cells, label_first=False):
    """Graphite pills, the number in amber: readable in GitHub's light and dark themes.
    label_first puts the label before the value (stars 17, release v0.5.2: no plural forms to get wrong)."""
    font = 'font-family="Manrope, -apple-system, BlinkMacSystemFont, Segoe UI, Noto Sans, Helvetica, Arial, sans-serif"'
    x, pills = 0, []
    for big, label in cells:
        nb, nl = text_width(str(big), 14), text_width(label, 13)
        w = round(12 + nb + 7 + nl + 12)
        bx, lx = (round(12 + nl + 7), 12) if label_first else (12, round(12 + nb + 7))
        pills.append(f'<g transform="translate({x},0)"><rect width="{w}" height="28" rx="14" fill="#27231E"/>'
                     f'<text x="{bx}" y="19" font-size="14" font-weight="800" fill="#E0A84A">{big}</text>'
                     f'<text x="{lx}" y="19" font-size="13" font-weight="600" fill="#D9D0C2">{label}</text></g>')
        x += w + 8
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{x - 8}" height="28" viewBox="0 0 {x - 8} 28">'
            f'<g {font}>{"".join(pills)}</g></svg>\n')


if __name__ == "__main__":
    downloads, apk, stars, tag = fetch()
    floor = downloads // 100 * 100 if downloads >= 1000 else downloads // 10 * 10
    stats = {"downloads": f"{floor}+", "languages": languages(), "apk_mb": max(1, apk // 1_000_000)}
    os.makedirs(os.path.join(ROOT, "docs/stats"), exist_ok=True)
    for lang, (d, l, mb, ads) in LABELS.items():
        cells = [(stats["downloads"], d), (stats["languages"], l), (stats["apk_mb"], mb), ("0", ads)]
        open(os.path.join(ROOT, f"docs/stats/{lang}.svg"), "w", encoding="utf-8").write(svg(cells))
        st, rel = REPO_LABELS[lang]
        open(os.path.join(ROOT, f"docs/stats/{lang}-stars.svg"), "w", encoding="utf-8").write(svg([(stars, st)], True))
        open(os.path.join(ROOT, f"docs/stats/{lang}-release.svg"), "w", encoding="utf-8").write(svg([(tag, rel)], True))
    json.dump(stats, open(os.path.join(ROOT, "web/src/stats.json"), "w"), indent=1)
    print(stats, stars, "stars", tag, "from", downloads, "downloads,", apk, "bytes")
