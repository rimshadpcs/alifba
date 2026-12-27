# The Sheikh Zayed Grand Mosque at sunset, its dome lying in the pool. Drawn by draw.py.
# Every region id of the first drawing is kept, so a child's saved colours still land on the same things.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403


def sheikh_zayed():
    p = Page(); bands(p, (150, 306, 452), (LAVENDER, BLUSH_PINK, PEACH, BUTTER_YELLOW))
    p.add('r-sun', circle(1106, 238, 50), SUNFLOWER)
    def wisp(cx, cy, w): return smooth(unary_union([rounded(cx - w / 2, cy - 20, w, 40, 20), circle(cx - w * .10, cy - 20, 27), circle(cx + w * .14, cy - 16, 22)]), 5)
    p.add('r-cloud-1', wisp(546, 96, 190), BLUSH_PINK); p.add('r-cloud-2', wisp(1052, 88, 180), BLUSH_PINK)
    birds(p, ((470, 226, .9), (524, 252, .7), (1300, 84, .8)))
    def gilded(cx, y, w, h, rid, col=WARM_CREAM, lines=(-.72, -.36, 0, .36, .72), f=1.0):
        p.add(rid, smooth(full_dome(cx, y, w, h), 2), col); seams(p, rid, cx, y, w, h, lines); finial(p, cx, y - h * 1.04, f)
    for i, cx in ((1, 372), (2, 1228)):
        n = f'r-far-minaret-{i}'
        p.add(f'{n}-cap', smooth(full_dome(cx, 262, 52, 58), 1.5), SUNFLOWER); finial(p, cx, 202, .72)
        p.add(f'{n}-top', rect(cx - 22, 258, 44, 90), WARM_CREAM); p.add(n, rect(cx - 30, 360, 60, 170), WARM_CREAM); p.add(f'{n}-balcony', collar(cx, 328, 46, 30, 48), BUTTER_YELLOW); collar_lines(p, f'{n}-balcony', cx, 328, 46, 48, 2)
        p.detail([(cx, 280), (cx, 310)], inside=f'{n}-top'); p.detail([(cx - 7, 440), (cx - 7, 408), (cx, 398), (cx + 7, 408), (cx + 7, 440)], inside=n)
    for i, cx in ((1, 584), (2, 1016)):
        p.add(f'r-mid-drum-{i}', rect(cx - 74, 402, 148, 96), LIGHT_GREY); gilded(cx, 406, 176, 122, f'r-mid-dome-{i}', lines=(-.5, 0, .5), f=.85)
        for k in (-1, 0, 1): c = cx + k * 44; p.detail([(c - 12, 456), (c - 12, 434), (c, 420), (c + 12, 434), (c + 12, 456), (c - 12, 456)], inside=f'r-mid-drum-{i}')
    p.add('r-drum', rounded(664, 334, 272, 164, 4), LIGHT_GREY); gilded(800, 340, 312, 230, 'r-dome', f=1.05)
    for k in range(6): c = 800 + (k - 2.5) * 42; p.detail([(c - 13, 430), (c - 13, 386), (c, 370), (c + 13, 386), (c + 13, 430), (c - 13, 430)], inside='r-drum')
    p.detail([(664, 356), (936, 356)], inside='r-drum')
    for i, cx in ((1, 460), (2, 1140)): gilded(cx, 492, 112, 78, f'r-small-dome-{i}', lines=(-.4, .4), f=.72)
    p.add('r-parapet', merlons(296, 1304, 486, 28, 22, 46), LIGHT_GREY); p.detail([(296, 500), (1304, 500)], inside='r-parapet')
    p.add('r-colonnade', rect(296, 526, 1008, 206), WARM_CREAM)
    for i in range(9):
        c = 352 + i * 112; window(p, f'r-arch-{i + 1}', c, 730, 76, 172, BUTTER_YELLOW, 'r-colonnade', 10)
    for i in range(8):
        c = 408 + i * 112; p.detail([(c - 11, 580), (c, 565), (c + 11, 580), (c, 595), (c - 11, 580)], inside='r-colonnade')
    for i, cx in ((1, 206), (2, 1394)):
        n = f'r-minaret-{i}'
        p.add(f'{n}-cap', smooth(full_dome(cx, 112, 62, 56), 2), SUNFLOWER); finial(p, cx, 54, .8)
        p.add(f'{n}-top', rect(cx - 25, 108, 50, 84), WARM_CREAM); p.add(f'{n}-upper', rect(cx - 36, 214, 72, 152), WARM_CREAM); p.add(n, rect(cx - 50, 392, 100, 342), WARM_CREAM)
        p.add(f'{n}-balcony-2', collar(cx, 174, 54, 36, 54), BUTTER_YELLOW); collar_lines(p, f'{n}-balcony-2', cx, 174, 54, 54); p.add(f'{n}-balcony-1', collar(cx, 344, 74, 50, 62), BUTTER_YELLOW); collar_lines(p, f'{n}-balcony-1', cx, 344, 74, 62, 4)
        for dx in (-9, 9): p.detail([(cx + dx, 124), (cx + dx, 158)], inside=f'{n}-top')
        for r, y0, y1, w in ((f'{n}-upper', 250, 326, 14), (n, 432, 528, 22), (n, 580, 676, 22)): p.detail([(cx - w, y1), (cx - w, y0 + w), (cx, y0), (cx + w, y0 + w), (cx + w, y1), (cx - w, y1)], inside=r)
    p.add('r-terrace', box(0, 726, W, 772), LIGHT_GREY); p.detail([(0, 748), (W, 748)], inside='r-terrace')
    # ---- the long pool, with the dome lying in it upside down ----
    p.add('r-pool', box(0, 768, W, 860), TURQUOISE)
    flip = lambda g, y, k: affinity.scale(g, 1, -k, origin=(800, y))
    refl = unary_union([flip(full_dome(800, 750, 250, 190), 768, .40), rect(700, 768, 200, 20)] + [flip(full_dome(c, 754, 122, 100), 768, .44).union(rect(c - 46, 768, 92, 16)) for c in (578, 1022)])
    p.add('r-reflection', smooth(refl.intersection(box(0, 770, W, 856)), 2), AQUA)
    for x, y, l in ((250, 796, 34), (344, 828, 30), (468, 826, 24), (1132, 826, 24), (1256, 828, 30), (1350, 796, 34)): ripple(p, 'r-pool', x, y, l)
    for y, l in ((790, 60), (812, 40)): ripple(p, 'r-reflection', 800, y, l)
    p.add('r-deck', box(0, 856, W, H), SAND)
    for x in range(100, 1600, 140): p.detail([(x + (x - 800) * .02, 858), (x + (x - 800) * .07, 900)], inside='r-deck')
    for i, cx in ((1, 84), (2, 1516)):
        date_palm(p, i, cx, 484, 812, 1.02, 1 if i == 1 else -1)
        p.add(f'r-planter-{i}', smooth(poly((cx - 78, 822), (cx + 78, 822), (cx + 60, 905), (cx - 60, 905)), 4).intersection(PAGE), LAVENDER); p.detail([(cx - 66 + k * 13.2, 852 if k % 2 else 874) for k in range(11)], inside=f'r-planter-{i}')
        p.add(f'r-planter-{i}-rim', rounded(cx - 94, 786, 188, 44, 12).intersection(PAGE), WARM_CREAM)
    return p
