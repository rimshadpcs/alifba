"""Placeholder pictures for Memory: Masjid treasures, until the real art arrives.

Run with /usr/bin/python3 (it has Pillow). Writes art/*.webp. Drawn three times larger and scaled down for smooth edges.
In the house style (docs/activities-style-guide.md, section 2): flat fills, no outlines, one lighter and one darker step
for form, light from the top-right, no text, no people, faces or hands.

- card_back_masjid (600 x 800, 3:4, the face-down card, cropped to fill): a soft Islamic geometric pattern, eight-point
  stars on water blue, small gold centres, a light inner frame.
- card_<thing> (512 x 512, one per pair): a single clear object, big and centred, on a soft rounded background tile.
  The Quran on its rehal has no legible text (plain pages).
"""
import math
import os
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
os.makedirs(ART, exist_ok=True)
SS = 3
CLEAR = (0, 0, 0, 0)

SAND, SAND_D = (246, 231, 193, 255), (226, 206, 160, 255)
SKY, SKY_D = (214, 236, 248, 255), (186, 216, 236, 255)
NIGHT = (43, 58, 103, 255)
GOLD, GOLD_L, GOLD_D = (232, 179, 58, 255), (244, 206, 112, 255), (196, 146, 40, 255)
GRASS, GRASS_D = (168, 216, 138, 255), (132, 186, 104, 255)
WOOD, WOOD_L, WOOD_D = (176, 122, 74, 255), (202, 150, 100, 255), (140, 94, 56, 255)
STONE, STONE_L, STONE_D = (154, 149, 140, 255), (186, 182, 174, 255), (122, 118, 110, 255)
WATER, WATER_L, WATER_D = (74, 127, 224, 255), (127, 166, 238, 255), (54, 100, 190, 255)
MOON = (246, 196, 69, 255)
WHITE, CREAM = (255, 255, 255, 255), (250, 246, 236, 255)
RED, RED_D = (214, 96, 80, 255), (176, 70, 58, 255)


def make(name, w, h, draw):
    big = Image.new('RGBA', (w * SS, h * SS), CLEAR)
    draw(ImageDraw.Draw(big), SS)
    big.resize((w, h), Image.LANCZOS).save(os.path.join(ART, name + '.webp'), 'WEBP', quality=90)


def E(d, s, x0, y0, x1, y1, fill):
    d.ellipse([x0 * s, y0 * s, x1 * s, y1 * s], fill=fill)


def R(d, s, x0, y0, x1, y1, r, fill):
    d.rounded_rectangle([x0 * s, y0 * s, x1 * s, y1 * s], radius=r * s, fill=fill)


def P(d, s, pts, fill):
    d.polygon([(x * s, y * s) for x, y in pts], fill=fill)


def L(d, s, pts, w, fill):
    d.line([(x * s, y * s) for x, y in pts], fill=fill, width=int(w * s), joint='curve')


def star8(d, s, cx, cy, r, fill):
    """An eight-point star: two squares, one turned 45 degrees"""
    for a0 in (0, 45):
        P(d, s, [(cx + r * math.cos(math.radians(a0 + 90 * k)), cy + r * math.sin(math.radians(a0 + 90 * k))) for k in range(4)], fill)


def arch(d, s, x0, y0, x1, y1, fill):
    """A pointed-round arch: a rectangle with a half-ellipse top"""
    w = x1 - x0
    E(d, s, x0, y0, x1, y0 + w, fill)
    R(d, s, x0, y0 + w / 2, x1, y1, 0, fill)


def tile(d, s, bg, bg_d):
    """The soft background tile of a card front, a darker step along the bottom-left"""
    R(d, s, 0, 0, 512, 512, 70, bg_d)
    R(d, s, 10, 0, 512, 500, 66, bg)


def shadow(d, s, cx, y, w):
    E(d, s, cx - w / 2 - 14, y - 14, cx + w / 2 - 14, y + 14, (0, 0, 0, 40))


# ---- the card back: eight-point stars on water blue, gold centres, a light frame
def card_back(d, s):
    R(d, s, 0, 0, 600, 800, 60, WATER)
    step = 100
    for row in range(-1, 10):
        for col in range(-1, 8):
            cx = col * step + (50 if row % 2 else 0)
            cy = row * step
            star8(d, s, cx, cy, 34, WATER_L)
            E(d, s, cx - 9, cy - 9, cx + 9, cy + 9, GOLD)
    # The frame: a light band inset from the edge, the pattern seen through its middle
    frame = Image.new('RGBA', (600 * s, 800 * s), CLEAR)
    f = ImageDraw.Draw(frame)
    f.rounded_rectangle([0, 0, 600 * s, 800 * s], radius=60 * s, fill=CREAM)
    f.rounded_rectangle([34 * s, 34 * s, 566 * s, 766 * s], radius=36 * s, fill=CLEAR)
    d._image.alpha_composite(frame)
    R(d, s, 46, 46, 554, 56, 5, GOLD_L)
    R(d, s, 46, 744, 554, 754, 5, GOLD_L)
    star8(d, s, 300, 400, 70, GOLD)
    star8(d, s, 300, 400, 44, GOLD_L)
    # Nothing outside the card's rounded corners (the pattern runs past them)
    img = d._image
    mask = Image.new('L', img.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, img.size[0] - 1, img.size[1] - 1], radius=60 * s, fill=255)
    alpha = img.getchannel('A')
    img.putalpha(Image.composite(alpha, mask, mask))


make('card_back_masjid', 600, 800, card_back)


# ---- the card fronts
def lantern(d, s):
    tile(d, s, SKY, SKY_D)
    shadow(d, s, 256, 448, 150)
    L(d, s, [(256, 40), (256, 92)], 10, STONE_D)                        # the hanging ring's chain
    E(d, s, 236, 30, 276, 70, CLEAR)
    d.ellipse([234 * s, 26 * s, 278 * s, 70 * s], outline=GOLD_D, width=10 * s)
    P(d, s, [(196, 150), (316, 150), (286, 92), (226, 92)], GOLD_D)        # the cap
    P(d, s, [(256, 150), (316, 150), (286, 92), (256, 92)], GOLD)
    P(d, s, [(176, 160), (336, 160), (306, 380), (206, 380)], GOLD_D)      # the body
    P(d, s, [(256, 160), (336, 160), (306, 380), (256, 380)], GOLD)
    P(d, s, [(206, 186), (306, 186), (288, 352), (224, 352)], (255, 236, 170, 255))  # the lit glass
    E(d, s, 236, 236, 276, 300, (255, 250, 220, 255))                     # the flame's glow
    R(d, s, 196, 380, 316, 418, 14, GOLD_D)                               # the base
    R(d, s, 256, 380, 316, 418, 14, GOLD)


def prayer_mat(d, s):
    tile(d, s, SAND, SAND_D)
    shadow(d, s, 256, 440, 300)
    R(d, s, 106, 70, 406, 440, 26, RED_D)
    R(d, s, 118, 70, 406, 428, 24, RED)
    arch(d, s, 176, 120, 336, 300, (238, 150, 120, 255))                  # the arch towards the qibla
    arch(d, s, 196, 150, 316, 290, RED_D)
    R(d, s, 146, 330, 366, 390, 14, (238, 150, 120, 255))                 # a band of pattern
    for x in range(170, 360, 40):
        star8(d, s, x, 360, 12, GOLD_L)
    for x in range(118, 406, 22):                                         # the fringe
        L(d, s, [(x, 440), (x, 470)], 6, CREAM)


def tasbih(d, s):
    tile(d, s, SKY, SKY_D)
    shadow(d, s, 256, 440, 260)
    cx, cy, r = 256, 230, 150
    for k in range(33):
        a = math.radians(-90 + 360 * k / 33)
        x, y = cx + r * math.cos(a), cy + r * math.sin(a) * 0.86
        E(d, s, x - 15, y - 15, x + 15, y + 15, WOOD_D)
        E(d, s, x - 13, y - 15, x + 15, y + 11, WOOD_L)
    E(d, s, 236, 360, 276, 400, GOLD_D)                                   # the bead where it closes
    E(d, s, 238, 360, 276, 396, GOLD)
    P(d, s, [(246, 398), (266, 398), (290, 470), (222, 470)], GOLD_D)     # the tassel
    P(d, s, [(256, 398), (266, 398), (290, 470), (256, 470)], GOLD)


def quran_stand(d, s):
    tile(d, s, SAND, SAND_D)
    shadow(d, s, 256, 450, 260)
    # The rehal: two crossed wooden boards (an X from the side)
    P(d, s, [(130, 440), (170, 440), (382, 230), (342, 230)], WOOD_D)
    P(d, s, [(342, 440), (382, 440), (170, 230), (130, 230)], WOOD)
    # The open Quran resting in the V: green covers, plain pages (no text)
    P(d, s, [(96, 214), (256, 266), (256, 300), (90, 246)], GRASS_D)
    P(d, s, [(416, 214), (256, 266), (256, 300), (422, 246)], GRASS)
    P(d, s, [(110, 196), (256, 246), (256, 272), (104, 224)], CREAM)
    P(d, s, [(402, 196), (256, 246), (256, 272), (408, 224)], WHITE)
    L(d, s, [(256, 246), (256, 300)], 6, GRASS_D)


def minaret(d, s):
    tile(d, s, SKY, SKY_D)
    shadow(d, s, 256, 476, 140)
    R(d, s, 206, 170, 306, 476, 10, STONE_D)                              # the tower
    R(d, s, 256, 170, 306, 476, 10, STONE_L)
    R(d, s, 180, 250, 332, 276, 10, STONE_D)                              # the balcony
    R(d, s, 256, 250, 332, 276, 10, STONE_L)
    for y in (320, 400):                                                  # small arched windows
        arch(d, s, 240, y, 272, y + 44, NIGHT)
    P(d, s, [(206, 170), (306, 170), (256, 70)], GRASS_D)                 # the cone roof
    P(d, s, [(256, 170), (306, 170), (256, 70)], GRASS)
    E(d, s, 238, 30, 274, 66, MOON)                                       # the crescent on top
    E(d, s, 252, 24, 284, 58, SKY)


def dome(d, s):
    tile(d, s, SKY, SKY_D)
    shadow(d, s, 256, 450, 320)
    R(d, s, 96, 300, 416, 450, 12, SAND_D)                                # the building under it
    R(d, s, 256, 300, 416, 450, 12, SAND)
    for x in (140, 226, 312):
        arch(d, s, x, 340, x + 50, 420, WOOD_D)
    E(d, s, 116, 150, 396, 400, GRASS_D)                                  # the dome
    E(d, s, 256, 150, 396, 400, GRASS)
    R(d, s, 96, 290, 416, 312, 8, SAND_D)
    L(d, s, [(256, 150), (256, 100)], 8, GOLD_D)                          # the finial and crescent
    E(d, s, 238, 54, 274, 90, MOON)
    E(d, s, 252, 48, 284, 82, SKY)


def mihrab(d, s):
    tile(d, s, SAND, SAND_D)
    R(d, s, 60, 60, 452, 470, 20, STONE)                                  # the qibla wall
    R(d, s, 256, 60, 452, 470, 20, STONE_L)
    arch(d, s, 146, 110, 366, 470, GOLD_D)                                # the niche's frame
    arch(d, s, 166, 134, 346, 470, (120, 100, 140, 255))                  # the niche, set back
    arch(d, s, 186, 156, 326, 470, (98, 80, 120, 255))
    for x in (176, 336):                                                  # small pillars at its sides
        R(d, s, x - 10, 300, x + 10, 470, 8, GOLD)
    star8(d, s, 256, 220, 26, GOLD_L)


def minbar(d, s):
    tile(d, s, SAND, SAND_D)
    shadow(d, s, 256, 466, 320)
    # Steps rising to the left, a little seat with a domed canopy at the top
    for k in range(5):
        x0 = 120 + k * 50
        R(d, s, x0, 466 - (5 - k) * 50, 416, 466, 8, WOOD_D if k % 2 else WOOD)
    R(d, s, 96, 120, 176, 466, 10, WOOD_D)                                # the seat's tower
    R(d, s, 136, 120, 176, 466, 10, WOOD_L)
    E(d, s, 86, 70, 186, 160, GRASS_D)                                    # the canopy
    E(d, s, 136, 70, 186, 160, GRASS)
    R(d, s, 380, 300, 410, 466, 8, WOOD_D)                                # the door posts at the bottom
    arch(d, s, 356, 280, 436, 320, GOLD)


def wudu(d, s):
    tile(d, s, SKY, SKY_D)
    R(d, s, 60, 330, 452, 470, 20, STONE_D)                               # the basin
    R(d, s, 70, 330, 452, 456, 18, STONE_L)
    R(d, s, 90, 350, 432, 400, 14, WATER_L)
    R(d, s, 60, 90, 452, 130, 12, STONE)                                  # the pipe along the wall
    for x in (136, 256, 376):
        R(d, s, x - 14, 130, x + 14, 200, 8, STONE_D)                     # each tap
        R(d, s, x - 34, 186, x + 14, 214, 10, STONE_D)
        R(d, s, x - 6, 120, x + 6, 150, 4, GOLD)
        for k, y in enumerate((240, 280, 320)):                           # falling water
            E(d, s, x - 34 + 4 - 9, y - 12 + k * 4, x - 34 + 4 + 9, y + 12 + k * 4, WATER)


def shoe_rack(d, s):
    tile(d, s, SAND, SAND_D)
    shadow(d, s, 256, 470, 360)
    R(d, s, 76, 100, 436, 470, 14, WOOD_D)                                # the rack
    R(d, s, 96, 100, 436, 470, 14, WOOD)
    for y in (210, 330):
        R(d, s, 76, y, 436, y + 18, 6, WOOD_D)
    shoes = [(140, 196, WATER), (230, 196, RED), (330, 196, GRASS_D), (150, 316, NIGHT), (260, 316, GOLD_D), (350, 316, WATER_L), (190, 450, RED_D), (310, 450, WOOD_D)]
    for x, y, c in shoes:                                                 # pairs of shoes, toes out
        for dx in (-24, 6):
            E(d, s, x + dx, y - 30, x + dx + 34, y, c)


for name, fn in [('card_lantern', lantern), ('card_prayer_mat', prayer_mat), ('card_tasbih', tasbih),
                 ('card_quran_stand', quran_stand), ('card_minaret', minaret), ('card_dome', dome),
                 ('card_mihrab', mihrab), ('card_minbar', minbar), ('card_wudu', wudu), ('card_shoe_rack', shoe_rack)]:
    make(name, 512, 512, fn)
