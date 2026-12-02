# Draws clean placeholder pictures for "Signs in nature" into art/, until the real art arrives. Flat pastel shapes
# with the app's dark outline, following the art rules in docs/activities-style-guide.md (Bookshelf): no people,
# faces or hands. Each page shows a sign to think about, as the Quran describes it: the sky, the sun and moon, night
# and day, rain, clouds, mountains, fruits and colours.
#
#   /usr/bin/python3 placeholders.py        (needs Pillow with WebP)
#
# Sizes: the cover 900 x 1200; every page picture 1200 x 1200; pop-up parts and reveal parts 1200 x 1200 on a clear
# background, drawn to sit exactly over their page's picture; slider sprites 300 x 300 on a clear background, except
# the arc slider's night pictures (the moon and the stars), 1200 x 1200 like a pop-up part. The night-and-day picture
# is the land only, with a clear sky, so the sky colour the app draws behind it shows through.
#
# Where things sit must match the book file and the apps: the reveal spots (x, y in signs-in-nature.json), the orbit
# loops (the sun's round (0.29, 0.5) radius 0.18, the moon's round (0.74, 0.5) radius 0.15) and the arc (round
# (0.5, 0.8), 0.4 wide and 0.6 tall, the horizon at 0.78).
import math
import os

from PIL import Image, ImageChops, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
K = 2  # drawn at twice the size, then made smaller, for smooth edges
INK = (43, 43, 51, 255)
LINE = 7 * K
W = H = 1200

SKY, SKY_DEEP, MINT, SOFT_GREEN, LEAF, FOREST = (191, 221, 242), (91, 168, 224), (201, 235, 216), (184, 221, 160), (111, 180, 90), (62, 142, 79)
CREAM, BUTTER, SUN, PEACH, ROSE, BLUSH = (251, 243, 227), (248, 227, 160), (242, 199, 68), (248, 209, 176), (232, 122, 144), (246, 198, 207)
LAVENDER, PURPLE, NAVY, BROWN, CHOC, GOLD = (215, 200, 238), (155, 127, 209), (58, 91, 160), (166, 113, 75), (110, 74, 51), (232, 179, 58)
CORAL, TEAL, ORANGE, LEMON, GRAPE, RED = (242, 140, 122), (63, 175, 166), (242, 154, 85), (245, 222, 90), (128, 84, 170), (214, 80, 70)
DRY, DRY_DARK, GREY, CLOUD_GREY, SNOW, SPACE = (214, 178, 128), (176, 136, 90), (226, 226, 230), (176, 184, 196), (250, 250, 252), (34, 42, 84)
PLAIN = (244, 244, 246)


def canvas(w=W, h=H, bg=None):
    im = Image.new('RGBA', (w * K, h * K), bg + (255,) if bg else (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def save(im, name, w=W, h=H, opaque=True):
    path = os.path.join(ART, name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    out = im.resize((w, h), Image.LANCZOS)
    (out.convert('RGB') if opaque else out).save(path, 'WEBP', quality=88, method=6)


def s(*v):
    return [x * K for x in v]


def fill(c):
    return c + (255,)


def vgrad(d, box, top, bottom):
    x0, y0, x1, y1 = box
    for y in range(int(y0 * K), int(y1 * K)):
        t = (y - y0 * K) / max((y1 - y0) * K, 1)
        c = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3))
        d.line([(x0 * K, y), (x1 * K, y)], fill=c + (255,))


def ground(d, top, colour, amp=26, phase=0.0, w=W, h=H):
    pts = [(0, h * K)]
    for x in range(0, w + 1, 10):
        pts.append((x * K, (top + amp * math.sin(x / w * math.pi * 2 + phase)) * K))
    pts.append((w * K, h * K))
    d.polygon(pts, fill=fill(colour), outline=INK, width=LINE)


def circle(d, cx, cy, r, colour, width=LINE):
    d.ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=fill(colour), outline=INK, width=width)


def sun(d, cx, cy, r):
    for k in range(12):
        a = k * math.pi / 6
        d.line(s(cx + math.cos(a) * r * 1.2, cy + math.sin(a) * r * 1.2, cx + math.cos(a) * r * 1.55, cy + math.sin(a) * r * 1.55), fill=INK, width=LINE)
    circle(d, cx, cy, r, SUN)


def cloud(d, cx, cy, r, colour=SNOW):
    for dx, dy, rr in ((-0.9, 0.15, 0.6), (0.9, 0.15, 0.6), (-0.35, -0.2, 0.75), (0.4, -0.3, 0.7)):
        circle(d, cx + dx * r, cy + dy * r, rr * r, colour)
    d.rounded_rectangle(s(cx - 1.45 * r, cy, cx + 1.45 * r, cy + 0.75 * r), radius=0.37 * r * K, fill=fill(colour), outline=INK, width=LINE)
    # Hide the inner lines where the puffs meet
    d.rectangle(s(cx - 1.4 * r + 6, cy + 4, cx + 1.4 * r - 6, cy + 0.75 * r - 8), fill=fill(colour))
    for dx, dy, rr in ((-0.9, 0.15, 0.6), (0.9, 0.15, 0.6), (-0.35, -0.2, 0.75), (0.4, -0.3, 0.7)):
        d.ellipse(s(cx + dx * r - rr * r + 7, cy + dy * r - rr * r + 7, cx + dx * r + rr * r - 7, cy + dy * r + rr * r - 7), fill=fill(colour))


def drop(d, cx, cy, r, colour=SKY_DEEP):
    pts = [(cx, cy - r * 1.8)]
    for k in range(0, 21):
        a = math.pi * k / 20
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    d.polygon([(x * K, y * K) for x, y in pts], fill=fill(colour), outline=INK, width=LINE // 2)


def mountain(d, cx, base, w, h, colour, snow=True, stripes=None):
    pts = [(cx - w / 2, base), (cx - w * 0.08, base - h), (cx + w * 0.08, base - h), (cx + w / 2, base)]
    d.polygon([(x * K, y * K) for x, y in pts], fill=fill(colour), outline=INK, width=LINE)
    if stripes:
        for k, c in enumerate(stripes):
            y = base - h * (0.18 + 0.2 * k)
            t = (base - y) / h
            half = w / 2 * (1 - t) + w * 0.08 * t
            d.polygon(s(cx - half, y, cx + half, y, cx + half * 0.93, y - h * 0.08, cx - half * 0.93, y - h * 0.08), fill=fill(c))
        d.polygon([(x * K, y * K) for x, y in pts], outline=INK, width=LINE)
    if snow:
        sh = h * 0.28
        sw = w * 0.08 + (w / 2 - w * 0.08) * 0.28
        d.polygon(s(cx - sw, base - h + sh, cx - w * 0.08, base - h, cx + w * 0.08, base - h, cx + sw, base - h + sh,
                    cx + sw * 0.4, base - h + sh * 0.7, cx, base - h + sh, cx - sw * 0.4, base - h + sh * 0.7), fill=fill(SNOW), outline=INK, width=LINE // 2)


def flower(d, cx, cy, r, petal):
    d.line(s(cx, cy, cx, cy + r * 3), fill=INK, width=LINE)
    d.line(s(cx, cy + r * 3, cx, cy + r * 3), fill=fill(LEAF), width=LINE)
    d.ellipse(s(cx + 4, cy + r * 1.6, cx + r * 1.4, cy + r * 2.3), fill=fill(LEAF), outline=INK, width=LINE // 2)
    for k in range(5):
        a = k * 2 * math.pi / 5 - math.pi / 2
        circle(d, cx + math.cos(a) * r * 0.75, cy + math.sin(a) * r * 0.75, r * 0.55, petal, LINE // 2)
    circle(d, cx, cy, r * 0.42, SUN, LINE // 2)


def tree(d, cx, base, r, leaf=LEAF, trunk=BROWN):
    d.rectangle(s(cx - r * 0.16, base - r * 1.4, cx + r * 0.16, base), fill=fill(trunk), outline=INK, width=LINE)
    for dx, dy, rr in ((-0.5, -1.5, 0.65), (0.5, -1.5, 0.65), (0, -2.0, 0.75)):
        circle(d, cx + dx * r, cy_(base, dy, r), rr * r, leaf)


def cy_(base, dy, r):
    return base + dy * r


def star(d, cx, cy, r, colour=BUTTER):
    pts = []
    for k in range(10):
        a = -math.pi / 2 + k * math.pi / 5
        rr = r if k % 2 == 0 else r * 0.45
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    d.polygon([(x * K, y * K) for x, y in pts], fill=fill(colour), outline=INK, width=LINE // 2)


def crescent(im, cx, cy, r, colour=BUTTER, cut=(0.42, -0.18)):
    """A crescent moon: a round moon with a round bite taken out of it"""
    outer = Image.new('L', im.size, 0)
    ImageDraw.Draw(outer).ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=255)
    bite = Image.new('L', im.size, 0)
    bx, by = cx + cut[0] * r * 2, cy + cut[1] * r * 2
    ImageDraw.Draw(bite).ellipse(s(bx - r * 0.95, by - r * 0.95, bx + r * 0.95, by + r * 0.95), fill=255)
    shape = ImageChops.subtract(outer, bite)
    layer = Image.new('RGBA', im.size, fill(colour))
    lines = Image.new('RGBA', im.size, (0, 0, 0, 0))
    ld = ImageDraw.Draw(lines)
    ld.ellipse(s(cx - r, cy - r, cx + r, cy + r), outline=INK, width=LINE)
    ld.ellipse(s(bx - r * 0.95, by - r * 0.95, bx + r * 0.95, by + r * 0.95), outline=INK, width=LINE)
    # The outline only round the crescent itself
    edge = Image.new('L', im.size, 0)
    ImageDraw.Draw(edge).ellipse(s(cx - r - 8, cy - r - 8, cx + r + 8, cy + r + 8), fill=255)
    ImageDraw.Draw(edge).ellipse(s(bx - r * 0.95 + 8, by - r * 0.95 + 8, bx + r * 0.95 - 8, by + r * 0.95 - 8), fill=0)
    im.paste(layer, (0, 0), shape)
    im.alpha_composite(Image.composite(lines, Image.new('RGBA', im.size, (0, 0, 0, 0)), edge))


def house(d, cx, base, w):
    """A little house with its pillars holding up the roof"""
    h = w * 0.55
    d.rectangle(s(cx - w / 2, base - h, cx + w / 2, base), fill=fill(CREAM), outline=INK, width=LINE)
    for k in range(4):
        x = cx - w / 2 + w * (0.12 + 0.25 * k)
        d.rectangle(s(x - w * 0.04, base - h, x + w * 0.04, base), fill=fill(STONE_()), outline=INK, width=LINE // 2)
    d.polygon(s(cx - w * 0.62, base - h, cx, base - h - w * 0.38, cx + w * 0.62, base - h), fill=fill(CORAL), outline=INK, width=LINE)


def STONE_():
    return (236, 226, 206)


def masjid(d, cx, base, w, colour=CREAM):
    h = w * 0.5
    d.rectangle(s(cx - w / 2, base - h, cx + w / 2, base), fill=fill(colour), outline=INK, width=LINE)
    d.pieslice(s(cx - w * 0.28, base - h - w * 0.28, cx + w * 0.28, base - h + w * 0.28), 180, 360, fill=fill(colour), outline=INK, width=LINE)
    d.rectangle(s(cx + w / 2 - 6, base - h * 2.1, cx + w / 2 + w * 0.12, base), fill=fill(colour), outline=INK, width=LINE)
    d.rounded_rectangle(s(cx - w * 0.09, base - h * 0.6, cx + w * 0.09, base), radius=w * 0.09 * K, fill=fill(NAVY), outline=INK, width=LINE // 2)


def grass(d, x0, x1, y, colour=LEAF, n=8):
    for k in range(n):
        x = x0 + (x1 - x0) * (k + 0.5) / n
        h = 30 + 18 * ((k * 7) % 3)
        d.polygon(s(x - 12, y, x, y - h, x + 12, y), fill=fill(colour), outline=INK, width=LINE // 2)


def sky_land(top=SKY, bottom=CREAM, land=SOFT_GREEN, horizon=860, amp=24, phase=0.0):
    im, d = canvas()
    vgrad(d, (0, 0, W, H), top, bottom)
    ground(d, horizon, land, amp, phase)
    return im, d


# ---- the cover and the pages ----

def cover():
    w, h = 900, 1200
    im, d = canvas(w, h)
    vgrad(d, (0, 0, w, h), (150, 205, 240), (236, 246, 236))
    sun(d, 690, 210, 95)
    cloud(d, 260, 230, 80)
    mountain(d, 300, 900, 520, 430, LAVENDER)
    mountain(d, 640, 900, 420, 330, (190, 176, 226))
    ground(d, 880, SOFT_GREEN, 22, 1.0, w, h)
    for k, (x, c) in enumerate(((120, ROSE), (250, CORAL), (390, BLUSH), (530, ROSE), (660, CORAL), (790, BLUSH))):
        flower(d, x, 960 + (k % 2) * 40, 32, c)
    for x, y in ((160, 360), (220, 420), (330, 380)):
        drop(d, x, y, 13)
    save(im, 'cover.webp', w, h)


def intro():
    im, d = sky_land(horizon=800, amp=20)
    grass(d, 60, 1140, 1100, LEAF, 18)
    save(im, 'intro.webp')
    part, pd = canvas()
    sun(pd, 960, 230, 110)
    save(part, 'parts/sun.webp', opaque=False)
    part, pd = canvas()
    cloud(pd, 330, 260, 110)
    save(part, 'parts/cloud.webp', opaque=False)
    part, pd = canvas()
    mountain(pd, 640, 820, 640, 460, LAVENDER)
    save(part, 'parts/mountain.webp', opaque=False)
    part, pd = canvas()
    for k, (x, c) in enumerate(((160, ROSE), (330, CORAL), (500, BLUSH), (700, ROSE), (870, CORAL), (1040, BLUSH))):
        flower(pd, x, 900 + (k % 2) * 50, 44, c)
    save(part, 'parts/flowers.webp', opaque=False)


def sky_page():
    im, d = sky_land(top=(230, 240, 248), bottom=CREAM, horizon=880, amp=18)
    house(d, 300, 1000, 300)
    tree(d, 880, 1010, 110)
    save(im, 'sky.webp')
    part, pd = canvas()
    # The sky raised high over the land, like a great dome, with nothing holding it up
    pd.chord(s(-120, 60, 1320, 1700), 180, 360, fill=(150, 205, 240, 255), outline=INK, width=LINE)
    pd.chord(s(-50, 150, 1250, 1700), 180, 360, fill=(0, 0, 0, 0), outline=INK, width=LINE // 2)
    save(part, 'parts/sky_dome.webp', opaque=False)
    part, pd = canvas()
    cloud(pd, 330, 360, 80)
    cloud(pd, 860, 300, 95)
    save(part, 'parts/clouds.webp', opaque=False)


def sun_moon():
    im, d = canvas(bg=SPACE)
    for k in range(70):
        x = (k * 337) % 1180 + 10
        y = (k * 211) % 1180 + 10
        r = 3 + (k % 3) * 2
        d.ellipse(s(x - r, y - r, x + r, y + r), fill=(255, 247, 214, 255))
    for x, y in ((140, 160), (1040, 1030), (600, 120), (980, 200), (180, 1040)):
        star(d, x, y, 22)
    save(im, 'sun-moon.webp')
    sp, sd = canvas(300, 300)
    sun(sd, 150, 150, 92)
    save(sp, 'slider/sun-moon/sun.webp', 300, 300, opaque=False)
    sp, sd = canvas(300, 300)
    crescent(sp, 150, 150, 120)
    save(sp, 'slider/sun-moon/moon.webp', 300, 300, opaque=False)


def night_day():
    # The land only: the sky is clear, so the colour drawn behind it by the app shows through
    im, d = canvas()
    ground(d, 900, SOFT_GREEN, 30, 0.4)
    masjid(d, 760, 1040, 200)
    tree(d, 330, 1060, 100)
    tree(d, 1050, 1050, 80)
    grass(d, 60, 560, 1150, LEAF, 10)
    # The far hills, where the sun rises and sets
    hill = Image.new('RGBA', im.size, (0, 0, 0, 0))
    hd = ImageDraw.Draw(hill)
    ground(hd, 800, (150, 200, 140), 40, 2.1)
    hill.alpha_composite(im)
    save(hill, 'night-day.webp', opaque=False)
    sp, sd = canvas(300, 300)
    sun(sd, 150, 150, 92)
    save(sp, 'slider/night-day/sun.webp', 300, 300, opaque=False)
    part, _ = canvas()
    crescent(part, 900, 240, 90)
    save(part, 'slider/night-day/moon.webp', opaque=False)
    part, pd = canvas()
    for k in range(40):
        x = (k * 263) % 1140 + 30
        y = (k * 149) % 620 + 30
        if math.hypot(x - 900, y - 240) < 150:
            continue
        r = 4 + (k % 3) * 2
        pd.ellipse(s(x - r, y - r, x + r, y + r), fill=(255, 247, 214, 255))
    for x, y in ((160, 140), (420, 260), (640, 110), (300, 470), (1080, 520)):
        star(pd, x, y, 20)
    save(part, 'slider/night-day/stars.webp', opaque=False)


SPOTS = {
    'rain': [(0.2, 0.2), (0.5, 0.16), (0.8, 0.2)],
    'one-water': [(0.2, 0.42), (0.5, 0.58), (0.8, 0.5)],
    'colours': {'fruits': (0.28, 0.76), 'mountain': (0.66, 0.4), 'birds': (0.24, 0.24)},
}


def rain():
    im, d = canvas()
    vgrad(d, (0, 0, W, H), (206, 214, 224), (236, 230, 218))
    ground(d, 860, DRY, 16, 0.3)
    # Cracks in the dry ground
    for x, y in ((180, 960), (520, 1010), (860, 950), (1040, 1080), (330, 1110)):
        d.line(s(x, y, x + 40, y + 20, x + 30, y + 50, x + 70, y + 70), fill=fill(DRY_DARK), width=LINE // 2)
    for (fx, fy), r in zip(SPOTS['rain'], (95, 105, 95)):
        cloud(d, fx * W, fy * H, r, CLOUD_GREY)
    save(im, 'rain.webp')
    for name, (fx, _) in zip(('plants-left', 'plants-middle', 'plants-right'), SPOTS['rain']):
        part, pd = canvas()
        cx = fx * W
        grass(pd, cx - 170, cx + 170, 920, LEAF, 7)
        tree(pd, cx - 60, 960, 70, LEAF)
        flower(pd, cx + 90, 830, 30, ROSE)
        save(part, f'reveal/{name}.webp', opaque=False)


def clouds():
    im, d = sky_land(top=(170, 210, 238), bottom=(232, 242, 246), horizon=900, amp=20, phase=1.2)
    for x, y, r in ((180, 300, 55), (520, 240, 45), (900, 330, 60)):
        cloud(d, x, y, r)
    grass(d, 80, 1120, 1120, LEAF, 16)
    save(im, 'clouds.webp')
    part, pd = canvas()
    # The clouds joined and piled up high
    cloud(pd, 600, 420, 170, CLOUD_GREY)
    cloud(pd, 600, 250, 120, (200, 206, 216))
    save(part, 'parts/clouds_join.webp', opaque=False)
    part, pd = canvas()
    for k in range(14):
        drop(pd, 400 + (k % 7) * 65, 650 + (k // 7) * 120 + (k % 2) * 30, 14)
    save(part, 'parts/rain.webp', opaque=False)
    part, pd = canvas()
    for k in range(10):
        x = 430 + (k * 71) % 360
        y = 720 + (k * 53) % 220
        circle(pd, x, y, 14, SNOW, LINE // 2)
    save(part, 'parts/hail.webp', opaque=False)


def mountains():
    im, d = sky_land(top=(176, 214, 240), bottom=CREAM, horizon=760, amp=10, phase=0.7)
    # A tent held firm by its pegs
    d.polygon(s(800, 1010, 940, 860, 1080, 1010), fill=fill(PEACH), outline=INK, width=LINE)
    d.line(s(940, 860, 940, 1010), fill=INK, width=LINE // 2)
    for x0, x1 in ((800, 740), (1080, 1140)):
        d.line(s(940, 870, x1, 1030), fill=INK, width=LINE // 3)
        d.polygon(s(x1 - 8, 1020, x1 + 8, 1020, x1, 1060), fill=fill(BROWN), outline=INK, width=LINE // 3)
    grass(d, 60, 640, 1120, LEAF, 10)
    save(im, 'mountains.webp')
    for name, cx, w, h, c in (('mountain-1', 250, 440, 420, LAVENDER), ('mountain-2', 560, 520, 560, (190, 176, 226)), ('mountain-3', 900, 420, 380, (205, 192, 232))):
        part, pd = canvas()
        mountain(pd, cx, 780, w, h, c)
        save(part, f'parts/{name}.webp', opaque=False)


def one_water():
    im, d = sky_land(top=(196, 226, 244), bottom=CREAM, horizon=760, amp=12, phase=2.0)
    # One stream of water running past all three plants
    d.rounded_rectangle(s(-20, 1010, 1220, 1080), radius=30 * K, fill=fill(SKY_DEEP), outline=INK, width=LINE)
    for x in range(60, 1200, 160):
        d.arc(s(x, 1030, x + 60, 1060), 200, 340, fill=fill(SNOW), width=LINE // 2)
    (px1, py1), (px2, py2), (px3, py3) = SPOTS['one-water']
    # A date palm
    d.line(s(px1 * W, 990, px1 * W + 10, py1 * H + 40), fill=fill(BROWN), width=34 * K)
    d.line(s(px1 * W, 990, px1 * W + 10, py1 * H + 40), fill=INK, width=4)
    for a in range(0, 360, 45):
        r = math.radians(a)
        d.line(s(px1 * W + 10, py1 * H + 10, px1 * W + 10 + 170 * math.cos(r), py1 * H + 10 + 90 * math.sin(r) - 30), fill=fill(FOREST), width=26 * K)
    # A lemon tree
    tree(d, px2 * W, 990, 150, LEAF)
    # A grapevine on its frame
    gx = px3 * W
    d.rectangle(s(gx - 130, 640, gx - 110, 990), fill=fill(BROWN), outline=INK, width=LINE // 2)
    d.rectangle(s(gx + 110, 640, gx + 130, 990), fill=fill(BROWN), outline=INK, width=LINE // 2)
    d.rectangle(s(gx - 150, 620, gx + 150, 650), fill=fill(BROWN), outline=INK, width=LINE // 2)
    for k in range(6):
        circle(d, gx - 120 + k * 48, 600 - (k % 2) * 30, 46, LEAF, LINE // 2)
    save(im, 'one-water.webp')
    part, pd = canvas()
    for k in range(9):
        circle(pd, px1 * W - 40 + (k % 3) * 34, py1 * H + 70 + (k // 3) * 32, 18, CHOC, LINE // 2)
    save(part, 'reveal/dates.webp', opaque=False)
    part, pd = canvas()
    for dx, dy in ((-90, -10), (40, -70), (100, 30), (-20, 60), (-110, 90)):
        pd.ellipse(s(px2 * W + dx - 26, py2 * H + dy - 20, px2 * W + dx + 26, py2 * H + dy + 20), fill=fill(LEMON), outline=INK, width=LINE // 2)
    save(part, 'reveal/lemons.webp', opaque=False)
    part, pd = canvas()
    for cx in (gx - 70, gx + 60):  # hanging from the vine
        for row in range(4):
            for k in range(4 - row):
                circle(pd, cx - (3 - row) * 14 + k * 28, py3 * H + 70 + row * 26, 15, GRAPE, LINE // 2)
    save(part, 'reveal/grapes.webp', opaque=False)


def colours(coloured=None):
    """The colours page, all plain; or, with `coloured`, just that part in colour (a reveal part)"""
    if coloured is None:
        im, d = sky_land(top=(236, 238, 242), bottom=(248, 247, 244), land=(232, 234, 230), horizon=880, amp=14)
    else:
        im, d = canvas()
    sp = SPOTS['colours']
    if coloured in (None, 'mountain-stripes'):
        mx, my = sp['mountain']
        mountain(d, mx * W, 900, 560, 520, (190, 120, 110) if coloured else PLAIN, snow=False,
                 stripes=[SNOW, RED, SNOW] if coloured else [GREY, PLAIN, GREY])
    if coloured in (None, 'bird-colours'):
        bx, by = sp['birds']
        for (dx, dy), (body, wing) in zip(((-60, -10), (90, 40)), (((242, 140, 122), SUN), (TEAL, (128, 200, 240)))):
            if not coloured:
                body, wing = PLAIN, GREY
            x, y = bx * W + dx, by * H + dy
            d.ellipse(s(x - 50, y - 30, x + 50, y + 30), fill=fill(body), outline=INK, width=LINE // 2)
            circle(d, x + 52, y - 26, 24, body, LINE // 2)
            d.polygon(s(x + 72, y - 30, x + 98, y - 22, x + 72, y - 16), fill=fill(SUN if coloured else GREY), outline=INK, width=LINE // 3)
            d.polygon(s(x - 20, y - 10, x + 20, y - 10, x - 10, y - 60), fill=fill(wing), outline=INK, width=LINE // 2)
            d.ellipse(s(x + 54, y - 34, x + 64, y - 24), fill=INK)
    if coloured in (None, 'fruit-colours'):
        fx, fy = sp['fruits']
        cx, cy = fx * W, fy * H
        for k, c in enumerate((RED, ORANGE, LEMON, GRAPE, (120, 190, 90), CORAL)):
            col = c if coloured else PLAIN
            circle(d, cx - 130 + (k % 3) * 120, cy - 20 - (k // 3) * 80, 52, col, LINE // 2)
        d.chord(s(cx - 210, cy - 90, cx + 210, cy + 130), 0, 180, fill=fill(PEACH if coloured else PLAIN), outline=INK, width=LINE)
    if coloured is None:
        for x, c in ((820, PLAIN), (940, PLAIN), (1060, PLAIN)):
            flower(d, x, 960, 34, c)
        save(im, 'colours.webp')
    else:
        save(im, f'reveal/{coloured}.webp', opaque=False)


def dua():
    im, d = canvas()
    vgrad(d, (0, 0, W, H), (92, 96, 170), (248, 196, 150))
    for x, y in ((180, 150), (430, 90), (760, 170), (1010, 110)):
        star(d, x, y, 18)
    sun(d, 600, 840, 120)
    ground(d, 860, (150, 200, 140), 34, 1.6)
    mountain(d, 260, 900, 380, 300, LAVENDER, snow=False)
    tree(d, 930, 1060, 110)
    grass(d, 60, 700, 1140, LEAF, 12)
    save(im, 'dua.webp')


if __name__ == '__main__':
    cover()
    intro()
    sky_page()
    sun_moon()
    night_day()
    rain()
    clouds()
    mountains()
    one_water()
    colours()
    for part in ('fruit-colours', 'mountain-stripes', 'bird-colours'):
        colours(part)
    dua()
    print('drew the placeholders in', ART)
