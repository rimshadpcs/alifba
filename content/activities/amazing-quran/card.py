# Draws Amazing Quran's hub card, 300 x 200, as the same shapes in an SVG (iOS, and the hosted copy older builds show)
# and an Android vector drawable. The treasure room's Mushaf on its rehal in a lit niche, with gems round it. No
# lettering.
#
#   /usr/bin/python3 card.py   (writes card.svg and card.xml here; copy them into the apps as activity_wonder_quran)
import math
import os

HERE = os.path.dirname(os.path.abspath(__file__))
shapes = []


def rect(x, y, w, h, fill, r=0, alpha=1.0):
    shapes.append(('path', rounded(x, y, w, h, r), fill, alpha))


def rounded(x, y, w, h, r):
    if r <= 0:
        return f'M{x} {y} H{x + w} V{y + h} H{x} Z'
    return (f'M{x + r} {y} H{x + w - r} A{r} {r} 0 0 1 {x + w} {y + r} V{y + h - r} A{r} {r} 0 0 1 {x + w - r} {y + h} '
            f'H{x + r} A{r} {r} 0 0 1 {x} {y + h - r} V{y + r} A{r} {r} 0 0 1 {x + r} {y} Z')


def circle(cx, cy, r, fill, alpha=1.0):
    shapes.append(('path', f'M{cx - r} {cy} a{r} {r} 0 1 0 {2 * r} 0 a{r} {r} 0 1 0 {-2 * r} 0 Z', fill, alpha))


def poly(pts, fill, alpha=1.0):
    shapes.append(('path', 'M' + ' L'.join(f'{x:.1f} {y:.1f}' for x, y in pts) + ' Z', fill, alpha))


def gem(cx, cy, r, body, light):
    circle(cx, cy, r * 1.5, light, 0.35)
    poly([(cx, cy - r), (cx + r * 0.75, cy - r * 0.25), (cx, cy + r * 1.1), (cx - r * 0.75, cy - r * 0.25)], body)
    poly([(cx, cy - r), (cx + r * 0.35, cy - r * 0.25), (cx, cy + r * 1.1), (cx - r * 0.35, cy - r * 0.25)], light)


rect(0, 0, 300, 200, '#F6EAD6')
rect(0, 150, 300, 50, '#CD9E6C')
poly([(105, 150), (105, 70), (120, 48), (150, 36), (180, 48), (195, 70), (195, 150)], '#ECD6B6')
circle(150, 100, 52, '#FFE9A8', 0.45)
rect(110, 118, 80, 8, '#B07A50', 2)
rect(118, 126, 6, 30, '#82563A')
rect(176, 126, 6, 30, '#82563A')
poly([(120, 118), (150, 92), (154, 96), (128, 118)], '#D6A674')
poly([(180, 118), (150, 92), (146, 96), (172, 118)], '#D6A674')
poly([(118, 98), (150, 84), (182, 98), (150, 114)], '#2E7D60')
poly([(124, 98), (150, 88), (176, 98), (150, 110)], '#1E5C46')
poly([(118, 98), (150, 114), (150, 120), (118, 104)], '#F0E6D2')
poly([(182, 98), (150, 114), (150, 120), (182, 104)], '#E1D6C0')
circle(150, 98, 5, '#F2C744')
for x, y, r, body, light in ((52, 58, 11, '#78D6E6', '#D2F6FC'), (248, 52, 11, '#F2C744', '#FFEEAA'), (70, 128, 9, '#F2C744', '#FFEEAA'),
                             (236, 124, 10, '#78D6E6', '#D2F6FC'), (150, 22, 8, '#78D6E6', '#D2F6FC'), (32, 168, 8, '#78D6E6', '#D2F6FC'),
                             (272, 170, 8, '#F2C744', '#FFEEAA')):
    gem(x, y, r, body, light)
for x, y in ((92, 40), (212, 32), (262, 92), (40, 100)):
    poly([(x, y - 5), (x + 1.5, y - 1.5), (x + 5, y), (x + 1.5, y + 1.5), (x, y + 5), (x - 1.5, y + 1.5), (x - 5, y), (x - 1.5, y - 1.5)], '#FFFFFF')

svg = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 200">']
xml = ['<vector xmlns:android="http://schemas.android.com/apk/res/android"', '    android:width="300dp"', '    android:height="200dp"',
       '    android:viewportWidth="300"', '    android:viewportHeight="200">']
for _, d, fill, alpha in shapes:
    svg.append(f'  <path d="{d}" fill="{fill}"' + (f' fill-opacity="{alpha}"' if alpha < 1 else '') + '/>')
    xml.append(f'    <path android:fillColor="{fill}"' + (f' android:fillAlpha="{alpha}"' if alpha < 1 else '') + f' android:pathData="{d}" />')
svg.append('</svg>')
xml.append('</vector>')
open(os.path.join(HERE, 'card.svg'), 'w').write('\n'.join(svg) + '\n')
open(os.path.join(HERE, 'card.xml'), 'w').write('\n'.join(xml) + '\n')
print('wrote card.svg and card.xml')
