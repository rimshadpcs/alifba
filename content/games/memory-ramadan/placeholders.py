"""Placeholder pictures for Memory: Ramadan nights, until the real art arrives.

Run with /usr/bin/python3 (it has Pillow). Writes art/*.webp, in the house style (docs/activities-style-guide.md
section 2): flat fills, no outlines, no text, no people, faces or hands. Warm night colours: each object on a deep
navy tile with a soft warm glow behind it.

- card_back_ramadan (600 x 800, 3:4, cropped to fill each card): deep navy, small gold stars, a big crescent.
- card_<thing> (512 x 512): crescent, lantern (the journeys' lantern sprite), dates, glass of water, bowl of soup,
  suhur alarm clock (no numbers), charity box, moon telescope, masjid at night (the journeys' small masjid sprite, with
  lit windows), fruit bowl.
"""
import math
import os
import sys
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
from journey_sprites import draw_sprite  # noqa: E402

ART = os.path.join(HERE, 'art')
os.makedirs(ART, exist_ok=True)
SS = 3
CLEAR = (0, 0, 0, 0)
NIGHT, NIGHT_D, NIGHT_L = (43, 58, 103, 255), (32, 44, 82, 255), (60, 78, 130, 255)
GLOW = (246, 196, 69, 70)
MOON = (246, 196, 69, 255)
GOLD, GOLD_L, GOLD_D = (232, 179, 58, 255), (244, 206, 112, 255), (196, 146, 40, 255)
WOOD, WOOD_L, WOOD_D = (176, 122, 74, 255), (202, 150, 100, 255), (140, 94, 56, 255)
WATER, WATER_L = (74, 127, 224, 255), (127, 166, 238, 255)
GRASS, GRASS_D = (168, 216, 138, 255), (132, 186, 104, 255)
RED, RED_D = (214, 96, 80, 255), (176, 70, 58, 255)
ORANGE = (240, 150, 70, 255)
WHITE, CREAM = (255, 255, 255, 255), (250, 246, 236, 255)
STONE_L = (186, 182, 174, 255)


def make(name, w, h, draw):
    big = Image.new('RGBA', (w * SS, h * SS), CLEAR)
    draw(ImageDraw.Draw(big))
    big.resize((w, h), Image.LANCZOS).save(os.path.join(ART, name + '.webp'), 'WEBP', quality=90)


def R(d, x0, y0, x1, y1, r, fill):
    d.rounded_rectangle([x0 * SS, y0 * SS, x1 * SS, y1 * SS], radius=r * SS, fill=fill)


def E(d, x0, y0, x1, y1, fill):
    d.ellipse([x0 * SS, y0 * SS, x1 * SS, y1 * SS], fill=fill)


def P(d, pts, fill):
    d.polygon([(x * SS, y * SS) for x, y in pts], fill=fill)


def L(d, pts, w, fill):
    d.line([(x * SS, y * SS) for x, y in pts], fill=fill, width=int(w * SS), joint='curve')


def star(d, cx, cy, r, fill):
    k = r * 0.35
    P(d, [(cx, cy - r), (cx + k, cy - k), (cx + r, cy), (cx + k, cy + k), (cx, cy + r), (cx - k, cy + k), (cx - r, cy), (cx - k, cy - k)], fill)


def tile(d, glow=True):
    """A deep navy tile, a darker step along the bottom-left, a soft warm glow in the middle, a few small stars"""
    R(d, 0, 0, 512, 512, 70, NIGHT_D)
    R(d, 10, 0, 512, 500, 66, NIGHT)
    if glow:
        # Blended over the navy on a layer of its own (drawing it straight in would cut a see-through hole)
        layer = Image.new('RGBA', d._image.size, CLEAR)
        g = ImageDraw.Draw(layer)
        for k, a in [(0, 55), (30, 60), (60, 70)]:
            g.ellipse([(96 + k) * SS, (86 + k) * SS, (416 - k) * SS, (406 - k) * SS], fill=(255, 176, 80, a))
        d._image.alpha_composite(layer)
    for x, y, r in [(70, 70, 7), (440, 90, 6), (420, 430, 5), (80, 420, 6), (250, 40, 5)]:
        star(d, x, y, r, GOLD_L)


def crescent(d, cx, cy, r, bg):
    E(d, cx - r, cy - r, cx + r, cy + r, MOON)
    E(d, cx - r * 0.45, cy - r * 1.05, cx + r * 1.35, cy + r * 0.75, bg)


# ---- the card back: deep navy, small gold stars, a big crescent in the middle
def card_back(d):
    R(d, 0, 0, 600, 800, 60, NIGHT)
    for row in range(0, 9):
        for col in range(0, 7):
            x = col * 90 + (45 if row % 2 else 0) + 20
            y = row * 95 + 40
            star(d, x, y, 9 if (row + col) % 3 else 13, GOLD_L if (row + col) % 2 else GOLD)
    frame = Image.new('RGBA', (600 * SS, 800 * SS), CLEAR)
    f = ImageDraw.Draw(frame)
    f.rounded_rectangle([0, 0, 600 * SS, 800 * SS], radius=60 * SS, fill=NIGHT_D)
    f.rounded_rectangle([30 * SS, 30 * SS, 570 * SS, 770 * SS], radius=38 * SS, fill=CLEAR)
    d._image.alpha_composite(frame)
    R(d, 42, 42, 558, 50, 4, GOLD)
    R(d, 42, 750, 558, 758, 4, GOLD)
    E(d, 170, 270, 430, 530, NIGHT)              # a calm space round the crescent
    crescent(d, 300, 400, 110, NIGHT)
    star(d, 372, 330, 20, GOLD)
    img = d._image
    mask = Image.new('L', img.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, img.size[0] - 1, img.size[1] - 1], radius=60 * SS, fill=255)
    img.putalpha(Image.composite(img.getchannel('A'), mask, mask))


make('card_back_ramadan', 600, 800, card_back)


# ---- the card fronts
def f_crescent(d):
    tile(d)
    crescent(d, 240, 266, 150, NIGHT)
    star(d, 350, 180, 26, GOLD_L)


def f_lantern(d):
    tile(d)
    draw_sprite(d, 'Lantern', (106, 66, 406, 446), SS)


def f_dates(d):
    tile(d)
    E(d, 86, 300, 426, 420, WOOD_D)                  # the bowl
    E(d, 86, 290, 426, 380, WOOD)
    for x, y in [(130, 250), (190, 230), (250, 240), (310, 228), (360, 252), (160, 290), (230, 284), (300, 286), (350, 300)]:
        E(d, x - 30, y - 22, x + 30, y + 22, (120, 62, 40, 255))
        E(d, x - 20, y - 18, x + 4, y - 4, (160, 92, 62, 255))


def f_water(d):
    tile(d)
    P(d, [(170, 110), (342, 110), (322, 420), (190, 420)], (220, 236, 250, 255))
    P(d, [(178, 210), (334, 210), (322, 420), (190, 420)], WATER_L)
    R(d, 205, 240, 222, 380, 8, WHITE)


def f_soup(d):
    tile(d)
    L(d, [(300, 150), (370, 60)], 16, STONE_L)       # the spoon
    E(d, 350, 40, 400, 90, STONE_L)
    E(d, 76, 200, 436, 300, (210, 120, 70, 255))     # the soup
    P(d, [(76, 250), (436, 250), (390, 400), (122, 400)], RED_D)
    P(d, [(256, 250), (436, 250), (390, 400), (256, 400)], RED)
    E(d, 96, 212, 416, 288, ORANGE)
    for x, y in [(170, 240), (240, 228), (310, 246), (210, 262)]:
        E(d, x - 12, y - 8, x + 12, y + 8, GRASS)
    for x in (190, 256, 322):                         # steam
        L(d, [(x, 190), (x - 14, 160), (x + 6, 130), (x - 8, 100)], 8, (255, 255, 255, 150))


def f_clock(d):
    tile(d)
    for x in (156, 356):                              # the bells
        E(d, x - 46, 90, x + 46, 170, GOLD_D)
    L(d, [(160, 430), (190, 390)], 18, GOLD_D)        # the feet
    L(d, [(352, 430), (322, 390)], 18, GOLD_D)
    E(d, 116, 120, 396, 400, GOLD)
    E(d, 140, 144, 372, 376, CREAM)
    for k in range(12):                               # marks, no numbers
        a = math.radians(k * 30)
        x, y = 256 + 96 * math.sin(a), 260 - 96 * math.cos(a)
        E(d, x - 6, y - 6, x + 6, y + 6, NIGHT_L)
    L(d, [(256, 260), (256, 190)], 12, NIGHT)          # the hands, near the early hours
    L(d, [(256, 260), (306, 290)], 10, NIGHT)
    E(d, 244, 248, 268, 272, RED)


def f_charity(d):
    tile(d)
    R(d, 106, 190, 406, 430, 20, GRASS_D)
    R(d, 116, 190, 406, 420, 20, GRASS)
    R(d, 196, 210, 316, 230, 10, NIGHT_D)             # the slot
    E(d, 226, 120, 286, 180, GOLD)                    # a coin going in
    E(d, 240, 134, 272, 166, GOLD_L)
    E(d, 206, 280, 256, 330, RED)                     # a heart on the front
    E(d, 256, 280, 306, 330, RED)
    P(d, [(208, 312), (304, 312), (256, 374)], RED)


def f_telescope(d):
    tile(d)
    crescent(d, 400, 110, 50, NIGHT)
    L(d, [(256, 300), (170, 440)], 14, WOOD_D)        # the tripod
    L(d, [(256, 300), (342, 440)], 14, WOOD_D)
    L(d, [(256, 300), (256, 446)], 14, WOOD)
    P(d, [(120, 330), (150, 360), (380, 170), (350, 140)], WATER)   # the tube, pointing at the moon
    P(d, [(330, 120), (372, 162), (400, 136), (358, 94)], GOLD)
    E(d, 236, 280, 276, 320, GOLD_D)


def f_masjid(d):
    tile(d)
    draw_sprite(d, 'MasjidSmall', (76, 86, 436, 446), SS)
    crescent(d, 410, 100, 34, NIGHT)


def f_fruit(d):
    tile(d)
    for x, y, r, c in [(186, 250, 62, RED), (326, 250, 62, ORANGE), (256, 200, 64, GRASS), (226, 290, 50, (150, 90, 170, 255)), (300, 300, 48, GOLD)]:
        E(d, x - r, y - r, x + r, y + r, c)
    E(d, 76, 300, 436, 420, WOOD_D)
    E(d, 76, 290, 436, 370, WOOD)
    L(d, [(256, 140), (266, 112)], 8, WOOD_D)


for name, fn in [('card_crescent', f_crescent), ('card_lantern', f_lantern), ('card_dates', f_dates), ('card_water', f_water),
                 ('card_soup', f_soup), ('card_suhur_clock', f_clock), ('card_charity_box', f_charity),
                 ('card_telescope', f_telescope), ('card_night_masjid', f_masjid), ('card_fruit', f_fruit)]:
    make(name, 512, 512, fn)
