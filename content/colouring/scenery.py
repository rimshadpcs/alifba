# Things that stand round the children in "Kind hearts": trees, houses, birds, a cat, a small masjid. December 2026.
import math
from draw_lib import *
from shapes import *


def land(pts):
    """Ground with a smooth top edge through `pts`, down to the bottom of the page"""
    q = [(2 * pts[0][0] - pts[1][0], pts[0][1])] + list(pts) + [(2 * pts[-1][0] - pts[-2][0], pts[-1][1])]; out = []
    for i in range(1, len(q) - 2):
        a, b, c, d = q[i - 1:i + 3]
        for k in range(20):
            t = k / 20; out.append(tuple(.5 * (2 * b[j] + (c[j] - a[j]) * t + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * t * t + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * t ** 3) for j in (0, 1)))
    return Polygon([(pts[0][0], H)] + out + [pts[-1], (pts[-1][0], H)]).buffer(0).intersection(PAGE)


def leaf_marks(p, rid, spots, r=15):
    for x, y in spots: p.detail([(x + r * math.cos(math.radians(a)), y + r * .75 * math.sin(math.radians(a))) for a in range(200, 341, 14)], inside=rid)


def leafy(p, name, cx, base, w, h, colour=LEAF_GREEN, marks=True):
    p.add(f'{name}-trunk', Polygon(bezier((cx - 24, base - h * .5), (cx - 22, base - h * .2), (cx - 26, base - 20), (cx - 48, base)) + bezier((cx + 48, base), (cx + 26, base - 20), (cx + 22, base - h * .2), (cx + 24, base - h * .5))).buffer(0), BROWN)
    p.detail([(cx - 6, base - h * .26), (cx - 6, base - h * .12)], inside=f'{name}-trunk'); p.detail([(cx + 8, base - h * .18), (cx + 8, base - h * .08)], inside=f'{name}-trunk')
    puffs = [ellipse(cx + x * w, base - y * h, r * w, r * w * .88) for x, y, r in ((-.30, .50, .22), (.30, .50, .22), (-.20, .74, .24), (.20, .76, .24), (0, .56, .28), (0, .87, .20))]
    p.add(name, smooth(unary_union(puffs), 5).intersection(PAGE), colour)
    if marks: leaf_marks(p, name, [(cx + x * w, base - y * h) for x, y in ((-.28, .50), (.02, .58), (.30, .52), (-.14, .80), (.18, .82))])


def fir(p, name, cx, base, w, h, colour=FOREST):
    p.add(f'{name}-trunk', rect(cx - 24, base - 70, 48, 70), BROWN)
    tiers = []
    for k, (top, bot, half) in enumerate(((1.0, .60, .30), (.76, .36, .40), (.50, .14, .50))):
        y0, y1, x = base - top * h, base - bot * h, half * w
        hem = []
        for j in range(4): a, b = x - j * x / 2, x - (j + 1) * x / 2; hem += bezier((cx + a, y1), (cx + a - 4, y1 + 16), (cx + b + 4, y1 + 16), (cx + b, y1), 6)
        tiers.append(Polygon([(cx, y0)] + bezier((cx, y0), (cx + x * .3, y0 + (y1 - y0) * .5), (cx + x * .7, y0 + (y1 - y0) * .8), (cx + x, y1)) + hem + bezier((cx - x, y1), (cx - x * .7, y0 + (y1 - y0) * .8), (cx - x * .3, y0 + (y1 - y0) * .5), (cx, y0))).buffer(0))
    p.add(name, smooth(unary_union(tiers), 2), colour)
    for i in (0, 1): e = tiers[i].boundary.intersection(tiers[i + 1].buffer(-3)); [p.detail(list(l.coords), inside=name) for l in (e.geoms if hasattr(e, 'geoms') else [e]) if l.length > 12]


def hedge_row(p, name, x0, x1, top, bottom, colour, bump=118):
    n = max(1, round((x1 - x0) / bump)); st = (x1 - x0) / n
    p.add(name, smooth(unary_union([ellipse(x0 + (k + .5) * st, top + 34 + (k % 2) * 10, st * .60, 46) for k in range(n)] + [box(x0, top + 34, x1, bottom)]), 5).intersection(PAGE), colour)
    leaf_marks(p, name, [(x0 + (k + .5) * st + (18 if k % 2 else -14), top + 52 + (k % 3) * 34) for k in range(n)])


def tuft(cx, base, h, n=5, spread=110):
    """Long blades of grass fanning out"""
    out = []
    for k in range(n):
        t = (k / (n - 1) - .5) * 2; tip = (cx + t * spread * .75, base - h * (1 - .34 * abs(t))); a = cx + t * spread * .26
        out.append(Polygon(bezier((a - 14, base), (a - 14 + t * 6, base - h * .4), (tip[0] - t * 26 - 8, tip[1] + h * .2), tip) + bezier(tip, (tip[0] - t * 26 + 12, tip[1] + h * .24), (a + 14 + t * 10, base - h * .36), (a + 14, base))[1:]).buffer(0))
    return smooth(unary_union(out), 1)


def sunflower(p, name, x, y, ground, s=1.0, turn=0):
    q = []; mids = []
    for sg, dy, l in ((-1, .46, 92), (1, .66, 96)):
        yy = y + (ground - y) * dy + 26; sh, m = leaf_shape(x, yy + 20, x + sg * l * s, yy - 26 * s, 30 * s); q.append(sh); mids.append(m)
    p.add(f'{name}-leaves', smooth(unary_union([rect(x - 9, y, 18, ground - y)] + q), 2), LEAF_GREEN); [p.detail(m, inside=f'{name}-leaves') for m in mids]
    pet = []
    for k in range(14):
        a = math.radians(turn + k * 360 / 14); tip = (x + 84 * s * math.cos(a), y + 84 * s * math.sin(a))
        pet.append(leaf_shape(x + 26 * s * math.cos(a), y + 26 * s * math.sin(a), *tip, 19 * s)[0])
    p.add(f'{name}-petals', smooth(unary_union(pet), 1), SUNFLOWER); p.add(f'{name}-middle', circle(x, y, 37 * s), BROWN)
    p.detail(list(circle(x, y, 22 * s).exterior.coords), inside=f'{name}-middle'); p.detail([(x - 2, y), (x + 2, y)], inside=f'{name}-middle')


def songbird(p, name, cx, base, s, body, wing, flip=1, peck=False):
    """A round little bird; peck: its head down to the seeds"""
    def P(l): return [(cx + x * s * flip, base + y * s) for x, y in l]
    if peck: out = bezier((64, -40), (84, -26), (70, 0), (44, -8)) + bezier((44, -8), (20, -4), (-28, -4), (-50, -34))[1:] + [(-92, -74), (-74, -88)] + bezier((-74, -88), (-40, -84), (-20, -90), (0, -86))[1:] + bezier((0, -86), (30, -80), (50, -56), (64, -40))[1:]; beak, eye, wg = [(66, -16), (84, 4), (54, -4)], (54, -30), 8
    else: out = bezier((34, -112), (66, -108), (70, -74), (58, -58)) + bezier((58, -58), (66, -14), (24, -6), (-2, -8))[1:] + bezier((-2, -8), (-34, -10), (-48, -28), (-56, -44))[1:] + [(-102, -58), (-94, -78)] + bezier((-94, -78), (-50, -74), (-22, -76), (-6, -84))[1:] + bezier((-6, -84), (2, -106), (14, -114), (34, -112))[1:]; beak, eye, wg = [(65, -92), (86, -82), (63, -74)], (42, -90), 0
    for x in (-8, 16): p.detail(P([(x, -10), (x, 4)])); p.detail(P([(x - 7, 5), (x + 9, 5)]))
    p.add(name, smooth(Polygon(P(out)).buffer(0), 2), body); p.detail(P(beak + beak[:1])); ex, ey = eye; [p.detail(P([(ex - r, ey), (ex + r, ey)])) for r in (1.5,)]
    w = bezier((26, -48 - wg), (10, -74 - wg), (-34, -66 - wg), (-64, -52 - wg * 2)) + bezier((-64, -52 - wg * 2), (-40, -16 - wg), (14, -10 - wg), (26, -48 - wg))[1:]
    p.add(f'{name}-wing', smooth(Polygon(P(w)).buffer(0), 1.5), wing); p.detail(P(bezier((-34, -44 - wg), (-16, -34 - wg), (0, -34 - wg), (10, -42 - wg))), inside=f'{name}-wing')


def little_masjid(p, name, cx, base, s, walls, domes, trim, door, side_domes=True, side=1):
    w = 124 * s; hw = max(21 * s, 21.5); mx = cx + side * (w + 44 * s)
    p.add(f'{name}-minaret-cap', smooth(full_dome(mx, base - 268 * s, 2 * hw + 10, 50 * s + 6), 1.5), domes); finial(p, mx, base - 268 * s - (50 * s + 6) * 1.04, .7)
    p.add(f'{name}-minaret', rect(mx - hw, base - 272 * s, 2 * hw, 272 * s), walls); p.add(f'{name}-balcony', collar(mx, base - 214 * s, hw + 17, hw + 1, max(46 * s, 44)), trim); collar_lines(p, f'{name}-balcony', mx, base - 214 * s, hw + 17, max(46 * s, 44), 2)
    p.detail([(mx, base - 120 * s), (mx, base - 92 * s)], inside=f'{name}-minaret')
    if side_domes:
        for i, sg in enumerate((-1, 1), 1): p.add(f'{name}-small-dome-{i}', smooth(full_dome(cx + sg * 88 * s, base - 108 * s, 70 * s, 52 * s), 1.5), domes); finial(p, cx + sg * 88 * s, base - 162 * s, .6)
    p.add(f'{name}-dome', smooth(full_dome(cx, base - 156 * s, 146 * s, 104 * s), 2), domes); seams(p, f'{name}-dome', cx, base - 156 * s, 146 * s, 104 * s, (-.55, 0, .55)); finial(p, cx, base - 264 * s, .85)
    p.add(f'{name}-drum', rect(cx - 62 * s, base - 160 * s, 124 * s, 62 * s), trim); [p.detail([(cx + k * 26 * s, base - 144 * s), (cx + k * 26 * s, base - 130 * s)], inside=f'{name}-drum') for k in (-2, -1, 0, 1, 2)]
    p.add(name, merlons(cx - w, cx + w, base - 106 * s, 11, 15 * s, 106 * s), walls); p.detail([(cx - w, base - 94 * s), (cx + w, base - 94 * s)], inside=name)
    for sg in (-1, 1): c = cx + sg * 80 * s; p.detail([(c - 20 * s + a * s, base - 18 * s - b * s) for a, b in curve_arch(40, 56, 8)] + [(c - 20 * s, base - 18 * s)], inside=name)
    if door: p.add(f'{name}-door', arch_at(cx, base, max(50 * s, 44), 78 * s), door)
    else: p.detail([(cx - 25 * s + a * s, base - b * s) for a, b in curve_arch(50, 76, 8)], inside=name)


def cat(p, name, cx, ground, s, colour, chest):
    """A cat sitting up, its big head tilted to see"""
    def P(l): return Polygon([(cx + x * s, ground + y * s) for x, y in l]).buffer(0)
    d = lambda l: p.detail([(cx + x * s, ground + y * s) for x, y in l], inside=name)
    p.add(f'{name}-tail', LineString([(cx + x * s, ground + y * s) for x, y in bezier((44, -22), (120, -8), (140, -66), (104, -104)) + bezier((104, -104), (88, -124), (108, -144), (126, -132))[1:]]).buffer(17 * s), colour)
    body = P(bezier((-46, -118), (-58, -70), (-66, -30), (-52, -2)) + bezier((-52, -2), (-20, 2), (30, 2), (62, -4))[1:] + bezier((62, -4), (84, -46), (54, -104), (36, -124))[1:])
    head = P(bezier((-78, -168), (-80, -216), (-44, -214), (-8, -214)) + bezier((-8, -214), (30, -214), (64, -216), (62, -168))[1:] + bezier((62, -168), (60, -128), (28, -112), (-8, -112))[1:] + bezier((-8, -112), (-46, -112), (-76, -128), (-78, -168))[1:])
    ears = [P([(-76, -178), (-80, -248), (-30, -212)]), P([(60, -178), (64, -248), (14, -212)])]
    p.add(name, smooth(unary_union([body, head] + ears), 4), colour)
    d([(-68, -196), (-70, -230), (-48, -214)]); d([(52, -196), (54, -230), (32, -214)])
    d([(-58, -124), (-30, -110), (14, -110), (44, -124)]); d(bezier((34, -8), (14, -28), (18, -60), (46, -66))); d([(-14, -4), (-14, -34)])
    for x in (-8, -26, 10): d([(x, -208), (x, -194 if x == -8 else -200)])
    for sg in (-1, 1):
        ex = -8 + sg * 30; [d([(ex + 5 * k * math.cos(a), -166 + 8 * k * math.sin(a)) for a in [j * math.pi / 8 for j in range(17)]]) for k in (1, .5, .15)]
        for a, b in ((-146, -150), (-138, -134)): p.detail([(cx + (-8 + sg * 50) * s, ground + a * s), (cx + (-8 + sg * 88) * s, ground + b * s)])
    d([(-13, -152), (-3, -152), (-8, -146), (-13, -152)]); d(bezier((-22, -138), (-18, -130), (-10, -132), (-8, -146))); d(bezier((-8, -146), (-6, -132), (2, -130), (6, -138)))
    p.add(f'{name}-chest', smooth(P(bezier((-34, -100), (-46, -72), (-32, -48), (-10, -46)) + bezier((-10, -46), (14, -48), (26, -72), (14, -96))[1:] + bezier((14, -96), (4, -108), (-24, -108), (-34, -100))[1:]), 2), chest)


def pots_plant(p, rid, pot, cx, rim, base, wt, wb, colour, band=None):
    p.add(pot, smooth(unary_union([Polygon([(cx - wt / 2, rim), (cx + wt / 2, rim), (cx + wb / 2, base), (cx - wb / 2, base)]), rounded(cx - wt / 2 - 14, rim - 14, wt + 28, 40, 12)]), 3).intersection(PAGE), colour)
    p.detail([(cx - wt / 2 - 14, rim + 26), (cx + wt / 2 + 14, rim + 26)], inside=pot)


def sill_window(p, rid, x, y, w, h, colour=BABY_BLUE):
    p.add(rid, rounded(x, y, w, h, 8), colour); p.detail([(x + w / 2, y), (x + w / 2, y + h)], inside=rid); p.detail([(x, y + h * .46), (x + w, y + h * .46)], inside=rid)


def roof_tiles(p, rid, xa, xb, ya, xc, xd, yb, rows, colour):
    """A roof with rows of round tiles: ridge xa-xb at ya, eaves xc-xd at yb"""
    edge = lambda y: (xa + (xc - xa) * (y - ya) / (yb - ya), xb + (xd - xb) * (y - ya) / (yb - ya))
    n = 14; sc = []
    for k in range(n): a, b = xd - (xd - xc) * k / n, xd - (xd - xc) * (k + 1) / n; sc += bezier((a, yb), (a - 2, yb + 18), (b + 2, yb + 18), (b, yb), 6)
    p.add(rid, Polygon([(xa, ya), (xb, ya)] + sc).buffer(0), colour)
    for r in range(1, rows):
        y = ya + (yb - ya) * r / rows; l, rr = edge(y); m = max(2, round((rr - l) / ((xd - xc) / n))); st = (rr - l) / m
        for k in range(m): p.detail(bezier((l + k * st, y), (l + k * st + 2, y + 15), (l + (k + 1) * st - 2, y + 15), (l + (k + 1) * st, y), 6), inside=rid)
