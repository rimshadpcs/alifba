# Draws stand-in pictures for Amazing Quran, the Wonder section's treasure room, into art/, until the real art
# arrives. Flat pastel shapes with the app's dark outline. No people, faces or hands, and no lettering of any kind:
# the Mushaf's cover carries geometric decoration only. The Bismillah on the page cards and in the opened letter is
# written by the apps on top of page_card and letter_read (Pillow here can't join Arabic letters), in the space
# left blank for it.
#
#   /usr/bin/python3 placeholders.py        (needs Pillow with WebP)
#   node ../../../scripts/content-seed/upload-activity-art.mjs amazing-quran
#
# The room (art/room.webp, 1920 x 1080) is drawn with its furniture; the apps fit it to the screen and float a gem at
# each spot, at the same places as SPOTS below (shares of the picture). Its edges are plain wall and floor, so the
# apps can carry the wall and floor colours past them on a wider or taller screen.
import math
import os

from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
K = 2
INK = (43, 43, 51, 255)
LINE = 5 * K

WALL, WALL_LOW, FLOOR, FLOOR_DARK = (246, 234, 214), (238, 222, 196), (205, 158, 108), (184, 136, 88)
WOOD, WOOD_DARK, WOOD_LIGHT = (176, 122, 80), (130, 86, 54), (214, 166, 116)
GREEN, GREEN_DARK, GOLD, GOLD_DARK = (46, 125, 96), (30, 92, 70), (242, 199, 68), (200, 150, 40)
CREAM, SKY_NIGHT, SKY_DEEP = (252, 246, 232), (40, 56, 110), (24, 32, 72)
BOOKS = [(201, 96, 88), (88, 140, 196), (126, 176, 112), (226, 170, 86), (156, 116, 186), (96, 170, 168)]

# Where each gem floats, as shares of the room picture (the apps use the same numbers)
SPOTS = {
    'shelf-left-1': (0.11, 0.26), 'shelf-left-2': (0.11, 0.43), 'shelf-left-3': (0.11, 0.60), 'floor-left': (0.11, 0.84),
    'window': (0.28, 0.29), 'vase': (0.28, 0.60), 'prayer-mat': (0.29, 0.86), 'ceiling': (0.50, 0.12),
    'drawer': (0.62, 0.76), 'table': (0.76, 0.60), 'lamp': (0.76, 0.27), 'globe': (0.89, 0.76),
    'shelf-right-1': (0.89, 0.26), 'shelf-right-2': (0.89, 0.43), 'scroll-case': (0.89, 0.60),
}


def canvas(w, h, bg=None):
    im = Image.new('RGBA', (w * K, h * K), bg + (255,) if bg else (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def save(im, name, w, h, opaque=False):
    path = os.path.join(ART, name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    out = im.resize((w, h), Image.LANCZOS)
    (out.convert('RGB') if opaque else out).save(path, 'WEBP', quality=88, method=6)


def s(*v):
    return [x * K for x in v]


def f(c, a=255):
    return c + (a,)


def rect(d, x0, y0, x1, y1, fill, r=0, width=LINE):
    d.rounded_rectangle(s(x0, y0, x1, y1), radius=r * K, fill=f(fill), outline=INK, width=width)


def ell(d, cx, cy, rx, ry, fill, width=LINE):
    d.ellipse(s(cx - rx, cy - ry, cx + rx, cy + ry), fill=f(fill), outline=INK, width=width)


def poly(d, pts, fill, width=LINE):
    q = [(x * K, y * K) for x, y in pts]
    d.polygon(q, fill=f(fill))
    if width:
        d.line(q + [q[0]], fill=INK, width=width, joint='curve')


def glow(im, cx, cy, r, colour, strength):
    layer = Image.new('RGBA', im.size, colour + (0,))
    ImageDraw.Draw(layer).ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=colour + (strength,))
    im.alpha_composite(layer.filter(ImageFilter.GaussianBlur(r * K * 0.35)))


def star(d, cx, cy, r, fill, points=8, inner=0.45, width=LINE):
    pts = []
    for k in range(points * 2):
        a = math.pi * k / points - math.pi / 2
        rr = r if k % 2 == 0 else r * inner
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    poly(d, pts, fill, width)


def rosette(d, cx, cy, r, fill, ring):
    """The decoration used instead of lettering: an eight-point star in a ring of dots"""
    star(d, cx, cy, r, fill, 8, 0.55, LINE - 2)
    for k in range(12):
        a = 2 * math.pi * k / 12
        ell(d, cx + r * 1.35 * math.cos(a), cy + r * 1.35 * math.sin(a), r * 0.12, r * 0.12, ring, 0)


def book_row(d, x0, x1, base, gap_from, gap_to, h=70):
    """Book spines standing on a shelf, leaving room in the middle for the gem"""
    x, k = x0, 0
    while x < x1 - 18:
        w = 20 + (k * 7) % 12
        if gap_from <= x + w / 2 <= gap_to:
            x += w + 2; k += 1; continue
        hh = h - (k * 13) % 22
        lean = 6 if k % 5 == 3 else 0
        poly(d, [(x, base), (x + w, base), (x + w + lean, base - hh), (x + lean, base - hh)], BOOKS[k % len(BOOKS)], LINE - 2)
        d.line(s(x + 4 + lean * 0.5, base - hh * 0.75, x + w - 4 + lean * 0.5, base - hh * 0.75), fill=f(CREAM, 160), width=3 * K)
        x += w + 3; k += 1


# ---- the room ----------------------------------------------------------------------------------------------------
def room():
    W, H = 1920, 1080
    im, d = canvas(W, H, WALL)
    # The wall's lower part and the floor, plain at every edge
    d.rectangle(s(0, 560, W, 830), fill=f(WALL_LOW))
    d.rectangle(s(0, 830, W, H), fill=f(FLOOR))
    for k in range(5):
        d.line(s(0, 860 + k * 48, W, 860 + k * 48), fill=f(FLOOR_DARK), width=3 * K)
    d.line(s(0, 830, W, 830), fill=INK, width=LINE)
    # The arched niche behind the Mushaf, with a band of stars
    niche = [(760, 830), (760, 330), (820, 240), (960, 180), (1100, 240), (1160, 330), (1160, 830)]
    poly(d, niche, (236, 214, 182))
    glow(im, 960, 520, 260, (255, 233, 168), 120)
    d = ImageDraw.Draw(im)
    # The hanging lantern above it (the ceiling's gem floats above it)
    d.line(s(960, 0, 960, 200), fill=INK, width=LINE)
    poly(d, [(920, 210), (1000, 210), (1015, 260), (960, 300), (905, 260)], GOLD)
    glow(im, 960, 255, 70, (255, 220, 140), 160)
    d = ImageDraw.Draw(im)
    # Left: three shelves of books, and a cushion on the floor
    for y in (330, 515, 700):
        rect(d, 70, y, 360, y + 22, WOOD, 6)
        book_row(d, 84, 350, y, 160, 270)
    ell(d, 215, 950, 120, 34, (232, 122, 144))
    ell(d, 215, 940, 96, 22, (246, 168, 184), LINE - 2)
    # The window, with a sill, and a little stand with a vase under it
    poly(d, [(440, 520), (440, 260), (470, 210), (540, 180), (610, 210), (640, 260), (640, 520)], (176, 214, 240))
    d.line(s(540, 190, 540, 520), fill=INK, width=LINE); d.line(s(440, 360, 640, 360), fill=INK, width=LINE)
    rect(d, 420, 520, 660, 548, WOOD_LIGHT, 6)
    rect(d, 480, 760, 600, 790, WOOD, 6)
    rect(d, 500, 790, 520, 830, WOOD_DARK, 0); rect(d, 560, 790, 580, 830, WOOD_DARK, 0)
    poly(d, [(520, 760), (560, 760), (575, 712), (560, 680), (520, 680), (505, 712)], (96, 150, 200))
    # The prayer mat on the floor, with an arch woven in it
    poly(d, [(400, 900), (720, 900), (760, 1010), (360, 1010)], (178, 70, 76))
    poly(d, [(430, 912), (690, 912), (722, 998), (398, 998)], (214, 104, 104), LINE - 2)
    poly(d, [(520, 998), (520, 950), (560, 925), (600, 950), (600, 998)], GOLD, LINE - 2)
    # Right: a chest of drawers, a side table with its wall lamp above, the globe, and three shelves
    rect(d, 1080, 880, 1300, 1030, WOOD, 10)
    for y in (910, 960):
        rect(d, 1100, y, 1280, y + 40, WOOD_LIGHT, 6, LINE - 2)
        ell(d, 1190, y + 20, 7, 7, GOLD_DARK, 0)
    rect(d, 1370, 720, 1550, 744, WOOD, 6)
    rect(d, 1390, 744, 1410, 860, WOOD_DARK, 0); rect(d, 1510, 744, 1530, 860, WOOD_DARK, 0)
    d.line(s(1460, 330, 1460, 380), fill=INK, width=LINE)
    rect(d, 1430, 320, 1490, 334, WOOD_DARK, 4)
    rect(d, 1440, 380, 1480, 400, WOOD_DARK, 4)
    poly(d, [(1420, 400), (1500, 400), (1520, 470), (1400, 470)], (246, 210, 150))
    # The globe on its stand, on the floor under the shelves
    rect(d, 1665, 1000, 1755, 1020, WOOD_DARK, 6)
    d.line(s(1710, 1000, 1710, 950), fill=INK, width=LINE)
    ell(d, 1710, 905, 48, 48, (110, 170, 226))
    for pts in ([(1680, 880), (1715, 870), (1725, 900), (1695, 915)], [(1712, 925), (1735, 915), (1740, 940), (1720, 945)]):
        poly(d, pts, (120, 186, 110), LINE - 3)
    d.arc(s(1652, 847, 1768, 963), 300, 60, fill=INK, width=LINE)
    for y in (330, 515, 700):
        rect(d, 1560, y, 1850, y + 22, WOOD, 6)
        book_row(d, 1574, 1840, y, 1650, 1760)
    # The scroll case, lying on the lowest right shelf
    rect(d, 1660, 664, 1760, 700, (150, 96, 60), 18)
    rect(d, 1650, 660, 1672, 704, GOLD_DARK, 8); rect(d, 1748, 660, 1770, 704, GOLD_DARK, 8)
    return im, W, H


def gems():
    for name, body, light in (('gem.webp', (120, 214, 230), (210, 246, 252)), ('gem_gold.webp', (242, 199, 68), (255, 238, 170))):
        im, d = canvas(200, 200)
        glow(im, 100, 100, 70, light[:3], 150)
        d = ImageDraw.Draw(im)
        poly(d, [(100, 30), (150, 80), (100, 170), (50, 80)], body)
        poly(d, [(100, 30), (125, 80), (100, 170), (75, 80)], light, LINE - 2)
        d.line(s(50, 80, 150, 80), fill=INK, width=LINE - 2)
        star(d, 148, 40, 12, (255, 255, 255), 4, 0.35, 0)
        save(im, name, 200, 200)


def mushaf():
    """The Mushaf, closed, on its wooden rehal, raised on a small table. No lettering: a rosette on the cover."""
    im, d = canvas(720, 900)
    glow(im, 360, 330, 260, (255, 233, 168), 110)
    d = ImageDraw.Draw(im)
    rect(d, 140, 600, 580, 640, WOOD, 10)
    rect(d, 180, 640, 210, 880, WOOD_DARK, 0); rect(d, 510, 640, 540, 880, WOOD_DARK, 0)
    rect(d, 230, 760, 490, 780, WOOD_DARK, 0)
    # The rehal: two crossed boards
    poly(d, [(200, 600), (360, 420), (380, 440), (240, 600)], WOOD_LIGHT)
    poly(d, [(520, 600), (360, 420), (340, 440), (480, 600)], WOOD_LIGHT)
    # The book, closed, green with a gold border and rosette
    poly(d, [(190, 470), (360, 400), (530, 470), (360, 560)], GREEN)
    poly(d, [(215, 470), (360, 412), (505, 470), (360, 540)], GREEN_DARK, LINE - 2)
    poly(d, [(190, 470), (360, 560), (360, 590), (190, 500)], (240, 230, 210))
    poly(d, [(530, 470), (360, 560), (360, 590), (530, 500)], (225, 214, 192))
    rosette(d, 360, 472, 28, GOLD, GOLD)
    save(im, 'mushaf.webp', 720, 900)


# ---- the interactions' pictures ---------------------------------------------------------------------------------
def interactions():
    # The cave of Hira in its mountain, and the glowing banner the word "Iqra" is written on by the apps
    im, d = canvas(800, 600)
    poly(d, [(40, 560), (260, 160), (400, 60), (560, 170), (760, 560)], (176, 150, 120))
    poly(d, [(330, 560), (330, 420), (370, 360), (430, 350), (480, 410), (480, 560)], (60, 50, 60))
    for x, y in ((180, 420), (600, 400), (520, 250)):
        ell(d, x, y, 40, 16, (150, 126, 98), LINE - 2)
    save(im, 'cave_hira.webp', 800, 600)
    im, d = canvas(700, 260)
    glow(im, 350, 130, 220, (255, 230, 150), 150)
    d = ImageDraw.Draw(im)
    poly(d, [(60, 70), (640, 70), (600, 130), (640, 190), (60, 190), (100, 130)], GOLD)
    rect(d, 110, 85, 590, 175, (255, 240, 190), 30, LINE - 2)
    save(im, 'word_iqra.webp', 700, 260)
    # A night sky through a frame, and the bright star that appears in it
    im, d = canvas(800, 600)
    rect(d, 20, 20, 780, 580, SKY_NIGHT, 40)
    for k in range(24):
        x, y = 60 + (k * 137) % 680, 60 + (k * 89) % 480
        star(d, x, y, 5 + k % 3 * 2, (255, 246, 200), 4, 0.4, 0)
    ell(d, 640, 140, 54, 54, (255, 240, 180), 0); ell(d, 664, 126, 50, 50, SKY_NIGHT, 0)
    save(im, 'night_sky.webp', 800, 600)
    im, d = canvas(300, 300)
    glow(im, 150, 150, 120, (255, 244, 190), 230)
    d = ImageDraw.Draw(im)
    star(d, 150, 150, 70, (255, 236, 150), 8, 0.42)
    save(im, 'bright_star.webp', 300, 300)
    # An empty bookcase (the apps fill it with books), one small star, and the sky from dawn to night
    im, d = canvas(900, 600)
    rect(d, 40, 30, 860, 580, WOOD, 24)
    for y in (60, 230, 400):
        rect(d, 70, y, 830, y + 150, (120, 80, 50), 10, LINE - 2)
    save(im, 'shelf_books.webp', 900, 600)
    im, d = canvas(120, 120)
    glow(im, 60, 60, 44, (255, 246, 200), 160)
    d = ImageDraw.Draw(im)
    star(d, 60, 60, 34, (255, 236, 150), 5, 0.45, LINE - 2)
    save(im, 'stars.webp', 120, 120)
    im, d = canvas(1000, 300)
    cols = [(250, 190, 160), (190, 220, 250), (170, 210, 250), (246, 166, 120), (70, 80, 150)]
    for k, c in enumerate(cols):
        d.rounded_rectangle(s(20 + k * 192, 20, 20 + k * 192 + 190, 280), radius=30 * K, fill=f(c))
    for k, (x, y) in enumerate(((115, 210), (307, 90), (499, 130), (691, 210), (883, 80))):
        if k < 4:
            ell(d, x, y, 34, 34, (255, 214, 90), LINE - 2)
        else:
            ell(d, x, y, 30, 30, (255, 240, 180), 0); ell(d, x + 14, y - 8, 28, 28, (70, 80, 150), 0)
    d.rounded_rectangle(s(20, 20, 980, 280), radius=30 * K, outline=INK, width=LINE)
    save(im, 'five_prayers.webp', 1000, 300)
    # An empty glass jar (the apps fill it with light: its inside is 0.2 to 0.8 across, 0.32 to 0.9 down)
    im, d = canvas(400, 600)
    d.rounded_rectangle(s(60, 160, 340, 560), radius=60 * K, fill=(220, 240, 250, 90), outline=INK, width=LINE)
    rect(d, 90, 110, 310, 165, WOOD, 14)
    d.line(s(110, 220, 110, 480), fill=(255, 255, 255, 200), width=10 * K)
    save(im, 'light_jar.webp', 400, 600)
    # A lamp, unlit, and the soft light that comes from it
    im, d = canvas(400, 600)
    rect(d, 120, 520, 280, 560, WOOD_DARK, 10)
    rect(d, 185, 300, 215, 520, GOLD_DARK, 0)
    poly(d, [(110, 300), (290, 300), (250, 140), (150, 140)], (240, 228, 200))
    rect(d, 170, 110, 230, 140, GOLD_DARK, 8)
    save(im, 'lamp.webp', 400, 600)
    im, d = canvas(600, 600)
    glow(im, 300, 300, 240, (255, 226, 140), 230)
    save(im, 'soft_light.webp', 600, 600)
    # A page card: the first page of a surah, its verses as lines in the lower half. The upper half (rows 60 to 200)
    # is left blank: the apps write the Bismillah there, or more verse lines on the one surah that has none.
    im, d = canvas(300, 420)
    rect(d, 14, 14, 286, 406, CREAM, 26)
    rect(d, 34, 34, 266, 386, CREAM, 18, LINE - 2)
    for y in (240, 272, 304, 336):
        d.line(s(70, y, 230, y), fill=f((200, 186, 160)), width=6 * K)
    save(im, 'page_card.webp', 300, 420)
    # The sealed letter, and the letter open with a glow at its top, where the apps write the Bismillah
    im, d = canvas(700, 500)
    poly(d, [(60, 80), (640, 80), (640, 440), (60, 440)], CREAM)
    poly(d, [(60, 80), (350, 280), (640, 80)], (240, 228, 204))
    ell(d, 350, 280, 54, 54, (196, 56, 60)); star(d, 350, 280, 26, (226, 96, 96), 8, 0.6, 0)
    save(im, 'letter_seal.webp', 700, 500)
    im, d = canvas(700, 500)
    poly(d, [(80, 40), (620, 40), (620, 470), (80, 470)], CREAM)
    for y in (250, 300, 350, 400):
        d.line(s(140, y, 560, y), fill=f((200, 186, 160)), width=6 * K)
    glow(im, 350, 140, 130, (255, 226, 140), 190)
    save(im, 'letter_read.webp', 700, 500)
    # A rosebud, and the rose with its petals open
    for name, open_ in (('rose.webp', False), ('petals_open.webp', True)):
        im, d = canvas(400, 500)
        d.line(s(200, 480, 200, 260), fill=f((86, 150, 80)), width=12 * K)
        poly(d, [(200, 380), (270, 330), (230, 400)], (110, 176, 96))
        if open_:
            for k in range(6):
                a = 2 * math.pi * k / 6
                ell(d, 200 + 70 * math.cos(a), 190 + 60 * math.sin(a), 60, 50, (232, 102, 128))
            ell(d, 200, 190, 50, 44, (210, 70, 100))
        else:
            poly(d, [(200, 120), (250, 200), (200, 260), (150, 200)], (210, 70, 100))
            poly(d, [(150, 230), (200, 260), (250, 230), (230, 280), (170, 280)], (110, 176, 96))
        save(im, name, 400, 500)
    # A wooden staff (the apps add its sparkles)
    im, d = canvas(300, 700)
    poly(d, [(140, 660), (160, 660), (170, 140), (130, 140)], WOOD)
    d.arc(s(110, 60, 230, 180), 180, 360, fill=INK, width=30 * K)
    d.arc(s(110, 60, 230, 180), 180, 360, fill=f(WOOD), width=22 * K)
    save(im, 'staff_sparkles.webp', 300, 700)
    # The world map strip the globe turns (the apps clip it to a ball): sea, and the continents in green
    im, d = canvas(1200, 600, (110, 170, 226))
    lands = [[(120, 120), (300, 90), (380, 200), (300, 300), (220, 280), (150, 220)], [(260, 330), (340, 330), (360, 470), (300, 560), (270, 450)],
             [(520, 100), (640, 90), (660, 160), (560, 190)], [(540, 220), (660, 220), (700, 320), (640, 470), (580, 420), (560, 300)],
             [(680, 100), (980, 90), (1040, 200), (900, 280), (760, 240), (700, 180)], [(940, 380), (1060, 370), (1080, 450), (960, 470)]]
    for pts in lands:
        poly(d, pts, (120, 186, 110), LINE - 2)
    save(im, 'globe_lights.webp', 1200, 600, opaque=True)
    # A scroll's rolled end (the apps draw the paper pulled from it)
    im, d = canvas(200, 300)
    rect(d, 60, 20, 140, 280, (236, 220, 180), 40)
    rect(d, 80, 0, 120, 30, WOOD_DARK, 8); rect(d, 80, 270, 120, 300, WOOD_DARK, 8)
    d.line(s(100, 40, 100, 260), fill=f((200, 180, 140)), width=4 * K)
    save(im, 'scroll.webp', 200, 300)
    # The path from Makkah to Madinah (the apps put the marker on the same curve: CURVE below)
    im, d = canvas(1000, 500, (244, 222, 176))
    pts = [bez(t) for t in [k / 60 for k in range(61)]]
    d.line([(x * 1000 * K, y * 500 * K) for x, y in pts], fill=f((214, 180, 120)), width=36 * K, joint='curve')
    for k in range(0, 61, 3):
        x, y = pts[k]
        d.ellipse(s(x * 1000 - 5, y * 500 - 5, x * 1000 + 5, y * 500 + 5), fill=f((150, 110, 70)))
    rect(d, 60, 300, 140, 380, (60, 60, 70), 6)
    d.line(s(60, 322, 140, 322), fill=f(GOLD), width=6 * K)
    rect(d, 850, 130, 950, 200, CREAM, 6)
    ell(d, 900, 120, 34, 30, (86, 160, 110))
    save(im, 'timeline_path.webp', 1000, 500, opaque=True)


# The timeline's path as a cubic curve, in shares of its picture: from Makkah (left) to Madinah (right)
CURVE = [(0.10, 0.78), (0.40, 1.00), (0.55, 0.05), (0.90, 0.34)]


def bez(t):
    (x0, y0), (x1, y1), (x2, y2), (x3, y3) = CURVE
    u = 1 - t
    return (u ** 3 * x0 + 3 * u * u * t * x1 + 3 * u * t * t * x2 + t ** 3 * x3, u ** 3 * y0 + 3 * u * u * t * y1 + 3 * u * t * t * y2 + t ** 3 * y3)


if __name__ == '__main__':
    im, W, H = room()
    save(im, 'room.webp', W, H, opaque=True)
    gems()
    mushaf()
    interactions()
    print('drew the placeholders in', ART)
