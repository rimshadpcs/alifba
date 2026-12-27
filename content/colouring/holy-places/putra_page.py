# Putra Mosque: its patterned pink dome, and a boat, lilies and a duck on the lake. Drawn by draw.py.
# Every region id of the first drawing is kept, so a child's saved colours still land on the same things.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403


def putra():
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE); sunshine(p, 112, 108)
    for i, (x, y, w, f) in enumerate([(318, 214, 220, 1), (1006, 156, 230, -1), (1480, 212, 220, 1)], 1): p.add(f'r-cloud-{i}', soft_cloud(x, y, w, f), WARM_CREAM)
    p.add('r-hill', Polygon([(-5, 720), (-5, 520)] + bezier((-5, 520), (260, 440), (520, 560), (800, 520))[1:] + bezier((800, 520), (1080, 470), (1360, 440), (1605, 530))[1:] + [(1605, 720)]).intersection(PAGE), MINT)
    p.add('r-drum', rounded(462, 336, 316, 124, 4), WARM_CREAM); p.detail([(462, 354), (778, 354)], inside='r-drum')
    for i, x in enumerate([-114, -38, 38, 114], 1): window(p, f'r-drum-window-{i}', 620 + x, 436, 50, 70, SKY_BLUE)
    p.add('r-dome', smooth(full_dome(620, 342, 366, 246), 2), ROSE); dome_lattice(p, 'r-dome', 620, 342, 366, 246, 7, 1.2); finial(p, 620, 86, 1.05)
    for i, cx in ((1, 356), (2, 884)): p.add(f'r-small-dome-{i}', smooth(full_dome(cx, 460, 140, 92), 2), BLUSH_PINK); seams(p, f'r-small-dome-{i}', cx, 460, 140, 92, (-.5, 0, .5)); finial(p, cx, 364, .8)
    p.add('r-parapet', merlons(236, 1030, 452, 20, 24, 50), WARM_CREAM); p.detail([(236, 468), (1030, 468)], inside='r-parapet')
    p.add('r-hall', rect(236, 500, 794, 208), BLUSH_PINK)
    for i in range(8): window(p, f'r-arch-{i + 1}', 288 + i * 98.6, 706, 66, 158, WARM_CREAM, 'r-hall', 9)
    # ---- the tall five-part minaret ----
    cx = 1218
    p.add('r-minaret-cap', smooth(full_dome(cx, 112, 60, 56), 2), ROSE); finial(p, cx, 54, .8)
    p.add('r-minaret-lantern', rect(cx - 24, 110, 48, 66), WARM_CREAM); [p.detail([(cx + d, 122), (cx + d, 152)], inside='r-minaret-lantern') for d in (-8, 8)]
    for rid, hw, y0, y1 in (('r-minaret-tier-3', 33, 190, 306), ('r-minaret-tier-2', 45, 326, 474), ('r-minaret', 58, 496, 708)):
        p.add(rid, rect(cx - hw, y0, 2 * hw, y1 - y0), BLUSH_PINK); a, b, w = y0 + 40, y1 - 24, hw * .42
        p.detail([(cx - w, b), (cx - w, a + w), (cx, a), (cx + w, a + w), (cx + w, b), (cx - w, b)], inside=rid)
    for k, (y, t, f, h) in ((3, (162, 48, 32, 48)), (2, (290, 62, 44, 54)), (1, (456, 78, 58, 60))): p.add(f'r-minaret-balcony-{k}', collar(cx, y, t, f, h), WARM_CREAM); collar_lines(p, f'r-minaret-balcony-{k}', cx, y, t, h, 4 if k == 1 else 3)
    tree(p, 1, 92, 708, 236, 300); tree(p, 2, 1476, 708, 262, 330, FOREST)
    p.add('r-bank', box(0, 700, W, 750), LIGHT_GREY); p.detail([(0, 722), (W, 722)], inside='r-bank')
    for x in range(70, 1600, 108): p.detail([(x, 724), (x, 748)], inside='r-bank')
    p.add('r-lake', box(0, 746, W, H), SKY_BLUE)
    for x, y, l in ((270, 790, 34), (420, 772, 34), (600, 776, 34), (600, 874, 34), (800, 872, 28), (1330, 778, 36), (1180, 872, 40), (1330, 846, 24)): ripple(p, 'r-lake', x, y, l)
    def pad(k, cx_, cy, rx, a0): 
        p.add(f'r-lily-pad-{k}', smooth(ellipse(cx_, cy, rx, rx * .30).difference(Polygon([(cx_, cy), (cx_ + 2 * rx * math.cos(a0 - .22), cy + .6 * rx * math.sin(a0 - .22)), (cx_ + 2 * rx * math.cos(a0 + .22), cy + .6 * rx * math.sin(a0 + .22))])), 2), LEAF_GREEN)
        for d in (.9, 1.8, 2.7, 3.6, 4.5, 5.3): p.detail([(cx_ + .2 * rx * math.cos(a0 + d), cy + .06 * rx * math.sin(a0 + d)), (cx_ + .72 * rx * math.cos(a0 + d), cy + .216 * rx * math.sin(a0 + d))], inside=f'r-lily-pad-{k}')
    pad(1, 150, 852, 112, .3); pad(2, 374, 862, 78, 3.4); pad(3, 492, 806, 72, 5.9); pad(4, 1462, 852, 116, 2.7)
    def lily(k, cx_, base, s, col):
        pet = [Polygon([(cx_ + (x * math.cos(t) - y * math.sin(t)) * s, base + (x * math.sin(t) + y * math.cos(t)) * s) for x, y in bezier((0, 0), (-26, -30), (-16, -62), (0, -78)) + bezier((0, -78), (16, -62), (26, -30), (0, 0))[1:]]).buffer(0) for t in (-1.15, 1.15, -.62, .62, 0)]
        p.add(f'r-lily-{k}', smooth(unary_union(pet), 1), col); p.detail(list(pet[4].exterior.coords), inside=f'r-lily-{k}'); [p.detail(list(q.exterior.coords)[6:26] if t < 0 else list(q.exterior.coords)[24:44], inside=f'r-lily-{k}') for q, t in ((pet[2].difference(pet[4]), -1), (pet[3].difference(pet[4]), 1)) if q.geom_type == 'Polygon']
    lily(1, 140, 850, 1.0, BUBBLEGUM); lily(2, 1474, 850, 1.0, BLUSH_PINK)
    # ---- a little boat, and a duck ----
    p.add('r-boat-roof', smooth(Polygon(bezier((896, 744), (930, 700), (1070, 700), (1104, 744)) + [(1104, 764), (896, 764)]), 3), SUNFLOWER)
    for x in (948, 1000, 1052): p.detail([(1000 + (x - 1000) * .8, 716), (x, 744)], inside='r-boat-roof')
    p.detail([(896, 746), (1104, 746)], inside='r-boat-roof'); [p.detail([(x, 764), (x, 816)]) for x in (918, 1082)]
    p.add('r-boat', Polygon(bezier((822, 786), (870, 822), (1120, 824), (1184, 782)) + bezier((1184, 782), (1160, 868), (1100, 876), (1000, 876))[1:] + bezier((1000, 876), (900, 876), (846, 866), (822, 786))[1:]).buffer(0), CORAL)
    p.detail(bezier((836, 814), (900, 846), (1110, 846), (1172, 810)), inside='r-boat')
    duck(p, 'r-duck', 690, 846, 1.0, WHITE, BUTTER_YELLOW, 1)
    return p
