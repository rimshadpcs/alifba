# Draws The night sky's hub card, 300 x 200, as the same shapes in an SVG (iOS) and an Android vector drawable: a
# night sky with the Plough pointing to the bright Pole Star, a crescent moon, and a small caravan of camels on the
# dunes below. No lettering, no faces.
#
#   /usr/bin/python3 card.py   (writes card.svg and card.xml here; copy them into the apps as activity_wonder_sky)
import math
import os

HERE = os.path.dirname(os.path.abspath(__file__))
shapes = []


def rect(x, y, w, h, fill, alpha=1.0):
    shapes.append((f'M{x} {y} H{x + w} V{y + h} H{x} Z', fill, alpha))


def circle(cx, cy, r, fill, alpha=1.0):
    shapes.append((f'M{cx - r} {cy} a{r} {r} 0 1 0 {2 * r} 0 a{r} {r} 0 1 0 {-2 * r} 0 Z', fill, alpha))


def poly(pts, fill, alpha=1.0):
    shapes.append(('M' + ' L'.join(f'{x:.1f} {y:.1f}' for x, y in pts) + ' Z', fill, alpha))


def line(a, b, w, fill, alpha=1.0):
    dx, dy = b[0] - a[0], b[1] - a[1]
    n = math.hypot(dx, dy) or 1
    px, py = -dy / n * w / 2, dx / n * w / 2
    poly([(a[0] + px, a[1] + py), (b[0] + px, b[1] + py), (b[0] - px, b[1] - py), (a[0] - px, a[1] - py)], fill, alpha)


def sparkle(x, y, r, fill, alpha=1.0):
    k = r * 0.3
    poly([(x, y - r), (x + k, y - k), (x + r, y), (x + k, y + k), (x, y + r), (x - k, y + k), (x - r, y), (x - k, y - k)], fill, alpha)


def crescent(cx, cy, r, ix, iy, ir, fill):
    """The circle (cx, cy, r) with the circle (ix, iy, ir) taken out of it, as one shape"""
    d = math.hypot(ix - cx, iy - cy)
    a = (r * r - ir * ir + d * d) / (2 * d)
    h = math.sqrt(max(r * r - a * a, 0))
    mx, my = cx + a * (ix - cx) / d, cy + a * (iy - cy) / d
    p1 = (mx + h * (iy - cy) / d, my - h * (ix - cx) / d)
    p2 = (mx - h * (iy - cy) / d, my + h * (ix - cx) / d)
    shapes.append((f'M{p1[0]:.2f} {p1[1]:.2f} A{r} {r} 0 1 0 {p2[0]:.2f} {p2[1]:.2f} A{ir} {ir} 0 0 1 {p1[0]:.2f} {p1[1]:.2f} Z', fill, 1.0))


def camel(x, y, s, fill):
    """A camel facing right, its feet at (x, y)"""
    circle(x, y - 13 * s, 9 * s, fill)
    circle(x - 2 * s, y - 19 * s, 5 * s, fill)
    line((x + 7 * s, y - 14 * s), (x + 13 * s, y - 24 * s), 3.5 * s, fill)
    circle(x + 14 * s, y - 25 * s, 3 * s, fill)
    for lx in (-6, -2, 4, 7):
        line((x + lx * s, y - 8 * s), (x + lx * s, y), 1.8 * s, fill)


# The sky, deep navy, a little lighter towards the horizon, and a faint band of the Milky Way
rect(0, 0, 300, 200, '#101B44')
rect(0, 90, 300, 60, '#1B2A5E', 0.35)
for cx, cy, r in ((30, 128, 16), (62, 112, 18), (96, 98, 16), (130, 86, 18), (166, 76, 16), (200, 66, 18), (236, 56, 16), (272, 46, 18)):
    circle(cx, cy, r, '#8E86D8', 0.05)
# Small stars
for x, y, r in ((22, 20, 2.2), (60, 48, 1.8), (98, 18, 2), (118, 60, 1.6), (190, 22, 1.8), (212, 84, 2), (275, 92, 1.8),
                (36, 82, 1.6), (160, 104, 1.6), (250, 120, 1.8), (80, 128, 1.4), (285, 18, 1.6)):
    sparkle(x, y, r * 2, '#FFFFFF', 0.85)
# The crescent moon
crescent(250, 44, 17, 258, 39, 15, '#F6E9BE')
# The Plough, its last two stars pointing up to the Pole Star
plough = [(42, 66), (64, 58), (84, 64), (102, 74), (108, 96), (136, 98), (138, 76)]
for a, b in zip(plough, plough[1:]):
    line(a, b, 1.6, '#F2C744', 0.55)
line(plough[3], plough[6], 1.6, '#F2C744', 0.55)
line((138, 76), (148, 38), 1.2, '#FFE7A3', 0.35)
for x, y in plough:
    circle(x, y, 5.5, '#F2C744', 0.25)
    sparkle(x, y, 5, '#FFD75A')
# The Pole Star, bright, with a glow
circle(150, 30, 20, '#FFE7A3', 0.25)
circle(150, 30, 10, '#FFF3C8', 0.4)
sparkle(150, 30, 13, '#FFFFFF')
# The dunes, and the caravan walking along the crest
circle(50, 290, 130, '#5E4E6E')
circle(250, 300, 140, '#6E5C78')
circle(150, 330, 160, '#7E6A82')
for x in (138, 166, 194):
    camel(x, 171, 1.0, '#2C2236')
# A tiny guide walking ahead, faceless
poly([(212, 171), (216, 157), (220, 171)], '#2C2236')
circle(216, 154, 3, '#2C2236')

svg = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 200">']
xml = ['<vector xmlns:android="http://schemas.android.com/apk/res/android"', '    android:width="300dp"', '    android:height="200dp"',
       '    android:viewportWidth="300"', '    android:viewportHeight="200">']
for d, fill, alpha in shapes:
    svg.append(f'  <path d="{d}" fill="{fill}"' + (f' fill-opacity="{alpha}"' if alpha < 1 else '') + '/>')
    xml.append(f'    <path android:fillColor="{fill}"' + (f' android:fillAlpha="{alpha}"' if alpha < 1 else '') + f' android:pathData="{d}" />')
svg.append('</svg>')
xml.append('</vector>')
open(os.path.join(HERE, 'card.svg'), 'w').write('\n'.join(svg) + '\n')
open(os.path.join(HERE, 'card.xml'), 'w').write('\n'.join(xml) + '\n')
print('wrote card.svg and card.xml')
