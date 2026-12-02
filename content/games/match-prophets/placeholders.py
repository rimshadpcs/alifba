"""Placeholder picture for Prophets and their signs, until the real art arrives.

Run with /usr/bin/python3 (it has Pillow). Writes art/name_card_bg.webp: the name cards' soft background (600 x 240,
2.5:1, stretched to each card). Cream with a faint eight-point star pattern towards the right, so the name on the left
stays clear; no outline (the apps draw each card's coloured border from left.colour). Text only goes on top in the apps:
no prophet is ever shown. The signs are the Prophets' trail stickers, which the apps draw themselves.
"""
import math
import os
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
os.makedirs(ART, exist_ok=True)
SS = 3
W, H = 600, 240
CREAM = (255, 251, 240, 255)
SAND = (246, 231, 193, 255)
SAND_L = (250, 240, 214, 255)

big = Image.new('RGBA', (W * SS, H * SS), CREAM)
d = ImageDraw.Draw(big)


def star8(cx, cy, r, fill):
    for a0 in (0, 45):
        d.polygon([((cx + r * math.cos(math.radians(a0 + 90 * k))) * SS, (cy + r * math.sin(math.radians(a0 + 90 * k))) * SS) for k in range(4)], fill=fill)


# Faint stars, fading in towards the right edge
for row in range(-1, 5):
    for col in range(0, 9):
        cx = 330 + col * 60 + (30 if row % 2 else 0)
        cy = row * 60 + 30
        star8(cx, cy, 18, SAND_L if cx < 450 else SAND)
big.resize((W, H), Image.LANCZOS).save(os.path.join(ART, 'name_card_bg.webp'), 'WEBP', quality=90)
