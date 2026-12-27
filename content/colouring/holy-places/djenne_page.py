# The Great Mosque of Djenne: mud towers with their wooden beams, and market day in front. Drawn by draw.py.
# Every region id of the first drawing is kept, so a child's saved colours still land on the same things.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403


def djenne():
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE); sunshine(p, 1458, 112)
    for i, (x, y, w, f) in enumerate([(250, 186, 240, 1), (582, 172, 200, -1), (1100, 176, 220, 1)], 1): p.add(f'r-cloud-{i}', soft_cloud(x, y, w, f), WARM_CREAM)
    def spike(cx, base, w, h):
        """A mud pinnacle with an ostrich egg on its tip"""
        r = bezier((w / 2, 0), (w * .48, -h * .42), (w * .20, -h * .62), (w * .12, -h * .84))
        cone = Polygon([(cx + x, base + y) for x, y in r] + [(cx - x, base + y) for x, y in reversed(r)] + [(cx - w / 2, base + 14), (cx + w / 2, base + 14)])
        return smooth(unary_union([cone, ellipse(cx, base - h * .92, w * .20, w * .26)]), 1.5)
    # the long wall and its four buttresses
    p.add('r-wall', rounded(112, 474, 1376, 290, 14), PEACH)
    def torons(rid, xs, ys, l=24, wall_=None):
        for y in ys:
            for x in xs: p.detail([(x - l / 2, y), (x + l / 2, y)], inside=rid)
    for i, cx in enumerate([204, 582, 1018, 1396], 1):
        p.add(f'r-buttress-{i}-cap', spike(cx, 448, 104, 92), SAND)
        p.add(f'r-buttress-{i}', smooth(poly((cx - 48, 446), (cx + 48, 446), (cx + 58, 750), (cx - 58, 750)), 4), APRICOT)
        torons(f'r-buttress-{i}', (cx - 20, cx + 20), (500, 566, 632, 698))
    for i, (cx, top, wt, wb, tall) in enumerate([(394, 356, 168, 196, 104), (800, 262, 224, 264, 128), (1206, 356, 168, 196, 104)], 1):
        for k, (dx, h) in enumerate([(-.34, .80), (0, 1), (.34, .80)], 1): p.add(f'r-tower-{i}-pinnacle-{k}', spike(cx + dx * wt, top + 6, wt * .32, tall * h), SAND)
        p.add(f'r-tower-{i}', smooth(poly((cx - wt / 2, top), (cx + wt / 2, top), (cx + wb / 2, 750), (cx - wb / 2, 750)), 6), ORANGE)
        for f in (-.19, .19):       # two long hollows up the face
            for g in (-.055, .055): p.detail([(cx + (f + g) * wt, top + 34), (cx + (f + g) * wb, 742)], inside=f'r-tower-{i}')
            p.detail(bezier((cx + (f - .055) * wt, top + 34), (cx + (f - .05) * wt, top + 18), (cx + (f + .05) * wt, top + 18), (cx + (f + .055) * wt, top + 34), 8), inside=f'r-tower-{i}')
        rows = range(top + 64, 700, 62)
        torons(f'r-tower-{i}', (cx - wt * .39, cx, cx + wt * .39), rows, 22)
        for y in rows:              # the beams stick out on each side
            hw = (wt + (wb - wt) * (y - top) / (750 - top)) / 2
            for sg in (-1, 1): p.detail([(cx + sg * hw, y), (cx + sg * (hw + 17), y)])
    p.add('r-door-frame', arch_at(800, 750, 124, 168), SAND); p.add('r-door', arch_at(800, 750, 84, 134), CHOCOLATE); p.detail([(800, 750), (800, 622)], inside='r-door')
    p.add('r-platform', smooth(poly((84, 742), (1516, 742), (1540, 792), (60, 792)), 5), SAND); p.detail([(72, 768), (1528, 768)], inside='r-platform')
    p.add('r-square', box(0, 788, W, H), BUTTER_YELLOW)
    for x, y in ((752, 826), (812, 842), (760, 876), (846, 812)): p.detail([(x - 9, y), (x + 9, y)], inside='r-square')
    date_palm(p, 1, 62, 396, 846, 1.06, 1); date_palm(p, 2, 1538, 396, 846, 1.06, -1)
    # ---- market day: mats, pots and a basket of mangoes ----
    p.add('r-mat', poly((218, 832), (676, 832), (706, 896), (184, 896)), CORAL); p.add('r-mat-2', poly((914, 836), (1340, 836), (1372, 896), (882, 896)), LAVENDER)
    for x in (268, 330, 392, 510, 572, 630): p.detail([(x, 836), (x + (x - 447) * .13, 892)], inside='r-mat')
    p.detail([(906, 852), (1348, 852)], inside='r-mat-2'); p.detail([(890, 882), (1364, 882)], inside='r-mat-2')
    def pot(k, cx, base, w, h, col, lip, pattern):
        r = bezier((w * .20, -h * .80), (w * .20, -h * .72), (w * .56, -h * .64), (w * .50, -h * .34)) + bezier((w * .50, -h * .34), (w * .46, -h * .08), (w * .26, 0), (w * .16, 0))[1:]
        p.add(f'r-pot-{k}', Polygon([(cx + x, base + y) for x, y in r] + [(cx - x, base + y) for x, y in reversed(r)]).buffer(0), col)
        q = h * .42
        if pattern: p.detail([(cx - w * .5 + j * w / 10, base - q + (9 if j % 2 else -9)) for j in range(11)], inside=f'r-pot-{k}'); p.detail([(cx - w, base - q + 22), (cx + w, base - q + 22)], inside=f'r-pot-{k}'); p.detail([(cx - w, base - q - 22), (cx + w, base - q - 22)], inside=f'r-pot-{k}')
        else: [p.detail([(cx - w * .32 + j * w * .32 - 9, base - q), (cx - w * .32 + j * w * .32, base - q - 11), (cx - w * .32 + j * w * .32 + 9, base - q), (cx - w * .32 + j * w * .32, base - q + 11), (cx - w * .32 + j * w * .32 - 9, base - q)], inside=f'r-pot-{k}') for j in range(3)]
        p.add(f'r-pot-{k}-lip', smooth(poly((cx - w * .30, base - h), (cx + w * .30, base - h), (cx + w * .21, base - h * .74), (cx - w * .21, base - h * .74)), 3), lip)
    pot(1, 330, 876, 150, 176, BROWN, ORANGE, True); pot(2, 474, 884, 118, 158, ORANGE, BROWN, False)
    pot(3, 1010, 878, 142, 172, TAN, SAND, True); pot(4, 1138, 884, 112, 158, CORAL, BROWN, False)
    p.add('r-mangoes', smooth(unary_union([ellipse(598, 822, 25, 19, -20), ellipse(636, 818, 25, 19, 25), ellipse(568, 830, 21, 18, 0), ellipse(617, 800, 25, 18, 5)]), 1), SUNFLOWER); p.detail(bezier((592, 806), (602, 814), (620, 818), (640, 804)), inside='r-mangoes')
    p.add('r-basket', smooth(poly((536, 834), (664, 834), (642, 888), (558, 888)), 4), OCHRE)
    p.detail([(536, 850), (664, 850)], inside='r-basket'); [p.detail([(554 + j * 18, 852 if j % 2 else 886), (572 + j * 18, 886 if j % 2 else 852)], inside='r-basket') for j in range(6)]
    p.add('r-cloth', smooth(poly((1212, 846), (1316, 846), (1326, 886), (1204, 886)), 4), TEAL); p.add('r-cloth-2', smooth(rect(1218, 804, 94, 46), 5), SUNFLOWER); p.detail([(1206, 866), (1326, 866)], inside='r-cloth'); p.detail([(1218, 827), (1312, 827)], inside='r-cloth-2')
    return p
