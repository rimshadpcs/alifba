# Draws clean placeholder pictures for the Signs in nature playground into art/, until the real art arrives. It uses
# the Signs in nature book's drawing helpers (content/books/signs-in-nature/placeholders.py), so the two match. Art
# rules, as in docs/activities-style-guide.md (Wonder → Signs in nature): no people, faces or hands; the tools move
# on their own; each sign is something to think about, as the Quran describes it.
#
#   /usr/bin/python3 placeholders.py        (needs Pillow with WebP)
#
# The apps place every piece by itself, as shares of the screen (the numbers below, kept the same in the apps'
# Playground constants), so the landscape is only the land and the garden bed, with a clear sky: the sky colour,
# the sun, the clouds, the field, the mountains, the tent, the plants, the flowers and the birds are drawn over it.
#   horizon 0.56 of the height; the field from 0.03 to 0.28 of the width, 0.60 to 0.80 of the height; the mountains
#   at 0.40, 0.52 and 0.64, their feet at 0.58; the tent at 0.735, its feet at 0.66; the flowers round (0.46, 0.72);
#   the plants at 0.80, 0.87 and 0.94, their feet at 0.80; the birds round (0.11, 0.37); the clouds round (0.36, 0.13),
#   (0.52, 0.09), (0.68, 0.15) and (0.84, 0.10); the sun on an arc round (0.5, 0.56), 0.42 wide and 0.46 tall.
import importlib.util
import math
import os

from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
spec = importlib.util.spec_from_file_location('book_kit', os.path.join(HERE, '../../books/signs-in-nature/placeholders.py'))
kit = importlib.util.module_from_spec(spec)
spec.loader.exec_module(kit)
K, INK, LINE = kit.K, kit.INK, kit.LINE
s, fill, circle = kit.s, kit.fill, kit.circle

GREY, PLAIN, SOIL, SOIL_DARK = (214, 214, 220), (244, 244, 246), (150, 104, 70), (120, 80, 52)


def canvas(w, h, bg=None):
    return kit.canvas(w, h, bg)


def save(im, name, w, h, opaque=False):
    path = os.path.join(ART, name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    out = im.resize((w, h), Image.LANCZOS)
    (out.convert('RGB') if opaque else out).save(path, 'WEBP', quality=88, method=6)


def soft_glow(im, cx, cy, r, colour, strength):
    layer = Image.new('RGBA', im.size, colour + (0,))
    ImageDraw.Draw(layer).ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=colour + (strength,))
    im.alpha_composite(layer.filter(ImageFilter.GaussianBlur(r * K * 0.45)))


def glow():
    """The soft glow where a sign is found: round, brightest in the middle and fading smoothly to fully clear just inside
    the picture's edge, so it never shows as a square over the scene"""
    size, colour, strength, reach = 600, (255, 233, 168), 220, 292
    im = Image.new('RGBA', (size, size), colour + (0,))
    px = im.load()
    for y in range(size):
        for x in range(size):
            t = min(math.hypot(x + 0.5 - size / 2, y + 0.5 - size / 2) / reach, 1)
            fade = (1 - t * t * (3 - 2 * t)) ** 1.6
            px[x, y] = colour + (round(strength * fade),)
    # A new name, so a phone that kept the old square glow in its cache fetches this one
    im.save(os.path.join(ART, 'glow-round.webp'), 'WEBP', quality=90, method=6)


def landscape():
    W, H = 2400, 1200
    im, d = canvas(W, H)
    # Far hills, then the land; the sky is left clear
    pts = [(0, H * K)] + [(x * K, (620 + 40 * math.sin(x / 260)) * K) for x in range(0, W + 1, 20)] + [(W * K, H * K)]
    d.polygon(pts, fill=fill((168, 210, 150)), outline=INK, width=LINE)
    kit.ground(d, 672, kit.SOFT_GREEN, 10, 0.6, W, H)
    # The garden bed on the right, ready for its three plants
    d.rounded_rectangle(s(1830, 900, 2350, 1000), radius=40 * K, fill=fill(SOIL), outline=INK, width=LINE)
    for x in (1920, 2088, 2256):
        d.ellipse(s(x - 36, 930, x + 36, 966), fill=fill(SOIL_DARK))
    kit.grass(d, 40, 1800, 1180, kit.LEAF, 24)
    save(im, 'landscape.webp', W, H)


def sky_dome():
    W, H = 2400, 700
    im, d = canvas(W, H)
    d.chord(s(20, 20, W - 20, 2 * H - 40), 180, 360, fill=(150, 205, 240, 150), outline=INK, width=LINE)
    d.chord(s(110, 110, W - 110, 2 * H - 40), 180, 360, fill=(0, 0, 0, 0), outline=(43, 43, 51, 120), width=LINE // 2)
    save(im, 'sky-dome.webp', W, H)


def fields():
    W, H = 900, 360
    im, d = canvas(W, H)
    d.rounded_rectangle(s(10, 30, W - 10, H - 10), radius=60 * K, fill=fill(kit.DRY), outline=INK, width=LINE)
    for x, y in ((140, 130), (420, 220), (680, 140), (300, 290), (760, 270)):
        d.line(s(x, y, x + 40, y + 20, x + 30, y + 50, x + 70, y + 70), fill=fill(kit.DRY_DARK), width=LINE // 2)
    save(im, 'field-dry.webp', W, H)
    im, d = canvas(W, H)
    d.rounded_rectangle(s(10, 30, W - 10, H - 10), radius=60 * K, fill=fill((150, 205, 120)), outline=INK, width=LINE)
    kit.grass(d, 60, W - 60, 300, kit.LEAF, 12)
    for k, (x, c) in enumerate(((150, kit.ROSE), (330, kit.SUN), (520, kit.BLUSH), (720, kit.CORAL))):
        kit.flower(d, x, 120 + (k % 2) * 40, 28, c)
    save(im, 'field-green.webp', W, H)


def mountains():
    W, H = 600, 500
    im, d = canvas(W, H)
    kit.mountain(d, 300, 495, 590, 480, kit.LAVENDER)
    save(im, 'mountain.webp', W, H)
    # The white and red stripes, laid over the same mountain
    im, d = canvas(W, H)
    kit.mountain(d, 300, 495, 590, 480, (190, 120, 110), snow=True, stripes=[kit.SNOW, kit.RED, kit.SNOW])
    save(im, 'mountain-stripes.webp', W, H)


def tent():
    W, H = 400, 300
    im, d = canvas(W, H)
    d.polygon(s(80, 280, 200, 60, 320, 280), fill=fill(kit.PEACH), outline=INK, width=LINE)
    d.line(s(200, 60, 200, 280), fill=INK, width=LINE // 2)
    save(im, 'tent.webp', W, H)
    # Its ropes and pegs, holding it firm
    im, d = canvas(W, H)
    for x in (20, 380):
        d.line(s(200, 70, x, 270), fill=INK, width=LINE // 2)
        d.polygon(s(x - 10, 255, x + 10, 255, x, 296), fill=fill(kit.BROWN), outline=INK, width=LINE // 2)
    save(im, 'tent-pegs.webp', W, H)


def plants():
    im, d = canvas(300, 300)
    d.line(s(150, 290, 150, 170), fill=fill(kit.FOREST), width=LINE * 2)
    for dx in (-1, 1):
        d.ellipse(s(150 + dx * 10 - (60 if dx < 0 else 0), 150, 150 + dx * 10 + (60 if dx > 0 else 0), 200), fill=fill(kit.LEAF), outline=INK, width=LINE // 2)
    save(im, 'sprout.webp', 300, 300)
    # A date palm, with dates
    im, d = canvas(400, 500)
    d.line(s(200, 495, 210, 170), fill=fill(kit.BROWN), width=30 * K)
    for a in range(0, 360, 45):
        r = math.radians(a)
        d.line(s(210, 160, 210 + 170 * math.cos(r), 160 + 80 * math.sin(r) - 20), fill=fill(kit.FOREST), width=24 * K)
    for k in range(9):
        circle(d, 180 + (k % 3) * 28, 200 + (k // 3) * 26, 15, kit.CHOC, LINE // 2)
    save(im, 'date-palm.webp', 400, 500)
    # A lemon tree, with lemons
    im, d = canvas(400, 500)
    kit.tree(d, 200, 495, 150, kit.LEAF)
    for dx, dy in ((-80, -230), (50, -300), (100, -200), (-10, -170), (-110, -150)):
        d.ellipse(s(200 + dx - 22, 495 + dy - 17, 200 + dx + 22, 495 + dy + 17), fill=fill(kit.LEMON), outline=INK, width=LINE // 2)
    save(im, 'lemon-tree.webp', 400, 500)
    # A grapevine on its frame, with grapes
    im, d = canvas(400, 500)
    for x in (70, 330):
        d.rectangle(s(x - 10, 160, x + 10, 495), fill=fill(kit.BROWN), outline=INK, width=LINE // 2)
    d.rectangle(s(40, 140, 360, 170), fill=fill(kit.BROWN), outline=INK, width=LINE // 2)
    for k in range(6):
        circle(d, 70 + k * 52, 120 - (k % 2) * 26, 44, kit.LEAF, LINE // 2)
    for cx in (130, 270):
        for row in range(4):
            for k in range(4 - row):
                circle(d, cx - (3 - row) * 13 + k * 26, 200 + row * 24, 14, kit.GRAPE, LINE // 2)
    save(im, 'grapevine.webp', 400, 500)


def flowers_and_birds():
    for name, coloured in (('flowers-grey', False), ('flowers-colour', True)):
        im, d = canvas(700, 300)
        for k, (x, c) in enumerate(((80, kit.ROSE), (200, kit.SUN), (320, kit.PURPLE), (440, kit.CORAL), (560, kit.BLUSH), (650, kit.SKY_DEEP))):
            kit.flower(d, x, 90 + (k % 2) * 40, 40, c if coloured else GREY)
        save(im, f'{name}.webp', 700, 300)
    for name, coloured in (('birds-grey', False), ('birds-colour', True)):
        im, d = canvas(600, 300)
        for (x, y), (body, wing) in zip(((170, 170), (420, 120)), ((kit.CORAL, kit.SUN), (kit.TEAL, (128, 200, 240)))):
            if not coloured:
                body, wing = PLAIN, GREY
            d.ellipse(s(x - 80, y - 46, x + 80, y + 46), fill=fill(body), outline=INK, width=LINE // 2)
            circle(d, x + 84, y - 40, 38, body, LINE // 2)
            d.polygon(s(x + 116, y - 48, x + 156, y - 36, x + 116, y - 24), fill=fill(kit.SUN if coloured else GREY), outline=INK, width=LINE // 3)
            d.polygon(s(x - 30, y - 16, x + 30, y - 16, x - 14, y - 96), fill=fill(wing), outline=INK, width=LINE // 2)
            d.ellipse(s(x + 88, y - 54, x + 102, y - 40), fill=INK)
        save(im, f'{name}.webp', 600, 300)


def sky_things():
    im, d = canvas(1600, 900, kit.SPACE)
    for k in range(120):
        x, y = (k * 337) % 1580 + 10, (k * 211) % 880 + 10
        r = 3 + (k % 3) * 2
        d.ellipse(s(x - r, y - r, x + r, y + r), fill=(255, 247, 214, 255))
    for x, y in ((140, 120), (1460, 780), (800, 90), (1300, 160), (220, 790)):
        kit.star(d, x, y, 22)
    save(im, 'space.webp', 1600, 900, opaque=True)
    im, d = canvas(300, 300)
    kit.sun(d, 150, 150, 92)
    save(im, 'sun.webp', 300, 300)
    im, _ = canvas(300, 300)
    kit.crescent(im, 150, 150, 120)
    save(im, 'moon.webp', 300, 300)
    im, d = canvas(2400, 700)
    for k in range(60):
        x, y = (k * 263) % 2360 + 20, (k * 149) % 660 + 20
        r = 4 + (k % 3) * 2
        d.ellipse(s(x - r, y - r, x + r, y + r), fill=(255, 247, 214, 255))
    for x, y in ((300, 120), (900, 260), (1500, 90), (2000, 300), (1200, 520)):
        kit.star(d, x, y, 20)
    save(im, 'stars.webp', 2400, 700)
    im, d = canvas(400, 240)
    kit.cloud(d, 200, 130, 90)
    save(im, 'cloud.webp', 400, 240)
    im, d = canvas(900, 450)
    kit.cloud(d, 450, 270, 200, kit.CLOUD_GREY)
    kit.cloud(d, 450, 150, 130, (200, 206, 216))
    save(im, 'cloud-big.webp', 900, 450)
    im, d = canvas(600, 500)
    for k in range(16):
        kit.drop(d, 60 + (k % 8) * 68, 80 + (k // 8) * 220 + (k % 2) * 60, 14)
    save(im, 'rain.webp', 600, 500)
    im, d = canvas(600, 500)
    for k in range(14):
        circle(d, 60 + (k * 83) % 500, 90 + (k * 61) % 380, 14, kit.SNOW, LINE // 2)
    save(im, 'hail.webp', 600, 500)
    glow()


def tools():
    # The sun
    im, d = canvas(300, 300)
    kit.sun(d, 150, 150, 70)
    save(im, 'tools/sun.webp', 300, 300)
    # A cloud
    im, d = canvas(300, 300)
    kit.cloud(d, 150, 160, 70)
    save(im, 'tools/cloud.webp', 300, 300)
    # The wind: three curling gusts
    im, d = canvas(300, 300)
    for y, w in ((90, 200), (150, 240), (210, 170)):
        d.line(s(40, y, 40 + w, y), fill=fill(kit.SKY_DEEP), width=LINE * 2)
        d.arc(s(40 + w - 30, y - 60, 40 + w + 30, y), 270, 90 + 180, fill=fill(kit.SKY_DEEP), width=LINE * 2)
    save(im, 'tools/wind.webp', 300, 300)
    # A watering can
    im, d = canvas(300, 300)
    d.rounded_rectangle(s(70, 120, 210, 240), radius=20 * K, fill=fill(kit.TEAL), outline=INK, width=LINE)
    d.polygon(s(205, 160, 275, 95, 285, 110, 210, 190), fill=fill(kit.TEAL), outline=INK)
    d.line(s(205, 160, 275, 95, 285, 110, 210, 190), fill=INK, width=LINE)
    d.arc(s(90, 70, 190, 160), 180, 360, fill=INK, width=LINE)
    for k in range(4):
        kit.drop(d, 260 + k * 8, 140 + k * 26, 8)
    save(im, 'tools/can.webp', 300, 300)
    # A paintbrush with a drop of colour
    im, d = canvas(300, 300)
    d.polygon(s(80, 250, 200, 110, 220, 130, 100, 270), fill=fill(kit.BROWN), outline=INK)
    d.line(s(80, 250, 200, 110, 220, 130, 100, 270, 80, 250), fill=INK, width=LINE)
    d.polygon(s(195, 105, 240, 55, 265, 80, 225, 135), fill=fill(kit.STONE_() if hasattr(kit, 'STONE_') else (236, 226, 206)), outline=INK)
    d.polygon(s(235, 60, 270, 30, 285, 45, 260, 85), fill=fill(kit.ROSE), outline=INK)
    circle(d, 70, 90, 30, kit.SKY_DEEP, LINE // 2)
    save(im, 'tools/brush.webp', 300, 300)


def icons():
    """The small picture for each sign, in the row of signs found and on its card"""
    def frame(bg):
        im, d = canvas(300, 300)
        circle(d, 150, 150, 140, bg)
        return im, d
    im, d = frame((210, 232, 248))
    d.chord(s(30, 70, 270, 330), 180, 360, fill=fill((150, 205, 240)), outline=INK, width=LINE)
    kit.ground(d, 220, kit.SOFT_GREEN, 6, 0, 300, 300)
    save(im, 'icons/sky.webp', 300, 300)
    im, d = frame(kit.SPACE)
    kit.sun(d, 100, 150, 40)
    kit.crescent(im, 210, 150, 40)
    save(im, 'icons/sun-moon.webp', 300, 300)
    im, d = frame((150, 170, 220))
    d.pieslice(s(30, 30, 270, 270), 180, 360, fill=fill((255, 200, 150)))
    kit.sun(d, 150, 140, 40)
    d.chord(s(10, 150, 290, 290), 0, 180, fill=fill(kit.SOFT_GREEN), outline=INK, width=LINE)
    save(im, 'icons/night-day.webp', 300, 300)
    im, d = frame((220, 228, 236))
    kit.cloud(d, 150, 110, 60, kit.CLOUD_GREY)
    for k in range(4):
        kit.drop(d, 95 + k * 36, 200 + (k % 2) * 20, 10)
    save(im, 'icons/rain.webp', 300, 300)
    im, d = frame((200, 222, 240))
    kit.cloud(d, 150, 150, 80, kit.CLOUD_GREY)
    save(im, 'icons/clouds.webp', 300, 300)
    im, d = frame((214, 234, 246))
    kit.mountain(d, 150, 240, 230, 180, kit.LAVENDER)
    save(im, 'icons/mountains.webp', 300, 300)
    im, d = frame((232, 244, 222))
    for k, c in enumerate((kit.CHOC, kit.LEMON, kit.GRAPE)):
        circle(d, 90 + k * 60, 150, 28, c, LINE // 2)
    d.rectangle(s(50, 210, 250, 230), fill=fill(kit.SKY_DEEP), outline=INK, width=LINE // 2)
    save(im, 'icons/one-water.webp', 300, 300)
    im, d = frame((252, 240, 230))
    for k, c in enumerate((kit.RED, kit.SUN, kit.TEAL, kit.PURPLE)):
        circle(d, 150 + 60 * math.cos(k * math.pi / 2), 150 + 60 * math.sin(k * math.pi / 2), 34, c, LINE // 2)
    save(im, 'icons/colours.webp', 300, 300)


if __name__ == '__main__':
    landscape()
    sky_dome()
    fields()
    mountains()
    tent()
    plants()
    flowers_and_birds()
    sky_things()
    tools()
    icons()
    print('drew the placeholders in', ART)
