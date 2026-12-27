# The animals, palms, flowers and rivers of "Nature". December 2026. Animals have simple, kind faces.
import math
from draw_lib import *
from shapes import *
from scenery import *


def dot(p, rid, x, y, rx, ry):
    for k in (1, .55, .15): p.detail([(x + rx * k * math.cos(a), y + ry * k * math.sin(a)) for a in [j * math.pi / 8 for j in range(17)]], inside=rid)


def curve(pts, n=16):
    """A smooth line through `pts`"""
    q = [pts[0]] + list(pts) + [pts[-1]]; out = []
    for i in range(1, len(q) - 2):
        a, b, c, d = q[i - 1:i + 3]
        for k in range(n):
            t = k / n; out.append(tuple(.5 * (2 * b[j] + (c[j] - a[j]) * t + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * t * t + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * t ** 3) for j in (0, 1)))
    return out + [pts[-1]]


def flow(rows):
    """A river or path from its two banks: rows of (y, left x, right x)"""
    return Polygon(curve([(l, y) for y, l, r in rows]) + curve([(r, y) for y, l, r in rows])[::-1]).buffer(0).intersection(PAGE)


def spire(p, name, cx, base, w, h, colour):
    """A tall cypress"""
    a = bezier((cx, base - h), (cx + w * .20, base - h * .84), (cx + w * .62, base - h * .42), (cx + w * .46, base - h * .10)) + bezier((cx + w * .46, base - h * .10), (cx + w * .36, base + 2), (cx + w * .1, base), (cx, base))[1:]
    p.add(name, smooth(Polygon(a + [(2 * cx - x, y) for x, y in reversed(a[:-1])]).buffer(0), 1.5), colour)
    for x, y0, y1 in ((-.12, .66, .52), (.14, .50, .34), (-.16, .32, .18)): p.detail(bezier((cx + x * w, base - y0 * h), (cx + x * w * 1.6, base - (y0 * .6 + y1 * .4) * h), (cx + x * w * 1.6, base - (y0 * .4 + y1 * .6) * h), (cx + x * w, base - y1 * h)), inside=name)


def sheep(p, name, cx, ground, s, f=1, graze=False):
    """A woolly sheep looking out at the child, facing f; graze: its head down in the grass"""
    X = lambda x, y: (cx + x * s * f, ground + y * s); hx, hy = (84, -52) if graze else (76, -98)
    wool = [circle(*X(74 * math.cos(a), -76 + 38 * math.sin(a)), 25 * s) for a in [k * math.pi / 6 for k in range(12)]] + [ellipse(*X(0, -76), 76 * s, 44 * s)]
    legs = [rounded(X(x, 0)[0] - 9 * s, ground - 50 * s, 18 * s, 50 * s, 6 * s) for x in (-46, -18, 24, 50)]
    tuft = unary_union([circle(*X(hx + a, hy + b), 13 * s) for a, b in ((-17, -28), (0, -34), (17, -27))])
    face = unary_union([ellipse(*X(hx, hy), 28 * s, 35 * s)] + [affinity.rotate(ellipse(*X(hx + sg * 38, hy - 8), 19 * s, 10 * s), sg * f * 24) for sg in (-1, 1)])
    p.add(name, unary_union([smooth(unary_union(wool), 1.5), tuft] + legs), WARM_CREAM)
    for x, y in ((-44, -92), (-12, -66), (6, -98), (-40, -56)): p.detail(bezier(X(x - 14, y), X(x - 14, y + 13), X(x, y + 13), X(x, y), 8) + bezier(X(x, y), X(x, y + 13), X(x + 14, y + 13), X(x + 14, y), 8)[1:], inside=name)
    p.add(f'{name}-head', smooth(face.difference(tuft.buffer(.5)), 1.5), SAND); r = f'{name}-head'
    for sg in (-1, 1): dot(p, r, *X(hx + sg * 11, hy - 2), 2.6 * s + .8, 4.4 * s + .8)
    p.detail([X(hx - 5, hy + 13), X(hx, hy + 17), X(hx + 5, hy + 13)], inside=r); p.detail(bezier(X(hx - 9, hy + 20), X(hx - 6, hy + 26), X(hx + 6, hy + 26), X(hx + 9, hy + 20)), inside=r)


def camel(p, name, cx, ground, s, colour, cloth, f=1):
    """A camel resting on the ground, its neck up, a cloth over its hump"""
    P = lambda l: [(cx + x * s * f, ground + y * s) for x, y in l]; C = lambda *q: P(bezier(*q))
    out = C((-150, -20), (-178, -90), (-140, -132), (-92, -138)) + C((-92, -138), (-70, -206), (6, -210), (34, -132))[1:] + C((34, -132), (74, -112), (102, -130), (116, -226))[1:] + C((164, -222), (170, -120), (168, -40), (104, -10)) + C((104, -10), (30, 0), (-90, 0), (-150, -20))[1:]
    p.detail(C((-154, -84), (-184, -76), (-186, -50), (-176, -34))); p.detail(P([(-176, -36), (-184, -18)])); p.detail(P([(-176, -36), (-172, -18)]))
    p.add(name, smooth(Polygon(out).buffer(0), 2), colour)
    b = C((-88, -140), (-68, -208), (4, -210), (32, -136)) + P([(40, -66)]); n = 7
    for k in range(n): a, c = 40 - k * 132 / n, 40 - (k + 1) * 132 / n; b += P([((a + c) / 2, -50), (c, -66)])
    p.add(f'{name}-blanket', smooth(Polygon(b).buffer(0), 1), cloth); r = f'{name}-blanket'
    p.detail(P([(-92, -80), (38, -80)]), inside=r); p.detail(P([(-84, -138), (32, -138)]), inside=r); [p.detail(P([(x - 11, -109), (x, -122), (x + 11, -109), (x, -96), (x - 11, -109)]), inside=r) for x in (-62, -27, 8)]
    legs = [smooth(Polygon(C((x - 52, -8), (x - 58, -48), (x - 6, -52), (x + 40, -42)) + C((x + 40, -42), (x + 66, -36), (x + 62, -2), (x + 34, 0))[1:] + C((x + 34, 0), (x + 4, 2), (x - 30, 2), (x - 52, -8))[1:]).buffer(0), 2) for x in (-96, 78)]
    p.add(f'{name}-legs', unary_union(legs), colour); [p.detail(P([(x - 20, -22), (x + 24, -20)]), inside=f'{name}-legs') for x in (-96, 78)]
    h = C((110, -214), (102, -262), (134, -284), (164, -272)) + C((164, -272), (196, -266), (236, -262), (234, -232))[1:] + C((234, -232), (232, -206), (196, -204), (172, -206))[1:] + C((172, -206), (150, -202), (124, -204), (110, -214))[1:]
    ear = leaf_shape(*P([(130, -262)])[0], *P([(106, -306)])[0], 13 * s)[0]
    r = f'{name}-head'; p.add(r, smooth(unary_union([Polygon(h).buffer(0), ear]), 1.5), colour)
    dot(p, r, *P([(168, -246)])[0], 3.4 * s + .6, 5.6 * s + .6); p.detail(C((157, -260), (161, -269), (175, -269), (179, -260)), inside=r); p.detail(P([(220, -242), (222, -240)]), inside=r); p.detail(C((230, -226), (212, -218), (200, -218), (190, -226)), inside=r)


def bee(p, name, cx, cy, s, f=1, tilt=-8):
    """A round, friendly honey bee"""
    T = lambda g: affinity.translate(affinity.rotate(affinity.scale(g, s * f, s, origin=(0, 0)), tilt * f, origin=(0, 0)), cx, cy); L = lambda l: list(T(LineString(l)).coords)
    for i, (x, a) in enumerate(((-34, -30), (12, -4)), 1):
        p.add(f'{name}-wing-{i}', T(affinity.rotate(ellipse(x, -84, 30, 46), a, origin=(x, -44))), BABY_BLUE); p.detail(list(T(affinity.rotate(LineString([(x, -52), (x, -92)]), a, origin=(x, -44))).coords), inside=f'{name}-wing-{i}')
    b = unary_union([ellipse(0, 0, 88, 54), Polygon([(-78, -20), (-116, 2), (-78, 22)])]); p.add(name, smooth(T(b), 1.5), SUNFLOWER)
    for i, x in enumerate((-52, 4), 1): p.add(f'{name}-stripe-{i}', T(Polygon(bezier((x, -70), (x + 14, -30), (x + 14, 30), (x, 70)) + bezier((x + 34, 70), (x + 48, 30), (x + 48, -30), (x + 34, -70))).intersection(ellipse(0, 0, 88, 54))), BLACK)
    for a, b_, c, d in ((66, -36, 62, -80), (90, -40, 104, -82)): p.detail(L(bezier((a, b_), (a - 4, b_ - 20), (c - 2, d + 16), (c, d)))); [p.detail(list(T(circle(c, d - 5, k)).exterior.coords)) for k in (5, 2)]
    r = f'{name}-head'; p.add(r, T(ellipse(78, -4, 44, 44)), SUNFLOWER)
    for x in (72, 100): e = T(Point(x, -8)); dot(p, r, e.x, e.y, 3.6 * s + .6, 6 * s + .6)
    p.detail(L(bezier((76, 10), (80, 20), (94, 20), (98, 10))), inside=r)


def frond(p, rid, x0, y0, x1, y1, sag, w, colour):
    """One feathery palm leaf arching from x0,y0 to its tip"""
    q = lambda t: ((1 - t) ** 2 * x0 + 2 * t * (1 - t) * (x0 * .45 + x1 * .55) + t * t * x1, (1 - t) ** 2 * y0 + 2 * t * (1 - t) * ((y0 + y1) / 2 - sag) + t * t * y1)
    sides = {1: [], -1: []}; n = 8
    for k in range(n * 2 + 1):
        t = k / (n * 2); a, b = q(max(0, t - .02)), q(min(1, t + .02)); d = math.hypot(b[0] - a[0], b[1] - a[1]) or 1; nx, ny = -(b[1] - a[1]) / d, (b[0] - a[0]) / d; h = w * math.sin(math.pi * (t * .86 + .10)) ** .7 * (1 if k % 2 else .70) if k < n * 2 else 0
        for sg in sides: sides[sg].append((q(t)[0] + sg * nx * h, q(t)[1] + sg * ny * h))
    p.add(rid, smooth(Polygon(sides[1] + sides[-1][::-1]).buffer(0), 1.2), colour); p.detail([q(t / 20) for t in range(2, 18)], inside=rid)


def dates(p, rid, cx, top, s, colour):
    c = [circle(cx + x * s, top + y * s, 14 * s) for x, y in ((-20, 10), (4, 8), (24, 14), (-12, 32), (13, 33), (0, 54))]
    p.add(rid, smooth(unary_union(c), 1), colour); [p.details.append((rid, k.exterior.difference(unary_union([Point(0, 0).buffer(.1)] + c[i + 1:]).buffer(.5)))) for i, k in enumerate(c)]


def oasis_palm(p, n, x, y, foot, base, s, d1, d2):
    """A date palm in its parts: trunk, back leaves, seven leaves, two bunches of dates. Crown at x,y"""
    N = f'r-palm-{n}'; w = 20 * s
    l = bezier((x, y), (x + (foot - x) * .1, y + (base - y) * .4), (x + (foot - x) * .6, y + (base - y) * .7), (foot, base), 20)
    p.add(f'{N}-trunk', smooth(Polygon([(a - w * (1 + .5 * k / 20), b) for k, (a, b) in enumerate(l)] + [(a + w * (1 + .5 * k / 20), b) for k, (a, b) in reversed(list(enumerate(l)))]), 2), BROWN)
    for k in range(5, 20, 2): a, b = l[k]; e = w * (1 + .5 * k / 20); p.detail([(a - e, b - 7), (a, b + 6), (a + e, b - 7)], inside=f'{N}-trunk')
    q = Page(); [frond(q, f'b{i}', x, y, x + a * s, y + b * s, 34 * s, 20 * s, FOREST) for i, (a, b) in enumerate(((-118, -118), (118, -118), (-40, -162), (44, -162)))]
    p.add(f'{N}-crown-back', unary_union([g for _, g, *_ in q.regions]).intersection(PAGE), FOREST)
    for i, (a, b, sag) in enumerate(((-128, 86, 74), (128, 86, 74), (-176, 18, 72), (176, 18, 72), (-158, -58, 52), (158, -58, 52), (2, -140, 10)), 1): frond(p, f'{N}-frond-{i}', x, y, x + a * s, y + b * s, sag * s, 25 * s, LEAF_GREEN)
    dates(p, f'{N}-dates-1', x - 32 * s, y + 6 * s, s, d1); dates(p, f'{N}-dates-2', x + 32 * s, y + 6 * s, s, d2)


def petals(p, rid, cx, cy, r, colour, n=5, rot=0, wide=None, veins=1, inner=.3):
    """A ring of round petals"""
    wd = wide or r * (.78 if n == 5 else .50 if n == 8 else .35); out = []
    for k in range(n):
        a = rot + k * 360 / n; q = Polygon(bezier((0, -r * .12), (wd * .7, -r * .30), (wd * .80, -r * 1.02), (wd * .10, -r)) + bezier((wd * .10, -r), (0, -r * .94), (0, -r * .94), (-wd * .10, -r), 4)[1:] + bezier((-wd * .10, -r), (-wd * .80, -r * 1.02), (-wd * .7, -r * .30), (0, -r * .12))[1:]).buffer(0)
        out.append(affinity.translate(affinity.rotate(q, a, origin=(0, 0)), cx, cy))
    p.add(rid, smooth(unary_union(out + [circle(cx, cy, r * .3)]), 1).intersection(PAGE), colour)
    at = lambda a, d: (cx + d * r * math.sin(math.radians(a)), cy - d * r * math.cos(math.radians(a)))
    for k in range(n):
        a = rot + k * 360 / n; p.detail([at(a + 180 / n, inner), at(a + 180 / n, .80 if n == 5 else .74)], inside=rid)
        if veins: p.detail([at(a, .56), at(a, .78)], inside=rid)
        if veins > 1: [p.detail([at(a + b, .52), at(a + b * 1.25, .70)], inside=rid) for b in (-17, 17)]


def stem(p, rid, x, y, foot, base, colour, leaves=(), w=8):
    """A flower's stem with its leaves: each (how far down 0-1, reach, rise, half width)"""
    l = bezier((x, y), (x, y + (base - y) * .4), (foot, y + (base - y) * .6), (foot, base), 30); out = [LineString(l).buffer(w)]; m = []
    for t, dx, up, wd in leaves: a, b = l[int(t * 30)]; g, c = leaf_shape(a, b, a + dx, b - up, wd); out.append(g); m.append(c)
    p.add(rid, smooth(unary_union(out), 1.5).intersection(PAGE), colour); [p.detail(c, inside=rid) for c in m]


def heart(p, rid, cx, cy, r, colour):
    p.add(rid, circle(cx, cy, r), colour)
    if r > 25: [p.detail([(cx + d * r * math.cos(a) - 1, cy + d * r * math.sin(a)), (cx + d * r * math.cos(a) + 1, cy + d * r * math.sin(a))], inside=rid) for d, n in ((.28, 3), (.64, 7)) for a in [j * 2 * math.pi / n for j in range(n)]]


def basket(p, name, cx, base, s, colour, fruit):
    """A woven basket with a handle, heaped with three fruits drawn by `fruit(region, x, y, s)`"""
    p.add(f'{name}-handle', LineString(bezier((cx - 82 * s, base - 88 * s), (cx - 84 * s, base - 232 * s), (cx + 84 * s, base - 232 * s), (cx + 82 * s, base - 88 * s))).buffer(10 * s), BROWN)
    for i, (x, y) in enumerate(((-46, -112), (46, -112), (0, -128)), 1): fruit(f'{name}-fruit-{i}', cx + x * s, base + y * s, s)
    p.add(name, smooth(Polygon([(cx - 88 * s, base - 80 * s), (cx + 88 * s, base - 80 * s), (cx + 68 * s, base), (cx - 68 * s, base)]), 5), colour)
    for r in range(3):
        y = base - (54 - r * 19) * s; hw = (68 + 20 * (base - y) / (80 * s)) * s; p.detail([(cx - hw, y), (cx + hw, y)], inside=name)
        for k in range(-3, 4): x = cx + (k + (r % 2) * .5) * 23 * s; p.detail([(x, y), (x, y + 19 * s)], inside=name)
    p.add(f'{name}-rim', rounded(cx - 100 * s, base - 100 * s, 200 * s, 36 * s + 5, 14 * s), BROWN); [p.detail([(cx + k * 24 * s - 8, base - 66 * s), (cx + k * 24 * s + 8, base - 92 * s)], inside=f'{name}-rim') for k in range(-3, 4)]
