"""Cuts the Moon back to its own black outline (no white sticker edge, no background) and gives it a pencil to hold.

python3 build.py <mascot-moon.png> <out folder>   (needs pillow, numpy, scipy)
Writes write_mascot_moon.png and write_moon_pencil.png.
"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage as nd

src, out = sys.argv[1], sys.argv[2]
PAD = 12
im = Image.open(src).convert("RGBA")
big = Image.new("RGBA", (im.width + 2 * PAD, im.height + 2 * PAD))
big.paste(im, (PAD, PAD))
a = np.array(big).astype(float)
rgb, al = a[..., :3], a[..., 3] / 255
rgb = rgb * al[..., None] + 255 * (1 - al[..., None])          # on white, so the white edge and the outside are one
lum, spread = rgb.mean(2), rgb.max(2) - rgb.min(2)
light = (lum > 128) & (spread < 60)
lab, _ = nd.label(light)
outside = lab == lab[0, 0]
for i in range(1, lab.max() + 1):                              # the gaps under the arm and between the legs
    part = lab == i
    if i != lab[0, 0] and part.sum() > 30 and (al[part] < .5).any(): outside |= part
solid = ~outside
L, c = nd.label(solid)
solid = L == 1 + int(np.argmax(nd.sum(solid, L, range(1, c + 1))))   # drops the stray hairlines
solid = nd.binary_opening(solid, iterations=2)
# Smooth edge: the outline is black, so every edge pixel is black with a soft alpha
near = nd.distance_transform_edt(solid) < 3
rgb[near | ~solid] = np.minimum(rgb[near | ~solid], 12)
S = 4
up = Image.fromarray((solid * 255).astype("uint8")).resize((big.width * S, big.height * S), Image.BICUBIC)
soft = nd.gaussian_filter(np.array(up).astype(float) / 255, 1.3 * S)
soft = Image.fromarray((np.clip((soft - .5) * 6 + .5, 0, 1) * 255).astype("uint8")).resize(big.size, Image.LANCZOS)
moon = Image.fromarray(np.dstack([rgb, np.array(soft)]).clip(0, 255).astype("uint8"))


def pencil(size, centre, length, width, angle):
    """Same thick black outline as the Moon; angle 0 points right"""
    S = 4
    c = Image.new("RGBA", (size[0] * S, size[1] * S))
    d = ImageDraw.Draw(c)
    ca, sa = math.cos(math.radians(angle)), math.sin(math.radians(angle))
    L, W = length / 2, width / 2
    def q(pts): return [((centre[0] + x * ca - y * sa) * S, (centre[1] + x * sa + y * ca) * S) for x, y in pts]
    tip = L - width * 1.15
    shape = q([(-L, -W), (tip, -W), (L, 0), (tip, W), (-L, W)])
    d.polygon(q([(-L, -W), (-L + width * .55, -W), (-L + width * .55, W), (-L, W)]), fill="#F79DB4")
    d.polygon(q([(-L + width * .55, -W), (-L + width * .85, -W), (-L + width * .85, W), (-L + width * .55, W)]), fill="#D5DAE6")
    d.polygon(q([(-L + width * .85, -W), (tip, -W), (tip, W), (-L + width * .85, W)]), fill="#E8564A")
    d.polygon(q([(-L + width * .85, W * .25), (tip, W * .25), (tip, W), (-L + width * .85, W)]), fill="#C63F36")
    d.polygon(q([(tip, -W), (L, 0), (tip, W)]), fill="#FBE3BC")
    f = .62
    d.polygon(q([(tip + (L - tip) * f, -W * (1 - f)), (L, 0), (tip + (L - tip) * f, W * (1 - f))]), fill="#0C0C0C")
    w = 9 * S
    for p, r in zip(shape, shape[1:] + shape[:1]): d.line([p, r], fill="#0C0C0C", width=w)
    for x, y in shape: d.ellipse([x - w / 2, y - w / 2, x + w / 2, y + w / 2], fill="#0C0C0C")
    return c.resize(size, Image.LANCZOS)


moon.crop(moon.getbbox()).save(f"{out}/write_mascot_moon.png")
wide = Image.new("RGBA", (moon.width + 40, moon.height))
wide.alpha_composite(pencil(wide.size, (272, 196), 250, 50, -62))
wide.alpha_composite(moon)
wide = wide.crop(wide.getbbox())
wide.save(f"{out}/write_moon_pencil.png")
print(moon.getbbox(), wide.size)
