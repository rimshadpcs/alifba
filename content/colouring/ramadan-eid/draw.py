# Draws the ten pages of "Ramadan and Eid" into this folder. The palms' leaves, tulips, masjids and small shapes come
# from creatures.py, scenery.py and shapes.py, the rest from draw_lib.py. No people and no words; only the sheep has a face.
#
#   python3 -B draw.py            every page (needs shapely; -B keeps Python's cache folder out of content/)
#   python3 -B draw.py lanterns   just the pages named
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from creatures import *  # noqa: E402,F401,F403

HERE = os.path.dirname(os.path.abspath(__file__))


# ---- shapes these pages share ----

def at(cx, cy, r, deg): a = math.radians(deg); return (cx + r * math.cos(a), cy + r * math.sin(a))
def ring_pts(cx, cy, r, n=24, a0=0, a1=360): return [at(cx, cy, r, a0 + (a1 - a0) * i / n) for i in range(n + 1)]
def diamond(cx, cy, rx, ry=None): ry = ry or rx; return poly((cx, cy - ry), (cx + rx, cy), (cx, cy + ry), (cx - rx, cy))
def edge(g): return list(g.exterior.coords)
def parts(g): return list(g.geoms) if hasattr(g, 'geoms') else [g]
def star(cx, cy, r, turn=0): return smooth(Polygon([at(cx, cy, r * .5 if k % 2 else r, -90 + turn + 36 * k) for k in range(10)]), 2.5)
def crescent(cx, cy, r, bite=.42, tilt=-32, cut=.87): x, y = at(cx, cy, r * bite, tilt); return smooth(circle(cx, cy, r).difference(circle(x, y, r * cut)), 1.5)

def moon(p, rid, cx, cy, r, colour=BUTTER_YELLOW):
    p.add(rid, crescent(cx, cy, r), colour)
    if r > 70: [p.detail(ring_pts(*at(cx, cy, r * .76, a), r * .07, 14), inside=rid) for a in (122, 158)]

def stars(p, spots, name='r-star'):
    for i, (x, y, r) in enumerate(spots, 1): p.add(f'{name}-{i}', star(x, y, r, (i * 13) % 30 - 15), SUNFLOWER)

def twinkles(p, spots, r=10):
    for x, y in spots: p.detail([(x - r, y), (x + r, y)]); p.detail([(x, y - r), (x, y + r)])

def zigzag(p, rid, x0, y, x1, n, amp): p.detail([(x0 + (x1 - x0) * k / n, y + (amp if k % 2 else -amp)) for k in range(n + 1)], inside=rid)
def grass_marks(p, rid, spots):
    for x, y in spots: [p.detail([(x + a, y), (x + a * 1.7, y - 15 + abs(a) * .5)], inside=rid) for a in (-7, 0, 7)]
def sparks(p, rid, spots, r=9):
    for x, y in spots: [p.detail([at(x, y, 3, a), at(x, y, r, a)], inside=rid) for a in range(0, 360, 60)]
def arch_line(p, rid, c, foot, w, h): p.detail([(c - w / 2 + a, foot - b) for a, b in curve_arch(w, h)], inside=rid)

def palm3(p, name, x, y, foot, base, s):
    """The feathery date palm from Nature in three parts: trunk, leaves, dates. Its crown at x, y"""
    w = 20 * s; l = bezier((x, y), (x + (foot - x) * .1, y + (base - y) * .4), (x + (foot - x) * .6, y + (base - y) * .7), (foot, base), 20)
    p.add(f'{name}-trunk', smooth(Polygon([(a - w * (1 + .5 * k / 20), b) for k, (a, b) in enumerate(l)] + [(a + w * (1 + .5 * k / 20), b) for k, (a, b) in reversed(list(enumerate(l)))]), 2).intersection(PAGE), BROWN)
    for k in range(5, 20, 2): a, b = l[k]; e = w * (1 + .5 * k / 20); p.detail([(a - e, b - 7), (a, b + 6), (a + e, b - 7)], inside=f'{name}-trunk')
    q = Page(); [frond(q, f'{i}', x, y, x + a * s, y + b * s, sag * s, wd * s, LEAF_GREEN) for i, (a, b, sag, wd) in enumerate(((-118, -118, 34, 20), (118, -118, 34, 20), (-128, 86, 74, 25), (128, 86, 74, 25), (-176, 18, 72, 25), (176, 18, 72, 25), (-158, -58, 52, 25), (158, -58, 52, 25), (2, -140, 10, 25)))]
    g = [r[1] for r in q.regions]; rid = f'{name}-fronds'; p.add(rid, unary_union(g).intersection(PAGE), LEAF_GREEN)
    for i, f in enumerate(g):
        top = unary_union(g[i + 1:]) if i + 1 < len(g) else Polygon()
        for e in parts(f.exterior.difference(top)): p.detail(list(e.coords), inside=rid)
        for e in parts(LineString(q.details[i][1]).difference(top)):
            if e.length > 8: p.detail(list(e.coords), inside=rid)
    c = [circle(x + a * s, y + b * s, 15 * s) for a, b in ((-22, 14), (4, 12), (28, 18), (-12, 38), (15, 40), (2, 62))]
    p.add(f'{name}-dates', smooth(unary_union(c), 1), ORANGE); [p.details.append((f'{name}-dates', k.exterior.difference(unary_union([Point(0, 0).buffer(.1)] + c[i + 1:]).buffer(.5)))) for i, k in enumerate(c)]

def fanous(p, name, cx, top, s, cap_c, body_c, glass_c, trim_c, spire=False, starry=False):
    """A hanging Ramadan lantern from its ring down; `top` is where the cap begins. Gives back where it ends"""
    side, half, rr = max(30 * s, 42), 52 * s, max(20 * s, 24); hw = half + side; ch, bh = (116 if spire else 92) * s, max(28 * s, 44)
    p.add(f'{name}-ring', circle(cx, top - rr + 8, rr).difference(circle(cx, top - rr + 8, rr * .45)), trim_c); y = top + ch
    if spire:
        c = Polygon(bezier((cx, top), (cx + 10 * s, y - ch * .5), (cx + hw * .5, y - ch * .32), (cx + hw - 2, y)) + bezier((cx - hw + 2, y), (cx - hw * .5, y - ch * .32), (cx - 10 * s, y - ch * .5), (cx, top))).buffer(0); p.add(f'{name}-cap', smooth(c, 1.5), cap_c)
        for t in (-.45, 0, .45): p.detail(bezier((cx + t * hw, y - 4), (cx + t * hw * .7, y - ch * .35), (cx + t * hw * .2, y - ch * .45), (cx, y - ch * .72)), inside=f'{name}-cap')
    else: p.add(f'{name}-cap', smooth(full_dome(cx, y, 2 * hw - 16, ch * .97), 1.5), cap_c); seams(p, f'{name}-cap', cx, y, 2 * hw - 16, ch * .97, (-.55, 0, .55))
    y -= 4; p.add(f'{name}-band', rounded(cx - hw - 10, y, 2 * hw + 20, bh, 12), trim_c); zigzag(p, f'{name}-band', cx - hw, y + bh / 2, cx + hw, 14, 8)
    y += bh - 2; b = y + 196 * s
    for n, sg in (('left', -1), ('right', 1)):
        p.add(f'{name}-{n}', poly((cx + sg * half, y), (cx + sg * hw, y), (cx + sg * (half + side * .7), b), (cx + sg * half, b)), body_c); m = cx + sg * (half + side * .42)
        p.detail(edge(diamond(m, (y + b) / 2, 9, 24 * s + 4)), inside=f'{name}-{n}'); [p.detail(ring_pts(m, (y + b) / 2 + d * (52 * s + 8), 5, 12), inside=f'{name}-{n}') for d in (-1, 1)]
    p.add(f'{name}-front', rect(cx - half, y, 2 * half, b - y), body_c)
    if starry: p.add(f'{name}-window', star(cx, (y + b) / 2, half * .84), glass_c); [p.detail(ring_pts(cx + a * half * .66, (y + b) / 2 + d * 74 * s, 5, 12), inside=f'{name}-front') for a in (-1, 0, 1) for d in (-1, 1)]
    else:
        w, f = half * 1.34, b - 18 * s; p.add(f'{name}-window', arch_at(cx, f, w, 158 * s), glass_c)
        t, u = f - 78 * s, f - 26 * s; p.detail(bezier((cx, t), (cx + 26 * s, u - 18 * s), (cx + 18 * s, u), (cx, u)) + bezier((cx, u), (cx - 18 * s, u), (cx - 26 * s, u - 18 * s), (cx, t))[1:], inside=f'{name}-window')
    y = b - 4; k = half + side * .7 + 8; p.add(f'{name}-band-2', rounded(cx - k, y, 2 * k, bh, 12), trim_c); p.detail([(cx - k, y + bh / 2), (cx + k, y + bh / 2)], inside=f'{name}-band-2')
    y += bh - 4; a, c, h = half + side * .45, half * .40, 58 * s; p.add(f'{name}-base', smooth(Polygon(bezier((cx - a, y), (cx - a * .86, y + h * .75), (cx - c * 1.4, y + h * .6), (cx - c, y + h)) + bezier((cx + c, y + h), (cx + c * 1.4, y + h * .6), (cx + a * .86, y + h * .75), (cx + a, y))).buffer(0), 1), cap_c)
    [p.detail(bezier((cx + t * a, y + 4), (cx + t * a * .9, y + h * .5), (cx + t * c * 1.4, y + h * .6), (cx + t * c, y + h - 2)), inside=f'{name}-base') for t in (-.45, .45)]
    r = max(20 * s, 22); y += h + r - 4; p.add(f'{name}-tip', smooth(unary_union([circle(cx, y, r), poly((cx - r * .7, y + r * .6), (cx + r * .7, y + r * .6), (cx, y + r * 1.7))]), 1.5), trim_c); return y + r * 1.7

def ground_lantern(p, name, cx, base, cap_c, body_c, glass_c, trim_c, s=1.0, starry=False):
    """A lantern standing on the ground, with a ring to carry it by"""
    w = 100 * s; p.add(f'{name}-ring', circle(cx, base - 246 * s, 25).difference(circle(cx, base - 246 * s, 11)), trim_c)
    p.add(f'{name}-cap', smooth(full_dome(cx, base - 156 * s, w + 24 * s, 80 * s), 1.5), cap_c); seams(p, f'{name}-cap', cx, base - 156 * s, w + 24 * s, 80 * s, (-.5, 0, .5))
    p.add(f'{name}-body', rect(cx - w / 2, base - 160 * s, w, 126 * s), body_c)
    if starry: p.add(f'{name}-window', star(cx, base - 98 * s, 42 * s), glass_c)
    else: p.add(f'{name}-window', arch_at(cx, base - 48 * s, max(w * .6, 46), 100 * s), glass_c); t, u = base - 106 * s, base - 62 * s; p.detail(bezier((cx, t), (cx + 18 * s, u - 14 * s), (cx + 14 * s, u), (cx, u)) + bezier((cx, u), (cx - 14 * s, u), (cx - 18 * s, u - 14 * s), (cx, t))[1:], inside=f'{name}-window')
    h = 42; p.add(f'{name}-foot', smooth(poly((cx - w / 2 - 8, base - h), (cx + w / 2 + 8, base - h), (cx + w / 2 + 22, base), (cx - w / 2 - 22, base)), 2), trim_c); p.detail([(cx - w / 2 - 14, base - h / 2), (cx + w / 2 + 14, base - h / 2)], inside=f'{name}-foot')

def bow(p, name, cx, y, s, colour, tails=0, knot=True):
    """A ribbon bow: two loops with a crease in each, its tails, and a knot drawn in"""
    g = [Polygon([(cx + sg * a * s, y + b * s) for a, b in bezier((0, 0), (20, -62), (96, -58), (84, -12)) + bezier((84, -12), (70, 16), (24, 8), (0, 0))[1:]]).buffer(0) for sg in (-1, 1)]
    if tails: g += [Polygon([(cx + sg * a * s, y + b * s) for a, b in ((4, 0), (24, 0), (62, tails), (46, tails - 8), (30, tails + 6))]) for sg in (-1, 1)]
    p.add(name, smooth(unary_union(g + [circle(cx, y - 4 * s, 18 * s)]), 1.5), colour)
    for sg in (-1, 1): p.detail([(cx + sg * a * s, y + b * s) for a, b in bezier((22, -10), (38, -28), (56, -32), (66, -26), 8)], inside=name)
    if knot: p.detail(ring_pts(cx, y - 4 * s, 16 * s), inside=name)

def sag_y(x0, y0, x1, y1, sag, x): t = (x - x0) / (x1 - x0); return y0 + (y1 - y0) * t + sag * 4 * t * (1 - t)
def string(p, *a): x0, _, x1 = a[:3]; p.detail([(x0 + (x1 - x0) * k / 40, sag_y(*a, x0 + (x1 - x0) * k / 40)) for k in range(41)])

def pot(p, name, cx, base, w, h, colour, rim=None, cut=.72):
    """A clay pot with a rim; `rim`: the rim is a part of its own with that name"""
    body = poly((cx - w / 2, base - h + 16), (cx + w / 2, base - h + 16), (cx + w * cut / 2, base), (cx - w * cut / 2, base)); r = rounded(cx - w / 2 - 12, base - h, w + 24, max(44, h * .3) if rim else h * .28, 9)
    p.add(name, smooth(body if rim else unary_union([body, r]), 2), colour)
    if rim: p.add(rim, r, colour)
    else: p.detail([(cx - w / 2 - 12, base - h * .72), (cx + w / 2 + 12, base - h * .72)], inside=name)
    zigzag(p, name, cx - w * .42, base - h * .34, cx + w * .42, 8, h * .07)

def olive(p, name, cx, base, colour):
    """A little olive tree in a pot"""
    p.add(f'{name}-trunk', Polygon(bezier((cx - 24, base - 100), (cx - 30, base - 160), (cx + 10, base - 190), (cx - 8, base - 262)) + bezier((cx + 22, base - 262), (cx + 36, base - 190), (cx + 4, base - 160), (cx + 24, base - 100))), BROWN)
    g = [ellipse(cx + a, base + b, r, r * .84) for a, b, r in ((-58, -262, 50), (56, -266, 50), (-40, -318, 50), (40, -324, 50), (0, -282, 58), (2, -354, 40))]; p.add(f'{name}-crown', smooth(unary_union(g), 4).intersection(PAGE), SOFT_GREEN)
    for a, b, t in ((-70, -262, 20), (-34, -300, -40), (6, -268, 30), (58, -254, -25), (44, -312, 35), (2, -352, -20), (-58, -326, 40), (22, -230, -10)): x, y = cx + a, base + b; d = leaf_shape(*at(x, y, 13, t + 180), *at(x, y, 13, t), 6)[0]; p.detail(edge(d), inside=f'{name}-crown')
    pot(p, f'{name}-pot', cx, base, 112, 122, colour, rim=f'{name}-rim')


# ---- the pages ----

def ramadan_night():
    p = Page(); p.add('r-sky', PAGE, NAVY); gx, gy = 1226, 200
    p.add('r-glow', smooth(unary_union([circle(gx, gy, 168)] + [circle(*at(gx, gy, 166, 20 * k), 24) for k in range(18)]), 1), INDIGO); moon(p, 'r-moon', gx - 4, gy + 4, 126)
    stars(p, [(130, 100, 38), (356, 76, 34), (700, 112, 34), (330, 250, 32), (930, 86, 34), (1546, 560, 31), (978, 300, 32), (44, 580, 31), (1506, 90, 36)])
    twinkles(p, ((236, 170), (470, 150), (820, 60), (590, 70), (1012, 200), (1452, 230), (1540, 220), (400, 420), (1120, 500)))
    p.add('r-dunes', land([(0, 640), (300, 596), (700, 640), (1100, 596), (1600, 630)]), PURPLE); [p.detail(bezier((a, b), (a + 50, b - 14), (a + 110, b - 14), (a + 160, b + 2)), inside='r-dunes') for a, b in ((250, 660), (1060, 654), (1220, 690), (330, 706))]
    cx, b, s = 830, 742, 1.52; little_masjid(p, 'r-masjid', cx, b, s, WARM_CREAM, TEAL, SUNFLOWER, BUTTER_YELLOW, side=-1)
    for i, sg in enumerate((-1, 1), 1): x = cx + sg * 80 * s; p.add(f'r-masjid-window-{i}', arch_at(x, b - 26, 62, 92), BUTTER_YELLOW); p.detail([(x, b - 26), (x, b - 118)], inside=f'r-masjid-window-{i}'); p.detail([(x - 31, b - 64), (x + 31, b - 64)], inside=f'r-masjid-window-{i}')
    palm3(p, 'r-palm-1', 186, 404, 160, 830, 1.06); palm3(p, 'r-palm-2', 1410, 452, 1440, 830, 1.0)
    p.add('r-ground', land([(0, 746), (400, 730), (800, 742), (1200, 730), (1600, 746)]), INDIGO); grass_marks(p, 'r-ground', [(80, 850), (250, 850), (380, 870), (560, 840), (1150, 850), (1310, 836), (1540, 860), (1360, 878)])
    p.add('r-path', flow([(738, 792, 868), (790, 770, 890), (850, 716, 936), (905, 650, 1000)]), SAND); [p.detail([(600, y), (1040, y)], inside='r-path') for y in (770, 806, 852)]; [p.detail([(x, y0), (x + d, y1)], inside='r-path') for x, d, y0, y1 in ((830, 0, 742, 770), (800, -4, 770, 806), (862, 6, 770, 806), (830, 0, 806, 852), (780, -10, 852, 900), (880, 12, 852, 900))]
    big_bush(p, 'r-bush-1', 420, 786, 210, 116, FOREST); big_bush(p, 'r-bush-2', 1200, 786, 210, 116, FOREST)
    return p


def iftar_table():
    p = Page(); p.add('r-wall', PAGE, PEACH); sparks(p, 'r-wall', [(x, y) for x, y in ((90, 90), (90, 300), (420, 60), (500, 260), (440, 440), (110, 480), (1100, 260), (1180, 60), (1160, 440), (1510, 90), (1510, 300), (1490, 480))], 12)
    fr, inn = arch_at(800, 548, 440, 500), arch_at(800, 548, 356, 440); p.add('r-window-frame', fr.difference(inn), WARM_CREAM); p.add('r-window', inn, LAVENDER)
    p.detail([(800, 100), (800, 548)], inside='r-window'); p.detail([(600, 372), (1000, 372)], inside='r-window'); moon(p, 'r-window-moon', 868, 290, 58)
    stars(p, [(708, 300, 33), (704, 456, 32), (900, 458, 32)], 'r-window-star')
    for name, x, c, st in (('r-lantern-1', 264, TEAL, False), ('r-lantern-2', 1336, BERRY, True)): p.detail([(x, 0), (x, 54)]); fanous(p, name, x, 86, .82, c, BUTTER_YELLOW, SUNFLOWER, MUSTARD, starry=st)
    p.add('r-table', box(0, 548, W, H), MINT)
    # The cloth's embroidered edge along the front
    e = []
    for k in range(17): a = -12 + k * 96; e += bezier((a, 864), (a + 10, 842), (a + 86, 842), (a + 96, 864), 8)
    p.add('r-cloth-edge', Polygon([(-12, 910)] + e + [(1620, 910)]).buffer(0).intersection(PAGE), WARM_CREAM); [p.detail(edge(diamond(k * 96 + 36, 874, 11)), inside='r-cloth-edge') for k in range(17)]
    # Dates on a plate
    p.add('r-plate', ellipse(262, 762, 214, 58), WARM_CREAM); p.detail(edge(ellipse(262, 770, 178, 34)), inside='r-plate')
    for i, (dx, y, rot) in enumerate([(-74, 684, -14), (4, 676, 6), (82, 686, 16), (-118, 734, -8), (-38, 738, 10), (44, 738, -10), (124, 734, 10)], 1): p.add(f'r-date-{i}', ellipse(262 + dx, y, 45, 23, rot=rot), CHOCOLATE); a = math.radians(rot); p.detail([(262 + dx + t * math.cos(a) + 9 * math.sin(a), y + t * math.sin(a) - 9 * math.cos(a)) for t in (-26, -12, 0)], inside=f'r-date-{i}'); p.detail([(262 + dx + t * math.cos(a) - 6 * math.sin(a), y + t * math.sin(a) + 6 * math.cos(a)) for t in (4, 16, 28)], inside=f'r-date-{i}')
    # A jug of water and a glass
    p.add('r-jug-handle', LineString(bezier((620, 610), (706, 590), (704, 730), (616, 742))).buffer(12), SKY_BLUE)
    j = bezier((532, 806), (478, 760), (494, 670), (540, 634)) + bezier((540, 634), (552, 610), (546, 590), (506, 562))[1:] + [(612, 562)] + bezier((612, 562), (606, 590), (606, 612), (618, 634))[1:] + bezier((618, 634), (664, 670), (680, 760), (626, 806))[1:]
    p.add('r-jug', smooth(Polygon(j).buffer(0), 3), BABY_BLUE); p.detail([(538, 636), (620, 636)], inside='r-jug'); p.detail(bezier((490, 704), (540, 716), (620, 716), (668, 704)), inside='r-jug'); p.detail(bezier((512, 742), (516, 768), (526, 780), (540, 788)), inside='r-jug')
    p.add('r-glass', smooth(poly((716, 700), (802, 700), (790, 812), (728, 812)), 2), BABY_BLUE); p.detail([(718, 728), (800, 728)], inside='r-glass'); p.detail([(738, 748), (742, 790)], inside='r-glass')
    # A bowl of soup, steaming
    x = 968; p.add('r-bowl-foot', smooth(poly((x - 70, 780), (x + 70, 780), (x + 86, 852), (x - 86, 852)), 2), BERRY)
    p.add('r-bowl', smooth(Polygon(bezier((x - 158, 688), (x - 148, 762), (x - 100, 800), (x, 800)) + bezier((x, 800), (x + 100, 800), (x + 148, 762), (x + 158, 688))[1:]).buffer(0).union(ellipse(x, 688, 158, 42)), 1), ROSE); zigzag(p, 'r-bowl', x - 146, 748, x + 146, 18, 9)
    p.add('r-soup', ellipse(x, 686, 134, 29), ORANGE); [p.detail(ring_pts(x + a, 686 + b, 6, 12), inside='r-soup') for a, b in ((-70, -4), (-20, 8), (30, -8), (78, 4))]
    for a in (-52, 0, 52): p.detail(bezier((x + a, 640), (x + a - 26, 616), (x + a + 24, 600), (x + a, 572), 14))
    # Fruit in a bowl
    x = 1348; ban = Polygon(bezier((x - 150, 640), (x - 100, 520), (x + 70, 500), (x + 150, 590)) + bezier((x + 132, 610), (x + 60, 560), (x - 50, 570), (x - 96, 664))); p.add('r-banana', smooth(ban.buffer(0), 4), SUNFLOWER); p.detail(bezier((x - 118, 640), (x - 70, 556), (x + 50, 540), (x + 130, 594)), inside='r-banana')
    g = [circle(x - 108 + a, 634 + b, 21) for a, b in ((-34, 0), (0, -8), (34, 0), (-18, 28), (17, 28), (-52, 28), (50, 28), (0, 56))]; p.add('r-grapes', smooth(unary_union(g), 1), PURPLE); [p.details.append(('r-grapes', k.exterior.difference(unary_union([Point(0, 0).buffer(.1)] + g[i + 1:]).buffer(.5)))) for i, k in enumerate(g)]
    p.add('r-orange', circle(x - 6, 646, 60), ORANGE); p.detail([(x - 12, 602), (x - 6, 608), (x, 602)], inside='r-orange'); p.detail(ring_pts(x - 6, 646, 44, 10, 190, 245), inside='r-orange')
    q = x + 104; ap = Polygon(bezier((q, 604), (q + 26, 580), (q + 74, 596), (q + 60, 652)) + bezier((q + 60, 652), (q + 50, 710), (q - 50, 710), (q - 60, 652))[1:] + bezier((q - 60, 652), (q - 74, 596), (q - 26, 580), (q, 604))[1:]).buffer(0); p.add('r-apple', smooth(ap, 2), RED); p.detail(bezier((q, 606), (q, 590), (q + 4, 580), (q + 8, 572))); p.detail(bezier((q - 40, 646), (q - 44, 628), (q - 36, 616), (q - 26, 612)), inside='r-apple')
    l, m = leaf_shape(q + 6, 590, q + 72, 548, 19); p.add('r-apple-leaf', l, LEAF_GREEN); p.detail(m, inside='r-apple-leaf')
    p.add('r-fruit-bowl', smooth(Polygon(bezier((x - 184, 682), (x - 170, 780), (x - 110, 834), (x, 834)) + bezier((x, 834), (x + 110, 834), (x + 170, 780), (x + 184, 682))[1:]).buffer(0), 3), SKY_BLUE); p.detail([(x - 180, 708), (x + 180, 708)], inside='r-fruit-bowl'); [p.detail(edge(diamond(x + a, 758, 22, 28)), inside='r-fruit-bowl') for a in (-108, -54, 0, 54, 108)]
    return p


def lanterns():
    p = Page(); p.add('r-sky', PAGE, PURPLE)
    st = [(180, 156, .84, SKY_BLUE, BUTTER_YELLOW, ORANGE, SUNFLOWER, False, False), (490, 226, .9, BERRY, PEACH, SUNFLOWER, BUTTER_YELLOW, True, True), (800, 158, .98, TEAL, BUTTER_YELLOW, CORAL, SUNFLOWER, False, False),
          (1110, 226, .9, ORANGE, MINT, SUNFLOWER, BUTTER_YELLOW, True, True), (1420, 156, .84, ROSE, BUTTER_YELLOW, SKY_BLUE, SUNFLOWER, False, False)]
    for i, (x, t, s, *_) in enumerate(st, 1): cy, r = t + 210 * s, 146 * s; p.add(f'r-glow-{i}', smooth(unary_union([circle(x, cy, r)] + [circle(*at(x, cy, r, 22.5 * k), 24 * s) for k in range(16)]), 1).difference(unary_union([r_[1] for r_ in p.regions if r_[0].startswith('r-glow')] or [Polygon()])), LAVENDER)
    stars(p, [(335, 132, 32), (645, 128, 32), (955, 128, 32), (1265, 132, 32), (52, 560, 32), (330, 640, 32), (646, 668, 31), (954, 668, 31), (1270, 640, 32), (1548, 560, 32)]); twinkles(p, ((56, 170), (1544, 170), (330, 200), (1270, 200), (120, 640), (1480, 640)))
    rope = lambda x: 26 + 46 * math.sin(math.pi * x / 1600); p.detail([(x, rope(x)) for x in range(0, 1601, 40)])
    for i, (x, t, s, *c) in enumerate(st, 1): p.detail([(x, rope(x)), (x, t - 2 * max(20 * s, 24) + 8)]); fanous(p, f'r-lantern-{i}', x, t, s, *c)
    g = [land([(0, 834), (400, 846), (800, 838), (1200, 846), (1600, 834)])]; dm = [(130, 150, 1.0), (430, 170, 1.0), (800, 220, 1.0), (1170, 170, 1.0), (1470, 150, 1.0)]; fin = []
    for x, w, k in dm: g += [rect(x - w / 2, 800, w, 80), full_dome(x, 802, w * .62, w * .36)] + [full_dome(x + sg * w * .41, 802, w * .15, w * .12) for sg in (-1, 1)]; fin.append((x, 802 - w * .374, .7))
    for x in (276, 602, 998, 1324): g += [rect(x - 17, 750, 34, 120), full_dome(x, 752, 46, 42), rect(x - 26, 778, 52, 15)]; fin.append((x, 708, .6))
    p.add('r-town', smooth(unary_union(g), 1).intersection(PAGE), INDIGO); [finial(p, *f) for f in fin]
    for x, w, k in dm: [p.detail([(x + d - 13 + a, 862 - b) for a, b in curve_arch(26, 38, 8)], inside='r-town') for d in ((-w * .3, 0, w * .3))]
    return p


def eid_morning():
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE); moon(p, 'r-moon', 196, 262, 84); p.add('r-cloud-1', soft_cloud(1190, 420, 180), WARM_CREAM); p.add('r-cloud-2', soft_cloud(1450, 330, 230, -1), WARM_CREAM)
    f = (-10, 14, 1610, 14, 74); string(p, *f); st = 1620 / 11
    for k in range(11):
        a, b = -10 + st * (k + .1), -10 + st * (k + .9); m = (a + b) / 2; ya, yb, ym = (sag_y(*f, t) for t in (a, b, m)); rid = f'r-flag-{k + 1}'; p.add(rid, smooth(poly((a, ya), (m, ym), (b, yb), (m, ym + st * .94)), 2), [ROSE, SUNFLOWER, SKY_BLUE, MINT, ORANGE, LAVENDER][k % 6])
        p.detail(edge(star(m, ym + 38, 17) if k % 2 == 0 else crescent(m, ym + 38, 16)), inside=rid)
    p.add('r-hill', land([(0, 700), (400, 676), (900, 700), (1300, 660), (1600, 672)]), SOFT_GREEN); little_masjid(p, 'r-masjid', 1370, 694, .92, WARM_CREAM, SKY_BLUE, BUTTER_YELLOW, None, side_domes=False)
    p.add('r-grass', land([(0, 776), (500, 758), (1000, 782), (1600, 766)]), LEAF_GREEN); grass_marks(p, 'r-grass', [(60, 850), (500, 880), (560, 820), (1060, 860), (1346, 850), (1400, 880)])
    for i, (x, y, c) in enumerate([(556, 292, RED), (712, 224, SKY_BLUE), (888, 224, SUNFLOWER), (1044, 292, PURPLE), (416, 400, ORANGE)], 1):
        body = Polygon([(x + a, y + b) for a, b in bezier((0, 80), (-30, 76), (-66, 20), (-60, -24)) + bezier((-60, -24), (-52, -82), (52, -82), (60, -24))[1:] + bezier((60, -24), (66, 20), (30, 76), (0, 80))[1:]]).buffer(0)
        p.add(f'r-balloon-{i}', smooth(unary_union([body, poly((x - 13, y + 94), (x + 13, y + 94), (x, y + 74))]), 1.5), c); p.detail([at(x, y - 14, 42, a) for a in range(196, 250, 9)], inside=f'r-balloon-{i}'); d = 800 - x
        p.detail(bezier((x, y + 94), (x + d * .02 + 16, y + 94 + (476 - y - 94) * .5), (x + d * .45, 470 if i != 5 else 512), (800, 476)))
    p.add('r-gift', rect(596, 560, 408, 276), ROSE); [p.detail(edge(star(x, y, 15)), inside='r-gift') for x, y in ((646, 624), (716, 690), (646, 760), (884, 690), (954, 624), (954, 760), (716, 804), (884, 804))]
    p.add('r-gift-lid', rounded(570, 500, 460, 72, 10), BERRY); p.detail([(570, 554), (1030, 554)], inside='r-gift-lid'); p.add('r-ribbon', rect(766, 500, 68, 336), SUNFLOWER); [p.detail([(x, 500), (x, 836)], inside='r-ribbon') for x in (780, 820)]
    bow(p, 'r-bow', 800, 492, 1.42, SUNFLOWER, tails=62, knot=False); p.add('r-bow-knot', circle(800, 486, 27), MUSTARD); p.detail(ring_pts(800, 486, 13, 18), inside='r-bow-knot')
    p.add('r-small-gift', rect(212, 706, 224, 154), MINT); [p.detail([(x, 740), (x, 860)], inside='r-small-gift') for x in (242, 272, 376, 406)]; p.add('r-small-lid', rounded(198, 668, 252, 50, 8), TEAL); p.add('r-small-ribbon', rect(302, 668, 44, 192), ROSE); bow(p, 'r-small-bow', 324, 664, .74, ROSE)
    for i, (x, t, s, c, l) in enumerate([(92, 104, 1.0, SUNFLOWER, -.05), (1130, 92, .94, BUBBLEGUM, .04), (1256, 78, .9, ORANGE, -.04), (1496, 104, 1.0, ROSE, .05)], 1): tulip(p, f'r-flower-{i}', x, 880, t, s, c, l)
    return p


def eid_al_adha():
    p = Page(); p.add('r-sky', PAGE, SKY_BLUE); sunshine(p, 1496, 112, 48); p.add('r-cloud-1', soft_cloud(440, 180, 270), WARM_CREAM); p.add('r-cloud-2', soft_cloud(980, 150, 230, -1), WARM_CREAM); birds(p, [(660, 250, 1.1), (736, 216, .9), (590, 210, .8)])
    p.add('r-far-hills', land([(0, 470), (400, 430), (800, 460), (1200, 420), (1600, 450)]), SOFT_GREEN); hedge_row(p, 'r-woods', 230, 600, 404, 520, FOREST, 92)
    little_masjid(p, 'r-masjid', 1170, 516, .92, WARM_CREAM, TEAL, SUNFLOWER, None, side_domes=False)
    p.add('r-meadow', land([(0, 520), (500, 500), (1000, 520), (1600, 500)]), LIME); grass_marks(p, 'r-meadow', [(430, 570), (370, 660), (1120, 570), (1230, 640), (1440, 580), (1540, 660), (1100, 690)])
    leafy(p, 'r-tree', 190, 690, 380, 460); p.add('r-meadow-near', land([(0, 730), (600, 712), (1200, 736), (1600, 720)]), SOFT_GREEN); grass_marks(p, 'r-meadow-near', [(230, 800), (470, 850), (1130, 790), (1060, 870), (640, 880)])
    # The sheep, big and woolly, looking out at the child
    cx, g, s = 760, 840, 2.45; X = lambda x, y: (cx + x * s, g + y * s); hx, hy = 78, -104
    p.add('r-sheep-legs', unary_union([rounded(X(x, 0)[0] - 10 * s, g - 56 * s, 20 * s, 56 * s, 6 * s) for x in (-48, -18, 22, 50)]), CHOCOLATE); [p.detail([X(x - 10, -10), X(x + 10, -10)], inside='r-sheep-legs') for x in (-48, -18, 22, 50)]
    wool = [circle(*X(74 * math.cos(a), -80 + 40 * math.sin(a)), 22 * s) for a in [k * math.pi / 7 for k in range(14)]] + [ellipse(*X(0, -80), 78 * s, 46 * s)]
    top = unary_union([circle(*X(hx + a, hy + b), 13 * s) for a, b in ((-20, -27), (-7, -35), (8, -35), (21, -26))]); p.add('r-sheep', unary_union([smooth(unary_union(wool), 2), top]), WARM_CREAM)
    for x, y in ((-56, -104), (-22, -112), (12, -106), (-70, -78), (-38, -84), (-4, -80), (-54, -56), (-20, -56), (14, -54)): p.detail(bezier(X(x - 10, y), X(x - 10, y + 10), X(x, y + 10), X(x, y), 10) + bezier(X(x, y), X(x, y + 10), X(x + 10, y + 10), X(x + 10, y), 10)[1:], inside='r-sheep')
    face = Polygon([X(hx + a, hy + b) for a, b in bezier((-28, -14), (-28, -40), (28, -40), (28, -14)) + bezier((28, -14), (28, 6), (18, 36), (0, 36))[1:] + bezier((0, 36), (-18, 36), (-28, 6), (-28, -14))[1:]]).buffer(0)
    ears = [Polygon([X(hx + sg * a, hy + b) for a, b in bezier((22, -20), (40, -34), (60, -26), (58, -12)) + bezier((58, -12), (48, 0), (32, -2), (22, -8))[1:]]).buffer(0) for sg in (-1, 1)]
    r = 'r-sheep-head'; p.add(r, smooth(unary_union([face] + ears).difference(top.buffer(.5)), 2), SAND); [p.detail(bezier(X(hx + sg * 30, hy - 14), X(hx + sg * 38, hy - 22), X(hx + sg * 46, hy - 20), X(hx + sg * 52, hy - 15)), inside=r) for sg in (-1, 1)]
    for sg in (-1, 1):
        ex, ey = X(hx + sg * 12, hy - 4)
        for k in (1, .8, .6, .4, .2): p.detail([(ex + 6.5 * k * math.cos(a), ey + 10.5 * k * math.sin(a)) for a in [j * math.pi / 10 for j in range(21)]], inside=r)
    p.detail([X(hx - 6, hy + 14), X(hx, hy + 19), X(hx + 6, hy + 14), X(hx - 6, hy + 14)], inside=r); p.detail([X(hx, hy + 19), X(hx, hy + 23)], inside=r); p.detail(bezier(X(hx - 9, hy + 22), X(hx - 6, hy + 29), X(hx + 6, hy + 29), X(hx + 9, hy + 22)), inside=r)
    for i, (x, t, q, c, l) in enumerate([(330, 92, 1.0, ROSE, -.05), (1150, 92, .98, SUNFLOWER, .05), (1284, 116, 1.0, BUBBLEGUM, -.04), (1408, 84, .94, ORANGE, .05)], 1): tulip(p, f'r-flower-{i}', x, 884, t, q, c, l)
    p.add('r-grass-1', tuft(92, 905, 150).intersection(PAGE), FOREST); p.add('r-grass-2', tuft(1530, 905, 140).intersection(PAGE), LEAF_GREEN)
    return p


def eid_street():
    p = Page(); p.add('r-sky', PAGE, LAVENDER); moon(p, 'r-moon', 800, 76, 58); twinkles(p, ((640, 50), (960, 44), (1050, 96), (550, 96)))
    p.add('r-far-dome', full_dome(800, 474, 128, 82), TEAL); seams(p, 'r-far-dome', 800, 474, 128, 82, (-.5, 0, .5)); finial(p, 800, 390, .7)
    for i, (x0, x1, t, c) in enumerate([(500, 690, 500, PEACH), (680, 920, 470, BUTTER_YELLOW), (910, 1100, 506, BLUSH_PINK)], 1):
        rid = f'r-far-house-{i}'; p.add(rid, rect(x0, t, x1 - x0, 610 - t), c); p.detail([(x0, t + 16), (x1, t + 16)], inside=rid); m = (x0 + x1) / 2; [arch_line(p, rid, m + d, 606, 44, 72) for d in ((0,) if i != 2 else (-66, 0, 66))]
    p.add('r-pavement', box(0, 600, W, H), LIGHT_GREY); [p.detail([(0, y), (W, y)], inside='r-pavement') for y in (770, 834)]; [p.detail([(x, a), (x, b)], inside='r-pavement') for x, a, b in ((210, 770, 834), (300, 834, 900), (1350, 770, 834), (1260, 834, 900), (1410, 834, 900))]
    p.add('r-street', poly((680, 600), (920, 600), (1270, 905), (330, 905)), SAND)
    rows = (600, 634, 680, 740, 812, 905); f = lambda x, y: 800 + x * (120 + (y - 600) * 1.148)
    for y in rows[1:5]: p.detail([(0, y), (W, y)], inside='r-street')
    for r in range(5): [p.detail([(f(u, rows[r]), rows[r]), (f(u, rows[r + 1]), rows[r + 1])], inside='r-street') for u in ((-.5, 0, .5) if r % 2 else (-.75, -.25, .25, .75))]
    def house(n, x0, x1, t, wall, trim, bricks):
        rid = f'r-house-{n}'; p.add(rid, rect(x0, t, x1 - x0, 745 - t), wall); p.add(f'{rid}-ledge', merlons(x0 - 8, x1 + 8, t - 4, max(6, round((x1 - x0) / 34)), 22, 44).intersection(PAGE), trim); p.detail([(x0 - 8, t + 14), (x1 + 8, t + 14)], inside=f'{rid}-ledge')
        for x, y in bricks: p.detail([(x - 16, y), (x + 16, y)], inside=rid); p.detail([(x + 4, y), (x + 4, y + 14)], inside=rid)
    def door(rid, c, w, h, col): p.add(rid, arch_at(c, 745, w, h), col); arch_line(p, rid, c, 730, w - 34, h - 46); p.detail([(c, 745), (c, 745 - h)], inside=rid); [p.detail(ring_pts(c + d, 745 - h * .36, 3.5, 8), inside=rid) for d in (-9, 9)]
    def pane(rid, c, foot, w, h, col, wall): p.add(rid, arch_at(c, foot, w, h), col); arch_line(p, wall, c, foot, w + 28, h + 18); p.detail([(c, foot), (c, foot - h)], inside=rid); p.detail([(c - w, foot - h * .42), (c + w, foot - h * .42)], inside=rid)
    house(1, 0, 290, 134, BUTTER_YELLOW, ORANGE, ((40, 214), (252, 236), (200, 486))); pane('r-house-1-window', 150, 320, 108, 132, SKY_BLUE, 'r-house-1')
    p.add('r-house-1-balcony', rect(40, 314, 220, 100), BROWN); [p.detail(bezier((x, 330), (x - 9, 356), (x + 9, 378), (x, 402)), inside='r-house-1-balcony') for x in range(62, 250, 25)]; p.detail([(40, 328), (260, 328)], inside='r-house-1-balcony'); p.add('r-house-1-balcony-floor', rounded(26, 402, 248, 44, 8), CHOCOLATE); p.detail([(26, 422), (274, 422)], inside='r-house-1-balcony-floor')
    door('r-house-1-door', 222, 100, 216, TEAL)
    house(2, 290, 515, 328, BLUSH_PINK, BERRY, ((320, 392), (484, 412), (322, 520), (484, 520))); pane('r-house-2-window', 402, 512, 84, 110, BABY_BLUE, 'r-house-2'); door('r-house-2-door', 372, 96, 200, PURPLE)
    house(3, 1085, 1310, 328, MINT, TEAL, ((1116, 392), (1280, 412), (1120, 550), (1276, 520))); pane('r-house-3-window', 1198, 506, 84, 110, BUTTER_YELLOW, 'r-house-3'); door('r-house-3-door', 1232, 96, 200, ORANGE)
    house(4, 1310, 1600, 144, BABY_BLUE, NAVY, ((1350, 440), (1456, 470), (1570, 440), (1460, 210)))
    for i, x in enumerate((1392, 1520), 1): pane(f'r-house-4-window-{i}', x, 380, 80, 132, SUNFLOWER, 'r-house-4')
    door('r-house-4-door', 1382, 100, 216, RED)
    # Stars and crescents on strings across the street
    u = (282, 158, 1318, 166, 66); string(p, *u)
    for k in range(9):
        x = 290 + 1020 * (k + 1) / 10; y = sag_y(*u, x); d = (14, 28)[k % 2] if k not in (0, 8) else 10; p.detail([(x, y), (x, y + d)]); rid = f'r-hang-a-{k + 1}'
        p.add(rid, star(x, y + d + 31, 34) if k % 2 == 0 else crescent(x, y + d + 33, 35), SUNFLOWER if k % 2 == 0 else [ROSE, SKY_BLUE, MINT, ORANGE][k // 2])
    l = (507, 344, 1093, 344, 14); string(p, *l)
    for k, x in enumerate((604, 690, 910, 996)): y = sag_y(*l, x); p.detail([(x, y), (x, y + 14)]); p.add(f'r-hang-b-{k + 1}', crescent(x, y + 47, 35) if k in (1, 2) else star(x, y + 45, 34), [SUNFLOWER, BUBBLEGUM, TURQUOISE, SUNFLOWER][k])
    olive(p, 'r-olive-1', 100, 884, ORANGE); olive(p, 'r-olive-2', 1500, 884, CORAL)
    def gift(n, x, y, w, h, c, rc, band=True):
        rid = f'r-gift-{n}'; p.add(rid, rect(x, y, w, h), c); m = x + w / 2; g = [rect(m - 22, y, 44, h)] + ([rect(x, y + h / 2 - 20, w, 40)] if band else []); p.add(f'{rid}-ribbon', unary_union(g), rc)
        [p.detail(ring_pts(m + sx * (w / 4 + 11), y + h / 2 + sy * (h / 4 + 10), 5, 10), inside=rid) for sx in (-1, 1) for sy in ((-1, 1) if band else (0,))]
    gift(1, 392, 772, 236, 112, ROSE, SUNFLOWER); gift(2, 430, 684, 160, 88, MINT, BERRY); gift(3, 452, 612, 116, 72, SUNFLOWER, ROSE, False); bow(p, 'r-gift-3-bow', 510, 612, .82, ROSE)
    ground_lantern(p, 'r-lantern-1', 1016, 884, TEAL, BUTTER_YELLOW, ORANGE, MUSTARD); ground_lantern(p, 'r-lantern-2', 1178, 884, BERRY, BUTTER_YELLOW, SUNFLOWER, MUSTARD, .84, True)
    return p


def masjid_lights():
    p = Page(); p.add('r-sky', PAGE, INDIGO); stars(p, [(546, 84, 35), (1010, 96, 33), (1490, 96, 35), (1494, 448, 32), (236, 700, 32), (1490, 690, 32)]); twinkles(p, ((470, 190), (1120, 180), (1560, 200), (120, 690), (350, 660), (640, 60), (1400, 660)))
    cx = 760; p.add('r-dome', smooth(full_dome(cx, 442, 400, 288), 2), WARM_CREAM); seams(p, 'r-dome', cx, 442, 400, 288, (-.27, .27)); finial(p, cx, 142, 1.5)
    p.add('r-drum', rect(cx - 186, 432, 372, 78), SKY_BLUE); [p.add(f'r-drum-window-{k}', arch_at(cx + d, 498, 46, 56), BUTTER_YELLOW) for k, d in enumerate((-116, 0, 116), 1)]; [p.detail(edge(diamond(cx + d, 474, 12, 16)), inside='r-drum') for d in (-160, -58, 58, 160)]
    for k, d in enumerate((-284, 284), 1): p.add(f'r-small-dome-{k}', smooth(full_dome(cx + d, 512, 112, 88), 1.5), WARM_CREAM); seams(p, f'r-small-dome-{k}', cx + d, 512, 112, 88, (-.45, .45)); finial(p, cx + d, 422, .8)
    p.add('r-hall', rect(cx - 340, 520, 680, 276), WARM_CREAM); p.add('r-hall-trim', merlons(cx - 352, cx + 352, 512, 20, 22, 46), SKY_BLUE); p.detail([(cx - 352, 534), (cx + 352, 534)], inside='r-hall-trim')
    p.add('r-door', arch_at(cx, 796, 144, 186), BUTTER_YELLOW); arch_line(p, 'r-hall', cx, 796, 176, 206); p.detail([(cx, 600), (cx, 796)], inside='r-door'); [arch_line(p, 'r-door', cx + d, 784, 44, 110) for d in (-34, 34)]
    for k, d in enumerate((-272, -160, 160, 272), 1): c = cx + d; p.add(f'r-window-{k}', arch_at(c, 768, 72, 112), BUTTER_YELLOW); arch_line(p, 'r-hall', c, 768, 96, 128); p.detail([(c, 768), (c, 640)], inside=f'r-window-{k}'); p.detail([(c - 40, 720), (c + 40, 720)], inside=f'r-window-{k}')
    m = 1290; p.add('r-minaret-cap', smooth(full_dome(m, 204, 104, 104), 1.5), WARM_CREAM); seams(p, 'r-minaret-cap', m, 204, 104, 104, (-.4, .4)); finial(p, m, 97, 1.0); p.add('r-minaret', rect(m - 44, 200, 88, 596), WARM_CREAM)
    for k, y in enumerate((308, 540), 1): p.add(f'r-minaret-balcony-{k}', collar(m, y, 72, 46, 58), SKY_BLUE); collar_lines(p, f'r-minaret-balcony-{k}', m, y, 72, 58, 4)
    p.add('r-minaret-window', arch_at(m, 484, 48, 88), BUTTER_YELLOW); p.detail([(m - 44, 224), (m + 44, 224)], inside='r-minaret'); arch_line(p, 'r-minaret', m, 740, 44, 90)
    cols = [SUNFLOWER, ROSE, TURQUOISE, ORANGE, LIME]
    def lights(n, x0, y0, x1, y1, sag, k, c):
        string(p, x0, y0, x1, y1, sag)
        for i in range(k):
            x = x0 + (x1 - x0) * (i + .5) / k; y = sag_y(x0, y0, x1, y1, sag, x); g = Polygon(bezier((x, y + 2), (x + 10, y + 16), (x + 26, y + 24), (x + 24, y + 42)) + bezier((x + 24, y + 42), (x + 20, y + 66), (x - 20, y + 66), (x - 24, y + 42))[1:] + bezier((x - 24, y + 42), (x - 26, y + 24), (x - 10, y + 16), (x, y + 2))[1:]).buffer(0); rid = f'r-light-{n}-{i + 1}'
            p.add(rid, smooth(g, 1), cols[(i + c) % 5]); p.detail([(x + a, y + b) for a, b in bezier((-13, 42), (-14, 34), (-9, 28), (-5, 25), 6)], inside=rid)
    lights('a', cx - 4, 148, cx - 284, 404, 40, 4, 0); lights('b', cx + 4, 148, cx + 284, 404, 40, 4, 2); lights('c', cx - 284, 404, 0, 424, 46, 5, 1); lights('d', cx + 284, 404, m - 72, 322, 30, 2, 3)
    lights('e', 0, 548, m - 72, 556, 20, 12, 4); lights('f', m + 72, 322, W, 266, 46, 3, 1); lights('g', m + 72, 556, W, 506, 40, 3, 3)
    for k, (x0, y0, x1, y1, sag, w, c) in enumerate([(-40, 70, 440, 150, 90, 58, LEAF_GREEN), (-40, 130, 250, 384, 60, 50, FOREST)], 1): q = Page(); frond(q, 'x', x0, y0, x1, y1, sag, w, c); p.add(f'r-frond-{k}', q.regions[0][1].intersection(PAGE), c); [p.detail(list(l.coords), inside=f'r-frond-{k}') for _, l in q.details]
    t = W / 9
    for k in (0, 1, 2, 3, 5, 6, 7, 8):
        rid = f'r-tile-{k + 1}'; p.add(rid, rect(k * t, 796, t, 104), SKY_BLUE if k % 2 == 0 else BABY_BLUE)
        if k not in (3, 5): c = k * t + t / 2; p.detail(edge(diamond(c, 848, 66, 40)), inside=rid); p.detail(edge(diamond(c, 848, 32, 19)), inside=rid)
    p.add('r-step-1', rect(cx - 130, 796, 260, 48), LIGHT_GREY); p.add('r-step-2', rect(cx - 174, 844, 348, 56), GREY)
    return p


def new_moon():
    p = Page(); bands(p, (150, 280, 390), (LAVENDER, BLUSH_PINK, PEACH, BUTTER_YELLOW)); p.add('r-sun', circle(640, 500, 92), ORANGE); [p.detail([at(640, 500, 112, a), at(640, 500, 140 if k % 2 else 152, a)]) for k, a in enumerate(range(230, 311, 20))]
    p.add('r-cloud-1', soft_cloud(1330, 150, 240), BLUSH_PINK); p.add('r-cloud-2', soft_cloud(180, 200, 230, -1), WARM_CREAM)
    x, y = at(690, 176, 136 * .30, -112); p.add('r-moon', smooth(circle(690, 176, 136).difference(circle(x, y, 136 * .95)), 1), WARM_CREAM); p.add('r-star', star(880, 96, 38), SUNFLOWER); twinkles(p, ((440, 90), (1040, 110), (500, 200), (1090, 220)))
    # The town below, with the sun going down behind it
    g = [box(330, 500, 1120, 640)] + [rect(a, 500 - h, w, h + 4) for a, w, h in ((486, 80, 12), (724, 120, 34), (870, 90, 16))] + [full_dome(526, 490, 66, 44), full_dome(784, 468, 92, 62)]
    p.add('r-town', smooth(unary_union(g), 1), PURPLE); finial(p, 526, 444, .6); finial(p, 784, 403, .7); [arch_line(p, 'r-town', a, 572, 30, 44) for a in (526, 610, 680, 754, 814)]
    m = 1010; p.add('r-minaret-cap', smooth(full_dome(m, 300, 74, 70), 1.5), INDIGO); finial(p, m, 228, .8); p.add('r-minaret', rect(m - 27, 298, 54, 330), INDIGO); p.add('r-minaret-balcony', collar(m, 356, 48, 28, 50), PURPLE); collar_lines(p, 'r-minaret-balcony', m, 356, 48, 50, 3)
    # Two neighbours' houses with flat roofs, one with a water tank
    p.add('r-roof-1', rect(0, 470, 372, 160), SAND); p.add('r-roof-1-ledge', merlons(-24, 384, 462, 11, 20, 46).intersection(PAGE), BLUSH_PINK); p.detail([(0, 482), (384, 482)], inside='r-roof-1-ledge')
    t = 1330; p.add('r-tank-stand', unary_union([rect(t - 78, 376, 24, 84), rect(t + 54, 376, 24, 84), rect(t - 78, 396, 156, 22)]), GREY); p.add('r-tank', rounded(t - 92, 246, 184, 144, 18), SKY_BLUE); p.add('r-tank-lid', smooth(half_dome(t, 256, 188, 56), 2), NAVY); [p.detail([(t - 92, y), (t + 92, y)], inside='r-tank') for y in (296, 340)]
    p.add('r-roof-2', rect(1096, 460, 510, 170).intersection(PAGE), LIGHT_GREY); p.add('r-roof-2-ledge', merlons(1084, 1624, 452, 15, 20, 46).intersection(PAGE), PEACH); p.detail([(1084, 472), (1600, 472)], inside='r-roof-2-ledge'); [arch_line(p, 'r-roof-2', a, 604, 44, 72) for a in (1160, 1300)]
    # Our own rooftop: its low wall with pots and a lantern on it, and the tiled floor
    p.add('r-floor', box(0, 806, W, H), CORAL); [p.detail([(800 + 130 * k, 806), (800 + 176 * k, 902)], inside='r-floor') for k in range(-7, 8)]; p.detail([(0, 846), (W, 846)], inside='r-floor')
    p.add('r-wall', rect(0, 660, W, 148), WARM_CREAM); p.add('r-wall-top', rect(0, 616, W, 50), SAND); p.detail([(0, 652), (W, 652)], inside='r-wall-top')
    for a in range(80, 1600, 160): p.detail(edge(diamond(a, 736, 50, 44)), inside='r-wall'); p.detail(list(star(a, 736, 20).exterior.coords), inside='r-wall')
    p.add('r-pot-1-plant', tuft(150, 520, 230, 5, 120), LEAF_GREEN); pot(p, 'r-pot-1-pot', 150, 626, 140, 128, ORANGE)
    c = 356; p.add('r-pot-2-pot', smooth(Polygon(bezier((c - 62, 530), (c - 96, 566), (c - 60, 626), (c - 34, 626)) + bezier((c + 34, 626), (c + 60, 626), (c + 96, 566), (c + 62, 530))).buffer(0), 2), MUSTARD); zigzag(p, 'r-pot-2-pot', c - 78, 588, c + 78, 12, 8)
    p.add('r-pot-2-rim', rounded(c - 76, 496, 152, 46, 11), MUSTARD); lf = [leaf_shape(c + a, 508, c + a + dx, 508 + dy, 17) for a, dx, dy in ((-40, -74, -26), (-24, -46, -78), (0, 6, -100), (24, 56, -74), (40, 78, -22))]
    vine = bezier((c + 50, 504), (c + 118, 500), (c + 104, 590), (c + 116, 716), 24); lf += [leaf_shape(*vine[k], vine[k][0] + sg * 50, vine[k][1] + 26, 15) for k, sg in ((9, 1), (12, -1), (15, 1), (18, -1), (21, 1), (23, -1))]
    p.add('r-pot-2-plant', smooth(unary_union([l for l, _ in lf] + [LineString(vine).buffer(5), rect(c - 46, 486, 92, 20)]), 1.5), LEAF_GREEN); [p.detail(q, inside='r-pot-2-plant') for _, q in lf]
    ground_lantern(p, 'r-lantern', 904, 628, TEAL, BUTTER_YELLOW, ORANGE, SUNFLOWER, .94, True)
    c = 1460; big_bush(p, 'r-pot-3-plant', c, 556, 270, 176, FOREST); [bloom(p, f'r-pot-3-bloom-{i}', x, y, .84, ROSE, i * 20) for i, (x, y) in enumerate(((c - 76, 462), (c + 8, 416), (c + 82, 474)), 1)]; pot(p, 'r-pot-3-pot', c, 626, 176, 116, BROWN)
    return p


def eid_prayer():
    p = Page(); p.add('r-sky', PAGE, LAVENDER); [p.add(f'r-sky-{i}', wavy_band(y, 9, 1.4, phase=i), c) for i, y, c in ((2, 140, PEACH), (3, 246, BUTTER_YELLOW))]
    p.add('r-sun', circle(1150, 290, 88), SUNFLOWER); [p.detail([at(1150, 290, 108, a), at(1150, 290, 142 if k % 2 else 130, a)]) for k, a in enumerate(range(228, 313, 21))]; p.add('r-cloud-1', soft_cloud(600, 150, 230), WARM_CREAM); p.add('r-cloud-2', soft_cloud(880, 118, 190, -1), WARM_CREAM); palm3(p, 'r-palm', 1420, 196, 1410, 420, .94)
    m = 300; p.add('r-minaret-cap', smooth(full_dome(m, 150, 98, 88), 1.5), TEAL); seams(p, 'r-minaret-cap', m, 150, 98, 88, (-.4, .4)); finial(p, m, 60, .9); p.add('r-minaret', rect(m - 40, 146, 80, 270), WARM_CREAM); p.add('r-minaret-balcony', collar(m, 210, 64, 42, 54), SUNFLOWER); collar_lines(p, 'r-minaret-balcony', m, 210, 64, 54, 3)
    p.add('r-wall', rect(130, 316, 1340, 112), WARM_CREAM); p.add('r-wall-top', merlons(120, 1480, 300, 40, 20, 46), TEAL); p.detail([(120, 322), (1480, 322)], inside='r-wall-top'); [arch_line(p, 'r-wall', x, 420, 62, 62) for x in (184, 270, 356, 442, 528, 614, 1080, 1166, 1252, 1338, 1424)]
    p.add('r-mihrab', arch_at(780, 426, 106, 118), SKY_BLUE); p.add('r-mihrab-frame', arch_at(780, 426, 166, 160).difference(arch_at(780, 426, 106, 118)), SUNFLOWER); p.detail([(780, 308), (780, 340)], inside='r-mihrab'); p.detail(edge(diamond(780, 354, 12, 15)), inside='r-mihrab')
    p.add('r-minbar', poly((896, 426), (896, 396), (922, 396), (922, 366), (948, 366), (948, 336), (974, 336), (974, 262), (1022, 262), (1022, 426)), BROWN); arch_line(p, 'r-minbar', 998, 336, 32, 58); p.detail([(974, 336), (1022, 336)], inside='r-minbar'); p.add('r-minbar-dome', smooth(full_dome(998, 266, 62, 56), 1), SUNFLOWER); finial(p, 998, 209, .7)
    p.add('r-ground', box(0, 426, W, H), SAND)
    col = [ROSE, TEAL, SKY_BLUE, BERRY, ORANGE, PURPLE, LEAF_GREEN, NAVY, CORAL]
    for r, (y0, y1, n, sh) in enumerate([(448, 518, 8, 0), (546, 654, 7, 3), (690, 866, 6, 5)], 1):
        sp = lambda y: 716 + (y - 430) * .20
        for i in range(n):
            q = []
            for y in (y0, y1): k = sp(y); w = 2 * k / n; q.append((800 - k + w * (i + .17), 800 - k + w * (i + .83)))
            (a0, b0), (a1, b1) = q; T = lambda u, v: ((a0 + (a1 - a0) * v) + ((b0 + (b1 - b0) * v) - (a0 + (a1 - a0) * v)) * u, y0 + (y1 - y0) * v); rid = f'r-mat-{r}-{i + 1}'; p.add(rid, poly(T(0, 0), T(1, 0), T(1, 1), T(0, 1)), col[(i + sh) % 9])
            e = .10 if r > 1 else .12; f = [T(.24 + .52 * a / 100, .90 - .74 * b / 130) for a, b in curve_arch(100, 130, 10)]; p.detail(f + f[:1], inside=rid)
            if r > 1: p.detail([T(e * .8, e * .8), T(1 - e * .8, e * .8), T(1 - e * .8, 1 - e * .8), T(e * .8, 1 - e * .8), T(e * .8, e * .8)], inside=rid)
            if r == 3: p.detail([T(.5 + .11 * a, .58 + .11 * b) for a, b in ((0, -1), (1, 0), (0, 1), (-1, 0), (0, -1))], inside=rid)
            h = 5 + r * 3; [p.detail([T(u, v), (T(u, v)[0], T(u, v)[1] + (h if v else -h))]) for v in (0, 1) for u in [(j + .5) / (5 + r * 2) for j in range(5 + r * 2)]]
    return p


def sharing_basket():
    p = Page(); p.add('r-wall', PAGE, BUTTER_YELLOW)
    for x, y in ((90, 200), (70, 420), (620, 180), (760, 260), (1200, 170), (900, 160), (1560, 620), (650, 680)): p.detail([(x - 34, y), (x + 34, y)], inside='r-wall'); p.detail([(x + 8, y), (x + 8, y + 22)], inside='r-wall')
    p.add('r-eave', smooth(unary_union([box(0, -5, W, 62)] + [ellipse(x, 60, 35, 38) for x in range(32, W + 40, 64)]), 1.5).intersection(PAGE), CORAL); [p.detail([(x, 24), (x, 72)], inside='r-eave') for x in range(64, W, 64)]; [p.detail(bezier((x, 24), (x + 4, 44), (x + 60, 44), (x + 64, 24), 8), inside='r-eave') for x in range(-32, W, 64)]
    # The front door, with a crescent and three stars hung on it for Eid
    c = 360; p.add('r-door-frame', arch_at(c, 780, 396, 610), SAND); d = arch_at(c, 780, 300, 540); arch_line(p, 'r-door-frame', c, 780, 348, 576)
    p.add('r-door-left', d.intersection(box(0, 0, c, 900)), BROWN); p.add('r-door-right', d.intersection(box(c, 0, 900, 900)), CHOCOLATE)
    for sg, rid in ((-1, 'r-door-left'), (1, 'r-door-right')): a, b = sorted((c + sg * 24, c + sg * 128)); p.detail(edge(rect(a, 632, b - a, 124)), inside=rid); p.detail(edge(diamond((a + b) / 2, 694, 34, 42)), inside=rid); p.detail(ring_pts(c + sg * 14, 604, 6, 12), inside=rid)
    p.detail([(c, 296), (c, 340)]); p.add('r-wreath', crescent(c, 436, 96, .40, -60, .80), MUSTARD); [p.detail(ring_pts(*at(c, 436, 78, a), 6, 12), inside='r-wreath') for a in (80, 108, 136, 164, 192)]
    for k, (x, y0, y, r) in enumerate(((c - 52, 512, 556, 29), (c + 48, 512, 556, 29), (c + 14, 376, 424, 32)), 1): p.detail([(x, y0), (x, y - r * .8)]); p.add(f'r-wreath-star-{k}', star(x, y, r), SUNFLOWER)
    bow(p, 'r-wreath-bow', c, 352, .76, TEAL, knot=False)
    p.detail([(566, 316), (644, 316)]); p.detail(bezier((566, 346), (590, 346), (606, 336), (616, 316))); p.detail([(644, 316), (644, 366)]); ground_lantern(p, 'r-lantern', 644, 588, TEAL, BUTTER_YELLOW, ORANGE, MUSTARD, .82)
    w = 1432; p.add('r-window-frame', arch_at(w, 520, 256, 330), WARM_CREAM); p.add('r-window', arch_at(w, 512, 196, 280), BABY_BLUE); p.detail([(w, 200), (w, 520)], inside='r-window'); p.detail([(1300, 392), (1560, 392)], inside='r-window'); p.detail(bezier((w - 98, 330), (w - 60, 330), (w - 44, 300), (w - 40, 262)), inside='r-window'); p.detail(bezier((w + 98, 330), (w + 60, 330), (w + 44, 300), (w + 40, 262)), inside='r-window')
    p.add('r-window-sill', rounded(1284, 508, 296, 46, 8), SAND); p.detail([(1284, 526), (1580, 526)], inside='r-window-sill')
    p.add('r-ground', box(0, 780, W, H), SOFT_GREEN); grass_marks(p, 'r-ground', [(690, 830), (740, 880), (1340, 830), (1420, 880), (1500, 830), (1560, 880)]); p.add('r-step', rounded(130, 766, 460, 58, 6), LIGHT_GREY); p.add('r-mat', rounded(246, 772, 228, 46, 8), ROSE); zigzag(p, 'r-mat', 262, 795, 458, 14, 8)
    for i, (x, y, w_, h) in enumerate([(204, 838, 136, 60), (366, 842, 144, 56), (34, 846, 140, 54), (540, 838, 124, 58)], 1): p.add(f'r-stone-{i}', rounded(x, y, w_, h, 22), GREY if i in (1, 4) else LIGHT_GREY)
    p.add('r-pot-plant', tuft(76, 730, 170, 5, 96), LEAF_GREEN); pot(p, 'r-pot-pot', 76, 836, 104, 116, ORANGE)
    # The basket and the food heaped in it
    bx = 1010; h = LineString(bezier((bx - 246, 640), (bx - 250, 230), (bx + 250, 230), (bx + 246, 640), 40)); hg = h.buffer(23); p.add('r-basket-handle', hg, BROWN)
    for k in range(2, 24): q = h.interpolate(k / 25, normalized=True); r = h.interpolate(k / 25 + .012, normalized=True); dx, dy = r.x - q.x, r.y - q.y; l = math.hypot(dx, dy); nx, ny = -dy / l * 23, dx / l * 23; p.detail([(q.x - nx, q.y - ny), (r.x + nx + dx, r.y + ny + dy)], inside='r-basket-handle')
    p.add('r-rice-sack', smooth(Polygon(bezier((776, 660), (746, 580), (776, 500), (790, 456)) + bezier((924, 456), (940, 500), (968, 580), (940, 660))).buffer(0), 2), SAND); g = leaf_shape(856, 600, 856, 508, 15)[0]; p.detail([(856, 606), (856, 510)], inside='r-rice-sack'); [p.detail(edge(ellipse(856 + sg * 14, 528 + k * 20, 11, 6, rot=-sg * 40)), inside='r-rice-sack') for sg in (-1, 1) for k in range(4)]
    p.add('r-rice', smooth(half_dome(857, 442, 162, 78), 2), WARM_CREAM)
    for x, y, a in ((820, 408, 20), (850, 388, -10), (886, 404, 30), (838, 424, -30), (872, 424, 0), (804, 424, 40), (908, 424, -40), (862, 406, 60)): p.detail([at(x, y, 5, a + 180), at(x, y, 5, a)], inside='r-rice')
    p.add('r-rice-sack-rim', rounded(766, 428, 182, 46, 20), PEACH); [p.detail(bezier((x, 432), (x - 6, 446), (x + 6, 456), (x, 470), 6), inside='r-rice-sack-rim') for x in range(794, 940, 25)]
    p.add('r-bread', smooth(Polygon(bezier((950, 600), (930, 500), (1010, 470), (1062, 470)) + bezier((1062, 470), (1120, 470), (1190, 500), (1172, 600))[1:]).buffer(0), 5), PEACH); [p.detail(bezier((1062 + d - 14, 494), (1062 + d + 6, 510), (1062 + d + 12, 526), (1062 + d + 12, 544)), inside='r-bread') for d in (-62, -20, 22, 64)]
    p.add('r-jar', smooth(unary_union([rounded(1156, 482, 116, 160, 26)]), 2), SUNFLOWER); p.add('r-jar-lid', rounded(1150, 440, 128, 50, 10), RED); p.detail([(1150, 472), (1278, 472)], inside='r-jar-lid'); [p.detail([at(1214 + a, 562 + b, 15, 60 * j) for j in range(7)], inside='r-jar') for a, b in ((-23, 0), (0, -13.5), (23, 0), (0, 13.5))]
    p.add('r-orange', circle(994, 606, 54), ORANGE); p.detail([(988, 566), (994, 572), (1000, 566)], inside='r-orange'); p.detail(ring_pts(994, 606, 40, 10, 190, 245), inside='r-orange')
    q = 1104; p.add('r-apple', smooth(Polygon(bezier((q, 570), (q + 24, 548), (q + 68, 562), (q + 56, 614)) + bezier((q + 56, 614), (q + 46, 668), (q - 46, 668), (q - 56, 614))[1:] + bezier((q - 56, 614), (q - 68, 562), (q - 24, 548), (q, 570))[1:]).buffer(0), 2), RED); p.detail(bezier((q, 572), (q, 558), (q + 4, 550), (q + 6, 542))); l, mm = leaf_shape(q + 4, 556, q + 64, 516, 17); p.add('r-apple-leaf', l, LEAF_GREEN); p.detail(mm, inside='r-apple-leaf')
    b = Polygon(bezier((740, 640), (750, 770), (780, 880), (850, 884)) + bezier((1170, 884), (1240, 880), (1270, 770), (1280, 640))).buffer(0); p.add('r-basket', smooth(b, 2), MUSTARD)
    ys = (668, 712, 756, 800, 844, 890)
    for r in range(5):
        p.detail([(700, ys[r + 1]), (1320, ys[r + 1])], inside='r-basket')
        for k in range(-7, 8): x = bx + (k + (r % 2) * .5) * 44; p.detail([(x, ys[r]), (x, ys[r + 1])], inside='r-basket')
    p.add('r-basket-rim', rounded(716, 626, 588, 50, 24), BROWN); [p.detail([(x, 672), (x + 22, 630)], inside='r-basket-rim') for x in range(734, 1290, 32)]
    p.detail(bezier((856, 668), (860, 684), (858, 700), (856, 712)))
    for i, (x, y) in enumerate([(804, 724), (856, 736), (908, 724), (830, 796), (882, 796)], 1): p.add(f'r-date-{i}', ellipse(x, y, 25, 36), CHOCOLATE); p.detail(bezier((x - 10, y - 16), (x - 14, y - 4), (x - 13, y + 6), (x - 9, y + 14), 6), inside=f'r-date-{i}')
    p.detail(bezier((1226, 660), (1232, 676), (1230, 684), (1228, 696))); g = [circle(1228 + a, 712 + b, 22) for a, b in ((-38, 0), (0, -6), (38, 0), (-20, 32), (19, 32), (0, 64))]; p.add('r-grapes', smooth(unary_union(g), 1), PURPLE); [p.details.append(('r-grapes', k.exterior.difference(unary_union([Point(0, 0).buffer(.1)] + g[i + 1:]).buffer(.5)))) for i, k in enumerate(g)]
    l, mm = leaf_shape(1232, 692, 1322, 652, 32); p.add('r-grape-leaf', l, LEAF_GREEN); p.detail(mm, inside='r-grape-leaf')
    return p


PAGES = {'ramadan-night': ramadan_night, 'iftar-table': iftar_table, 'lanterns': lanterns, 'eid-morning': eid_morning, 'eid-al-adha': eid_al_adha, 'eid-street': eid_street, 'masjid-lights': masjid_lights, 'new-moon': new_moon, 'eid-prayer': eid_prayer, 'sharing-basket': sharing_basket}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        if sys.argv[1:] and name not in sys.argv[1:]:
            continue
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
