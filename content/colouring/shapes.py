# Shapes shared by the redrawn colouring pages (December 2026): clouds, pointed arches, crescents, tulips and birds.
# Built on draw_lib.py. Drawings that sit in a book's draw.py import them from here.
import math
from draw_lib import *  # noqa: F401,F403

# From the palette's more colours
CORAL, RED, BUBBLEGUM, BERRY = '#F28C7A', '#E05555', '#F29CC0', '#C2508F'
TURQUOISE, TEAL, NAVY, INDIGO = '#7FD3D0', '#3FAFA6', '#3A5BA0', '#6C63C9'
FOREST, LIME, MUSTARD, SAND, LIGHT_GREY, CHOCOLATE = '#3E8E4F', '#B5CC52', '#E0A82E', '#E3C9A0', '#D3D0CA', '#6E4A33'
CORNFLOWER, LILAC, APRICOT, TAN, AQUA, RUST, OCHRE = '#8CC0EA', '#BBA5E3', '#F5B47E', '#C99B6B', '#C8EEEC', '#B85A26', '#C08A22'
PAGE = box(0, 0, W, H)


def soft_cloud(cx, base, w, flip=1):
    s = w / 300
    puffs = [(-104, -34, 38), (-52, -66, 56), (18, -86, 68), (82, -54, 50), (122, -28, 30)]
    g = unary_union([circle(cx + flip * x * s, base + y * s, r * s) for x, y, r in puffs] + [box(cx - 118 * s, base - 40 * s, cx + 128 * s, base)])
    g = g.intersection(box(0, 0, W, base))
    return smooth(g, 9 * s)
def curve_arch(w, h, n=26):
    """A pointed (four-centred) arch as points, foot at 0,0, `w` wide, `h` tall"""
    spring = h - w * 0.60
    left = [(0, 0), (0, spring)] + bezier((0, spring), (w * .02, spring + w * .30), (w * .24, spring + w * .47), (w * .5, h), n)[1:]
    return left + [(w - x, y) for x, y in reversed(left[:-1])]
def finial(p, cx, y, s=1.0):
    """A crescent on a short stem, in line"""
    p.detail([(cx, y), (cx, y - 16 * s)])
    p.detail([(cx + 15 * s * math.sin(math.radians(a)), y - 31 * s + 15 * s * math.cos(math.radians(a))) for a in range(-128, 129, 8)])
    p.detail([(cx + 13 * s * math.sin(math.radians(a)), y - 35 * s + 13 * s * math.cos(math.radians(a))) for a in range(-104, 105, 8)])

def tulip(p, name, cx, base, tall, s, colour, lean=0.0, leaf=LEAF_GREEN):
    hx, hy = cx + lean * tall, base - tall
    stem = LineString(bezier((cx, base + 30), (cx, base - tall * .4), (hx - lean * 20, hy + 60 * s), (hx, hy + 20 * s))).buffer(6.5, cap_style=1)
    def blade(side, reach, height, wide):
        tip = (cx + side * reach, base - height)
        foot = base + 26
        outer = bezier((cx - side * 2, foot), (cx + side * (reach * .1 + wide), foot - height * .12), (cx + side * (reach * .55 + wide * .9), base - height * .42), tip, 20)
        inner = bezier(tip, (cx + side * (reach * .42), base - height * .70), (cx + side * 2, base - height * .42), (cx - side * 2, foot), 20)
        mid = [((u[0] + v[0]) / 2, (u[1] + v[1]) / 2) for u, v in zip(outer, reversed(inner))][5:16]
        return Polygon(outer + inner[1:]).buffer(0), mid
    left, lm = blade(-1, 56 * s, tall * .80 + 8, 24 * s)
    right, rm = blade(1, 60 * s, tall * .62 + 8, 24 * s)
    p.add(f'{name}-leaves', smooth(unary_union([stem, left, right]), 2), leaf)
    p.detail(lm, inside=f'{name}-leaves'); p.detail(rm, inside=f'{name}-leaves')
    # The cup: two side petals folding round one in front
    r = 40 * s
    def petal(a, b, c): return affinity.translate(affinity.rotate(Polygon(a + b[1:] + c), lean * 40, origin=(0, 0)), hx, hy)
    L = bezier((0, r * 1.02), (-r * 1.15, r * .98), (-r * 1.2, -r * .1), (-r * .86, -r * 1.28))
    M = bezier((-r * .86, -r * 1.28), (-r * .5, -r * 1.05), (-r * .34, -r * .84), (-r * .27, -r * .72)) + bezier((-r * .27, -r * .72), (-r * .18, -r * 1.0), (-r * .1, -r * 1.2), (0, -r * 1.42))[1:]
    half = L + M[1:]
    cup = Polygon(half + [(-x, y) for x, y in reversed(half[:-1])]).buffer(0)
    cup = affinity.translate(affinity.rotate(cup, lean * 40, origin=(0, 0)), hx, hy)
    p.add(name, smooth(cup, 2.5), colour)
    for sgn in (-1, 1):
        ln = LineString(bezier((sgn * r * .27, -r * .74), (sgn * r * .62, -r * .3), (sgn * r * .58, r * .35), (sgn * r * .1, r * .84)))
        ln = affinity.translate(affinity.rotate(ln, lean * 40, origin=(0, 0)), hx, hy)
        p.detail(list(ln.coords), inside=name)

def pigeon(p, name, cx, base, s, body, wing, flip=1, peck=False):
    """A pigeon on the marble, looking to the right (flip=-1: to the left); peck: head down to the grain"""
    def T(g): return affinity.translate(affinity.scale(g, s * flip, s, origin=(0, 0)), cx, base)
    def pts(l): return [(cx + x * s * flip, base + y * s) for x, y in l]
    if not peck:
        out = bezier((78, -118), (96, -112), (98, -86), (88, -70)) + bezier((88, -70), (92, -30), (52, -8), (14, -8))[1:] \
            + bezier((14, -8), (-24, -8), (-50, -24), (-72, -34))[1:] + [(-122, -34), (-128, -52)] + bezier((-128, -52), (-84, -62), (-40, -84), (6, -88))[1:] \
            + bezier((6, -88), (34, -92), (42, -122), (78, -118))[1:]
        beak, eye, neck = [(93, -103), (108, -94), (91, -88)], (74, -99), bezier((36, -92), (50, -76), (72, -72), (88, -76))
    else:
        out = bezier((112, -42), (126, -30), (116, -10), (98, -12)) + bezier((98, -12), (80, -14), (72, -26), (58, -20))[1:] \
            + bezier((58, -20), (40, -8), (10, -6), (-10, -10))[1:] + bezier((-10, -10), (-44, -22), (-66, -44), (-86, -62))[1:] + [(-128, -84), (-126, -104)] \
            + bezier((-126, -104), (-80, -104), (-30, -112), (16, -100))[1:] + bezier((16, -100), (62, -88), (84, -60), (112, -42))[1:]
        beak, eye, neck = [(116, -26), (122, -6), (104, -11)], (102, -30), bezier((58, -84), (54, -62), (58, -40), (74, -24))
    legs = [(-4, -10, -8, 0), (22, -10, 20, 0)]
    for x0, y0, x1, y1 in legs:
        p.detail(pts([(x0, y0), (x1, y1 + 8)])); p.detail(pts([(x1 - 9, y1 + 10), (x1, y1 + 8), (x1 + 13, y1 + 10)]))
    b = T(Polygon(out).buffer(0)); p.add(name, smooth(b, 2), body)
    if not peck:
        w = bezier((44, -58), (30, -88), (-20, -84), (-104, -44)) + bezier((-104, -44), (-66, -30), (-30, -20), (0, -24))[1:] + bezier((0, -24), (28, -26), (46, -38), (44, -58))[1:]
        feathers = [bezier((-66, -42), (-44, -40), (-24, -42), (-6, -50)), bezier((-40, -31), (-18, -30), (2, -34), (16, -42))]
    else:
        w = bezier((42, -52), (44, -84), (-10, -98), (-106, -88)) + bezier((-106, -88), (-74, -60), (-44, -32), (-8, -24))[1:] + bezier((-8, -24), (24, -20), (40, -32), (42, -52))[1:]
        feathers = [bezier((-70, -76), (-46, -66), (-24, -62), (-4, -64)), bezier((-44, -52), (-22, -44), (0, -42), (16, -46))]
    p.add(f'{name}-wing', smooth(T(Polygon(w).buffer(0)), 2), wing)
    for f in feathers: p.detail(pts(f), inside=f'{name}-wing')
    p.detail(pts(neck), inside=name)
    p.detail(pts(beak))
    ex, ey = eye; p.detail(pts([(ex, ey), (ex + 1.2, ey + .6)]))

def flying(p, name, cx, cy, s, colour, flip=1):
    def P(l): return [(cx + x * s * flip, cy + y * s) for x, y in l]
    body = bezier((92, -10), (84, -34), (54, -30), (36, -16)) + bezier((36, -16), (0, -14), (-30, -4), (-62, 6))[1:] + [(-112, 2), (-104, 20), (-112, 36)] \
        + bezier((-112, 36), (-70, 30), (-30, 34), (6, 26))[1:] + bezier((6, 26), (44, 24), (78, 14), (92, -10))[1:]
    back = bezier((22, -14), (18, -60), (-6, -98), (-44, -122)) + bezier((-44, -122), (-52, -80), (-44, -36), (-22, -4))[1:]
    front = bezier((40, -12), (52, -64), (40, -112), (10, -146)) + bezier((10, -146), (-18, -104), (-26, -50), (-10, 4))[1:] + bezier((-10, 4), (8, 12), (30, 6), (40, -12))[1:]
    whole = unary_union([Polygon(P(body)).buffer(0), Polygon(P(back)).buffer(0)])
    p.add(name, smooth(whole, 2), colour)
    p.add(f'{name}-wing', smooth(Polygon(P(front)).buffer(0), 2), WHITE)
    p.detail(P([(66, -12), (67, -11.5)])); p.detail(P([(91, -12), (106, -8), (88, 0)]))
    p.detail(P(bezier((8, -108), (4, -70), (6, -40), (12, -18))), inside=f'{name}-wing')


def sunshine(p, sx, sy, r=50, colour=SUNFLOWER, name='r-sun'):
    """The sun with twelve rays, long and short"""
    for k in range(12):
        a = k * math.pi / 6; near, far = r + 18, r + (48 if k % 2 == 0 else 34)
        p.detail([(sx + math.cos(a) * near, sy + math.sin(a) * near), (sx + math.cos(a) * far, sy + math.sin(a) * far)])
    p.add(name, circle(sx, sy, r), colour)


def full_dome(cx, base, w, h):
    """A full, round-shouldered dome that swells a little and rises to a soft point"""
    r = bezier((w * .45, 0), (w * .53, -h * .20), (w * .53, -h * .52), (w * .33, -h * .76)) + bezier((w * .33, -h * .76), (w * .19, -h * .92), (w * .05, -h * .92), (0, -h * 1.04))[1:]
    return Polygon([(cx + x, base + y) for x, y in r] + [(cx - x, base + y) for x, y in reversed(r[:-1])])


def seams(p, rid, cx, base, w, h, at):
    """Lines running up a dome to its tip; `at`: how far out each starts, -1 to 1"""
    for t in at:
        p.detail(bezier((cx + t * w * .45, base - 6), (cx + t * w * .53, base - h * .28), (cx + t * w * .48, base - h * .62), (cx + t * w * .12, base - h * .90)), inside=rid)


def palm(p, name, cx, top, foot, s, flip=1, green=LEAF_GREEN, trunk_colour=BROWN):
    """A date palm: a ringed trunk and a crown of drooping fronds"""
    lean = 14 * flip
    trunk = Polygon([(cx - 21 * s, top), (cx + 21 * s, top), (cx + lean + 25 * s, foot), (cx + lean - 25 * s, foot)])
    p.add(f'{name}-trunk', trunk, trunk_colour)
    for y in range(int(top + 46 * s), int(foot), int(34 * s)):
        k = (y - top) / (foot - top) * lean
        p.detail([(cx + k - 24 * s, y - 7), (cx + k, y + 5), (cx + k + 24 * s, y - 7)], inside=f'{name}-trunk')
    fronds, ribs = [], []
    for a, reach, drop in [(-1, 150, 96), (-1, 156, 10), (-1, 104, -74), (0, 0, -120), (1, 104, -74), (1, 156, 10), (1, 150, 96)]:
        if a == 0:
            tip = (cx + 8 * s, top - 128 * s); up = bezier((cx - 4, top), (cx - 34 * s, top - 40 * s), (cx - 22 * s, top - 96 * s), tip); dn = bezier(tip, (cx + 34 * s, top - 90 * s), (cx + 26 * s, top - 36 * s), (cx + 4, top))
        else:
            tip = (cx + a * reach * s, top + drop * s); rise = -92 if drop < 50 else -58
            up = bezier((cx, top - 6 * s), (cx + a * reach * .30 * s, top + (min(drop, 0) + rise * .75) * s), (cx + a * reach * .78 * s, top + (drop + rise * .72) * s), tip)
            dn = bezier(tip, (cx + a * reach * .74 * s, top + (drop + rise * .18) * s), (cx + a * reach * .34 * s, top + (min(drop, 0) * .5 + rise * .12) * s), (cx, top + 12 * s))
        fronds.append(Polygon(up + dn[1:]).buffer(0)); ribs.append([((u[0] + v[0]) / 2, (u[1] + v[1]) / 2) for u, v in zip(up, reversed(dn))][3:20])
    p.add(name, smooth(unary_union(fronds), 2), green)
    for r in ribs: p.detail(r, inside=name)


def big_rose(p, name, cx, cy, s, colour):
    """A garden rose: five soft outer petals round a curled heart"""
    petals = unary_union([circle(cx + 21 * s * math.cos(a), cy + 21 * s * math.sin(a), 22 * s) for a in [k * 2 * math.pi / 5 - math.pi / 2 for k in range(5)]])
    p.add(name, smooth(petals, 3), colour)
    heart = [(cx + (2 + 15 * t) * s * math.cos(3.6 * math.pi * t + .6), cy + (2 + 15 * t) * s * math.sin(3.6 * math.pi * t + .6)) for t in [k / 36 for k in range(37)]]
    p.detail(heart, inside=name)
    for k in range(5):
        a = k * 2 * math.pi / 5 - math.pi / 2 + math.pi / 5
        p.detail([(cx + r * s * math.cos(a + (r - 20) * .012), cy + r * s * math.sin(a + (r - 20) * .012)) for r in range(21, 38, 4)], inside=name)


def leaf_shape(x0, y0, x1, y1, wide):
    """A pointed leaf from its stalk to its tip, and its centre line"""
    dx, dy = x1 - x0, y1 - y0; n = math.hypot(dx, dy); nx, ny = -dy / n * wide, dx / n * wide
    a = bezier((x0, y0), (x0 + dx * .25 + nx, y0 + dy * .25 + ny), (x0 + dx * .7 + nx * .9, y0 + dy * .7 + ny * .9), (x1, y1))
    b = bezier((x1, y1), (x0 + dx * .7 - nx * .9, y0 + dy * .7 - ny * .9), (x0 + dx * .25 - nx, y0 + dy * .25 - ny), (x0, y0))
    return Polygon(a + b[1:]).buffer(0), [(x0 + dx * t, y0 + dy * t) for t in (.18, .8)]


def arch_at(c, foot, w, h, warp=None):
    pts = [(c - w / 2 + a, foot - b) for a, b in curve_arch(w, h)]
    return Polygon([warp(*q) for q in pts] if warp else pts).buffer(0)


def window(p, rid, c, foot, w, h, colour, wall=None, gap=16, stones=False, warp=None, bars=False):
    """A pointed window with a line round it on `wall`; stones: lines across the surround; bars: a simple lattice"""
    f = warp or (lambda x, y: (x, y))
    p.add(rid, arch_at(c, foot, w, h, warp), colour)
    if wall:
        out = [(c - w / 2 - gap + a, foot - b) for a, b in curve_arch(w + 2 * gap, h + gap * 1.2)]
        p.detail([f(*q) for q in out], inside=wall)
        if stones:
            i, o = curve_arch(w, h, 10), curve_arch(w + 2 * gap, h + gap * 1.2, 10)
            for k in range(2, len(i) - 2, 2):
                if k != len(i) // 2: p.detail([f(c - w / 2 + i[k][0], foot - i[k][1]), f(c - w / 2 - gap + o[k][0], foot - o[k][1])], inside=wall)
    if bars:
        p.detail([f(c, foot), f(c, foot - h)], inside=rid); p.detail([f(c - w / 2, foot - h * .42), f(c + w / 2, foot - h * .42)], inside=rid)


def merlons(x0, x1, y, n, tall=26, drop=44):
    """A crown-edged parapet from x0 to x1; `y` the foot of its points"""
    pitch = (x1 - x0) / n; q = [(x0, y + drop)]
    for k in range(n):
        a = x0 + k * pitch
        q += [(a, y), (a + pitch * .16, y)] + bezier((a + pitch * .16, y), (a + pitch * .10, y - tall * .5), (a + pitch * .44, y - tall * .58), (a + pitch * .5, y - tall), 8) + bezier((a + pitch * .5, y - tall), (a + pitch * .56, y - tall * .58), (a + pitch * .9, y - tall * .5), (a + pitch * .84, y), 8)[1:]
    return Polygon(q + [(x1, y), (x1, y + drop)]).buffer(0)


def collar(cx, y, top, foot, h):
    """A balcony: a rail with a cup under it, `top` and `foot` its half widths"""
    return smooth(poly((cx - top, y), (cx + top, y), (cx + top, y + h * .42), (cx + foot, y + h), (cx - foot, y + h), (cx - top, y + h * .42)), 3)


def collar_lines(p, rid, cx, y, top, h, n=3):
    p.detail([(cx - top, y + h * .46), (cx + top, y + h * .46)], inside=rid)
    for k in range(-n + 1, n): p.detail([(cx + k * top / n, y), (cx + k * top / n, y + h * .46)], inside=rid)


def bloom(p, name, cx, cy, s, colour, rot=0):
    """A five-petalled blossom, each petal softly notched, with fine lines at its heart"""
    pts = []
    for k in range(5):
        a = math.radians(rot - 90 + k * 72)
        def P(r, t): return (cx + s * r * math.cos(a + t), cy + s * r * math.sin(a + t))
        pts += bezier(P(16, -.628), P(28, -.66), P(47, -.60), P(46, -.16), 10) + bezier(P(46, -.16), P(45, -.08), P(42, -.03), P(41, 0), 4)[1:] + bezier(P(41, 0), P(42, .03), P(45, .08), P(46, .16), 4)[1:] + bezier(P(46, .16), P(47, .60), P(28, .66), P(16, .628), 10)[1:]
    p.add(name, Polygon(pts).buffer(0), colour)
    for k in range(5):
        a = math.radians(rot - 90 + k * 72)
        p.detail([(cx + s * 7 * math.cos(a), cy + s * 7 * math.sin(a)), (cx + s * 22 * math.cos(a), cy + s * 22 * math.sin(a))], inside=name)


def butterfly(p, name, cx, cy, s, upper, lower, tilt=0):
    def T(g): return affinity.translate(affinity.rotate(affinity.scale(g, s, s, origin=(0, 0)), tilt, origin=(0, 0)), cx, cy)
    up = bezier((4, -4), (14, -46), (52, -62), (66, -44)) + bezier((66, -44), (74, -24), (48, 0), (4, 4))[1:]
    lo = bezier((4, 2), (40, 2), (56, 18), (46, 34)) + bezier((46, 34), (34, 48), (12, 34), (4, 8))[1:]
    both = lambda q: unary_union([Polygon(q).buffer(0), Polygon([(-x, y) for x, y in q]).buffer(0), box(-5, -3, 5, 6)])
    p.add(f'{name}-low', T(both(lo)), lower); p.add(name, T(both(up)), upper)
    for q in ([(0, -16), (0, 26)], bezier((0, -16), (-4, -30), (-10, -36), (-16, -40), 8), bezier((0, -16), (4, -30), (10, -36), (16, -40), 8)): p.detail(list(T(LineString(q)).coords))
    for sg in (-1, 1): p.detail(list(T(LineString([(sg * 44 + 7 * math.cos(a), -34 + 7 * math.sin(a)) for a in [k * .7 for k in range(10)]])).coords), inside=name)


def cypress(p, name, cx, top, foot, w):
    h = foot - top
    p.add(f'{name}-trunk', rect(cx - 22, foot - 26, 44, 78), BROWN)
    side = bezier((cx, top), (cx + w * .16, top + h * .14), (cx + w * .60, top + h * .56), (cx + w * .50, top + h * .86)) + bezier((cx + w * .50, top + h * .86), (cx + w * .44, foot), (cx + w * .2, foot + 6), (cx, foot + 6))[1:]
    p.add(name, Polygon(side + [(2 * cx - x, y) for x, y in reversed(side)][1:-1]).buffer(0), LEAF_GREEN)
    for dx, y0, y1 in ((-.10, .30, .46), (.12, .42, .58), (-.22, .55, .72), (.02, .62, .80), (.27, .66, .82), (-.08, .16, .28)):
        p.detail(bezier((cx + dx * w, top + h * y1), (cx + dx * w - 7, top + h * (y1 * .6 + y0 * .4)), (cx + dx * w - 2, top + h * (y0 * .8 + y1 * .2)), (cx + dx * w + 8, top + h * y0)), inside=name)


def big_bush(p, name, cx, base, w, h, colour=LEAF_GREEN):
    puffs = [ellipse(cx + x * w, base - y * h, rx * w, ry * h) for x, y, rx, ry in ((-.34, .34, .17, .34), (-.17, .62, .19, .36), (.05, .70, .20, .32), (.25, .52, .18, .36), (.38, .28, .13, .28), (0, .3, .36, .4))]
    p.add(name, smooth(unary_union(puffs + [box(cx - w * .46, base - h * .26, cx + w * .46, base + 8)]), 5).intersection(PAGE), colour)
    for x, y in ((-.36, .22), (-.02, .22), (.36, .16), (-.12, .84), (.12, .92)):
        p.detail([(cx + x * w + 15 * math.cos(math.radians(a)), base - y * h + 11 * math.sin(math.radians(a))) for a in range(200, 341, 14)], inside=name)


def birds(p, spots):
    """Little birds far off, as two curved strokes each"""
    for x, y, s in spots:
        p.detail(bezier((x - 24 * s, y - 8 * s), (x - 14 * s, y - 16 * s), (x - 5 * s, y - 10 * s), (x, y), 8)); p.detail(bezier((x, y), (x + 5 * s, y - 10 * s), (x + 14 * s, y - 16 * s), (x + 24 * s, y - 8 * s), 8))


def date_palm(p, n, cx, top, foot, s, flip=1):
    """A palm in the three parts these pages have always had: trunk, fronds, dates"""
    q = Page(); palm(q, 'x', cx, top, foot, s, flip)
    p.add(f'r-palm-{n}-trunk', q.regions[0][1], BROWN)
    p.add(f'r-palm-{n}-dates', unary_union([smooth(ellipse(cx + sg * 30 * s, top + 34 * s, 19 * s, 33 * s, rot=-sg * 14), 1) for sg in (-1, 1)]), ORANGE)
    for sg in (-1, 1):
        for a, b in ((-6, 18), (6, 30), (-4, 44)): p.detail([(cx + sg * 30 * s + a * s - 5, top + b * s), (cx + sg * 30 * s + a * s + 5, top + b * s)], inside=f'r-palm-{n}-dates')
    p.add(f'r-palm-{n}-fronds', q.regions[1][1], LEAF_GREEN)
    for ins, ln in q.details: p.detail(list(ln.coords), inside=f'r-palm-{n}-trunk' if ins == 'x-trunk' else f'r-palm-{n}-fronds')


def tulip_bits(cx, base, tall, s, lean=0.0):
    """A tulip as pieces: its leaves, its cup, the cup's lines and the leaves' lines"""
    q = Page(); tulip(q, 'x', cx, base, tall, s, ROSE, lean)
    return q.regions[0][1], q.regions[1][1], [list(l.coords) for i, l in q.details if i == 'x'], [list(l.coords) for i, l in q.details if i == 'x-leaves']


def half_dome(cx, base, w, h):
    """A low Ottoman dome"""
    r = bezier((w / 2, 0), (w * .50, -h * .56), (w * .28, -h * .98), (0, -h))
    return Polygon([(cx + x, base + y) for x, y in r] + [(cx - x, base + y) for x, y in reversed(r[:-1])])


def ribs(p, rid, cx, base, w, h, at):
    for t in at: p.detail(bezier((cx + t * w / 2, base - 4), (cx + t * w * .50, base - h * .52), (cx + t * w * .30, base - h * .86), (cx + t * w * .06, base - h * .94)), inside=rid)


def dome_lattice(p, rid, cx, base, w, h, n=8, twist=1.5):
    """A net of crossing curves over a full_dome"""
    shape = full_dome(cx, base, w, h)
    def half(y):
        c = shape.intersection(LineString([(cx, y), (cx + w, y)])); return c.length
    for sg in (-1, 1):
        for k in range(-n, n + 1):
            seg = []
            for m in range(0, 25):
                f = m / 24 * .92; a = (k / n) * math.pi * 1.0 + sg * twist * f
                if abs(a) < math.pi / 2 - .06: y = base - 5 - f * h; seg.append((cx + half(y) * math.sin(a), y))
                elif len(seg) > 1: p.detail(seg, inside=rid); seg = []
                else: seg = []
            if len(seg) > 1: p.detail(seg, inside=rid)


def duck(p, name, cx, base, s, body, wing, flip=1):
    def T(l): return [(cx + x * s * flip, base + y * s) for x, y in l]
    b = bezier((62, -92), (92, -92), (94, -58), (74, -48)) + bezier((74, -48), (92, -30), (76, 0), (30, 0))[1:] + bezier((30, 0), (-30, 0), (-66, -4), (-82, -48))[1:] + bezier((-82, -48), (-56, -34), (-20, -40), (22, -42))[1:] + bezier((22, -42), (46, -44), (28, -92), (62, -92))[1:]
    p.add(f'{name}-beak', smooth(Polygon(T(bezier((78, -80), (92, -84), (120, -76), (124, -66)) + bezier((124, -66), (112, -56), (92, -56), (76, -58))[1:])).buffer(0), 1), ORANGE) if s > 1.2 else p.detail(T([(88, -76), (108, -70), (86, -62)]))
    p.add(name, smooth(Polygon(T(b)).buffer(0), 2), body)
    p.add(f'{name}-wing', smooth(Polygon(T(bezier((30, -34), (12, -56), (-30, -54), (-64, -50)) + bezier((-64, -50), (-48, -6), (14, 2), (30, -34))[1:])).buffer(0), 1.5), wing)
    p.detail(T([(68, -74), (69, -73)])); p.detail(T(bezier((-34, -28), (-18, -20), (-4, -20), (8, -26))), inside=f'{name}-wing')


def curls(top, amp, period, off):
    """The top edge of a sea of curling waves, left to right"""
    pts = [(-5, top)]; x = -off
    while x < W + period:
        P = lambda a, b: (x + a * period, top - b * amp)
        pts += bezier(P(0, 0), P(.26, .02), P(.40, 1.0), P(.62, 1.0), 12) + bezier(P(.62, 1.0), P(.80, 1.0), P(.90, .72), P(.86, .44), 8)[1:] + bezier(P(.86, .44), P(.80, .62), P(.68, .60), P(.68, .38), 8)[1:] + bezier(P(.68, .38), P(.70, .10), P(.84, 0), P(1, 0), 8)[1:]
        x += period
    return pts


def tree(p, n, cx, base, w, h, colour=LEAF_GREEN):
    p.add(f'r-tree-{n}-trunk', Polygon([(cx - 22, base - h * .5), (cx + 22, base - h * .5), (cx + 26, base - 12), (cx + 40, base), (cx - 40, base), (cx - 26, base - 12)]), BROWN)
    puffs = [ellipse(cx + x * w, base - y * h, r * w, r * w * .9) for x, y, r in ((-.28, .52, .24), (.28, .52, .24), (-.18, .76, .24), (.18, .78, .24), (0, .58, .28), (0, .88, .20))]
    p.add(f'r-tree-{n}', smooth(unary_union(puffs), 5).intersection(PAGE), colour)
    for x, y in ((-.26, .52), (.04, .62), (.28, .54), (-.12, .82), (.20, .84)): p.detail([(cx + x * w + 15 * math.cos(math.radians(a)), base - y * h + 12 * math.sin(math.radians(a))) for a in range(200, 341, 14)], inside=f'r-tree-{n}')


def bands(p, ys, colours):
    """A sunset sky in gently waving bands"""
    p.add('r-sky', PAGE, colours[0])
    for i, (y, c) in enumerate(zip(ys, colours[1:]), 2): p.add(f'r-sky-{i}', wavy_band(y, 9, 1.4, phase=i), c)


def rock_shape(cx, base, w, h, seed=0):
    k = [(-.5, 0), (-.46, .34), (-.30, .70), (-.06, .98), (.16, 1.0), (.30, .74), (.44, .48), (.5, 0)] if not seed else [(-.5, 0), (-.42, .50), (-.22, .78), (-.04, .92), (.14, .84), (.34, .96), (.46, .42), (.5, 0)]
    return smooth(Polygon([(cx + x * w, base - y * h) for x, y in k]), 6)


def ripple(p, rid, x, y, l):
    """A small wave line on water, `l` half its width"""
    p.detail(bezier((x - l, y), (x - l * .7, y - 7), (x - l * .35, y - 7), (x, y), 8) + bezier((x, y), (x + l * .35, y + 7), (x + l * .7, y + 7), (x + l, y), 8)[1:], inside=rid)
