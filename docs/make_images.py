#!/usr/bin/env python3
# SPDX-FileCopyrightText: 2026 m41z3
# SPDX-License-Identifier: GPL-3.0-or-later
"""Builds the README images in docs/ from the app views in app/build/readme.

1. README_LANGUAGES=en,de,fr,ru,zh,es,pt,id,hi,bn,ar,ur ./gradlew testDebugUnitTest --tests '*ReadmeImagesTest*'
2. pip install pillow playwright && playwright install chromium
3. python3 docs/make_images.py

English images go to docs/, the others to docs/<language>/. travel.gif is large and shared by all languages.
With the argument "search", only search.gif is rebuilt.
"""
import base64
import io
import random
import sys
from pathlib import Path

from PIL import Image, ImageDraw
from playwright.sync_api import sync_playwright

DOCS = Path(__file__).parent
VIEWS = DOCS.parent / "app/build/readme"
FONT = "-apple-system,'Segoe UI',Roboto,Helvetica,Arial,sans-serif"
THEMES = {
    "light": dict(card="#F3F8F6", line="#D3E2DD", ink="#12302B", muted="#55706A", accent="#12544B", tile="#FFFFFF"),
    "dark": dict(card="#12211E", line="#2B423D", ink="#E6F2EE", muted="#9DB8B1", accent="#7FD1C0", tile="#1C302C"),
}
FOLDERS = {
    "en": ("Trip", "Apartment", "Recipes"), "de": ("Reise", "Wohnung", "Rezepte"), "fr": ("Voyage", "Logement", "Recettes"),
    "ru": ("Поездка", "Квартира", "Рецепты"), "zh": ("旅行", "租房", "菜谱"), "es": ("Viaje", "Piso", "Recetas"),
    "pt": ("Viagem", "Moradia", "Receitas"), "id": ("Perjalanan", "Rumah", "Resep"), "hi": ("यात्रा", "घर", "रेसिपी"),
    "bn": ("ভ্রমণ", "বাসা", "রেসিপি"), "ar": ("رحلة", "الشقة", "وصفات"), "ur": ("سفر", "گھر", "ترکیبیں"),
}
TEXTS = {
    "en": dict(before="Before", before_info="One folder, thousands of images", after="After",
               after_info="Sessions, sorted into folders", session="Session", pause="long break", time="time",
               slogan="Turns one endless screenshot folder<br>into sessions you can sort.",
               problem="Before: one unsorted folder. After: sessions in separate folders.",
               timeline="Screenshots on a timeline. A long break starts a new session."),
    "de": dict(before="Vorher", before_info="Ein Ordner, tausende Bilder", after="Nachher",
               after_info="Sitzungen, in Ordner sortiert", session="Sitzung", pause="lange Pause", time="Zeit",
               slogan="Macht aus einem endlosen Ordner<br>Sitzungen, die du sortieren kannst.",
               problem="Vorher: ein unsortierter Ordner. Nachher: Sitzungen in eigenen Ordnern.",
               timeline="Screenshots auf einer Zeitachse. Nach einer langen Pause beginnt eine neue Sitzung."),
    "fr": dict(before="Avant", before_info="Un dossier, des milliers d’images", after="Après",
               after_info="Des sessions rangées dans des dossiers", session="Session", pause="longue pause", time="temps",
               slogan="Transforme un dossier sans fin<br>en sessions faciles à trier.",
               problem="Avant : un dossier en désordre. Après : des sessions dans des dossiers séparés.",
               timeline="Captures sur une ligne du temps. Une longue pause commence une nouvelle session."),
    "ru": dict(before="До", before_info="Одна папка, тысячи изображений", after="После",
               after_info="Сеансы, разложенные по папкам", session="Сеанс", pause="перерыв", time="время",
               slogan="Превращает бесконечную папку<br>в сеансы, которые легко разобрать.",
               problem="До: одна неразобранная папка. После: сеансы в отдельных папках.",
               timeline="Скриншоты на шкале времени. После долгого перерыва начинается новый сеанс."),
    "zh": dict(before="整理前", before_info="一个文件夹，成千上万张图片", after="整理后",
               after_info="按时段归入不同文件夹", session="时段", pause="长间隔", time="时间",
               slogan="把没有尽头的截图文件夹<br>变成便于整理的时段。",
               problem="整理前：一个杂乱的文件夹。整理后：各时段归入不同文件夹。",
               timeline="时间轴上的截图。较长的间隔之后开始新的时段。"),
    "es": dict(before="Antes", before_info="Una carpeta, miles de imágenes", after="Después",
               after_info="Sesiones ordenadas en carpetas", session="Sesión", pause="pausa larga", time="tiempo",
               slogan="Convierte una carpeta sin fin<br>en sesiones fáciles de ordenar.",
               problem="Antes: una carpeta sin ordenar. Después: sesiones en carpetas separadas.",
               timeline="Capturas en una línea de tiempo. Una pausa larga inicia una nueva sesión."),
    "pt": dict(before="Antes", before_info="Uma pasta, milhares de imagens", after="Depois",
               after_info="Sessões organizadas em pastas", session="Sessão", pause="pausa longa", time="tempo",
               slogan="Transforma uma pasta sem fim<br>em sessões fáceis de organizar.",
               problem="Antes: uma pasta desorganizada. Depois: sessões em pastas separadas.",
               timeline="Capturas em uma linha do tempo. Uma pausa longa inicia uma nova sessão."),
    "id": dict(before="Sebelum", before_info="Satu folder, ribuan gambar", after="Sesudah",
               after_info="Sesi, tersusun dalam folder", session="Sesi", pause="jeda panjang", time="waktu",
               slogan="Mengubah folder tanpa ujung<br>menjadi sesi yang mudah dirapikan.",
               problem="Sebelum: satu folder berantakan. Sesudah: sesi dalam folder terpisah.",
               timeline="Tangkapan layar pada garis waktu. Jeda panjang memulai sesi baru."),
    "hi": dict(before="पहले", before_info="एक फ़ोल्डर, हज़ारों चित्र", after="बाद में",
               after_info="फ़ोल्डरों में व्यवस्थित सत्र", session="सत्र", pause="लंबा अंतराल", time="समय",
               slogan="एक अंतहीन फ़ोल्डर को<br>आसानी से छाँटे जाने वाले सत्रों में बदलता है।",
               problem="पहले: एक अव्यवस्थित फ़ोल्डर। बाद में: अलग-अलग फ़ोल्डरों में सत्र।",
               timeline="समयरेखा पर स्क्रीनशॉट। लंबे अंतराल के बाद नया सत्र शुरू होता है।"),
    "bn": dict(before="আগে", before_info="একটি ফোল্ডার, হাজার হাজার ছবি", after="পরে",
               after_info="ফোল্ডারে গোছানো সেশন", session="সেশন", pause="দীর্ঘ বিরতি", time="সময়",
               slogan="অন্তহীন এক ফোল্ডারকে<br>সহজে গোছানো যায় এমন সেশনে বদলে দেয়।",
               problem="আগে: একটি অগোছালো ফোল্ডার। পরে: আলাদা ফোল্ডারে সেশন।",
               timeline="সময়রেখায় স্ক্রিনশট। দীর্ঘ বিরতির পর নতুন সেশন শুরু হয়।"),
    "ar": dict(before="قبل", before_info="مجلد واحد وآلاف الصور", after="بعد",
               after_info="جلسات مرتبة في مجلدات", session="الجلسة", pause="فاصل طويل", time="الوقت",
               slogan="يحوّل مجلدًا لا نهاية له<br>إلى جلسات يسهل ترتيبها.",
               problem="قبل: مجلد واحد غير مرتب. بعد: جلسات في مجلدات منفصلة.",
               timeline="لقطات شاشة على خط زمني. يبدأ الفاصل الطويل جلسة جديدة."),
    "ur": dict(before="پہلے", before_info="ایک فولڈر، ہزاروں تصاویر", after="بعد میں",
               after_info="فولڈرز میں ترتیب شدہ سیشنز", session="سیشن", pause="لمبا وقفہ", time="وقت",
               slogan="ایک لامتناہی فولڈر کو<br>آسانی سے ترتیب دیے جانے والے سیشنز میں بدلتی ہے۔",
               problem="پہلے: ایک بے ترتیب فولڈر۔ بعد میں: الگ الگ فولڈرز میں سیشنز۔",
               timeline="ٹائم لائن پر اسکرین شاٹس۔ لمبے وقفے کے بعد نیا سیشن شروع ہوتا ہے۔"),
}
# Only for the languages whose README explains the code.
CODE = {
    "en": dict(media="Android media library", sessions="sessions and folders", move="move, undo",
               look="slider, appearance", gap="break between sessions", title="How the parts of the app work together."),
    "de": dict(media="Mediendatenbank", sessions="Sitzungen, Ordner", move="verschieben, zurück",
               look="Regler, Aussehen", gap="Pause zwischen Sitzungen", title="So arbeiten die Teile der App zusammen."),
    "fr": dict(media="Médiathèque d’Android", sessions="sessions et dossiers", move="déplacer, annuler",
               look="curseur, apparence", gap="pause entre les sessions", title="Comment les parties de l’application interagissent."),
    "ru": dict(media="Медиатека Android", sessions="сеансы и папки", move="перенос, отмена",
               look="ползунок, вид", gap="перерыв между сеансами", title="Как взаимодействуют части приложения."),
    "zh": dict(media="Android 媒体库", sessions="时段和文件夹", move="移动、撤销", look="滑块、外观", gap="时段之间的间隔",
               title="应用各部分如何协同工作。"),
}
TOPICS = {"trip": "#3E8FD0", "flat": "#E0A11B", "food": "#D8624A"}


def svg(width, height, theme, body, title):
    c = THEMES[theme]
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {width} {height}" width="{width}" height="{height}" '
        f'role="img" font-family="{FONT}"><title>{title}</title>'
        f'<rect x="1" y="1" width="{width - 2}" height="{height - 2}" rx="20" fill="{c["card"]}" stroke="{c["line"]}"/>'
        f"{body}</svg>\n"
    )


def text(x, y, content, color, size=15, weight=400, anchor="middle"):
    return (f'<text x="{x}" y="{y}" fill="{color}" font-size="{size}" font-weight="{weight}" '
            f'text-anchor="{anchor}">{content}</text>')


def tile(x, y, topic, c, w=34, angle=0):
    """A tiny screenshot: colored header, then lines of text."""
    h = w * 1.8
    color = TOPICS[topic]
    return (
        f'<g transform="translate({x:.1f} {y:.1f}) rotate({angle:.1f} {w / 2} {h / 2})">'
        f'<rect width="{w}" height="{h}" rx="5" fill="{c["tile"]}" stroke="{color}" stroke-width="1.5"/>'
        f'<rect x="4" y="4" width="{w - 8}" height="{h * .36:.1f}" rx="2.5" fill="{color}"/>'
        + "".join(f'<rect x="5" y="{h * (.52 + i * .13):.1f}" width="{(w - 10) * k:.1f}" height="2.6" rx="1.3" '
                  f'fill="{color}" opacity=".45"/>' for i, k in enumerate((1, .85, .6)))
        + "</g>"
    )


def problem(theme, language):
    c, t = THEMES[theme], TEXTS[language]
    rnd = random.Random(11)
    o = [text(205, 44, t["before"], c["ink"], 19, 700), text(205, 68, t["before_info"], c["muted"])]
    topics = [topic for topic in TOPICS for _ in range(9)]
    rnd.shuffle(topics)
    for i, topic in enumerate(topics):
        o.append(tile(48 + (i % 9) * 35 + rnd.uniform(-7, 7), 96 + (i // 9) * 58 + rnd.uniform(-8, 8), topic, c,
                      angle=rnd.uniform(-13, 13)))
    o.append(f'<path d="M430 186h66m-18 -16l18 16l-18 16" fill="none" stroke="{c["accent"]}" stroke-width="5" '
             'stroke-linecap="round" stroke-linejoin="round"/>')
    o += [text(735, 44, t["after"], c["ink"], 19, 700), text(735, 68, t["after_info"], c["muted"])]
    for row, (topic, name) in enumerate(zip(TOPICS, FOLDERS[language])):
        y = 92 + row * 70
        o.append(f'<rect x="536" y="{y}" width="398" height="60" rx="12" fill="{c["tile"]}" stroke="{c["line"]}"/>')
        o.append(f'<path transform="translate(552 {y + 16})" d="M3 0h9l4 5h13a3 3 0 0 1 3 3v17a3 3 0 0 1 -3 3h-26a3 3 0 0 1 '
                 f'-3 -3v-22a3 3 0 0 1 3 -3z" fill="{TOPICS[topic]}"/>')
        o.append(text(600, y + 36, name, c["ink"], 16, 600, "start"))
        o += [tile(708 + i * 24, y + 9, topic, c, w=23) for i in range(9)]
    return svg(960, 316, theme, "".join(o), t["problem"])


def timeline(theme, language):
    c, t = THEMES[theme], TEXTS[language]
    axis = 178
    groups = [(70, 5, "trip", f"{t['session']} 1", "9:02 – 9:24"), (400, 4, "flat", f"{t['session']} 2", "12:40 – 12:58"),
              (690, 5, "food", f"{t['session']} 3", "18:15 – 18:39")]
    o = [f'<path d="M40 {axis}h866m-10 -7l10 7l-10 7" fill="none" stroke="{c["muted"]}" stroke-width="2" '
         'stroke-linecap="round" stroke-linejoin="round"/>', text(920, axis + 32, t["time"], c["muted"], 14, anchor="end")]
    ends = []
    for x, n, topic, name, clock in groups:
        w = n * 40
        color = TOPICS[topic]
        o.append(f'<rect x="{x - 10}" y="34" width="{w + 14}" height="122" rx="14" fill="{color}" opacity=".13"/>')
        o.append(text(x + w / 2 - 3, 62, name, c["ink"], 16, 700))
        for i in range(n):
            o.append(tile(x + i * 40, 78, topic, c))
            o.append(f'<circle cx="{x + i * 40 + 17}" cy="{axis}" r="5" fill="{color}"/>')
        o.append(text(x + w / 2 - 3, axis + 32, clock, c["muted"], 14))
        ends.append((x - 10, x + w + 4))
    for (_, a), (b, _) in zip(ends, ends[1:]):
        m = (a + b) / 2
        o.append(text(m, 100, t["pause"], c["accent"], 14, 600))
        o.append(f'<path d="M{a + 10} 114H{b - 10}M{a + 16} 108l-6 6l6 6M{b - 16} 108l6 6l-6 6" fill="none" '
                 f'stroke="{c["accent"]}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>')
    return svg(960, 232, theme, "".join(o), t["timeline"])


def architecture(theme, language):
    c, t = THEMES[theme], CODE[language]
    boxes = [(30, 30, t["media"]), (450, 30, "MediaRepository"), (30, 170, "Compose UI"), (450, 170, "MainViewModel"),
             (240, 310, "SettingsRepository")]
    o = [f'<rect x="{x}" y="{y}" width="240" height="60" rx="14" fill="{c["tile"]}" stroke="{c["accent"]}" '
         f'stroke-width="2"/>' + text(x + 120, y + 36, name, c["ink"], 18, 700) for x, y, name in boxes]
    lines = ["M282 60H438M290 53l-8 7l8 7M430 53l8 7l-8 7", "M570 102V158M563 150l7 8l7-8",  # media, repository
             "M438 188H282M290 181l-8 7l8 7", "M282 212H438M430 205l8 7l-8 7",  # sessions, move
             "M150 242V340H228M220 333l8 7l-8 7", "M492 340H570V242M563 250l7-8l7 8"]  # look, gap
    o += [f'<path d="{d}" fill="none" stroke="{c["muted"]}" stroke-width="2" stroke-linecap="round" '
          'stroke-linejoin="round"/>' for d in lines]
    o += [text(x, y, t[key], c["accent"], 16, 600) for x, y, key in
          ((360, 174, "sessions"), (360, 236, "move"), (130, 372, "look"), (592, 372, "gap"))]
    return svg(720, 400, theme, "".join(o), t["title"])


def data_uri(image):
    buffer = io.BytesIO()
    image.save(buffer, "PNG")
    return "data:image/png;base64," + base64.b64encode(buffer.getvalue()).decode()


def view(language, name, below=None):
    image = Image.open(VIEWS / language / f"{name}.png").convert("RGBA")
    if below:  # A sheet is captured on its own, so put the dimmed screen behind it.
        base = Image.alpha_composite(view(language, below), Image.new("RGBA", image.size, (0, 0, 0, 82)))
        image = Image.alpha_composite(base, image)
    return image


def phone(image, width, dark=False):
    bar, ink = image.convert("RGB").getpixel((image.width // 2, 4)), "#E6F2EE" if dark else "#20302C"
    return f"""<div class="phone" style="width:{width}px;--u:{width / 300}px">
      <div class="status" style="background:rgb{bar};color:{ink}"><b>9:41</b><i></i>
        <svg viewBox="0 0 44 12" fill="currentColor"><path d="M0 12L12 0V12z"/><rect x="18" y="1" width="22" height="10" rx="3"/>
        <rect x="41" y="4" width="2" height="4" rx="1"/></svg></div>
      <img src="{data_uri(image)}"></div>"""


def animate(frames, durations, name, dither=Image.Dither.FLOYDSTEINBERG):
    """Saves a GIF. One shared palette for all frames, otherwise the colors flicker."""
    width, height = frames[0].size
    strip = Image.new("RGB", (width * len(frames), height))
    for i, frame in enumerate(frames):
        strip.paste(frame, (i * width, 0))
    palette = strip.quantize(256, method=Image.Quantize.MEDIANCUT)
    images = [f.quantize(palette=palette, dither=dither) for f in frames]
    images[0].save(name, save_all=True, append_images=images[1:], loop=0, optimize=True, duration=durations)


def travel():
    """Four jumps into the past: one image at rest, then the frames in motion."""
    paths = sorted((VIEWS / "en").glob("travel_*.png"))
    size = (360, 360 * 860 // 411)
    frames = [Image.open(p).convert("RGB").resize(size, Image.Resampling.LANCZOS) for p in paths]
    resting = (len(frames) - 1) // 4
    animate(frames, [1100 if i % resting == 0 else 60 for i in range(len(frames))], DOCS / "travel.gif")


def taps(language, name):
    """Frames from <name>.txt: how long each step stays, and a finger that taps where it points afterwards."""
    size = (360, 360 * 860 // 411)
    steps = [list(map(int, line.split())) for line in (VIEWS / language / f"{name}.txt").read_text().splitlines()]
    frames, durations = [], []
    for number, (hold, x, y) in enumerate(steps):
        image = view(language, f"{name}_{number:02d}")
        frames.append(image.convert("RGB").resize(size, Image.Resampling.LANCZOS))
        durations.append(hold)
        if x >= 0:
            # Drawn four times larger and scaled down for smooth edges.
            radius, dot = 46, Image.new("RGBA", (400, 400))
            ImageDraw.Draw(dot).ellipse((200 - 4 * radius,) * 2 + (200 + 4 * radius,) * 2, fill=(255, 255, 255, 110),
                                        outline=(255, 255, 255, 235), width=16)
            image.alpha_composite(dot.resize((100, 100), Image.Resampling.LANCZOS), (max(0, x - 50), max(0, y - 50)))
            frames.append(image.convert("RGB").resize(size, Image.Resampling.LANCZOS))
            durations.append(260)
    return frames, durations


def search(language, path):
    """Typing a word finds it in screenshots from many sessions, a tap opens one of them."""
    frames, durations = taps(language, "search")
    # Start with the results, so that the still image already shows what the search finds.
    start = max(range(len(durations)), key=durations.__getitem__)
    animate(frames[start:] + frames[:start], durations[start:] + durations[:start], path, Image.Dither.NONE)


def trail(language, path):
    """The travel log in use. trail.txt holds the duration of each step and where a finger taps afterwards."""
    size = (360, 360 * 860 // 411)
    steps = [list(map(int, line.split())) for line in (VIEWS / language / "trail.txt").read_text().splitlines()]
    frames, durations = [], []
    for number, (hold, x, y) in enumerate(steps):
        image = view(language, f"trail_{number:02d}")
        frames.append(image.convert("RGB").resize(size, Image.Resampling.LANCZOS))
        durations.append(hold)
        if x >= 0:
            # Drawn four times larger and scaled down for smooth edges.
            radius, dot = 46, Image.new("RGBA", (400, 400))
            ImageDraw.Draw(dot).ellipse((200 - 4 * radius,) * 2 + (200 + 4 * radius,) * 2, fill=(255, 255, 255, 110),
                                        outline=(255, 255, 255, 235), width=16)
            image.alpha_composite(dot.resize((100, 100), Image.Resampling.LANCZOS), (max(0, x - 50), max(0, y - 50)))
            frames.append(image.convert("RGB").resize(size, Image.Resampling.LANCZOS))
            durations.append(260)
    below = view(language, f"trail_{len(steps) - 1:02d}")
    sheet = view(language, "trail_sheet")
    for share, hold in ((.35, 60), (.7, 60), (.9, 60), (1, 2400)):
        base = Image.alpha_composite(below, Image.new("RGBA", below.size, (0, 0, 0, int(82 * share))))
        moved = Image.new("RGBA", below.size)
        moved.paste(sheet, (0, int(sheet.height * (1 - share))))
        frames.append(Image.alpha_composite(base, moved).convert("RGB").resize(size, Image.Resampling.LANCZOS))
        durations.append(hold)
    # Start where the log opens: the first frame is also the still image and should show the red thread.
    start = next(i for i, d in enumerate(durations) if d == 1300)
    frames, durations = frames[start:] + frames[:start], durations[start:] + durations[:start]
    # Without dithering the file is a fraction of the size, and flat surfaces stay clean.
    animate(frames, durations, path, Image.Dither.NONE)


CSS = """*{box-sizing:border-box;margin:0} body{background:transparent;font-family:Roboto,'Segoe UI',Arial,'Noto Sans CJK SC','Noto Sans Devanagari','Noto Sans Bengali','Noto Sans Arabic',sans-serif}
.phone{background:#0D1412;padding:calc(8*var(--u));border-radius:calc(36*var(--u));overflow:hidden;
  border:calc(1.5*var(--u)) solid #5E716C}
.phone img{display:block;width:100%;border-radius:0 0 calc(27*var(--u)) calc(27*var(--u))}
.status{position:relative;height:calc(26*var(--u));border-radius:calc(27*var(--u)) calc(27*var(--u)) 0 0;display:flex;
  align-items:center;justify-content:space-between;padding:calc(3*var(--u)) calc(18*var(--u)) 0;font-size:calc(11*var(--u))}
.status i{position:absolute;left:50%;top:calc(7*var(--u));width:calc(12*var(--u));height:calc(12*var(--u));
  margin-left:calc(-6*var(--u));border-radius:50%;background:#0D1412}
.status svg{width:calc(38*var(--u))}
#banner{width:1280px;height:640px;position:relative;overflow:hidden;color:#fff;
  background:radial-gradient(900px 620px at 88% 12%,#23806F 0,#12544B 55%,#0C3F38 100%)}
#banner .copy{position:absolute;left:76px;top:132px;width:620px}
#banner .icon{width:116px;height:116px;margin-left:-8px} #banner h1{font-size:66px;line-height:1.06;letter-spacing:-1.5px;margin:20px 0 22px}
#banner p{font-size:29px;line-height:1.4;color:#CBEBE3;text-align:left}
#banner .phone{position:absolute;box-shadow:0 30px 70px rgba(0,0,0,.42)}"""

ICON = """<svg class="icon" viewBox="22 20 64 64"><path fill="#7FD1C0" d="M39,30h14a3,3 0 0 1 3,3v28h-20v-28a3,3 0 0 1 3,-3z"/>
<path fill="#fff" d="M55,35h14a3,3 0 0 1 3,3v23h-20v-23a3,3 0 0 1 3,-3z"/><path fill="#FFC65C"
d="M32,50h13l5,6h26a3,3 0 0 1 3,3v17a3,3 0 0 1 -3,3h-44a3,3 0 0 1 -3,-3v-23a3,3 0 0 1 3,-3z"/></svg>"""


def save(data, path, width=None):
    image = Image.open(io.BytesIO(data))
    if width:
        image = image.resize((width, image.height * width // image.width), Image.Resampling.LANCZOS)
    image.save(path, optimize=True)


def build(shot, language):
    out = DOCS if language == "en" else DOCS / language
    out.mkdir(exist_ok=True)
    for theme in THEMES:
        (out / f"problem-{theme}.svg").write_text(problem(theme, language), encoding="utf-8")
        (out / f"timeline-{theme}.svg").write_text(timeline(theme, language), encoding="utf-8")
        if language in CODE:
            (out / f"code-{theme}.svg").write_text(architecture(theme, language), encoding="utf-8")

    def get(name, below=None):
        return view(language, name, below)

    save(shot(f"""<div id="banner"><div class="copy">{ICON}<h1>Screenshot Organizer</h1>
        <p dir="auto">{TEXTS[language]["slogan"]}</p></div>
        <div style="position:absolute;left:722px;top:132px">{phone(get("sessions"), 290)}</div>
        <div style="position:absolute;left:972px;top:66px">{phone(get("selection"), 290)}</div></div>""", "#banner"),
         out / "banner.png", None if language == "en" else 1600)
    for name, image, dark in (("sessions", get("sessions"), False), ("selection", get("selection"), False),
                              ("folders", get("folders", below="selection"), False), ("settings", get("settings"), True)):
        save(shot(phone(image, 270, dark), ".phone"), out / f"{name}.png")
    # The slider moves back and forth and rests at the default.
    steps = [30, 20, 15, 10, 5, 2, 5, 10, 15, 20]
    frames = {}
    for step in set(steps):
        data = shot(f'<div id="f" style="background:#fff">{phone(get(f"slider_{step:02d}"), 300)}</div>', ".phone img")
        image = Image.open(io.BytesIO(data)).convert("RGB")
        image = image.crop((0, 0, image.width, int(image.width * 1.5)))
        frames[step] = image.resize((480, 720), Image.Resampling.LANCZOS)
    animate([frames[s] for s in steps], [1900] + [800] * 4 + [1500] + [800] * 4, out / "slider.gif")
    trail(language, out / "trail.gif")
    search(language, out / "search.gif")


def main():
    if sys.argv[1:] == ["search"]:
        for language in TEXTS:
            if (VIEWS / language / "search.txt").exists():
                search(language, DOCS / "search.gif" if language == "en" else DOCS / language / "search.gif")
        return
    with sync_playwright() as p:
        browser = p.chromium.launch()
        page = browser.new_page(viewport={"width": 1280, "height": 900}, device_scale_factor=2)

        def shot(html, selector):
            page.set_content(f"<style>{CSS}</style>{html}")
            page.wait_for_function("[...document.images].every(i => i.complete)")
            return page.locator(selector).screenshot(omit_background=True)

        for language in TEXTS:
            if (VIEWS / language).exists():
                build(shot, language)
        browser.close()
    if (VIEWS / "en").exists():
        travel()


if __name__ == "__main__":
    main()
