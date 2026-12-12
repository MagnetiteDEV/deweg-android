#!/usr/bin/env python3
"""Build assets/www/index.html from the pristine preview.

The preview <style> block is copied byte-for-byte. Changes are only:
head (drop Google Fonts, link additions.css), extra icon symbols,
ids on the stats pill, extra empty page sections + sheet containers,
and the inline preview script replaced by app.js.
"""
import re, pathlib
root = pathlib.Path(__file__).resolve().parent.parent
base = (root / "preview-base.html").read_text(encoding="utf-8")
html = base

# head: local fonts instead of Google Fonts (no INTERNET permission).
# additions.css MUST load AFTER the preview <style> block: its
# fullscreen overrides have the same specificity as the preview's
# phone-frame rules, so cascade order decides. Linking it before
# <style> (v4.4.0 bug) left the fake phone frame rendered on device.
html = html.replace("""<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Vazirmatn:wght@400;500;600;700;800;900&display=swap" rel="stylesheet">
""", "")
html = html.replace("</style>", '</style>\n<link rel="stylesheet" href="additions.css">\n'
                    '<link rel="stylesheet" href="live.css">', 1)
html = html.replace("<title>DEweg Flutter Preview</title>", "<title>DEweg</title>")

# extra icons (same stroke language as the preview sprite)
extra_icons = """    <symbol id="i-search" viewBox="0 0 24 24"><circle cx="11" cy="11" r="7"/><path d="m20.5 20.5-4.6-4.6"/></symbol>
    <symbol id="i-shuffle" viewBox="0 0 24 24"><path d="M3 7h4l10 10h4M3 17h4l2.5-2.5M14.5 9.5 17 7h4M18.5 4.5 21 7l-2.5 2.5M18.5 14.5 21 17l-2.5 2.5"/></symbol>
    <symbol id="i-trash" viewBox="0 0 24 24"><path d="M4 7h16M9.5 7V4.5h5V7M6.5 7l1 13h9l1-13M10 11v5.5M14 11v5.5"/></symbol>
    <symbol id="i-upload" viewBox="0 0 24 24"><path d="M12 15V4M7.5 8 12 3.5 16.5 8M4.5 20h15"/></symbol>
    <symbol id="i-heart" viewBox="0 0 24 24"><path d="M12 20.5S4 15.5 4 9.8A4.6 4.6 0 0 1 12 7a4.6 4.6 0 0 1 8 2.8c0 5.7-8 10.7-8 10.7Z"/></symbol>
    <symbol id="i-compass" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="m15.5 8.5-2 5-5 2 2-5 5-2Z"/></symbol>
    <symbol id="i-briefcase" viewBox="0 0 24 24"><rect x="3.5" y="7.5" width="17" height="12" rx="2.5"/><path d="M9 7.5V6a3 3 0 0 1 3-3h0a3 3 0 0 1 3 3v1.5M3.5 13h17"/></symbol>
    <symbol id="i-landmark" viewBox="0 0 24 24"><path d="m3.5 9 8.5-5.5L20.5 9M5 9.5v8M9.7 9.5v8M14.3 9.5v8M19 9.5v8M3.5 20.5h17"/></symbol>
"""
html = html.replace("  </defs>", extra_icons + "  </defs>", 1)

# stats pill ids (markup otherwise identical)
html = html.replace('<div class="stat"><span class="num">0%</span>',
                    '<div class="stat"><span class="num" id="statPct">0%</span>')
html = html.replace('<div class="stat"><span class="num">0</span><svg class="ic"><use href="#i-gem"/></svg></div>',
                    '<div class="stat"><span class="num" id="statXp">0</span><svg class="ic"><use href="#i-gem"/></svg></div>')
html = html.replace('<div class="stat"><span class="num">0</span><svg class="ic"><use href="#i-flame"/></svg></div>',
                    '<div class="stat"><span class="num" id="statStreak">0</span><svg class="ic"><use href="#i-flame"/></svg></div>')

# extra screens the preview lacked (rendered by app.js, preview classes)
extra_pages = """
      <section class="tab-page" id="page-groups" aria-label="گروه‌ها"></section>
      <section class="tab-page" id="page-words" aria-label="واژه‌ها"></section>
      <section class="tab-page" id="page-cards" aria-label="فلش‌کارت"></section>
      <section class="tab-page" id="page-groupquiz" aria-label="آزمون گروه"></section>
      <section class="tab-page" id="page-review" aria-label="مرور امروز"></section>
"""
marker = "    </div>\n\n    <!-- dock -->"
assert marker in html
html = html.replace(marker, extra_pages + marker, 1)

# sheet containers for backup + word detail
html = html.replace('<div id="sheetSettings" style="display:none">',
                    '<div id="sheetBackup" style="display:none"></div>\n'
                    '      <div id="sheetDetail" style="display:none"></div>\n'
                    '      <div id="sheetSettings" style="display:none">', 1)

# preview demo script -> real app
html = re.sub(r"<script>.*?</script>", '<script src="app.js"></script>', html, flags=re.S)
html = html.replace('<script src="app.js"></script>',
                    '<script src="app.js"></script>\n<script src="live.js"></script>')
assert "app.js" in html and "flashDeck" not in html

out = root / "app/src/main/assets/www/index.html"
out.write_text(html, encoding="utf-8")

# fidelity proof: original style block must appear verbatim
def style_of(t): return re.search(r"<style>(.*?)</style>", t, re.S).group(1)
assert style_of(html) == style_of(base), "preview CSS changed!"
print("index.html written;", len(html), "bytes; preview <style> byte-identical")
