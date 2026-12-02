"""Placeholder pictures for Memory: Hajj journey, until the real art arrives.

Run with /usr/bin/python3 (it has Pillow). Writes art/*.webp, in the house style (docs/activities-style-guide.md
section 2): flat fills, no outlines, no text, no people, faces or hands.

Every card front reuses the Hajj journey's sprites, drawn from the journey's own shapes (../journey_sprites.py reads
them from JourneySprites.kt), on a soft sand or sky tile: the Kaaba, the ihram cloths (izar and rida), the Zamzam cup,
Safa and Marwah (two rock hills), the Mina tents, Mount Arafat (Jabal al-Rahmah), the pebbles, the Jamarat (three
pillars), the sheep and the scissors.
- card_back_hajj (600 x 800, 3:4, cropped to fill each card): soft sand with gold arches in rows and a small Kaaba
  in a gold frame in the middle.
- card_<thing> (512 x 512).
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
SAND, SAND_D, SAND_L = (246, 231, 193, 255), (226, 206, 160, 255), (251, 242, 220, 255)
SKY, SKY_D = (214, 236, 248, 255), (186, 216, 236, 255)
GOLD, GOLD_L, GOLD_D = (232, 179, 58, 255), (244, 206, 112, 255), (196, 146, 40, 255)
CREAM = (250, 246, 236, 255)


def make(name, w, h, draw):
    big = Image.new('RGBA', (w * SS, h * SS), CLEAR)
    draw(ImageDraw.Draw(big))
    big.resize((w, h), Image.LANCZOS).save(os.path.join(ART, name + '.webp'), 'WEBP', quality=90)


def R(d, x0, y0, x1, y1, r, fill):
    d.rounded_rectangle([x0 * SS, y0 * SS, x1 * SS, y1 * SS], radius=r * SS, fill=fill)


def E(d, x0, y0, x1, y1, fill):
    d.ellipse([x0 * SS, y0 * SS, x1 * SS, y1 * SS], fill=fill)


def tile(d, bg, bg_d):
    R(d, 0, 0, 512, 512, 70, bg_d)
    R(d, 10, 0, 512, 500, 66, bg)


def shadow(d, cx, y, w):
    E(d, cx - w / 2 - 14, y - 14, cx + w / 2 - 14, y + 14, (0, 0, 0, 40))


def arch(d, x0, y0, x1, y1, fill):
    w = x1 - x0
    E(d, x0, y0, x1, y0 + w, fill)
    R(d, x0, y0 + w / 2, x1, y1, 0, fill)


# ---- the card back: rows of small gold arches on sand, a Kaaba in a gold frame in the middle
def card_back(d):
    R(d, 0, 0, 600, 800, 60, SAND)
    for row in range(-1, 9):
        for col in range(-1, 8):
            x = col * 90 + (45 if row % 2 else 0)
            y = row * 100 + 20
            arch(d, x, y, x + 56, y + 76, GOLD_L)
            arch(d, x + 10, y + 12, x + 46, y + 76, SAND_L)
    frame = Image.new('RGBA', (600 * SS, 800 * SS), CLEAR)
    f = ImageDraw.Draw(frame)
    f.rounded_rectangle([0, 0, 600 * SS, 800 * SS], radius=60 * SS, fill=CREAM)
    f.rounded_rectangle([34 * SS, 34 * SS, 566 * SS, 766 * SS], radius=36 * SS, fill=CLEAR)
    d._image.alpha_composite(frame)
    R(d, 46, 46, 554, 56, 5, GOLD)
    R(d, 46, 744, 554, 754, 5, GOLD)
    R(d, 190, 290, 410, 510, 40, GOLD)
    R(d, 202, 302, 398, 498, 32, SAND_L)
    draw_sprite(d, 'Kaaba', (220, 320, 380, 480), SS)
    img = d._image
    mask = Image.new('L', img.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, img.size[0] - 1, img.size[1] - 1], radius=60 * SS, fill=255)
    img.putalpha(Image.composite(img.getchannel('A'), mask, mask))


make('card_back_hajj', 600, 800, card_back)


# ---- the card fronts: the journey's sprites, big and centred
def single(sprite, bg=SAND, bg_d=SAND_D, box=(86, 76, 426, 416), floor=None):
    def f(d):
        tile(d, bg, bg_d)
        if floor:
            shadow(d, 256, floor, box[2] - box[0] - 60)
        draw_sprite(d, sprite, box, SS)
    return f


def ihram(d):
    tile(d, SKY, SKY_D)
    shadow(d, 256, 400, 300)
    draw_sprite(d, 'Rida', (120, 60, 440, 300), SS)
    draw_sprite(d, 'Cloth', (70, 170, 390, 450), SS)


def safa_marwah(d):
    tile(d, SKY, SKY_D)
    shadow(d, 256, 420, 360)
    R(d, 150, 384, 362, 408, 10, (226, 206, 160, 255))   # the path between them
    draw_sprite(d, 'RockHill', (40, 220, 230, 420), SS)
    draw_sprite(d, 'RockHill', (282, 190, 472, 420), SS)


def pebbles(d):
    tile(d, SAND, SAND_D)
    shadow(d, 256, 400, 300)
    for (x, y, s) in [(110, 250, 120), (230, 210, 130), (330, 270, 110), (170, 320, 100), (280, 330, 105), (380, 190, 80), (90, 180, 70)]:
        draw_sprite(d, 'Pebble', (x, y, x + s, y + s * 0.8), SS)


def jamarat(d):
    tile(d, SKY, SKY_D)
    shadow(d, 256, 452, 380)
    draw_sprite(d, 'Pillar', (66, 250, 156, 452), SS)
    draw_sprite(d, 'Pillar', (190, 170, 300, 452), SS)
    draw_sprite(d, 'Pillar', (334, 80, 464, 452), SS)


for name, fn in [
    ('card_kaaba', single('Kaaba', floor=446)),
    ('card_ihram', ihram),
    ('card_zamzam', single('ZamzamCup', SKY, SKY_D, (96, 86, 416, 406), floor=420)),
    ('card_safa_marwah', safa_marwah),
    ('card_mina_tents', single('Tents', SKY, SKY_D, (56, 80, 456, 440), floor=450)),
    ('card_arafat', single('JabalRahmah', SKY, SKY_D, (46, 60, 466, 470))),
    ('card_pebbles', pebbles),
    ('card_jamarat', jamarat),
    ('card_sheep', single('Sheep', (220, 238, 200, 255), (196, 220, 172, 255), (56, 66, 456, 466), floor=440)),
    ('card_scissors', single('Scissors', SAND, SAND_D, (96, 86, 416, 406))),
]:
    make(name, 512, 512, fn)
