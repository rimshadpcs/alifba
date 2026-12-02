"""Placeholder pictures for Memory: Quran zoo, until the real art arrives.

Run with /usr/bin/python3 (it has Pillow) and node on the PATH. Writes art/*.webp, in the house style
(docs/activities-style-guide.md section 2): flat fills, no outlines, no text, no people, faces or hands.

Every card front is the Quran zoo's own animal drawing (content/activities/quran-zoo/sprites/zoo_<animal>.svg, drawn
to PNG by ../render_svg.mjs) on a soft meadow tile: the camel, elephant, horse, cow, sheep, bee, ant, spider, hoopoe
and dog.
- card_back_zoo (600 x 800, 3:4, cropped to fill each card): soft green with rows of small leaves and a palm tree
  (cover_palm.svg, not a card front) in a gold ring in the middle, the whole back clipped to its rounded corners.
- card_<animal> (512 x 512).
"""
import os
import subprocess
import tempfile
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
ZOO = os.path.join(HERE, '../../activities/quran-zoo/sprites')
RENDER = os.path.join(HERE, '../render_svg.mjs')
os.makedirs(ART, exist_ok=True)
SS = 3
CLEAR = (0, 0, 0, 0)
MEADOW, MEADOW_D, MEADOW_L = (222, 240, 204, 255), (196, 224, 172, 255), (236, 247, 226, 255)
LEAF = (168, 216, 138, 255)
GOLD, GOLD_L = (232, 179, 58, 255), (244, 206, 112, 255)
CREAM = (250, 246, 236, 255)

ANIMALS = ['camel', 'elephant', 'horse', 'cow', 'sheep', 'bee', 'ant', 'spider', 'hoopoe', 'dog']


def drawings(names, width, prefix='zoo_'):
    """The zoo's SVG drawings as Pillow images, by name"""
    tmp = tempfile.mkdtemp()
    args = []
    for n in names:
        args += [os.path.join(ZOO, f'{prefix}{n}.svg'), os.path.join(tmp, f'{n}.png')]
    subprocess.run(['node', RENDER, str(width), *args], check=True)
    return {n: Image.open(os.path.join(tmp, f'{n}.png')).convert('RGBA') for n in names}


def rounded(img, r):
    """img clipped to rounded corners of radius r (so nothing spills past the card's corners)"""
    mask = Image.new('L', (img.width * SS, img.height * SS), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, mask.width - 1, mask.height - 1], radius=r * SS, fill=255)
    out = Image.new('RGBA', img.size, CLEAR)
    out.paste(img, (0, 0), mask.resize(img.size, Image.LANCZOS))
    return out


def save(img, name):
    img.save(os.path.join(ART, name + '.webp'), 'WEBP', quality=90)


pics = drawings(ANIMALS, 1024)
palm = drawings(['palm'], 1024, prefix='cover_')['palm']

# ---- the card fronts: a meadow tile with a soft lower edge, the animal on it
for n in ANIMALS:
    big = Image.new('RGBA', (512 * SS, 512 * SS), CLEAR)
    d = ImageDraw.Draw(big)
    d.rounded_rectangle([0, 0, 512 * SS, 512 * SS], radius=70 * SS, fill=MEADOW_D)
    d.rounded_rectangle([10 * SS, 0, 512 * SS, 500 * SS], radius=66 * SS, fill=MEADOW)
    animal = pics[n].resize((440 * SS, 440 * SS), Image.LANCZOS)
    big.alpha_composite(animal, (36 * SS, 30 * SS))
    save(big.resize((512, 512), Image.LANCZOS), f'card_{n}')

# ---- the card back: rows of small leaves on green, a palm tree in a gold ring in the middle
W, H = 600, 800
big = Image.new('RGBA', (W * SS, H * SS), MEADOW)
d = ImageDraw.Draw(big)
for row in range(-1, 11):
    for col in range(-1, 9):
        x = (col * 80 + (40 if row % 2 else 0)) * SS
        y = (row * 80 + 30) * SS
        d.ellipse([x, y, x + 26 * SS, y + 44 * SS], fill=LEAF)
        d.ellipse([x + 9 * SS, y + 10 * SS, x + 17 * SS, y + 40 * SS], fill=MEADOW_L)
cx, cy, r = W / 2, H / 2, 150
d.ellipse([(cx - r - 14) * SS, (cy - r - 14) * SS, (cx + r + 14) * SS, (cy + r + 14) * SS], fill=GOLD)
d.ellipse([(cx - r - 4) * SS, (cy - r - 4) * SS, (cx + r + 4) * SS, (cy + r + 4) * SS], fill=GOLD_L)
d.ellipse([(cx - r) * SS, (cy - r) * SS, (cx + r) * SS, (cy + r) * SS], fill=CREAM)
tree = palm.resize((270 * SS, 270 * SS), Image.LANCZOS)
big.alpha_composite(tree, (int((cx - 135) * SS), int((cy - 140) * SS)))
save(rounded(big.resize((W, H), Image.LANCZOS), 60), 'card_back_zoo')
print('wrote', len(ANIMALS) + 1, 'pictures to', ART)
