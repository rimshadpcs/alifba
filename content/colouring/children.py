# The children of "Kind hearts", redrawn (December 2026): modestly dressed, with real hands, lively eyes and a tilt of
# the head. Made to docs/colouring-page-format.md (Faces). A girl wears a long dress and a draped hijab; a boy a thobe,
# or a shirt and trousers, with a kufi or his own hair. Skin is its own region, named r-skin-..., and the face is drawn
# in the lines. Nothing here is a grown-up. At size 1 a child is about 465 units tall.
import math
from draw_lib import *
from shapes import *
from shapely.geometry import MultiPoint

SKIN = ['#F9DCC4', '#F1C29B', '#D9A06F', '#B5784A', '#8A5634', '#5E3A24']
BLACK_HAIR = '#2B2B33'


def chain(*segs, n=18):
    """Bezier pieces joined end to end: each is (p0, p1, p2, p3), or a plain point"""
    out = []
    for q in segs:
        pts = bezier(*q, n) if isinstance(q[0], tuple) else [q]
        out += pts[1:] if out and out[-1] == pts[0] else pts
    return out


class Frame:
    """Turns a drawing made round (0, 0) into its place on the page: scaled, tilted about `pivot`, then moved"""
    def __init__(self, x, y, s, tilt=0, pivot=(0, 0), flip=1):
        self.x, self.y, self.s, self.flip = x, y, s, flip
        self.c, self.n, self.p = math.cos(math.radians(tilt)), math.sin(math.radians(tilt)), pivot

    def pt(self, q):
        x, y = q[0] - self.p[0], q[1] - self.p[1]
        x, y = x * self.c - y * self.n + self.p[0], x * self.n + y * self.c + self.p[1]
        return (self.x + x * self.s * self.flip, self.y + y * self.s)

    def pts(self, l): return [self.pt(q) for q in l]
    def poly(self, l): return Polygon(self.pts(l)).buffer(0)


def ribbon(a, e, b, w0, w1, w2):
    """A sleeve: a curve from a, bending at e, to b, its half width going from w0 through w1 to w2"""
    left, right = [], []
    for k in range(25):
        t = k / 24
        x = (1 - t) ** 2 * a[0] + 2 * (1 - t) * t * e[0] + t * t * b[0]; y = (1 - t) ** 2 * a[1] + 2 * (1 - t) * t * e[1] + t * t * b[1]
        dx = 2 * (1 - t) * (e[0] - a[0]) + 2 * t * (b[0] - e[0]); dy = 2 * (1 - t) * (e[1] - a[1]) + 2 * t * (b[1] - e[1])
        n = math.hypot(dx, dy) or 1; w = w0 + (w1 - w0) * t * 2 if t < .5 else w1 + (w2 - w1) * (t * 2 - 1)
        left.append((x - dy / n * w, y + dx / n * w)); right.append((x + dy / n * w, y - dx / n * w))
    return unary_union([Polygon(left + right[::-1]).buffer(0), Point(a).buffer(w0)]), [left[-3], right[-3]], math.degrees(math.atan2(dy, dx))


def hand(kind, at, angle, s, thumb=1):
    """A child's hand at a wrist, its fingers pointing along `angle`: 'open' (waving), 'mitt' (resting), 'cup'
    (raised in dua) or 'grip' (closed round something). `thumb`: 1 or -1, which side it is on. Returns the shape and its finger lines."""
    f = lambda g: affinity.translate(affinity.rotate(affinity.scale(g, s, s * thumb, origin=(0, 0)), angle, origin=(0, 0)), *at)
    if kind == 'open':
        parts = [ellipse(17, 0, 21, 21), LineString([(8, -10), (17, -33)]).buffer(8)] + [LineString([(20, y), (52 - abs(i - 1.4) * 4, y * 1.62)]).buffer(6.8) for i, y in enumerate((-14, -4.6, 4.8, 14))]
        return f(smooth(unary_union(parts), 1)), []
    if kind == 'cup':       # an open palm turned up, its fingers together, as in dua
        return f(smooth(unary_union([rounded(-2, -20, 62, 40, 18), LineString([(12, -14), (34, -32)]).buffer(8)]), 1.5)), [f(LineString([(36, y), (56, y)])) for y in (-7, 6)]
    if kind == 'grip':
        return f(smooth(unary_union([rounded(-4, -21, 42, 42, 15), ellipse(16, -18, 13, 9)]), 1.5)), [f(LineString([(22, y), (38, y)])) for y in (-6, 7)]
    return f(smooth(unary_union([ellipse(18, 0, 26, 20), LineString([(8, -10), (24, -23)]).buffer(8)]), 1.5)), [f(LineString([(33, y), (43, y * 1.1)])) for y in (-4, 6)]


def eyes_and_smile(p, rid, F, happy=False, look=0, mouth='smile', low=0):
    """The face, in the lines. `look` turns the features to one side; `happy` closes the eyes; `low` moves it down"""
    d = lambda l: p.detail(F.pts(l), inside=rid)
    turn = lambda x: x + look * (1 - abs(x) / 90)
    for sg in (-1, 1):
        ex, ey = turn(sg * 25), 3 + low
        d(chain(((ex - 11, ey - 23 + (3 if sg < 0 else 0)), (ex - 5, ey - 29), (ex + 5, ey - 29), (ex + 11, ey - 23 + (3 if sg > 0 else 0))), n=8))
        if happy:
            d(chain(((ex - 10, ey), (ex - 6, ey + 8), (ex + 6, ey + 8), (ex + 10, ey)), n=8))
        else:       # a tall round eye, filled in by the lines
            for k in (1, .62, .25): d([(ex + 5 * k * math.cos(a), ey + 8.4 * k * math.sin(a)) for a in [j * math.pi / 9 for j in range(19)]])
    nx = turn(0) + look * .3; d(chain(((nx - 4, 17 + low), (nx - 2, 21 + low), (nx + 2, 21 + low), (nx + 4, 17 + low)), n=6))
    if mouth == 'open':
        d(chain(((nx - 14, 30 + low), (nx - 6, 33 + low), (nx + 6, 33 + low), (nx + 14, 30 + low)), ((nx + 14, 30 + low), (nx + 12, 48 + low), (nx - 12, 48 + low), (nx - 14, 30 + low)), n=10))
    else:
        d(chain(((nx - 15, 30 + low), (nx - 8, 40 + low), (nx + 8, 40 + low), (nx + 15, 30 + low)), n=10))


FACE = lambda top: chain(((0, top), (36, top), (58, -36), (58, -2)), ((58, -2), (58, 30), (34, 61), (0, 62)), ((0, 62), (-34, 61), (-58, 30), (-58, -2)), ((-58, -2), (-58, -36), (-36, top), (0, top)))


def _arms(p, rid, body, F, s, arms, cuff=25):
    """Both sleeves joined to the body. `arms`: two of (elbow, wrist) in the child's own measures. Returns the shape, and
    for each hand where its wrist is and which way it points"""
    shapes, cuffs, wrists = [], [], []
    for sg, (e, w) in zip((-1, 1), arms):
        g, c, a = ribbon(F.pt((sg * 47, -262)), F.pt(e), F.pt(w), 25 * s, 23 * s, cuff * s)
        shapes.append(g); cuffs.append(c); wrists.append((F.pt(w), a))
    p.add(rid, smooth(unary_union([body] + shapes), 2), p._colour)
    for g in shapes:       # where a sleeve lies over the body, its edge; not across the shoulder
        edge = g.boundary.intersection(body.buffer(-2)).difference(Polygon(F.pts([(-120, -330), (120, -330), (120, -248), (-120, -248)])))
        for l in (edge.geoms if hasattr(edge, 'geoms') else [edge]):
            if l.geom_type == 'LineString' and l.length > 14: p.detail(list(l.coords), inside=rid)
    for c in cuffs: p.detail(c, inside=rid)
    return wrists


def _hands(p, base, wrists, hands, skin, s, hold):
    if hold: hold([w[0] for w in wrists])
    for k, ((at, a), h) in enumerate(zip(wrists, hands), 1):
        kind, turn, th = (h + (None, None))[:3] if isinstance(h, tuple) else (h, None, None)
        g, lines = hand(kind, at, a + (turn or 0), max(s, .92), th or ((1 if k == 2 else -1) * (-1 if kind == 'mitt' else 1)))
        rid = f'r-skin-{base}-hand-{k}'; p.add(rid, g, skin)
        for l in lines: p.detail(list(l.coords), inside=rid)


def _shoes(p, name, F, colour, apart=31):
    for k, sg in enumerate((-1, 1), 1):
        x = sg * apart
        p.add(f'{name}-shoe-{k}', smooth(F.poly(chain(((x - 26, -2), (x - 34, -20), (x - 26 - sg * 3, -44), (x - sg * 2, -56)), ((x - sg * 2, -56), (x + 26 - sg * 3, -44), (x + 34, -20), (x + 26, -2)))), 2), colour)
        p.detail(F.pts([(x - 30, -11), (x + 30, -11)]), inside=f'{name}-shoe-{k}')


def _pattern(p, rid, F, kind, spots):
    for x, y in spots:
        if kind == 'flowers':
            for a in range(0, 180, 60): p.detail(F.pts([(x - 6 * math.cos(math.radians(a)), y - 6 * math.sin(math.radians(a))), (x + 6 * math.cos(math.radians(a)), y + 6 * math.sin(math.radians(a)))]), inside=rid)
        elif kind == 'dots': p.detail(F.pts([(x, y), (x + 1, y)]), inside=rid)
        elif kind == 'diamonds': p.detail(F.pts([(x - 6, y), (x, y - 8), (x + 6, y), (x, y + 8), (x - 6, y)]), inside=rid)


def girl(p, name, cx, ground, s, skin, hijab, dress, shoes, arms, hands, hold=None, tilt=0, look=0, happy=False, mouth='smile', pattern='flowers', drape=1, sit=False, behind=None):
    F = Frame(cx, ground, s); base = name[2:]
    if sit:      # kneeling on a mat, her dress spread round her
        body = unary_union([F.poly(chain((-56, -292), ((-56, -292), (-74, -210), (-86, -150), (-96, -100)), (96, -100), ((96, -100), (86, -150), (74, -210), (56, -292)))),
                            F.poly(chain(((0, -150), (112, -150), (166, -100), (168, -46)), ((168, -46), (168, -6), (96, 0), (0, 0)), ((0, 0), (-96, 0), (-168, -6), (-170, -46)), ((-170, -46), (-166, -100), (-112, -150), (0, -150))))])
    else:
        _shoes(p, name, F, shoes)
        body = F.poly(chain((-54, -292), ((-54, -292), (-72, -210), (-88, -120), (-104, -46)), ((-104, -46), (-60, -34), (-26, -46), (4, -38)), ((4, -38), (36, -30), (70, -46), (104, -46)), ((104, -46), (88, -120), (72, -210), (54, -292))))
    p._colour = dress; rid = f'{name}-dress'
    wrists = _arms(p, rid, smooth(body, 3), F, s, arms)
    d = lambda l: p.detail(F.pts(l), inside=rid)
    if sit:
        d(chain(((-150, -28), (-104, -58), (-50, -58), (-8, -26)))); d(chain(((150, -28), (104, -58), (50, -58), (8, -26))))
    else:
        d(chain(((-98, -70), (-58, -58), (-26, -70), (4, -62)), ((4, -62), (36, -54), (66, -70), (98, -70))))
        d(chain(((-30, -150), (-34, -120), (-40, -98), (-42, -78)))); d(chain(((34, -160), (40, -126), (44, -100), (46, -78))))
        _pattern(p, rid, F, pattern, [(-4, -104), (-66, -104), (74, -112), (4, -146), (-48, -178), (58, -186)])
    _hands(p, base, wrists, hands, skin, s, hold)
    G = Frame(cx, ground - 372 * s, s, tilt, (0, 66)); m = drape
    crown = G.poly(chain(((0, -90), (56, -92), (88, -58), (86, -4)), ((86, -4), (85, 34), (78, 56), (70, 78)), (-70, 78), ((-70, 78), (-78, 56), (-85, 34), (-86, -4)), ((-86, -4), (-88, -58), (-56, -92), (0, -90))))
    E = Frame(cx, ground - 372 * s, s, 0, (0, 0), m)
    shawl = E.poly(chain((-68, 62), ((-68, 62), (-90, 78), (-106, 102), (-104, 132)), ((-104, 132), (-70, 150), (-34, 146), (-6, 158)), ((-6, 158), (24, 184), (62, 176), (84, 158)), ((84, 158), (102, 144), (108, 106), (92, 86)), ((92, 86), (82, 74), (74, 70), (68, 62))))
    hid = f'{name}-hijab'; p.add(hid, smooth(unary_union([crown, shawl]), 3), hijab)
    p.detail(E.pts(chain(((-52, 64), (-20, 92), (40, 92), (94, 98)))), inside=hid); p.detail(E.pts(chain(((-76, 86), (-30, 126), (30, 124), (88, 132)))), inside=hid)
    fid = f'r-skin-{base}-face'; p.add(fid, G.poly(FACE(-50)), skin)
    p.detail(G.pts(chain(((-68, -18), (-62, -52), (-36, -67), (0, -67)), ((0, -67), (36, -67), (62, -52), (68, -18)))), inside=hid)
    eyes_and_smile(p, fid, G, happy, look, mouth)
    return wrists


def boy(p, name, cx, ground, s, skin, shoes, arms, hands, thobe=None, shirt=None, trousers=None, kufi=None, hair=None, hold=None, tilt=0, look=0, happy=False, mouth='smile', stripes=False):
    F = Frame(cx, ground, s); base = name[2:]
    _shoes(p, name, F, shoes, 29)
    if thobe:
        body = F.poly(chain((-34, -302), ((-34, -302), (-62, -292), (-68, -200), (-80, -48)), ((-80, -48), (-40, -40), (40, -40), (80, -48)), ((80, -48), (68, -200), (62, -292), (34, -302))))
        rid, p._colour = f'{name}-thobe', thobe
    else:
        legs = unary_union([F.poly([(-62, -170), (62, -170), (62, -44), (7, -44), (1, -118), (-1, -118), (-7, -44), (-62, -44)])])
        p.add(f'{name}-trousers', smooth(legs, 2), trousers)
        for a, b in ((-62, -7), (7, 62)): p.detail(F.pts([(a, -60), (b, -60)]), inside=f'{name}-trousers')
        body = F.poly(chain((-34, -302), ((-34, -302), (-62, -292), (-68, -220), (-70, -140)), ((-70, -140), (-30, -132), (30, -132), (70, -140)), ((70, -140), (68, -220), (62, -292), (34, -302))))
        rid, p._colour = f'{name}-shirt', shirt
    wrists = _arms(p, rid, smooth(body, 3), F, s, arms, 23)
    d = lambda l: p.detail(F.pts(l), inside=rid)
    if thobe:
        d([(-9, -290), (-9, -206), (9, -206), (9, -290)]); [d([(0, y), (.5, y)]) for y in (-266, -244, -222)]
        d(chain(((-76, -66), (-38, -58), (38, -58), (76, -66)))); d(chain(((-30, -150), (-32, -120), (-34, -96), (-34, -78)))); d(chain(((32, -160), (34, -126), (36, -100), (36, -78))))
    elif stripes:
        for y in (-236, -206, -176): d(chain(((-80, y), (-30, y + 8), (30, y + 8), (80, y))))
    else:
        d(chain(((-68, -156), (-30, -148), (30, -148), (68, -156)))); d([(16, -232), (16, -208), (28, -200), (40, -208), (40, -232), (16, -232)])
    _hands(p, base, wrists, hands, skin, s, hold)
    G = Frame(cx, ground - 364 * s, s, tilt, (0, 66)); fid = f'r-skin-{base}-face'
    head = unary_union([G.poly(FACE(-70))] + [Point(G.pt((sg * 61, 6))).buffer(13.5 * s) for sg in (-1, 1)] + [G.poly([(-22, 50), (22, 50), (22, 84), (-22, 84)])])
    collar_ = G.poly(chain((-40, 66), ((-40, 66), (-20, 78), (20, 78), (40, 66)), ((40, 66), (46, 78), (46, 88), (40, 94)), ((40, 94), (16, 100), (-16, 100), (-40, 94)), ((-40, 94), (-46, 88), (-46, 78), (-40, 66))))
    p.add(fid, smooth(head, 1.5).difference(collar_), skin)
    p.details.append((rid, collar_.boundary))
    p.detail(G.pts(chain(((-26, 58), (-10, 64), (10, 64), (26, 58)))), inside=fid)
    if kufi:
        kid = f'{name}-kufi'
        p.add(kid, smooth(G.poly(chain(((-63, -22), (-70, -60), (-58, -92), (0, -94)), ((0, -94), (58, -92), (70, -60), (63, -22)), ((63, -22), (30, -33), (-30, -33), (-63, -22)))), 2), kufi)
        p.detail(G.pts(chain(((-65, -42), (-30, -53), (30, -53), (65, -42)))), inside=kid)
        for x in (-38, -13, 13, 38): y = -72 + abs(x) * .06; p.detail(G.pts([(x - 7, y), (x, y - 9), (x + 7, y), (x, y + 9), (x - 7, y)]), inside=kid)
        eyes_and_smile(p, fid, G, happy, look, mouth, 4)
    else:
        h = G.poly(chain(((-66, 8), (-86, -40), (-66, -96), (-14, -92)), ((-14, -92), (-4, -106), (22, -106), (34, -92)), ((34, -92), (76, -86), (84, -40), (66, 8)), ((66, 8), (56, 4), (57, -22), (50, -32)), ((50, -32), (40, -22), (24, -22), (14, -36)), ((14, -36), (2, -22), (-16, -22), (-24, -36)), ((-24, -36), (-32, -24), (-44, -24), (-52, -30)), ((-52, -30), (-57, -22), (-56, 4), (-66, 8))))
        p.add(f'{name}-hair', smooth(h, 1.5), hair)
        for q in (((-40, -48), (-34, -66), (-20, -76), (-4, -80)), ((24, -50), (30, -62), (28, -74), (20, -82)), ((52, -48), (54, -60), (50, -70), (44, -76))): p.detail(G.pts(chain(q)), inside=f'{name}-hair')
        eyes_and_smile(p, fid, G, happy, look, mouth, 8)
    return wrists
