#!/usr/bin/env python3
"""Language pills on top of every README (flag + name, current one in amber): python3 web/langs.py
Writes docs/langs/<lang>.svg and <lang>-on.svg and rewrites line 1 of each README."""
import os
from stats import text_width, ROOT
FLAGS = {  # 20x14 simplified flags (no fonts: Windows has no flag emoji)
 "en": '<rect width="20" height="14" fill="#012169"/><path d="M0 0L20 14M20 0L0 14" stroke="#fff" stroke-width="2.8"/><path d="M0 0L20 14M20 0L0 14" stroke="#C8102E" stroke-width="1"/><path d="M10 0V14M0 7H20" stroke="#fff" stroke-width="4.2"/><path d="M10 0V14M0 7H20" stroke="#C8102E" stroke-width="2.4"/>',
 "uk": '<rect width="20" height="7" fill="#0057B7"/><rect y="7" width="20" height="7" fill="#FFD700"/>',
 "de": '<rect width="20" height="4.7" fill="#000"/><rect y="4.7" width="20" height="4.7" fill="#DD0000"/><rect y="9.4" width="20" height="4.6" fill="#FFCE00"/>',
 "es": '<rect width="20" height="14" fill="#AA151B"/><rect y="3.5" width="20" height="7" fill="#F1BF00"/>',
 "fr": '<rect width="6.7" height="14" fill="#0055A4"/><rect x="6.7" width="6.6" height="14" fill="#fff"/><rect x="13.3" width="6.7" height="14" fill="#EF4135"/>',
 "zh-CN": '<rect width="20" height="14" fill="#EE1C25"/><path d="M4 1.6l.9 2.7h2.8l-2.3 1.7.9 2.7L4 7l-2.3 1.7.9-2.7L.3 4.3h2.8z" fill="#FFDE00"/><g fill="#FFDE00"><circle cx="8" cy="1.6" r=".7"/><circle cx="9.4" cy="3.2" r=".7"/><circle cx="9.4" cy="5.4" r=".7"/><circle cx="8" cy="7" r=".7"/></g>',
 "hi": '<rect width="20" height="4.7" fill="#FF9933"/><rect y="4.7" width="20" height="4.7" fill="#fff"/><rect y="9.4" width="20" height="4.6" fill="#138808"/><circle cx="10" cy="7" r="1.9" fill="none" stroke="#000080" stroke-width=".7"/>',
}
NAMES = {"en":"English","uk":"Українська","de":"Deutsch","es":"Español","fr":"Français","zh-CN":"简体中文","hi":"हिन्दी"}
def pill(code, active):
    w = round(36 + text_width(NAMES[code], 13) + 12)
    stroke = f' stroke="#E0A84A" stroke-width="1.5"' if active else ''
    col = "#E0A84A" if active else "#D9D0C2"
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="28" viewBox="0 0 {w} 28">'
            f'<rect x=".75" y=".75" width="{w-1.5}" height="26.5" rx="13.25" fill="#27231E"{stroke}/>'
            f'<defs><clipPath id="c"><rect width="20" height="14" rx="2.5"/></clipPath></defs>'
            f'<g transform="translate(10,7)" clip-path="url(#c)">{FLAGS[code]}</g>'
            f'<text x="36" y="19" font-family="Manrope, -apple-system, BlinkMacSystemFont, Segoe UI, Noto Sans, Helvetica, Arial, sans-serif" font-size="13" font-weight="600" fill="{col}">{NAMES[code]}</text></svg>\n')
README = {"en": "README.md", "uk": "README.uk.md", "de": "README.de.md", "es": "README.es.md",
          "fr": "README.fr.md", "zh-CN": "README.zh-CN.md", "hi": "README.hi.md"}

if __name__ == "__main__":
    os.makedirs(os.path.join(ROOT, "docs/langs"), exist_ok=True)
    for c in NAMES:
        open(os.path.join(ROOT, f"docs/langs/{c}.svg"), "w", encoding="utf-8").write(pill(c, False))
        open(os.path.join(ROOT, f"docs/langs/{c}-on.svg"), "w", encoding="utf-8").write(pill(c, True))
    for cur, md in README.items():  # line 1 of every README is the language row
        row = " ".join(f'<a href="{README[c]}"><img src="docs/langs/{c}{"-on" if c == cur else ""}.svg" alt="{NAMES[c]}"></a>'
                       for c in NAMES)
        path = os.path.join(ROOT, md)
        lines = open(path, encoding="utf-8").read().split("\n")
        lines[0] = row
        open(path, "w", encoding="utf-8").write("\n".join(lines))
