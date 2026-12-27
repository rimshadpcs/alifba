# Masjid Quba, with date palms, flowering bushes, stepping stones and two butterflies. Drawn by draw.py.
# Every region id of the first drawing is kept, so a child's saved colours still land on the same things.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403


def quba():
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE); sunshine(p, 1504, 104, 46)
    p.add('r-cloud-1', soft_cloud(470, 196, 280), WARM_CREAM); p.add('r-cloud-2', soft_cloud(1130, 172, 240, -1), WARM_CREAM)
    birds(p, ((640, 88, 1), (706, 120, .8), (968, 74, .8)))
    for i, cx in ((1, 236), (2, 1364)):
        p.add(f'r-minaret-{i}-cap', smooth(full_dome(cx, 172, 70, 72), 2), LAVENDER); finial(p, cx, 98, .85)
        p.add(f'r-minaret-{i}-top', rect(cx - 27, 170, 54, 130), WARM_CREAM)
        p.add(f'r-minaret-{i}', rect(cx - 38, 320, 76, 420), WARM_CREAM)
        p.add(f'r-minaret-{i}-balcony', collar(cx, 280, 58, 38, 54), MINT); collar_lines(p, f'r-minaret-{i}-balcony', cx, 280, 58, 54)
        for y0, y1 in ((196, 256),): p.detail([(cx - 8, y1), (cx - 8, y0 + 12), (cx, y0), (cx + 8, y0 + 12), (cx + 8, y1), (cx - 8, y1)], inside=f'r-minaret-{i}-top')
        for y0, y1 in ((372, 440), (492, 560)): p.detail([(cx - 10, y1), (cx - 10, y0 + 14), (cx, y0), (cx + 10, y0 + 14), (cx + 10, y1), (cx - 10, y1)], inside=f'r-minaret-{i}')
    for i, cx in enumerate([410, 552, 1048, 1190], 1):
        p.add(f'r-small-dome-{i}', smooth(full_dome(cx, 470, 132, 82), 2), MINT); seams(p, f'r-small-dome-{i}', cx, 470, 132, 82, (-.5, .5)); finial(p, cx, 385, .7)
    p.add('r-big-drum', rect(676, 356, 248, 90), WARM_CREAM)
    for k in range(5): c = 800 + (k - 2) * 46; p.detail([(c - 13, 410), (c - 13, 384), (c, 370), (c + 13, 384), (c + 13, 410), (c - 13, 410)], inside='r-big-drum')
    p.add('r-big-dome', smooth(full_dome(800, 360, 276, 188), 2), LAVENDER); seams(p, 'r-big-dome', 800, 360, 276, 188, (-.75, -.38, 0, .38, .75)); finial(p, 800, 164, 1.0)
    p.add('r-masjid', rect(312, 480, 976, 262), WARM_CREAM); p.add('r-parapet', merlons(312, 1288, 456, 24, 24, 46), PEACH); p.detail([(312, 470), (1288, 470)], inside='r-parapet')
    for i, c in enumerate([404, 552, 1048, 1196], 1): window(p, f'r-window-{i}', c, 672, 92, 138, SKY_BLUE, 'r-masjid', 18, stones=True, bars=True)
    p.add('r-portal', smooth(rect(684, 414, 232, 328), 3), BLUSH_PINK); p.detail([(700, 742), (700, 432), (900, 432), (900, 742)], inside='r-portal')
    window(p, 'r-door', 800, 742, 148, 262, BROWN, 'r-portal', 14); p.detail([(800, 742), (800, 484)], inside='r-door')
    for sg in (-1, 1):
        for a, b in ((566, 628), (650, 722)): p.detail([(800 + sg * 18, a), (800 + sg * 54, a), (800 + sg * 54, b), (800 + sg * 18, b), (800 + sg * 18, a)], inside='r-door')
    p.add('r-plaza', box(0, 738, W, H), PEACH)
    lawn = lambda sg: Polygon([(800 + sg * x, y) for x, y in [(805, 905), (805, 738), (190, 738)] + bezier((190, 738), (210, 800), (260, 850), (330, 905))[1:]]).buffer(0)
    p.add('r-lawn-1', lawn(-1).intersection(PAGE), SOFT_GREEN); p.add('r-lawn-2', lawn(1).intersection(PAGE), SOFT_GREEN)
    date_palm(p, 1, 78, 372, 812, 1.12, 1); date_palm(p, 2, 1522, 372, 812, 1.12, -1)
    for i, (x, y, rx, ry, c) in enumerate([(806, 768, 74, 21, GREY), (770, 814, 98, 23, WARM_CREAM), (828, 868, 122, 28, GREY)], 1):
        p.add(f'r-stone-{i}', smooth(ellipse(x, y, rx, ry), 2), c); p.detail(bezier((x - rx * .5, y - ry * .2), (x - rx * .2, y - ry * .5), (x + rx * .2, y - ry * .4), (x + rx * .42, y - ry * .1)), inside=f'r-stone-{i}')
    for i, cx in ((1, 404), (2, 1196)):
        big_bush(p, f'r-bush-{i}', cx, 896, 372, 190)
        for k, (x, y, r) in enumerate([(-104, 834, 8), (2, 780, 30), (106, 838, 50)], 1): bloom(p, f'r-bush-{i}-flower-{k}', cx + x, y, 1.02, ([ROSE, BLUSH_PINK, SUNFLOWER] if i == 1 else [BLUSH_PINK, SUNFLOWER, ROSE])[k - 1], r)
    butterfly(p, 'r-butterfly-1', 640, 690, .90, ORANGE, SUNFLOWER, -18); butterfly(p, 'r-butterfly-2', 966, 700, .92, CORNFLOWER, LILAC, 16)
    return p
