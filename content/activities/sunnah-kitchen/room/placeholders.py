# Draws the Sunnah kitchen's picture of Grandma's room into art/: a cosy room drawn in flat pastel shapes with the
# app's dark outline, no people (docs/sunnah-kitchen-art-brief.md has a prompt for a painted one).
#
#   /usr/bin/python3 placeholders.py        (needs Pillow with WebP)
#   node ../../../../scripts/content-seed/upload-activity-art.mjs sunnah-kitchen --from content/activities/sunnah-kitchen/room/art
#
# art/ mirrors the kitchen's folder in Storage (activities/sunnah-kitchen/v1/): art/scenes/grandma-room.webp, 1920 x 1080.
# Her little round table's top is at (0.60, 0.55) of the picture: the apps put the bowl's drop spot there.
import math
import os

from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
K = 2
INK = (43, 43, 51, 255)
LINE = 6 * K

WOOD, WOOD_DARK = (176, 122, 80), (130, 86, 54)


def canvas(w, h, bg=None):
    im = Image.new('RGBA', (w * K, h * K), bg + (255,) if bg else (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def save(im, name, w, h, opaque=False):
    path = os.path.join(ART, name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    out = im.resize((w, h), Image.LANCZOS)
    (out.convert('RGB') if opaque else out).save(path, 'WEBP', quality=90, method=6)


def s(*v):
    return [x * K for x in v]


def f(c):
    return c + (255,)


def ell(d, cx, cy, rx, ry, fill, width=LINE):
    d.ellipse(s(cx - rx, cy - ry, cx + rx, cy + ry), fill=f(fill), outline=INK, width=width)


def poly(d, pts, fill, width=LINE):
    q = [(x * K, y * K) for x, y in pts]
    d.polygon(q, fill=f(fill))
    d.line(q + [q[0]], fill=INK, width=width, joint='curve')


def grandma_room():
    W, H = 1920, 1080
    im, d = canvas(W, H, (250, 226, 214))
    # Wallpaper with small flowers, a wooden rail, and the floor
    for y in range(60, 760, 110):
        for x in range(60 + (y // 110 % 2) * 55, W, 110):
            for k in range(5):
                a = k * 2 * math.pi / 5
                d.ellipse(s(x + 10 * math.cos(a) - 6, y + 10 * math.sin(a) - 6, x + 10 * math.cos(a) + 6, y + 10 * math.sin(a) + 6), fill=(246, 198, 207, 255))
            d.ellipse(s(x - 4, y - 4, x + 4, y + 4), fill=(242, 199, 68, 255))
    d.rectangle(s(0, 760, W, 800), fill=f((200, 150, 110)), outline=INK, width=LINE)
    d.rectangle(s(0, 800, W, H), fill=f((214, 168, 120)))
    for k in range(8):
        d.line(s(0, 830 + k * 34, W, 830 + k * 34), fill=(190, 140, 96, 255), width=3 * K)
    # A round rug
    ell(d, 1100, 940, 520, 90, (246, 198, 207))
    ell(d, 1100, 940, 430, 66, (252, 228, 200), LINE - 2)
    # The window: curtains, sky and potted flowers on the sill
    d.rounded_rectangle(s(220, 170, 640, 600), radius=24 * K, fill=f((191, 221, 242)), outline=INK, width=LINE)
    d.line(s(430, 170, 430, 600), fill=INK, width=LINE)
    d.line(s(220, 390, 640, 390), fill=INK, width=LINE)
    for x0, x1 in ((170, 290), (570, 690)):
        poly(d, [(x0, 140), (x1, 140), (x1 - 20, 640), (x0 + 10, 640)], (176, 208, 160))
    d.rectangle(s(150, 120, 710, 150), fill=f(WOOD_DARK), outline=INK, width=LINE)
    d.rectangle(s(200, 600, 660, 630), fill=f((236, 226, 206)), outline=INK, width=LINE)
    for x, c in ((290, (232, 122, 144)), (430, (242, 199, 68)), (570, (155, 127, 209))):
        poly(d, [(x - 40, 600), (x + 40, 600), (x + 30, 540), (x - 30, 540)], (201, 118, 74))
        for k in range(5):
            a = k * 2 * math.pi / 5
            ell(d, x + 22 * math.cos(a), 500 + 22 * math.sin(a), 16, 16, c, LINE - 4)
        ell(d, x, 500, 12, 12, (255, 236, 160), LINE - 4)
    # A framed picture of a calm garden, and a shelf with a Quran on its stand
    d.rectangle(s(860, 200, 1080, 360), fill=f((201, 235, 216)), outline=INK, width=LINE)
    d.rectangle(s(845, 185, 1095, 375), outline=f(WOOD), width=12 * K)
    ell(d, 970, 320, 90, 30, (111, 180, 90), LINE - 2)
    d.rectangle(s(780, 470, 1060, 492), fill=f(WOOD_DARK), outline=INK, width=LINE)
    poly(d, [(860, 470), (920, 410), (980, 470)], (110, 74, 51))
    poly(d, [(870, 452), (920, 400), (970, 452)], (62, 142, 79))
    # The standing lamp, glowing
    glow = Image.new('RGBA', im.size, (255, 236, 180, 0))
    ImageDraw.Draw(glow).ellipse(s(1590, 180, 1830, 420), fill=(255, 236, 180, 170))
    im.alpha_composite(glow.filter(ImageFilter.GaussianBlur(40 * K)))
    d = ImageDraw.Draw(im)
    d.line(s(1710, 300, 1710, 860), fill=INK, width=8 * K)
    ell(d, 1710, 870, 60, 16, WOOD_DARK)
    poly(d, [(1640, 320), (1780, 320), (1750, 220), (1670, 220)], (255, 236, 180))
    # Grandma's armchair with her knitted shawl, and a cushion
    d.rounded_rectangle(s(1330, 420, 1620, 820), radius=70 * K, fill=f((232, 122, 144)), outline=INK, width=LINE)
    d.rounded_rectangle(s(1290, 600, 1380, 860), radius=40 * K, fill=f((226, 104, 128)), outline=INK, width=LINE)
    d.rounded_rectangle(s(1570, 600, 1660, 860), radius=40 * K, fill=f((226, 104, 128)), outline=INK, width=LINE)
    d.rounded_rectangle(s(1370, 690, 1580, 800), radius=30 * K, fill=f((246, 198, 207)), outline=INK, width=LINE)
    poly(d, [(1350, 470), (1600, 470), (1560, 640), (1390, 640)], (248, 227, 160))
    for k in range(6):
        d.line(s(1360 + k * 6, 490 + k * 26, 1590 - k * 6, 490 + k * 26), fill=(232, 179, 58, 255), width=5 * K)
    ell(d, 1470, 640, 60, 40, (155, 127, 209))
    # Her little round table, with her glasses and a cup of tea (the bowl goes on it, at (0.60, 0.55))
    ell(d, 1150, 600, 150, 34, WOOD)
    d.rectangle(s(1136, 620, 1164, 860), fill=f(WOOD_DARK), outline=INK, width=LINE)
    ell(d, 1150, 864, 70, 16, WOOD_DARK)
    ell(d, 1060, 594, 34, 10, (255, 255, 255))
    d.rounded_rectangle(s(1040, 556, 1080, 594), radius=10 * K, fill=f((246, 198, 207)), outline=INK, width=LINE - 2)
    d.arc(s(1072, 562, 1096, 586), 270, 90, fill=INK, width=LINE - 2)
    for x in (1230, 1272):
        d.ellipse(s(x - 18, 582, x + 18, 604), outline=INK, width=LINE - 2)
    d.line(s(1248, 592, 1254, 592), fill=INK, width=LINE - 2)
    save(im, 'scenes/grandma-room.webp', W, H, opaque=True)


if __name__ == '__main__':
    grandma_room()
    print('drew the placeholders in', ART)
