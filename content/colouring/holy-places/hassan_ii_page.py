# The Hassan II Mosque: its tiled minaret above curling waves, with gulls. Drawn by draw.py.
# Every region id of the first drawing is kept, so a child's saved colours still land on the same things.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403


def hassan_ii():
    p = Page(); bands(p, (170, 340, 486), (LAVENDER, BLUSH_PINK, PEACH, BUTTER_YELLOW))
    def wisp(cx, cy, w): return smooth(unary_union([rounded(cx - w / 2, cy - 21, w, 42, 21), circle(cx - w * .12, cy - 22, 30), circle(cx + w * .14, cy - 16, 24)]), 5)
    p.add('r-cloud-1', wisp(830, 128, 260), BLUSH_PINK); p.add('r-cloud-2', wisp(150, 286, 210), PEACH); p.add('r-cloud-3', wisp(1290, 262, 230), PEACH)
    p.add('r-sun', circle(1424, 632, 92), SUNFLOWER)
    for k in range(1, 9): a = math.pi + k * math.pi / 9; p.detail([(1424 + 112 * math.cos(a), 632 + 112 * math.sin(a)), (1424 + (150 if k % 2 else 136) * math.cos(a), 632 + (150 if k % 2 else 136) * math.sin(a))])
    p.add('r-sea', box(0, 636, W, H), SKY_BLUE)
    for y, l in ((658, 62), (680, 40), (702, 54)): ripple(p, 'r-sea', 1424, y, l)
    # ---- the prayer hall under its green tiled roofs ----
    def tiles(rid, xa, xb, ya, xc, xd, yb, n, c):
        """A sloping tiled roof: top edge xa-xb at ya, bottom edge xc-xd at yb"""
        sc = []
        for k in range(n): a, b = xd - (xd - xc) * k / n, xd - (xd - xc) * (k + 1) / n; sc += bezier((a, yb), (a - 2, yb + 13), (b + 2, yb + 13), (b, yb), 6)
        p.add(rid, Polygon([(xa, ya), (xb, ya)] + sc).buffer(0), c)
        for k in range(1, n): p.detail([(xa + (xb - xa) * k / n, ya + 4), (xc + (xd - xc) * k / n, yb)], inside=rid)
    tiles('r-roof-top', 742, 1020, 376, 700, 1062, 430, 13, FOREST); p.add('r-hall', rect(486, 540, 780, 130), WARM_CREAM)
    p.add('r-roof-wall', rect(724, 434, 314, 62), SAND); [p.detail([(c - 9, 478), (c - 9, 464), (c, 455), (c + 9, 464), (c + 9, 478), (c - 9, 478)], inside='r-roof-wall') for c in range(748, 1030, 38)]
    tiles('r-roof', 540, 1216, 484, 486, 1282, 544, 25, LEAF_GREEN)
    for i in range(6): window(p, f'r-arch-{i + 1}', 566 + i * 126, 660, 74, 84, TEAL, 'r-hall', 11)
    p.add('r-gallery', rect(34, 580, 320, 90), WARM_CREAM); tiles('r-gallery-roof', 62, 354, 536, 22, 354, 580, 12, LEAF_GREEN)
    for i in range(3): window(p, f'r-gallery-arch-{i + 1}', 88 + i * 92, 660, 56, 56, TEAL)
    # ---- the great square minaret ----
    cx = 420; hw = 82
    p.add('r-lantern-roof', smooth(poly((cx, 44), (cx + 50, 112), (cx - 50, 112)), 3), FOREST); [p.detail(list(circle(cx, 44 - y, r).exterior.coords)) for y, r in ((8, 5), (22, 3))]
    p.add('r-lantern', rect(cx - 38, 108, 76, 92), SAND); window(p, 'r-lantern-window', cx, 190, 42, 60, TEAL)
    p.add('r-crown', merlons(cx - hw - 12, cx + hw + 12, 196, 6, 24, 50), WARM_CREAM); p.detail([(cx - hw - 12, 208), (cx + hw + 12, 208)], inside='r-crown'); [p.detail([(cx - 72 + k * 29, 226), (cx - 65 + k * 29, 219), (cx - 58 + k * 29, 226), (cx - 65 + k * 29, 233), (cx - 72 + k * 29, 226)], inside='r-crown') for k in range(6)]
    p.add('r-minaret', rect(cx - hw, 244, 2 * hw, 420), SAND)
    p.add('r-zellige-1', rect(cx - hw, 262, 2 * hw, 58), TEAL); p.add('r-zellige-2', rect(cx - hw, 570, 2 * hw, 58), TEAL)
    for y, r in ((291, 'r-zellige-1'), (599, 'r-zellige-2')):
        for k in range(5): c = cx - 66 + k * 33; p.detail([(c - 14, y), (c, y - 18), (c + 14, y), (c, y + 18), (c - 14, y)], inside=r)
    window(p, 'r-panel', cx, 548, 104, 204, MINT, 'r-minaret', 13)
    for k in range(-7, 8):
        for sg in (-1, 1): p.detail([(cx + k * 30 - sg * 100, 560), (cx + k * 30 + sg * 100, 330)], inside='r-panel')
    p.detail([(cx - hw, 644), (cx + hw, 644)], inside='r-minaret')
    p.add('r-terrace', smooth(rect(-10, 660, 1296, 62), 3).intersection(PAGE), LIGHT_GREY); p.detail([(0, 682), (1284, 682)], inside='r-terrace'); [p.detail([(x, 684), (x, 720)], inside='r-terrace') for x in range(70, 1280, 110)]
    for i, (x, b, w, h, c, sd) in enumerate([(1296, 790, 170, 134, GREY, 0), (1206, 796, 140, 92, BROWN, 1), (1392, 800, 140, 88, LIGHT_GREY, 1)], 1): p.add(f'r-rock-{i}', rock_shape(x, b, w, h, sd), c); p.detail([(x - w * .10, b - h * .76), (x - w * .02, b - h * .50), (x - w * .14, b - h * .34)], inside=f'r-rock-{i}')
    for i, (top, amp, per, off, c) in enumerate([(796, 62, 232, 40, TURQUOISE), (872, 58, 268, 170, NAVY)], 1):
        p.add(f'r-wave-{i}', Polygon(curls(top, amp, per, off) + [(W + 400, H + 5), (-5, H + 5)]).buffer(0).intersection(PAGE), c)
        x = -off
        while x < W: p.detail(bezier((x + per * .20, top + 4), (x + per * .34, top - amp * .34), (x + per * .46, top - amp * .66), (x + per * .60, top - amp * .70)), inside=f'r-wave-{i}'); x += per
    for i, (x, b, w, h, c, sd) in enumerate([(92, 930, 270, 168, GREY, 0), (274, 926, 170, 96, BROWN, 1), (1500, 930, 280, 172, GREY, 1)], 4): p.add(f'r-rock-{i}', rock_shape(x, b, w, h, sd).intersection(PAGE), c); p.detail([(x - w * .08, b - h * .80), (x + w * .02, b - h * .56), (x - w * .10, b - h * .40)], inside=f'r-rock-{i}')
    flying(p, 'r-gull-1', 640, 292, .74, WHITE, 1); flying(p, 'r-gull-2', 1150, 386, .66, WHITE, -1)
    return p
