#!/usr/bin/env python3
"""Builds the site from src/: English at /, the other languages at /<code>/. In a template,
[[English||Українська]] picks one side for en and uk; the other languages look the English side up in
src/i18n/<code>.json (a missing string fails the build). {{name}} fills a value.
`python3 web/build.py strings` writes src/i18n/strings.json, every English string with its Ukrainian
pair, as the source for translators. Run: python3 web/build.py
Preview: python3 -m http.server -d web 8090"""
import hashlib
import html
import os
import json
import re
import sys

SITE = "https://likhtar.syvyj.dev/"
REPO = "https://github.com/Syvyj/likhtar-home"
# The newest release's APK; the release must carry an asset with exactly this name.
DOWNLOAD = REPO + "/releases/latest/download/likhtar-home.apk"
INSTALLER = REPO + "/releases/latest/download/likhtar-installer.apk"

# Donation links — the same as Shotleaf's (the author's), shown on the site and behind the QR in the app.
DONATE = [
    ("Ko-fi", "https://ko-fi.com/syvyj", "[[Card or PayPal||Картка чи PayPal]]"),
    ("Buy Me a Coffee", "https://buymeacoffee.com/syvyj", "[[A coffee, any amount||Кава, будь-яка сума]]"),
    ("[[Monobank jar||Банка Monobank]]", "https://send.monobank.ua/jar/5juJPj142b", "[[Card, Apple Pay, Google Pay||Картка, Apple Pay, Google Pay]]"),
]

HERE = os.path.dirname(os.path.abspath(__file__))

# (code, path, name in its own language). Order = order in the switcher.
LANGS = [
    ("en", "", "English"), ("uk", "uk/", "Українська"), ("de", "de/", "Deutsch"), ("es", "es/", "Español"),
    ("fr", "fr/", "Français"), ("zh-CN", "zh-cn/", "简体中文"), ("hi", "hi/", "हिन्दी"),
]
PAIR = re.compile(r"\[\[(.*?)\|\|(.*?)\]\]", re.S)


def lang_menu(lang):
    return "\n".join(
        f'<a href="{{{{root}}}}{path}" hreflang="{code}" lang="{code}"' + (' aria-current="page"' if code == lang else "") + f">{name}</a>"
        for code, path, name in LANGS
    )


def alternates():
    return "\n".join(f'<link rel="alternate" hreflang="{c}" href="{SITE}{p}">' for c, p, _ in LANGS) \
        + f'\n<link rel="alternate" hreflang="x-default" href="{SITE}">'


def donate_block():
    return "\n".join(
        f'<a class="give" href="{html.escape(url)}" target="_blank" rel="noopener"><b>{name}</b><small>{note}</small>'
        f'<span class="give-arrow" aria-hidden="true">↗</span></a>'
        for name, url, note in DONATE
    )


def render(template, lang, path):
    page = template.replace("{{donate}}", donate_block()).replace("{{lang_menu}}", lang_menu(lang))
    if lang in ("en", "uk"):
        page = PAIR.sub(lambda m: m.group(1 if lang == "en" else 2), page)
    else:
        table = json.load(open(os.path.join(HERE, f"src/i18n/{lang}.json"), encoding="utf-8"))
        missing = sorted({m.group(1) for m in PAIR.finditer(page)} - table.keys())
        assert not missing, f"{lang}: {len(missing)} strings untranslated, first: {missing[0][:80]!r}"
        page = PAIR.sub(lambda m: table[m.group(1)], page)
    root = "../" if path else ""
    name = next(n for c, _, n in LANGS if c == lang)
    # A new version of the CSS/JS gets a new URL, so browsers don't keep the old one.
    ver = hashlib.sha1(b"".join(open(os.path.join(HERE, f), "rb").read() for f in ("style.css", "motion.js", "sound.js"))).hexdigest()[:8]
    stats = json.load(open(os.path.join(HERE, "src/stats.json")))  # python3 web/stats.py, at every release
    values = {
        "downloads": stats["downloads"], "languages": str(stats["languages"]), "apk_mb": str(stats["apk_mb"]),
        "ver": ver, "lang": lang, "root": root, "download": DOWNLOAD, "installer": INSTALLER, "repo": REPO,
        "home": root + path, "url": SITE + path, "alternates": alternates(), "lang_name": name,
    }
    page = re.sub(r"\{\{(\w+)\}\}", lambda m: values[m.group(1)], page)
    assert "[[" not in page and "{{" not in page, f"unfilled placeholder in {lang}"
    return page


def write(out, text):
    path = os.path.join(HERE, out)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w", encoding="utf-8").write(text)
    print("wrote", out)


template = open(os.path.join(HERE, "src/page.html"), encoding="utf-8").read()
if sys.argv[1:] == ["strings"]:
    pairs = {m.group(1): m.group(2) for m in PAIR.finditer(template.replace("{{donate}}", donate_block()))}
    write("src/i18n/strings.json", json.dumps(pairs, ensure_ascii=False, indent=1) + "\n")
    sys.exit()
for code, path, _ in LANGS:
    write(path + "index.html", render(template, code, path))
write("robots.txt", "User-agent: *\nAllow: /\n\nSitemap: https://likhtar.syvyj.dev/sitemap.xml\n")

# Кожна мовна сторінка з посиланнями на сестер — так пошуковик не вважає їх дублями.
ALTS = "".join(
    f'\n    <xhtml:link rel="alternate" hreflang="{l}" href="https://likhtar.syvyj.dev/{p}"/>'
    for l, p in [(c, p) for c, p, _ in LANGS] + [("x-default", "")]
)
write("sitemap.xml", '<?xml version="1.0" encoding="UTF-8"?>\n'
      '<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9" xmlns:xhtml="http://www.w3.org/1999/xhtml">\n'
      + "".join(f"  <url>\n    <loc>https://likhtar.syvyj.dev/{p}</loc>{ALTS}\n  </url>\n" for _, p, _ in LANGS)
      + "</urlset>\n")

# /favicon.ico браузери просять самі, без <link>. ICO з PNG усередині — один заголовок
# над готовою іконкою 32×32.
png = open(os.path.join(HERE, "assets/icon-32.png"), "rb").read()
ico = (0).to_bytes(2, "little") + (1).to_bytes(2, "little") + (1).to_bytes(2, "little") \
    + bytes([32, 32, 0, 0]) + (1).to_bytes(2, "little") + (32).to_bytes(2, "little") \
    + len(png).to_bytes(4, "little") + (22).to_bytes(4, "little") + png
open(os.path.join(HERE, "favicon.ico"), "wb").write(ico)
print("wrote favicon.ico")
