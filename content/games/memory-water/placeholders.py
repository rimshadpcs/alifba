"""Placeholder pictures for Memory: Wonders of water, until the real art arrives.

Run with /usr/bin/python3 (it has Pillow) and node on the PATH. Writes art/*.webp, in the house style
(docs/activities-style-guide.md section 2): flat fills, no outlines, no text, no people, faces or hands. No prophet is
ever drawn.

Every card front is a Wonders of water sticker as it is (content/activities/wonders-of-water/sprites/sticker_*.svg,
already on its own rounded tile, drawn to PNG by ../render_svg.mjs): water gives life (flowers), the ships, Nuh's ark,
the sea that split, fresh fish, pearls and coral, the two seas, Yunus's whale, waves upon waves (a deep-sea fish) and
the sea as ink. Blessed rain and the twelve springs are left out: their stickers show the moment before the water
comes (a cloud, a bare rock), which doesn't read on a card.
- card_back_water (600 x 800, 3:4, cropped to fill each card): soft sea blue with rows of small waves and a water drop
  (water_drop.svg, not a card front) in a gold ring in the middle, the whole back clipped to its rounded corners.
- card_<wonder> (512 x 512).
"""
import os
import subprocess
import tempfile
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
WATER = os.path.join(HERE, '../../activities/wonders-of-water/sprites')
RENDER = os.path.join(HERE, '../render_svg.mjs')
os.makedirs(ART, exist_ok=True)
SS = 3
CLEAR = (0, 0, 0, 0)
SEA, SEA_L, WAVE = (204, 228, 246, 255), (226, 240, 251, 255), (150, 196, 232, 255)
GOLD, GOLD_L = (232, 179, 58, 255), (244, 206, 112, 255)

# card name: the wonder's sticker
WONDERS = {
    'water_life': 'sticker_water_life', 'ships': 'sticker_ships',
    'ark': 'sticker_ark_judi', 'sea_split': 'sticker_sea_split', 'fish': 'sticker_fish', 'pearls': 'sticker_pearls',
    'two_seas': 'sticker_two_seas', 'whale': 'sticker_whale_water', 'deep': 'sticker_deep', 'sea_ink': 'sticker_sea_ink',
}


def drawings(stickers, width):
    """The stickers' SVGs as Pillow images, by sticker name"""
    tmp = tempfile.mkdtemp()
    args = []
    for s in stickers:
        args += [os.path.join(WATER, f'{s}.svg'), os.path.join(tmp, f'{s}.png')]
    subprocess.run(['node', RENDER, str(width), *args], check=True)
    return {s: Image.open(os.path.join(tmp, f'{s}.png')).convert('RGBA') for s in stickers}


def rounded(img, r):
    """img clipped to rounded corners of radius r (so nothing spills past the card's corners)"""
    mask = Image.new('L', (img.width * SS, img.height * SS), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, mask.width - 1, mask.height - 1], radius=r * SS, fill=255)
    out = Image.new('RGBA', img.size, CLEAR)
    out.paste(img, (0, 0), mask.resize(img.size, Image.LANCZOS))
    return out


def save(img, name):
    img.save(os.path.join(ART, name + '.webp'), 'WEBP', quality=90)


pics = drawings(list(WONDERS.values()) + ['water_drop'], 1024)

# ---- the card fronts: each sticker as it is
for name, sticker in WONDERS.items():
    save(pics[sticker].resize((512, 512), Image.LANCZOS), f'card_{name}')

# ---- the card back: rows of small waves on sea blue, a water drop in a gold ring in the middle
W, H = 600, 800
big = Image.new('RGBA', (W * SS, H * SS), SEA)
d = ImageDraw.Draw(big)
for row in range(-1, 14):
    for col in range(-1, 9):
        x = (col * 80 + (40 if row % 2 else 0)) * SS
        y = (row * 60 + 20) * SS
        d.arc([x, y, x + 40 * SS, y + 30 * SS], 200, 340, fill=WAVE, width=6 * SS)
        d.arc([x + 40 * SS, y, x + 80 * SS, y + 30 * SS], 200, 340, fill=SEA_L, width=4 * SS)
cx, cy, r = W / 2, H / 2, 150
d.ellipse([(cx - r - 14) * SS, (cy - r - 14) * SS, (cx + r + 14) * SS, (cy + r + 14) * SS], fill=GOLD)
d.ellipse([(cx - r - 4) * SS, (cy - r - 4) * SS, (cx + r + 4) * SS, (cy + r + 4) * SS], fill=GOLD_L)
d.ellipse([(cx - r) * SS, (cy - r) * SS, (cx + r) * SS, (cy + r) * SS], fill=SEA_L)
drop = pics['water_drop'].resize((240 * SS, 240 * SS), Image.LANCZOS)
big.alpha_composite(drop, (int((cx - 120) * SS), int((cy - 120) * SS)))
save(rounded(big.resize((W, H), Image.LANCZOS), 60), 'card_back_water')
print('wrote', len(WONDERS) + 1, 'pictures to', ART)
