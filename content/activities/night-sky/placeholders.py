"""Placeholder pictures for The night sky, until the real art arrives.

Run with /usr/bin/python3 (it has Pillow). Writes scenes/night-panorama.webp, art/*.webp and the stamp placeholder
content/stamps/star_guide.png (only if no stamp is there yet). Every name is one the apps ask for
(scripts/content-seed/activities.schema.mjs, skyArtList). Drawn three times larger and scaled down, so edges are smooth.
No faces: people are tiny faceless figures.

The panorama (3 screens wide, 5760 x 1080): sky to 72% of the height, then the horizon: dunes and the caravan camp on
the left, open ground in the middle (the apps draw the town there: art/town_lights_on, 0.9 x 0.3 of the height, its
bottom at 80%, centred), the sea and the ship on the right.
"""
import math
import os
import random
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
SCENES = os.path.join(HERE, 'scenes')
os.makedirs(ART, exist_ok=True)
os.makedirs(SCENES, exist_ok=True)
SS = 3
INK = (28, 30, 52, 255)
NAVY = (14, 24, 56, 255)
GOLD = (240, 192, 70, 255)
SAND = (120, 96, 70, 255)
SAND_DARK = (88, 70, 54, 255)
WINDOW = (255, 214, 120, 255)
WALL = (58, 62, 92, 255)


def make(name, w, h, draw, folder=ART, rgb=False):
    big = Image.new('RGBA', (w * SS, h * SS), (0, 0, 0, 0))
    draw(ImageDraw.Draw(big), SS, w, h, big)
    im = big.resize((w, h), Image.LANCZOS)
    (im.convert('RGB') if rgb else im).save(os.path.join(folder, name + '.webp'), 'WEBP', quality=88)
    return im


def star_shape(d, cx, cy, r_out, r_in, fill, outline=None, points=5, rot=-90):
    pts = []
    for k in range(points * 2):
        r = r_out if k % 2 == 0 else r_in
        a = math.radians(rot + k * 180 / points)
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    d.polygon(pts, fill=fill, outline=outline)


def radial(big, cx, cy, r, color, alpha):
    glow = Image.new('RGBA', big.size, (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    steps = 40
    for k in range(steps, 0, -1):
        rr = r * k / steps
        a = int(alpha * (1 - k / steps) ** 1.4)
        gd.ellipse([cx - rr, cy - rr, cx + rr, cy + rr], fill=color + (a,))
    big.alpha_composite(glow)


def faceless(d, x, y, s, robe):
    """A tiny faceless figure, feet at (x, y)"""
    d.polygon([(x - 10 * s, y), (x, y - 34 * s), (x + 10 * s, y)], fill=robe)
    d.ellipse([x - 6 * s, y - 46 * s, x + 6 * s, y - 34 * s], fill=(200, 170, 140, 255))
    d.chord([x - 7 * s, y - 50 * s, x + 7 * s, y - 38 * s], 180, 360, fill=(235, 230, 220, 255))


def camel(d, x, y, s, k=1.0, fill=SAND_DARK):
    """A camel facing right, feet at (x, y), k its size"""
    q = s * k
    d.ellipse([x - 40 * q, y - 70 * q, x + 30 * q, y - 34 * q], fill=fill)
    d.ellipse([x - 22 * q, y - 84 * q, x + 6 * q, y - 58 * q], fill=fill)
    d.line([(x + 24 * q, y - 54 * q), (x + 44 * q, y - 86 * q)], fill=fill, width=int(12 * q))
    d.ellipse([x + 36 * q, y - 96 * q, x + 60 * q, y - 80 * q], fill=fill)
    for lx in (-30, -16, 10, 22):
        d.line([(x + lx * q, y - 40 * q), (x + lx * q, y)], fill=fill, width=int(6 * q))


# ---- the panorama
def panorama(d, s, w, h, big):
    for y in range(0, int(h * 0.74 * s), s):
        t = y / (h * 0.74 * s)
        d.rectangle([0, y, w * s, y + s], fill=(int(10 + 22 * t), int(18 + 34 * t), int(48 + 46 * t), 255))
    rnd = random.Random(7)
    for _ in range(420):
        x, y = rnd.uniform(0, w * s), rnd.uniform(0, h * 0.7 * s)
        r = rnd.choice([1, 1, 1.5, 2]) * s
        a = rnd.randint(90, 220)
        d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, a))
    hy = h * 0.72 * s
    # Left: dunes and the sleeping caravan camp
    for k in range(6):
        x = k * 420 * s - 200 * s
        d.chord([x, hy - 60 * s, x + 900 * s, hy + 260 * s], 180, 360, fill=(70, 58, 52, 255))
    d.rectangle([0, hy + 40 * s, w * 0.36 * s, h * s], fill=(70, 58, 52, 255))
    for tx in (380, 520):
        d.polygon([(tx * s, (h * 0.78) * s), ((tx + 70) * s, (h * 0.70) * s), ((tx + 140) * s, (h * 0.78) * s)], fill=(150, 120, 96, 255))
    camel(d, 720 * s, h * 0.79 * s, s, 1.0, (52, 42, 38, 255))
    camel(d, 820 * s, h * 0.79 * s, s, 0.9, (52, 42, 38, 255))
    d.ellipse([640 * s, h * 0.77 * s, 680 * s, h * 0.79 * s], fill=(255, 150, 60, 200))
    # Middle: open ground (the town is drawn by the apps over it)
    d.rectangle([w * 0.36 * s, hy, w * 0.72 * s, h * s], fill=(56, 50, 58, 255))
    d.line([(w * 0.36 * s, hy), (w * 0.72 * s, hy)], fill=(80, 74, 86, 255), width=3 * s)
    # Right: a calm sea with the ship
    d.rectangle([w * 0.72 * s, hy, w * s, h * s], fill=(24, 44, 86, 255))
    for k in range(30):
        x = w * 0.72 * s + k * 90 * s
        d.line([(x, hy + (40 + (k % 5) * 50) * s), (x + 40 * s, hy + (40 + (k % 5) * 50) * s)], fill=(70, 100, 150, 255), width=3 * s)
    sx, sy = w * 0.86 * s, h * 0.80 * s
    d.chord([sx - 90 * s, sy - 40 * s, sx + 90 * s, sy + 40 * s], 0, 180, fill=(60, 44, 36, 255))
    d.line([(sx, sy - 150 * s), (sx, sy)], fill=(60, 44, 36, 255), width=6 * s)
    d.polygon([(sx, sy - 150 * s), (sx, sy - 20 * s), (sx + 80 * s, sy - 20 * s)], fill=(210, 205, 190, 255))


make('night-panorama', 5760, 1080, panorama, folder=SCENES, rgb=True)


# ---- the wonders' glow and the gold star
def glow(d, s, w, h, big):
    radial(big, w * s / 2, h * s / 2, w * s / 2, (255, 236, 170), 230)
    star_shape(ImageDraw.Draw(big), w * s / 2, h * s / 2, w * s * 0.16, w * s * 0.06, (255, 255, 245, 255), points=4, rot=-90)


make('glow', 300, 300, glow)
make('star_gold', 200, 200, lambda d, s, w, h, big: (radial(big, w * s / 2, h * s / 2, w * s / 2, (255, 210, 90), 150),
                                                     star_shape(ImageDraw.Draw(big), w * s / 2, h * s / 2, w * s * 0.42, w * s * 0.18, GOLD, INK)))
make('star_bright', 160, 160, lambda d, s, w, h, big: (radial(big, w * s / 2, h * s / 2, w * s / 2, (220, 235, 255), 200),
                                                       star_shape(ImageDraw.Draw(big), w * s / 2, h * s / 2, w * s * 0.3, w * s * 0.08, (255, 255, 255, 255), points=4)))


# ---- the moon, the sun, the Earth
def moon(d, s, w, h, big):
    radial(big, w * s / 2, h * s / 2, w * s / 2, (230, 235, 255), 120)
    d = ImageDraw.Draw(big)
    m = w * s * 0.14
    d.ellipse([m, m, w * s - m, h * s - m], fill=(236, 236, 222, 255), outline=INK, width=4 * s)
    for (x, y, r) in [(0.38, 0.4, 0.07), (0.6, 0.6, 0.05), (0.55, 0.32, 0.04)]:
        d.ellipse([(x - r) * w * s, (y - r) * h * s, (x + r) * w * s, (y + r) * h * s], fill=(210, 210, 196, 255))


make('moon', 300, 300, moon)


def sun(d, s, w, h, big):
    radial(big, w * s / 2, h * s / 2, w * s / 2, (255, 200, 90), 200)
    d = ImageDraw.Draw(big)
    c, r = w * s / 2, w * s * 0.24
    for k in range(12):
        a = k * math.pi / 6
        d.line([(c + r * 1.2 * math.cos(a), c + r * 1.2 * math.sin(a)), (c + r * 1.6 * math.cos(a), c + r * 1.6 * math.sin(a))], fill=(255, 190, 60, 255), width=8 * s)
    d.ellipse([c - r, c - r, c + r, c + r], fill=(255, 205, 70, 255), outline=INK, width=4 * s)


make('sun', 320, 320, sun)


def earth(d, s, w, h, big):
    m = 8 * s
    d.ellipse([m, m, w * s - m, h * s - m], fill=(70, 140, 220, 255), outline=INK, width=4 * s)
    for pts in ([(0.3, 0.3), (0.5, 0.25), (0.55, 0.45), (0.35, 0.55)], [(0.55, 0.6), (0.75, 0.55), (0.7, 0.8), (0.55, 0.78)]):
        d.polygon([(x * w * s, y * h * s) for x, y in pts], fill=(90, 170, 90, 255))


make('earth', 240, 240, earth)


# ---- the clock dial
def dial(d, s, w, h, big):
    m = 10 * s
    d.ellipse([m, m, w * s - m, h * s - m], fill=(30, 40, 80, 255), outline=GOLD, width=10 * s)
    c = w * s / 2
    for k in range(12):
        a = k * math.pi / 6
        r1, r2 = c - 30 * s, c - 50 * s
        d.line([(c + r1 * math.cos(a), c + r1 * math.sin(a)), (c + r2 * math.cos(a), c + r2 * math.sin(a))], fill=GOLD, width=6 * s)
    # A little moon and stars on the face (the apps draw the hand)
    d.ellipse([c - 30 * s, c + 40 * s, c + 10 * s, c + 80 * s], fill=(236, 236, 222, 255))
    d.ellipse([c - 18 * s, c + 36 * s, c + 22 * s, c + 76 * s], fill=(30, 40, 80, 255))
    star_shape(d, c + 50 * s, c - 60 * s, 14 * s, 6 * s, (255, 255, 255, 255))


make('clock_dial', 300, 300, dial)


# ---- the telescope lens and the four planets
def lens(d, s, w, h, big):
    m = 10 * s
    d.ellipse([m, m, w * s - m, h * s - m], outline=(150, 110, 60, 255), width=22 * s)
    d.ellipse([m, m, w * s - m, h * s - m], outline=INK, width=4 * s)
    d.ellipse([m + 22 * s, m + 22 * s, w * s - m - 22 * s, h * s - m - 22 * s], outline=INK, width=3 * s)
    d.arc([m + 40 * s, m + 40 * s, w * s - m - 40 * s, h * s - m - 40 * s], 200, 250, fill=(255, 255, 255, 160), width=8 * s)


make('telescope_lens', 400, 400, lens)


def planet(base, bands=None, ring=False):
    def f(d, s, w, h, big):
        c, r = w * s / 2, w * s * 0.3
        if ring:
            d.ellipse([c - r * 1.7, c - r * 0.45, c + r * 1.7, c + r * 0.45], outline=(220, 200, 150, 255), width=10 * s)
        d.ellipse([c - r, c - r, c + r, c + r], fill=base, outline=INK, width=3 * s)
        for k, col in enumerate(bands or []):
            y = c - r * 0.6 + k * r * 0.4
            d.chord([c - r + 4 * s, y - r * 0.12, c + r - 4 * s, y + r * 0.12], 0, 360, fill=col)
        if ring:
            d.arc([c - r * 1.7, c - r * 0.45, c + r * 1.7, c + r * 0.45], 0, 180, fill=(220, 200, 150, 255), width=10 * s)
    return f


make('planet_venus', 240, 240, planet((250, 240, 200, 255)))
make('planet_mars', 240, 240, planet((210, 90, 60, 255), [(180, 70, 50, 255)]))
make('planet_jupiter', 240, 240, planet((220, 180, 140, 255), [(180, 120, 80, 255), (240, 210, 170, 255), (190, 130, 90, 255)]))
make('planet_saturn', 240, 240, planet((230, 205, 150, 255), [(210, 180, 120, 255)], ring=True))


# ---- the shooting star (its head on the right)
def shooting(d, s, w, h, big):
    for k in range(40):
        t = k / 40
        x = t * (w - 40) * s
        r = (2 + 10 * t) * s
        d.ellipse([x - r, h * s / 2 - r, x + r, h * s / 2 + r], fill=(255, 255, 230, int(30 + 200 * t)))
    radial(big, (w - 30) * s, h * s / 2, 30 * s, (255, 250, 220), 255)


make('shooting_star', 500, 100, shooting)


# ---- the town, lights on and off (the same buildings)
def town(lit):
    def f(d, s, w, h, big):
        blocks = [(0.02, 0.45, 0.2), (0.2, 0.25, 0.16), (0.34, 0.55, 0.14), (0.46, 0.15, 0.12), (0.56, 0.4, 0.18), (0.72, 0.3, 0.14), (0.84, 0.5, 0.14)]
        for (x, top, bw) in blocks:
            d.rectangle([x * w * s, top * h * s, (x + bw) * w * s, h * s], fill=WALL, outline=INK, width=3 * s)
        # A dome and a minaret
        d.chord([0.46 * w * s, 0.0, 0.58 * w * s, 0.3 * h * s], 180, 360, fill=WALL, outline=INK, width=3 * s)
        for (x, top, bw) in blocks:
            for wy in range(int(top * h) + 20, h - 30, 50):
                for wx in range(int(x * w) + 12, int((x + bw) * w) - 20, 36):
                    if lit:
                        radial(big, (wx + 9) * s, (wy + 12) * s, 26 * s, (255, 210, 120), 90)
                    ImageDraw.Draw(big).rectangle([wx * s, wy * s, (wx + 18) * s, (wy + 24) * s], fill=WINDOW if lit else (34, 36, 56, 255))
    return f


make('town_lights_on', 972, 324, town(True))
make('town_lights_off', 972, 324, town(False))


# ---- the Milky Way band
def milky(d, s, w, h, big):
    rnd = random.Random(3)
    for k in range(60):
        x = rnd.uniform(0, w * s)
        y = h * s / 2 + rnd.gauss(0, h * s * 0.12)
        r = rnd.uniform(30, 90) * s
        radial(big, x, y, r, (220, 210, 255), 60)
    d = ImageDraw.Draw(big)
    for _ in range(900):
        x = rnd.uniform(0, w * s)
        y = h * s / 2 + rnd.gauss(0, h * s * 0.14)
        r = rnd.choice([1, 1.5, 2]) * s
        d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, rnd.randint(120, 255)))


make('milky_way', 1600, 500, milky)


# ---- the ship, the caravan camp, the moving caravan, the town gate
def ship(d, s, w, h, big):
    d.chord([20 * s, 140 * s, (w - 20) * s, 260 * s], 0, 180, fill=(110, 76, 50, 255), outline=INK, width=4 * s)
    d.line([(w * s / 2, 20 * s), (w * s / 2, 200 * s)], fill=(90, 60, 40, 255), width=8 * s)
    d.polygon([(w * s / 2, 24 * s), (w * s / 2, 180 * s), ((w - 40) * s, 180 * s)], fill=(240, 236, 220, 255), outline=INK)
    for x in (110, 150):
        faceless(d, x * s, 200 * s, s * 0.9, (60, 80, 130, 255))


make('ship', 300, 260, ship)


def camp(d, s, w, h, big):
    d.ellipse([110 * s, 210 * s, 170 * s, 240 * s], fill=(255, 150, 60, 230))
    radial(big, 140 * s, 220 * s, 60 * s, (255, 170, 80), 120)
    d = ImageDraw.Draw(big)
    for tx in (20, 170):
        d.polygon([(tx * s, 240 * s), ((tx + 60) * s, 140 * s), ((tx + 120) * s, 240 * s)], fill=(196, 160, 120, 255), outline=INK)
    camel(d, 250 * s, 245 * s, s, 0.9, (150, 110, 70, 255))


make('caravan_camp', 320, 260, camp)


def caravan(d, s, w, h, big):
    for k, x in enumerate((80, 190, 300)):
        camel(d, x * s, 190 * s, s, 1.1, (176, 136, 90, 255))
        faceless(d, (x - 10) * s, 110 * s, s * 0.9, [(60, 90, 140, 255), (140, 70, 60, 255), (70, 120, 80, 255)][k])


make('caravan', 360, 200, caravan)


def gate(d, s, w, h, big):
    d.rectangle([20 * s, 80 * s, (w - 20) * s, (h - 4) * s], fill=(150, 120, 90, 255), outline=INK, width=4 * s)
    for x in range(20, w - 20, 36):
        d.rectangle([x * s, 56 * s, (x + 20) * s, 80 * s], fill=(150, 120, 90, 255), outline=INK, width=3 * s)
    d.chord([w * s / 2 - 60 * s, 120 * s, w * s / 2 + 60 * s, 240 * s], 180, 360, fill=(40, 30, 30, 255))
    d.rectangle([w * s / 2 - 60 * s, 180 * s, w * s / 2 + 60 * s, (h - 4) * s], fill=(40, 30, 30, 255))
    for x in (60, w - 60):
        radial(big, x * s, 150 * s, 30 * s, (255, 200, 110), 160)


make('town_gate', 300, 300, gate)


# ---- the finale's desert, seen looking north: dunes to the horizon at 40% of the height
def desert(d, s, w, h, big):
    for y in range(0, int(h * 0.42 * s), s):
        t = y / (h * 0.42 * s)
        d.rectangle([0, y, w * s, y + s], fill=(int(10 + 20 * t), int(18 + 30 * t), int(48 + 40 * t), 255))
    for k in range(8):
        y = h * (0.40 + k * 0.08) * s
        d.chord([-200 * s + (k % 2) * 300 * s, y - 40 * s, w * s + 200 * s, y + 120 * s], 180, 360, fill=(int(80 + k * 10), int(64 + k * 8), int(56 + k * 6), 255))
    d.rectangle([0, h * 0.9 * s, w * s, h * s], fill=(150, 120, 90, 255))


make('finale_desert', 1920, 1080, desert, rgb=True)

# ---- the stamp placeholder (only until the real one arrives)
stamp_path = os.path.join(HERE, '..', '..', 'stamps', 'star_guide.png')
if not os.path.exists(stamp_path):
    im = Image.new('RGBA', (512 * SS, 512 * SS), (0, 0, 0, 0))
    sd = ImageDraw.Draw(im)
    edge = []
    for k in range(160):
        a = k * 2 * math.pi / 160
        r = (236 + 8 * math.sin(a * 24)) * SS
        edge.append((256 * SS + r * math.cos(a), 256 * SS + r * math.sin(a)))
    sd.polygon(edge, fill=(247, 240, 222, 255), outline=INK)
    sd.rounded_rectangle([70 * SS, 70 * SS, 442 * SS, 442 * SS], 20 * SS, fill=NAVY, outline=INK, width=6 * SS)
    star_shape(sd, 256 * SS, 190 * SS, 70 * SS, 28 * SS, GOLD, INK)
    camel(sd, 230 * SS, 400 * SS, SS, 1.0, (176, 136, 90, 255))
    im.resize((512, 512), Image.LANCZOS).save(stamp_path)
print('made', len(os.listdir(ART)), 'art and', len(os.listdir(SCENES)), 'scene')
