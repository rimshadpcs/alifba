# Masjid al-Qiblatayn: its two domes, a border of eight-pointed stars and urns of flowers. Drawn by draw.py.
# Every region id of the first drawing is kept, so a child's saved colours still land on the same things.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403


def qiblatayn():
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE); sunshine(p, 100, 104, 46)
    p.add('r-cloud-1', soft_cloud(440, 172, 250), WARM_CREAM); p.add('r-cloud-2', soft_cloud(1168, 190, 240, -1), WARM_CREAM)
    flying(p, 'r-dove-1', 784, 196, .78, WHITE, 1)
    for i, cx in ((1, 256), (2, 1344)):
        n = f'r-minaret-{i}'
        p.add(f'{n}-cap', smooth(full_dome(cx, 118, 64, 58), 2), LAVENDER); finial(p, cx, 58, .8)
        p.add(f'{n}-top', rect(cx - 26, 170, 52, 110), WARM_CREAM); p.add(f'{n}', rect(cx - 38, 320, 76, 420), WARM_CREAM)
        p.add(f'{n}-balcony-2', unary_union([rect(cx - 22, 116, 44, 40), collar(cx, 134, 46, 27, 48)]), MINT); collar_lines(p, f'{n}-balcony-2', cx, 134, 46, 48, 2)
        p.add(f'{n}-balcony-1', collar(cx, 274, 60, 38, 56), MINT); collar_lines(p, f'{n}-balcony-1', cx, 274, 60, 56)
        window(p, f'{n}-window', cx, 470, 44, 96, SKY_BLUE, n, 9)
        p.detail([(cx - 8, 250), (cx - 8, 212), (cx, 200), (cx + 8, 212), (cx + 8, 250), (cx - 8, 250)], inside=f'{n}-top'); p.detail([(cx - 38, 520), (cx + 38, 520)], inside=n); p.detail([(cx - 38, 536), (cx + 38, 536)], inside=n)
    for i, cx in ((1, 584), (2, 1016)):
        p.add(f'r-drum-{i}', rounded(cx - 106, 372, 212, 110, 4), MINT); p.detail([(cx - 104, 388), (cx + 104, 388)], inside=f'r-drum-{i}')
        for k in range(3): window(p, f'r-drum-{i}-arch-{k + 1}', cx + (k - 1) * 66, 462, 46, 62, WARM_CREAM)
        p.add(f'r-dome-{i}', smooth(full_dome(cx, 376, 248, 160), 2), LAVENDER); seams(p, f'r-dome-{i}', cx, 376, 248, 160, (-.72, -.36, 0, .36, .72)); finial(p, cx, 209, 1.0)
    p.add('r-masjid', rect(336, 490, 928, 250), WARM_CREAM); p.add('r-parapet', merlons(336, 1264, 484, 23, 24, 46), PEACH); p.detail([(336, 498), (1264, 498)], inside='r-parapet')
    for i, c in enumerate([436, 588, 1012, 1164], 1): window(p, f'r-window-{i}', c, 684, 90, 128, SKY_BLUE, 'r-masjid', 17, stones=True, bars=True)
    p.add('r-portal', smooth(rect(690, 446, 220, 294), 3), TURQUOISE); p.detail([(706, 740), (706, 464), (894, 464), (894, 740)], inside='r-portal')
    window(p, 'r-door', 800, 740, 140, 234, BROWN, 'r-portal', 13); p.detail([(800, 740), (800, 510)], inside='r-door')
    for sg in (-1, 1):
        for a, b in ((580, 636), (658, 722)): p.detail([(800 + sg * 17, a), (800 + sg * 50, a), (800 + sg * 50, b), (800 + sg * 17, b), (800 + sg * 17, a)], inside='r-door')
    p.add('r-plaza', box(0, 736, W, H), PEACH)
    # ---- a border of eight-pointed stars ----
    p.add('r-tile-band', rect(-5, 780, W + 10, 106).intersection(PAGE), WARM_CREAM)
    st = lambda c, r: unary_union([affinity.rotate(box(c - r * .7071, 833 - r * .7071, c + r * .7071, 833 + r * .7071), a) for a in (0, 45)])
    for k in range(12):
        c = 42 + k * 1600 / 12
        p.add(f'r-star-{k + 1}', st(c, 45), ROSE if k % 2 == 0 else SKY_BLUE); p.detail(list(st(c, 20).exterior.coords), inside=f'r-star-{k + 1}')
        d = c + 1600 / 24; p.add(f'r-diamond-{k + 1}', poly((d - 22, 833), (d, 796), (d + 22, 833), (d, 870)).intersection(PAGE), MINT)
    # ---- urns of flowers ----
    for i, (cx, col, lip, day) in enumerate([(96, SKY_BLUE, SUNFLOWER, WARM_CREAM), (1504, ORANGE, SUNFLOWER, LAVENDER)], 1):
        n = f'r-urn-{i}'; parts, mids = [], []
        for q in ((cx - 10, 632, cx - 92, 604, 19), (cx + 10, 632, cx + 92, 604, 19), (cx - 6, 620, cx - 58, 520, 17), (cx + 6, 620, cx + 58, 520, 17)): sh, m = leaf_shape(*q); parts.append(sh); mids.append(m)
        for x, y in ((cx - 48, 578), (cx + 48, 578), (cx, 530)): parts.append(LineString([(x, y), (cx, 640)]).buffer(6))
        p.add(f'{n}-stems', unary_union(parts).intersection(PAGE), LEAF_GREEN); [p.detail(m, inside=f'{n}-stems') for m in mids]
        side = bezier((cx + 42, 640), (cx + 40, 662), (cx + 86, 672), (cx + 82, 710)) + bezier((cx + 82, 710), (cx + 78, 748), (cx + 40, 756), (cx + 34, 776))[1:] + [(cx + 48, 790)]
        p.add(n, Polygon(side + [(2 * cx - x, y) for x, y in reversed(side)]).buffer(0), col)
        p.detail([(cx - 84 + k * 14, 700 if k % 2 else 724) for k in range(13)], inside=n); p.detail([(cx - 90, 684), (cx + 90, 684)], inside=n); p.detail([(cx - 90, 740), (cx + 90, 740)], inside=n)
        p.add(f'{n}-lip', smooth(poly((cx - 62, 618), (cx + 62, 618), (cx + 46, 660), (cx - 46, 660)), 4), lip)
        big_rose(p, f'{n}-rose-1', cx - 50, 572, .98, ROSE); big_rose(p, f'{n}-rose-2', cx + 50, 572, .98, BLUSH_PINK)
        ring = unary_union([ellipse(cx + 32 * math.cos(math.radians(a)), 516 + 32 * math.sin(math.radians(a)), 20, 12, rot=a) for a in range(0, 360, 40)])
        p.add(f'{n}-daisy-petals', smooth(ring, 1.5), day); p.add(f'{n}-daisy-middle', circle(cx, 516, 21), SUNFLOWER)
    return p
