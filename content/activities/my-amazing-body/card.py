# Draws My amazing body's hub card, 300 x 200, as the same shapes in an SVG (iOS) and an Android vector drawable.
#
#   /usr/bin/python3 card.py   (writes card.svg and card.xml here; copy them into the apps as activity_wonder_body)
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


# A soft pink room, a cheerful child in a light-blue shirt with a round friendly x-ray bubble on the chest showing a
# cartoon heart, and sparkles round. The child's face is simple: dot eyes, a small smile, rosy cheeks (faces are
# allowed for the explorer).
rect(0, 0, 300, 200, '#FCE9EC')
rect(0, 150, 300, 50, '#F6D3DA')
for x, y, r in ((40, 40, 6), (262, 36, 7), (52, 128, 5), (250, 120, 6), (90, 24, 4), (214, 70, 4)):
    sparkle(x, y, r, '#F2B84B')
# Body: shirt and trousers, hands, head with a white kufi
rect(122, 148, 22, 40, '#5C7FB0')
rect(156, 148, 22, 40, '#5C7FB0')
poly([(112, 92), (188, 92), (196, 156), (104, 156)], '#9CC6EA')
line((112, 98), (92, 140), 16, '#9CC6EA')
line((188, 98), (208, 140), 16, '#9CC6EA')
circle(90, 144, 8, '#E9B98F')
circle(210, 144, 8, '#E9B98F')
circle(150, 62, 30, '#E9B98F')
poly([(150 + 27 * math.cos(math.radians(a)), 48 + 20 * math.sin(math.radians(a))) for a in range(180, 361, 10)], '#FFFFFF')
circle(138, 62, 3.2, '#2B2B33')
circle(162, 62, 3.2, '#2B2B33')
circle(130, 72, 5, '#F2A0A8', 0.6)
circle(170, 72, 5, '#F2A0A8', 0.6)
poly([(142, 76), (158, 76), (150, 82)], '#C0505E')
# The x-ray bubble on the chest with a cartoon heart
circle(150, 118, 24, '#2E4A78')
circle(150, 118, 24, '#9FD3F7', 0.25)
circle(144, 114, 7, '#F25C6E')
circle(156, 114, 7, '#F25C6E')
poly([(137.5, 116), (162.5, 116), (150, 130)], '#F25C6E')
circle(150, 118, 30, '#FFFFFF', 0.25)

svg = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 200">']
xml = ['<vector xmlns:android="http://schemas.android.com/apk/res/android"', '    android:width="300dp"', '    android:height="200dp"',
       '    android:viewportWidth="300"', '    android:viewportHeight="200">']
for d, fill, alpha in shapes:
    if alpha <= 0:
        continue
    svg.append(f'  <path d="{d}" fill="{fill}"' + (f' fill-opacity="{alpha}"' if alpha < 1 else '') + '/>')
    xml.append(f'    <path android:fillColor="{fill}"' + (f' android:fillAlpha="{alpha}"' if alpha < 1 else '') + f' android:pathData="{d}" />')
svg.append('</svg>')
xml.append('</vector>')
open(os.path.join(HERE, 'card.svg'), 'w').write('\n'.join(svg) + '\n')
open(os.path.join(HERE, 'card.xml'), 'w').write('\n'.join(xml) + '\n')
print('wrote card.svg and card.xml')
