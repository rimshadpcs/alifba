# Al-Aqsa: the Dome of the Rock on its terrace, with cypresses, almond blossom and tulips. Drawn by draw.py.
# Every region id of the first drawing is kept, so a child's saved colours still land on the same things.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403


GOLD = '#E8B33A'
def al_aqsa():
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE); sunshine(p, 122, 118)
    p.add('r-cloud-1', soft_cloud(410, 210, 270), WARM_CREAM); p.add('r-cloud-2', soft_cloud(1090, 150, 220, -1), WARM_CREAM)
    p.add('r-hill-1', Polygon([(0, 760), (0, 560)] + bezier((0, 560), (160, 500), (330, 520), (520, 610))[1:] + [(520, 760)]), MINT)
    p.add('r-hill-2', Polygon([(1080, 760), (1080, 610)] + bezier((1080, 610), (1260, 510), (1440, 500), (1600, 548))[1:] + [(1600, 760)]), MINT)
    p.add('r-plaza', box(0, 716, W, H), WARM_CREAM)
    p.detail([(0, 772), (W, 772)], inside='r-plaza')
    for x in (150, 420, 1180, 1450): p.detail([(x + (x - 800) * .06, 716), (x + (x - 800) * .22, 772)], inside='r-plaza')
    cypress(p, 'r-cypress-1', 176, 300, 716, 150); cypress(p, 'r-cypress-2', 1424, 350, 716, 150)
    # ---- the Dome of the Rock ----
    EYE, FAR = 640, .85
    def side(sg):
        def warp(u, y):                      # u: 0 the near edge, 1 the far edge
            return (800 + sg * (232 + 274 * u), EYE + (y - EYE) * (1 - (1 - FAR) * u))
        return warp
    L, R = side(-1), side(1)
    quad = lambda f, y0, y1: Polygon([f(0, y0), f(1, y0), f(1, y1), f(0, y1)])
    note = 'The golden Dome of the Rock.'
    p.add('r-drum', rect(648, 336, 304, 130), MINT)
    p.detail([(648, 354), (952, 354)], inside='r-drum')
    for i, x in enumerate([-114, -38, 38, 114], 1): window(p, f'r-drum-arch-{i}', 800 + x, 440, 50, 68, WARM_CREAM)
    p.lock('r-gold-dome', smooth(full_dome(800, 340, 336, 220), 2), GOLD, note)
    seams(p, 'r-gold-dome', 800, 340, 336, 220, (-.78, -.42, 0, .42, .78)); finial(p, 800, 340 - 229, 1.0)
    p.add('r-face-left', quad(L, 456, 640), SKY_BLUE); p.add('r-face-right', quad(R, 456, 640), SKY_BLUE); p.add('r-face-front', rect(568, 456, 464, 184), SKY_BLUE)
    p.add('r-marble-left', quad(L, 640, 748), WARM_CREAM); p.add('r-marble-right', quad(R, 640, 748), WARM_CREAM); p.add('r-marble', rect(568, 640, 464, 108), WARM_CREAM)
    p.add('r-parapet', rect(568, 446, 464, 52), BABY_BLUE); p.add('r-parapet-left', quad(L, 446, 498), BABY_BLUE); p.add('r-parapet-right', quad(R, 446, 498), BABY_BLUE)
    for k in range(9):
        c = 568 + 464 * (k + .5) / 9; p.detail([(c - 16, 472), (c, 460), (c + 16, 472), (c, 484), (c - 16, 472)], inside='r-parapet')
    for f, rid in ((L, 'r-parapet-left'), (R, 'r-parapet-right')):
        for k in range(5): u = (k + .5) / 5; p.detail([f(u - .06, 472), f(u, 460), f(u + .06, 472), f(u, 484), f(u - .06, 472)], inside=rid)
    window(p, 'r-window-1', 638, 632, 74, 116, BUTTER_YELLOW, 'r-face-front', 13, bars=True); window(p, 'r-window-3', 962, 632, 74, 116, BUTTER_YELLOW, 'r-face-front', 13, bars=True)
    for f, a, b, wall in ((L, 4, 2, 'r-face-left'), (R, 5, 6, 'r-face-right')):
        for n, u in ((a, .27), (b, .73)): window(p, f'r-window-{n}', 0, 632, 70, 112, BUTTER_YELLOW, wall, 13, warp=lambda x, y, f=f, u=u: f(u + x / 274, y), bars=True)
    for x in (604, 672, 928, 996): p.detail([(x, 660), (x, 730)], inside='r-marble')
    for f, rid in ((L, 'r-marble-left'), (R, 'r-marble-right')):
        for u in (.25, .5, .75): p.detail([f(u, 660), f(u, 730)], inside=rid)
    p.add('r-porch', arch_at(800, 748, 186, 244), TURQUOISE)
    p.add('r-door', arch_at(800, 748, 120, 196), BROWN)
    p.detail([(800, 748), (800, 556)], inside='r-door')
    for sg in (-1, 1): p.detail([(800 + sg * 16, 728), (800 + sg * 16, 632), (800 + sg * 44, 632), (800 + sg * 44, 728), (800 + sg * 16, 728)], inside='r-door')
    p.add('r-steps', poly((664, 742), (936, 742), (1010, 842), (590, 842)), LIGHT_GREY)
    for y, d in ((764, 17), (788, 35), (814, 54)): p.detail([(664 - d, y), (936 + d, y)], inside='r-steps')
    # ---- almond blossom across the corner ----
    br = LineString(bezier((1612, 30), (1510, 54), (1410, 150), (1262, 176))).buffer(12, cap_style=1).union(LineString(bezier((1440, 118), (1430, 180), (1452, 226), (1424, 270))).buffer(8, cap_style=1)).union(LineString(bezier((1540, 50), (1560, 110), (1580, 130), (1590, 190))).buffer(8, cap_style=1))
    p.add('r-branch', br, BROWN)
    for i, q in enumerate([(1366, 158, 1312, 92, 22), (1430, 190, 1352, 232, 23), (1470, 84, 1430, 12, 24), (1440, 236, 1512, 280, 24)], 1):
        sh, mid = leaf_shape(*q); p.add(f'r-leaf-{i}', sh, SOFT_GREEN); p.detail(mid, inside=f'r-leaf-{i}')
    for i, (x, y, s, r) in enumerate([(1262, 178, .92, 10), (1404, 122, .98, 30), (1524, 46, .92, 0), (1420, 288, .92, 20), (1574, 186, .9, 44)], 1): bloom(p, f'r-blossom-{i}', x, y, s, BLUSH_PINK, r)
    lawn = lambda sg: Polygon([(800 + sg * x, y) for x, y in [(810, 905), (810, 792)] + bezier((810, 792), (620, 770), (420, 800), (240, 905))[1:]]).buffer(0)
    p.add('r-grass', unary_union([lawn(-1), lawn(1)]).intersection(PAGE), SOFT_GREEN)
    beds = [(62, 122, 1.06, ROSE, -.05), (164, 76, .94, PURPLE, .04), (268, 104, 1.0, SUNFLOWER, .02), (372, 62, .86, BLUSH_PINK, .08), (474, 44, .8, ORANGE, .06), (1150, 48, .82, ROSE, -.06), (1262, 92, .96, PURPLE, -.04), (1394, 74, .94, SUNFLOWER, 0), (1524, 120, 1.06, BLUSH_PINK, .05)]
    for k in (1, 3, 7, 0, 2, 4, 5, 6, 8): cx, t, s, c, l = beds[k]; tulip(p, f'r-tulip-{k + 1}', cx, 888, t, s, c, l)
    return p
