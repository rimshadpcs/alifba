# Draws the ten pages of "Patterns and prayer mats" into this folder. The trees, ground and small shapes come from
# scenery.py and shapes.py, the rest from draw_lib.py. Calm patterns with large shapes, for older children especially.
# No people, faces or words.
#
#   python3 -B draw.py            every page (needs shapely; -B keeps Python's cache folder out of content/)
#   python3 -B draw.py star-tile  just the pages named
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from scenery import *  # noqa: E402,F401,F403

HERE = os.path.dirname(os.path.abspath(__file__))


# ---- shapes and line patterns these pages share ----

def at(cx, cy, r, deg):
    """The point `r` from (cx, cy) at `deg` degrees (0 is to the right, 90 is down)"""
    a = math.radians(deg); return (cx + r * math.cos(a), cy + r * math.sin(a))

def disc(cx, cy, r): return Point(cx, cy).buffer(r, resolution=64)
def ring_pts(cx, cy, r, a0=0, a1=360, n=48): return [at(cx, cy, r, a0 + (a1 - a0) * i / n) for i in range(n + 1)]
def sector(cx, cy, r, a0, a1): return Polygon([(cx, cy)] + ring_pts(cx, cy, r, a0, a1, max(4, int(abs(a1 - a0) / 2))))
def ring_star(cx, cy, n, r_out, r_in, turn=-90): return Polygon([at(cx, cy, r_in if k % 2 else r_out, turn + 180 / n * k) for k in range(2 * n)])
def diamond(cx, cy, rx, ry=None): ry = ry or rx; return poly((cx, cy - ry), (cx + rx, cy), (cx, cy + ry), (cx - rx, cy))
def octagon(cx, cy, r): return Polygon([at(cx, cy, r, 22.5 + 45 * k) for k in range(8)])
def parts(g): return list(g.geoms) if hasattr(g, 'geoms') else [g]
def placed(g, x, y, rot=0): return affinity.translate(affinity.rotate(g, rot, origin=(0, 0)), x, y)
def mirror(g, cx=800): return affinity.scale(g, -1, 1, origin=(cx, 0))

def star8(cx, cy, r):
    """An eight-pointed star: two squares, one turned 45 degrees"""
    sq = box(cx - r * .72, cy - r * .72, cx + r * .72, cy + r * .72); return unary_union([sq, affinity.rotate(sq, 45, origin=(cx, cy))])

def inset(p, rid, g, d):
    """A line just inside a shape's edge"""
    for q in parts(g.buffer(-d, join_style=2)):
        if not q.is_empty: p.detail(list(q.exterior.coords), inside=rid)

def rosette(cx, cy, r, n=8, turn=-90):
    """A round flower of `n` petals"""
    k = r * math.sin(math.pi / n) * 1.06; return smooth(unary_union([circle(*at(cx, cy, r - k, turn + 360 / n * i), k) for i in range(n)] + [circle(cx, cy, r - k)]), 1.5)

def heart_lines(p, rid, cx, cy, r, n=8, turn=-90):
    """The middle of a flower, and a line between each pair of petals"""
    p.detail(ring_pts(cx, cy, r * .30, n=24), inside=rid)
    for i in range(n): p.detail([at(cx, cy, r * .46, turn + 360 / n * (i + .5)), at(cx, cy, r * .80, turn + 360 / n * (i + .5))], inside=rid)

def sparks(p, rid, spots, r=9):
    """Tiny eight-line flowers"""
    for x, y in spots: [p.detail([at(x, y, 3, a), at(x, y, r, a)], inside=rid) for a in range(0, 360, 60)]

def zigzag(p, rid, x0, y0, x1, y1, n, amp):
    """A zigzag along a line"""
    dx, dy = x1 - x0, y1 - y0; l = math.hypot(dx, dy); nx, ny = -dy / l * amp, dx / l * amp
    p.detail([(x0 + dx * k / n + (nx if k % 2 else -nx), y0 + dy * k / n + (ny if k % 2 else -ny)) for k in range(n + 1)], inside=rid)

def arch_line(p, rid, c, foot, w, h): p.detail([(c - w / 2 + a, foot - b) for a, b in curve_arch(w, h)], inside=rid)

def hanging_lamp(p, rid, T, colour):
    """An old glass masjid lamp: a wide neck, a round body and a foot. T places its points; it is 158 tall from (0, 0)"""
    r = bezier((40, 0), (32, 20), (22, 32), (24, 50), 10) + bezier((24, 50), (80, 60), (80, 122), (26, 138), 16)[1:] + [(38, 158)]
    p.add(rid, smooth(Polygon([T(x, y) for x, y in r + [(-x, y) for x, y in reversed(r)]]).buffer(0), 1.5), colour)
    for l in ([(-26, 50), (26, 50)], [(-26, 138), (26, 138)], [(-32, 18), (32, 18)]): p.detail([T(*q) for q in l], inside=rid)
    p.detail([T(*q) for q in ((0, 72), (20, 95), (0, 118), (-20, 95), (0, 72))], inside=rid)
    for sg in (-1, 1): p.detail([T(0, -70), T(sg * 34, 0)])

def vein(a, b, sag=0, n=12): return bezier(a, ((a[0] * 2 + b[0]) / 3, (a[1] * 2 + b[1]) / 3 + sag), ((a[0] + b[0] * 2) / 3, (a[1] + b[1] * 2) / 3 + sag), b, n)


# ---- the pages ----

def prayer_mat():
    p = Page(); p.add('r-floor', PAGE, PEACH)
    for y in (76, 230, 384, 538, 692, 824): p.detail([(0, y), (W, y)], inside='r-floor')
    for x, y0, y1 in ((330, 0, 76), (1020, 0, 76), (160, 76, 230), (690, 76, 230), (1340, 76, 230), (46, 230, 384), (1556, 384, 538), (40, 538, 692), (470, 692, 824), (1160, 692, 824), (240, 824, 900), (840, 824, 900), (1450, 824, 900)): p.detail([(x, y0), (x, y1)], inside='r-floor')
    # The mat, with a knotted fringe at each end
    for side, x0, x1 in (('left', 92, 152), ('right', 1508, 1448)):
        s = [LineString([(x0 + (4 if k % 2 else -4), 200 + k * 33.3), (x1, 200 + k * 33.3)]).buffer(9.5) for k in range(16)]
        a, b = min(x1, x1 - 26 * (1 if side == 'left' else -1)), max(x1, x1 - 26 * (1 if side == 'left' else -1))
        p.add(f'r-tassels-{side}', unary_union(s + [box(a, 182, b, 718)]), WARM_CREAM)
    p.add('r-border', rounded(150, 150, 1300, 600, 24), ROSE); k = 0
    spots = [(x, y) for x in range(275, 1400, 150) for y in (191, 709)] + [(x, y) for y in (330, 450, 570) for x in (191, 1409)]
    for x, y in spots: k += 1; p.add(f'r-border-diamond-{k}', diamond(x, y, 31), SUNFLOWER); inset(p, f'r-border-diamond-{k}', diamond(x, y, 31), 11)
    sparks(p, 'r-border', [(x, y) for x in range(350, 1300, 150) for y in (191, 709)] + [(x, y) for x in (191, 1409) for y in (270, 390, 510, 630, 191, 709)], 13)
    field = rounded(232, 232, 1136, 436, 14); p.add('r-field', field, LAVENDER); inset(p, 'r-field', field, 13)
    for i, (x, y, sx, sy) in enumerate([(232, 232, 1, 1), (1368, 232, -1, 1), (232, 668, 1, -1), (1368, 668, -1, -1)], 1):
        g = unary_union([circle(x, y, 88)] + [circle(x + sx * 88 * math.cos(math.radians(a)), y + sy * 88 * math.sin(math.radians(a)), 25) for a in (0, 30, 60, 90)])
        p.add(f'r-corner-{i}', smooth(g, 1).intersection(field), BLUSH_PINK)
        p.detail([(x + sx * 62 * math.cos(math.radians(a)), y + sy * 62 * math.sin(math.radians(a))) for a in range(0, 91, 6)], inside=f'r-corner-{i}')
        for a in (15, 45, 75): p.detail([(x + sx * r * math.cos(math.radians(a)), y + sy * r * math.sin(math.radians(a))) for r in (20, 44)], inside=f'r-corner-{i}')
    # The arch points the way of prayer, a lamp hanging from its point
    lying = lambda w, h, left: [(left + h - b, 450 - w / 2 + a) for a, b in curve_arch(w, h)]
    p.add('r-arch', Polygon(lying(376, 640, 262)).buffer(0), PURPLE); p.add('r-arch-inner', Polygon(lying(256, 540, 320)).buffer(0), BABY_BLUE)
    mid = lying(316, 590, 291); p.detail(mid + mid[:1], inside='r-arch')
    hanging_lamp(p, 'r-lamp', lambda x, y: (452 + y * 1.06, 450 - x * 1.06), SUNFLOWER); p.detail([(322, 450), (380, 450)])
    sparks(p, 'r-arch-inner', [(700, 380), (700, 520), (770, 450), (820, 370), (820, 530)], 12)
    p.add('r-medallion', star8(1110, 450, 156), MINT); inset(p, 'r-medallion', star8(1110, 450, 156), 16)
    p.add('r-medallion-ring', rosette(1110, 450, 98, 16), SKY_BLUE); p.add('r-medallion-centre', rosette(1110, 450, 66), BLUSH_PINK); heart_lines(p, 'r-medallion-centre', 1110, 450, 66)
    return p


def star_tile():
    p = Page(); panel = box(60, 60, W - 60, H - 60); step = 290
    xs, ys = [W / 2 + step * k for k in range(-3, 4)], [H / 2 + step * k for k in range(-2, 3)]
    stars = [s for s in (star8(x, y, 150).intersection(panel) for x in xs for y in ys) if not s.is_empty and s.area > 4000]
    ground = panel.difference(unary_union(stars))
    small = [g for g in parts(ground) if g.area < 5000 or min(g.bounds[2] - g.bounds[0], g.bounds[3] - g.bounds[1]) < 50]
    big = sorted([g for g in parts(ground) if g not in small], key=lambda g: (round(g.centroid.y / 50), g.centroid.x))
    for i, g in enumerate(big, 1):
        rid = f'r-cross-{i}'; p.add(rid, g, WARM_CREAM if i % 2 else BUTTER_YELLOW); inset(p, rid, g, 15)
        if g.area > 20000: x, y = g.centroid.x, g.centroid.y; p.detail(list(rosette(x, y, 30, 4, 0).exterior.coords), inside=rid); p.detail(ring_pts(x, y, 6, n=12), inside=rid)
    n = 0
    for x in xs:
        for y in ys:
            s = star8(x, y, 150).intersection(panel)
            if s.is_empty or s.area <= 4000: continue
            n += 1; odd = n % 2; rid = f'r-star-{n}'; p.add(rid, s, SKY_BLUE if odd else TEAL); inset(p, rid, s, 17)
            c = rosette(x, y, 68)
            if c.intersection(panel).area > 2500: p.add(f'{rid}-centre', c.intersection(panel), SUNFLOWER if odd else CORAL); heart_lines(p, f'{rid}-centre', x, y, 68)
    frame = unary_union([PAGE.difference(panel)] + small); p.add('r-frame', frame, NAVY)
    zigzag(p, 'r-frame', 60, 30, W - 60, 30, 74, 9); zigzag(p, 'r-frame', 60, H - 30, W - 60, H - 30, 74, 9); zigzag(p, 'r-frame', 30, 60, 30, H - 60, 38, 9); zigzag(p, 'r-frame', W - 30, 60, W - 30, H - 60, 38, 9)
    sparks(p, 'r-frame', [(30, 30), (W - 30, 30), (30, H - 30), (W - 30, H - 30)], 15)
    return p


def the_arch():
    p = Page(); p.add('r-wall', PAGE, WARM_CREAM)
    p.add('r-frieze', rect(0, 36, W, 88), SKY_BLUE); [p.detail([(0, y), (W, y)], inside='r-frieze') for y in (48, 112)]
    for i, x in enumerate(range(80, W, 160), 1): p.add(f'r-frieze-tile-{i}', diamond(x, 80, 36), SUNFLOWER); inset(p, f'r-frieze-tile-{i}', diamond(x, 80, 36), 12)
    sparks(p, 'r-frieze', [(x, 80) for x in range(160, W, 160)], 14)
    # Tiles in a lattice along the foot of the wall, and the floor running away
    for y in (606, 622): [p.detail([(a, y), (b, y)], inside='r-wall') for a, b in ((0, 356), (1244, W))]
    for k in range(-2, 18):
        for sg in (-1, 1):
            a = LineString([(k * 98 + 40, 622 if sg > 0 else 790), (k * 98 + 40 + 163, 790 if sg > 0 else 622)])
            for side in (box(-5, 600, 356, 800), box(1244, 600, W + 5, 800)):
                c = a.intersection(side)
                if c.length > 20: p.detail(list(c.coords), inside='r-wall')
    p.add('r-floor', rect(0, 786, W, 114), PEACH); [p.detail([(800 + k * 130, 786), (800 + k * 240, 902)], inside='r-floor') for k in range(-7, 8)]; p.detail([(0, 842), (W, 842)], inside='r-floor')
    # Slim columns either side
    for i, x in enumerate((392, 1208), 1):
        p.add(f'r-column-{i}', rect(x - 36, 340, 72, 410), LAVENDER); [p.detail([(x + d, 372), (x + d, 716)], inside=f'r-column-{i}') for d in (-13, 11)]
        cap = Polygon([(x - 62, 296), (x + 62, 296), (x + 62, 316)] + bezier((x + 62, 316), (x + 58, 342), (x + 38, 346), (x + 36, 366))[1:] + [(x - 36, 366)] + bezier((x - 36, 366), (x - 38, 346), (x - 58, 342), (x - 62, 316))[1:])
        p.add(f'r-capital-{i}', cap, PURPLE); p.detail([(x - 62, 316), (x + 62, 316)], inside=f'r-capital-{i}'); [p.detail(bezier((x + d, 362), (x + d * 1.1, 342), (x + d * 1.4, 334), (x + d * 1.7, 326)), inside=f'r-capital-{i}') for d in (-20, 0, 20)]
        p.add(f'r-base-{i}', smooth(unary_union([rect(x - 62, 742, 124, 34), rounded(x - 48, 716, 96, 40, 12)]), 2), PURPLE); p.detail([(x - 50, 743), (x + 50, 743)], inside=f'r-base-{i}')
    # The arch in striped stones, a frame line round it, and a garden through it
    outer, inner = arch_at(800, 778, 640, 600), arch_at(800, 778, 492, 500); band = outer.difference(inner)
    p.detail([(462, 740), (462, 160), (1138, 160), (1138, 740)], inside='r-wall')
    for sg in (-1, 1):
        x = 800 + sg * 268; p.detail(list(rosette(x, 230, 38, 6).exterior.coords), inside='r-wall'); p.detail(ring_pts(x, 230, 12, n=20), inside='r-wall')
    for i in range(12):
        a0, a1 = 180 + 15 * i, 195 + 15 * i; t = band.intersection(Polygon([(800, 760), at(800, 760, 2000, a0 if i else 170), at(800, 760, 2000, a1 if i < 11 else 370)]))
        rid = f'r-arch-tile-{i + 1}'; p.add(rid, t, WARM_CREAM if i % 2 else ROSE); c = t.centroid; p.detail(list(diamond(c.x, c.y, 13).exterior.coords), inside=rid)
    p.add('r-opening', inner, BABY_BLUE); birds(p, [(650, 520, 1.0), (930, 470, .9), (980, 510, .8)])
    p.add('r-garden', land([(500, 660), (640, 632), (800, 652), (980, 628), (1100, 650)]).intersection(inner), SOFT_GREEN)
    sparks(p, 'r-garden', [(606, 700), (716, 724), (884, 704), (990, 690), (800, 690)], 13)
    for x, y in ((650, 752), (760, 758), (850, 752), (950, 748), (660, 680), (930, 668)): [p.detail([(x + d, y), (x + d * 1.8, y - 15 + abs(d) * .5)], inside='r-garden') for d in (-7, 0, 7)]
    hanging_lamp(p, 'r-lamp', lambda x, y: (800 + x * 1.05, 396 + y * 1.05), SUNFLOWER); p.detail([(800, 282), (800, 324)])
    for i, x in enumerate((180, 1420), 1):
        p.add(f'r-wall-star-{i}', star8(x, 350, 116), MINT); inset(p, f'r-wall-star-{i}', star8(x, 350, 116), 15); p.add(f'r-wall-star-{i}-centre', rosette(x, 350, 56), ROSE); heart_lines(p, f'r-wall-star-{i}-centre', x, 350, 56)
    p.add('r-step', smooth(unary_union([rect(300, 772, 1000, 26), rect(270, 796, 1060, 28)]), 2), BROWN); p.detail([(300, 797), (1300, 797)], inside='r-step')
    return p


def lantern():
    p = Page(); p.add('r-night', PAGE, PURPLE)
    p.add('r-glow', smooth(unary_union([disc(800, 460, 340)] + [circle(*at(800, 460, 336, 15 * k), 32) for k in range(24)]), 1), LAVENDER)
    for k in range(24): p.detail([at(800, 460, 300, 15 * k + 7.5), at(800, 460, 324, 15 * k + 7.5)], inside='r-glow')
    for i, (x, y, r) in enumerate([(160, 150, 40), (330, 320, 34), (130, 460, 34), (1230, 120, 34), (1500, 430, 36), (1290, 480, 32)], 1): p.add(f'r-sky-star-{i}', smooth(ring_star(x, y, 5, r, r * .48), 1.5), SUNFLOWER)
    for x, y in ((400, 110), (60, 300), (270, 540), (1120, 60), (1550, 90), (1380, 560), (250, 60), (1120, 780)): p.detail([(x - 9, y), (x + 9, y)], inside='r-night'); p.detail([(x, y - 9), (x, y + 9)], inside='r-night')
    p.add('r-moon', smooth(circle(1420, 220, 96).difference(circle(1464, 192, 84)), 2), BUTTER_YELLOW); [p.detail(ring_pts(x, y, r, n=16), inside='r-moon') for x, y, r in ((1352, 238, 9), (1392, 288, 7))]
    # The masjid far off, at the edge of the town
    s = [land([(0, 850), (500, 864), (800, 872), (1100, 864), (1600, 850)])]
    for cx, sg in ((210, 1), (1390, -1)):
        s += [rect(cx - 130, 770, 260, 120), full_dome(cx, 772, 124, 104), full_dome(cx - 98, 772, 48, 40), full_dome(cx + 98, 772, 48, 40), rect(cx + sg * 172 - 17, 690, 34, 200), full_dome(cx + sg * 172, 692, 46, 46), rect(cx + sg * 172 - 27, 726, 54, 16)]
        finial(p, cx, 664, .8); finial(p, cx + sg * 172, 644, .7)
    p.add('r-skyline', smooth(unary_union(s), 1).intersection(PAGE), INDIGO)
    for cx, sg in ((210, 1), (1390, -1)):
        for d in (-84, 0, 84): p.detail([(cx + d - 18 + a, 846 - b) for a, b in curve_arch(36, 52, 8)], inside='r-skyline')
        p.detail([(cx - 130, 774), (cx + 130, 774)], inside='r-skyline')
    # The lantern
    p.detail([(800, 0), (800, 44)]); p.add('r-ring', circle(800, 72, 31).difference(circle(800, 72, 14)), SUNFLOWER)
    p.add('r-cap', smooth(full_dome(800, 262, 288, 154), 2), SKY_BLUE); seams(p, 'r-cap', 800, 262, 288, 154, (-.66, -.3, .3, .66)); p.detail([(800, 252), (800, 130)], inside='r-cap')
    p.add('r-cap-band', rounded(612, 250, 376, 50, 14), SUNFLOWER); zigzag(p, 'r-cap-band', 626, 275, 974, 275, 22, 9)
    for side, sg in (('left', -1), ('right', 1)): p.add(f'r-panel-{side}', poly((800 + sg * 172, 296), (800 + sg * 92, 296), (800 + sg * 92, 640), (800 + sg * 146, 640)), BUTTER_YELLOW)
    p.add('r-panel-front', rect(708, 296, 184, 344), BUTTER_YELLOW); arch_line(p, 'r-panel-front', 800, 632, 152, 292)
    for i, y in enumerate((424, 552), 1): p.add(f'r-cutout-{i}', star8(800, y, 56), ORANGE); p.detail(list(rosette(800, y, 32).exterior.coords), inside=f'r-cutout-{i}'); p.detail(ring_pts(800, y, 9, n=16), inside=f'r-cutout-{i}')
    for i, sg in enumerate((-1, 1), 3): x = 800 + sg * 126; p.add(f'r-cutout-{i}', diamond(x, 480, 25, 58), ORANGE); inset(p, f'r-cutout-{i}', diamond(x, 480, 25, 58), 9); [p.detail(ring_pts(x - sg * dx, y, 8, n=14), inside=f'r-panel-{"left" if sg < 0 else "right"}') for y, dx in ((372, -4), (588, 4))]
    p.add('r-base-band', rounded(628, 632, 344, 48, 14), SUNFLOWER); zigzag(p, 'r-base-band', 640, 656, 960, 656, 20, 9)
    bowl = Polygon(bezier((650, 678), (672, 744), (724, 740), (740, 776)) + bezier((860, 776), (876, 740), (928, 744), (950, 678))); p.add('r-base', smooth(bowl, 2), SKY_BLUE); [p.detail(bezier((800 + d * 1.5, 686), (800 + d * 1.35, 730), (800 + d * .7, 740), (800 + d * .6, 768)), inside='r-base') for d in (-62, 0, 62)]
    p.add('r-foot', smooth(unary_union([rounded(722, 770, 156, 30, 10), rounded(752, 794, 96, 26, 10)]), 1), SUNFLOWER)
    return p


def fountain():
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE)
    p.add('r-dome', smooth(full_dome(800, 180, 300, 116), 2), TURQUOISE); seams(p, 'r-dome', 800, 180, 300, 116, (-.6, 0, .6)); finial(p, 800, 60, .9)
    p.add('r-wall', merlons(-20, 1620, 176, 24, 30, 420).intersection(PAGE), WARM_CREAM); [p.detail([(0, y), (W, y)], inside='r-wall') for y in (194, 208)]
    cs = (150, 475, 800, 1125, 1450); p.add('r-arches', unary_union([arch_at(c, 592, 214, 330) for c in cs]), LILAC)
    for c in cs: arch_line(p, 'r-wall', c, 592, 250, 352)
    for a, b in zip(cs, cs[1:]): x = (a + b) / 2; p.detail(list(diamond(x, 268, 20).exterior.coords), inside='r-wall'); p.detail(ring_pts(x, 268, 5, n=10), inside='r-wall')
    # The courtyard floor in big tiles
    fl = box(0, 590, W, H); f = lambda k, y: (800 + k * 230 * (y - 330) / 570, y); rows = (590, 640, 712, 806, 930)
    p.add('r-courtyard', fl, SAND)
    pool = unary_union([ellipse(800, 688, 392, 96), rect(408, 688, 784, 92), ellipse(800, 780, 392, 96)])
    pots = [(330, 640, .7), (1270, 640, .7), (112, 850, 1.05), (1488, 850, 1.05)]
    hide = unary_union([pool] + [box(x - 70 * s, y - 100 * s, x + 70 * s, y) for x, y, s in pots] + [circle(x, y - 230 * s, 95 * s) for x, y, s in pots]); q = []
    for r in range(4):
        for k in range(-14, 0):
            if (r + k) % 2 == 0: continue
            g = poly(f(k, rows[r]), f(k + 1, rows[r]), f(k + 1, rows[r + 1]), f(k, rows[r + 1])).intersection(fl); v = g.difference(hide)
            if v.is_empty: continue
            v = max(parts(v), key=lambda t: t.area); b = v.bounds
            if min(b[2] - b[0], b[3] - b[1]) > 46: q.append((v.area, g))
    best = sorted([g for _, g in sorted(q, key=lambda t: -t[0])[:6]], key=lambda g: (g.centroid.y, g.centroid.x))
    for i, g in enumerate(best + [mirror(g).buffer(0) for g in best], 1): p.add(f'r-floor-tile-{i}', g, BLUSH_PINK if i % 2 else PEACH)
    for y in rows[1:4]: p.detail([(0, y), (W, y)], inside='r-courtyard')
    for k in range(-7, 8): p.detail([f(k, 590), f(k, 930)], inside='r-courtyard')
    for i, (x, y, s) in enumerate(pots, 1):
        p.add(f'r-tree-{i}', smooth(unary_union([rect(x - 11 * s, y - 170 * s, 22 * s, 100 * s)] + [circle(x + a * s, y + b * s, r * s) for a, b, r in ((-48, -196, 44), (48, -196, 44), (0, -180, 48), (-30, -252, 44), (32, -252, 44), (0, -280, 36))]), 4), LEAF_GREEN if i % 2 else FOREST)
        [p.detail(ring_pts(x + a * s, y + b * s, 11 * s + 1, n=18), inside=f'r-tree-{i}') for a, b in ((-46, -208), (4, -190), (50, -200), (-22, -262), (34, -254))]
        p.add(f'r-planter-{i}', smooth(unary_union([poly((x - 58 * s, y - 84 * s), (x + 58 * s, y - 84 * s), (x + 42 * s, y), (x - 42 * s, y)), rounded(x - 70 * s, y - 100 * s, 140 * s, 32 * s, 8 * s)]), 2), CORAL); p.detail([(x - 60 * s, y - 68 * s), (x + 60 * s, y - 68 * s)], inside=f'r-planter-{i}'); zigzag(p, f'r-planter-{i}', x - 50 * s, y - 42 * s, x + 50 * s, y - 42 * s, 8, 8 * s)
    # The pool: eight tiled panels round its wall, a stone ledge, the water, then the bowl and its spout
    top, cuts = ellipse(800, 688, 392, 96), [-1, -.83, -.60, -.31, 0, .31, .60, .83, 1]; wall = pool.difference(top)
    for k in range(8):
        a, b = 800 + 392 * cuts[k], 800 + 392 * cuts[k + 1]; g = wall.intersection(box(a - (4 if k == 0 else 0), 0, b + (4 if k == 7 else 0), H)); p.add(f'r-rim-{k + 1}', g, MINT if k % 2 else SKY_BLUE)
        m = (a + b) / 2; t = (cuts[k] + cuts[k + 1]) / 2; my = 688 + 96 * math.sqrt(1 - t * t) + 46; w = (b - a) * .32; p.detail(list(diamond(m, my, w, 30).exterior.coords), inside=f'r-rim-{k + 1}'); p.detail(list(diamond(m, my, w * .42, 12).exterior.coords), inside=f'r-rim-{k + 1}')
    p.add('r-ledge', top, WARM_CREAM); water = ellipse(800, 684, 342, 72); p.add('r-water', water, BABY_BLUE)
    p.add('r-ripple', ellipse(800, 692, 236, 48).difference(ellipse(800, 692, 170, 27)), SKY_BLUE)
    for x, y, l in ((520, 672, 20), (1086, 672, 20), (560, 716, 16), (1046, 716, 16)): ripple(p, 'r-water', x, y, l)
    bowl = [Polygon(bezier((628, 496), (640, 566), (730, 580), (768, 590)) + [(772, 640), (752, 692)] + [(848, 692), (828, 640), (832, 590)] + bezier((832, 590), (870, 580), (960, 566), (972, 496))[1:]).buffer(0), ellipse(800, 496, 172, 24)]
    p.add('r-basin', smooth(unary_union(bowl), 2), LAVENDER); p.detail(bezier((628, 496), (640, 526), (960, 526), (972, 496)), inside='r-basin'); [p.detail(bezier((800 + d * 2.1, 528), (800 + d * 1.9, 556), (800 + d * 1.1, 570), (800 + d * .5, 588)), inside='r-basin') for d in (-52, -22, 22, 52)]; p.detail([(768, 592), (832, 592)], inside='r-basin')
    sp = [Polygon(bezier((732, 404), (738, 440), (776, 440), (780, 460)) + [(774, 502), (826, 502)] + bezier((820, 460), (824, 440), (862, 440), (868, 404))).buffer(0), onion_dome(800, 406, 52, 62)]
    p.add('r-spout', smooth(unary_union(sp), 2), SUNFLOWER); p.detail([(734, 406), (866, 406)], inside='r-spout'); p.detail([(780, 462), (820, 462)], inside='r-spout')
    for sg in (-1, 1):
        X = lambda x: 800 + sg * x
        p.detail(bezier((X(4), 338), (X(24), 300), (X(74), 320), (X(96), 482))); p.detail(bezier((X(60), 414), (X(90), 420), (X(118), 450), (X(124), 484)))
        p.detail(bezier((X(166), 506), (X(208), 520), (X(224), 590), (X(228), 668))); p.detail(bezier((X(150), 520), (X(178), 540), (X(190), 600), (X(192), 676)))
    return p


def cordoba_arches():
    p = Page(); VP = (800, 470); FLOOR, YC, BAY = 800, 505, 480; YS, YU = YC + 58, YC - 187
    COLS = [560 + BAY * k for k in range(-9, 10)]; BAYS = [(COLS[i] + COLS[i + 1]) / 2 for i in range(len(COLS) - 1)]
    def lower(cx):
        o = disc(cx, YC, 204).intersection(box(cx - 300, 0, cx + 300, YS)); return o, disc(cx, YC - 25, 254).intersection(box(cx - BAY / 2, 0, cx + BAY / 2, YS)).difference(o)
    def upper(cx):
        return unary_union([disc(cx, YU, 196), box(cx - 196, YU, cx + 196, YS)]), disc(cx, YU - 30, 242).intersection(box(cx - BAY / 2, -100, cx + BAY / 2, YU)).difference(disc(cx, YU, 196))
    def wall(front=False):
        g = box(-5000, 0, W + 5000, YS)
        for cx in BAYS:
            if not front or 0 < cx < W: g = g.difference(lower(cx)[0]).difference(upper(cx)[0])
        return g
    column = lambda x: smooth(unary_union([box(x - 22, YS + 40, x + 22, FLOOR - 30), rounded(x - 32, FLOOR - 52, 64, 24, 10), rounded(x - 40, FLOOR - 32, 80, 32, 6)]), 1)
    def capital(x): return Polygon([(x - 54, YS), (x + 54, YS), (x + 54, YS + 13)] + bezier((x + 54, YS + 13), (x + 48, YS + 30), (x + 30, YS + 32), (x + 28, YS + 50))[1:] + [(x - 28, YS + 50)] + bezier((x - 28, YS + 50), (x - 30, YS + 32), (x - 48, YS + 30), (x - 54, YS + 13))[1:])
    def voussoirs(cx, band, centre, a0, a1, n):
        cuts = [a0 + (a1 - a0) * k / n for k in range(n + 1)]; cuts[0], cuts[-1] = a0 - 60, a1 + 60
        return [band.intersection(sector(cx, centre, 600, cuts[k], cuts[k + 1])) for k in range(n)]
    far = lambda g, s: affinity.scale(g, s, s, origin=VP).intersection(PAGE)
    F = .18; p.add('r-far-wall', PAGE, BUTTER_YELLOW); p.add('r-ceiling', box(0, 0, W, VP[1] - F * VP[1]), BROWN); p.add('r-floor', box(0, VP[1] + F * (FLOOR - VP[1]), W, FLOOR), LIGHT_GREY)
    for k in range(-5, 6):
        x = 240 * k; p.detail([VP, (800 - x * VP[1] / (FLOOR - VP[1]), 0)], inside='r-ceiling'); p.detail([VP, (800 + x * (H - VP[1]) / (FLOOR - VP[1]), H)], inside='r-floor')
    for y in (588, 672): p.detail([(0, y), (W, y)], inside='r-floor')
    stone = unary_union([wall()] + [column(x) for x in COLS] + [capital(x) for x in COLS])
    p.add('r-back-stone', far(stone, .32), WARM_CREAM); p.add('r-back-arches', far(unary_union([lower(c)[1] for c in BAYS] + [upper(c)[1] for c in BAYS]), .32), CORAL)
    edge = [g for c in BAYS if not 0 < 800 + (c - 800) * .58 < W for g in (lower(c)[1], upper(c)[1])]
    p.add('r-mid-stone', far(unary_union([stone] + edge), .58), SAND)
    for i, c in enumerate(BAYS, 1):
        for part, g, colour, cy, a0, a1, n in (('arch', lower(c)[1], RED, YC, 163.5, 376.5, 11), ('upper', upper(c)[1], WARM_CREAM, YU, 180, 360, 9)):
            if 0 < 800 + (c - 800) * .58 < W:
                p.add(f'r-mid-{part}-{i}', far(g, .58), colour)
                for j in range(1, n): p.detail(list(affinity.scale(LineString([at(c, cy, 190, a0 + (a1 - a0) * j / n), at(c, cy, 300, a0 + (a1 - a0) * j / n)]), .58, .58, origin=VP).coords), inside=f'r-mid-{part}-{i}')
    p.add('r-front-wall', wall(front=True).intersection(PAGE), PEACH)
    for x, y in ((30, 90), (30, 230), (30, 390), (W - 30, 90), (W - 30, 230), (W - 30, 390), (560, 60), (1040, 60), (200, 30), (1400, 30), (800, 26), (430, 24), (1170, 24)): p.detail([(x - 34, y), (x + 34, y)], inside='r-front-wall'); p.detail([(x + 8, y), (x + 8, y + 22)], inside='r-front-wall')
    k = 0
    for c in BAYS:
        if not 0 < c < W: continue
        k += 1
        for j, v in enumerate(voussoirs(c, lower(c)[1], YC, 163.5, 376.5, 7), 1): rid = f'r-arch-{k}-stone-{j}'; p.add(rid, v, RED if j % 2 else WARM_CREAM); p.detail(ring_pts(c, YC, 217, 150, 390, 90), inside=rid)
        for j, v in enumerate(voussoirs(c, upper(c)[1], YU, 180, 360, 5), 1): rid = f'r-upper-{k}-stone-{j}'; p.add(rid, v, RED if j % 2 else WARM_CREAM); p.detail(ring_pts(c, YU, 209, 180, 360, 70), inside=rid)
    for i, x in enumerate([x for x in COLS if 0 <= x <= W], 1):
        p.add(f'r-column-{i}', column(x), BABY_BLUE if i % 2 else BLUSH_PINK); p.detail([(x + 6, YS + 66), (x + 6, FLOOR - 66)], inside=f'r-column-{i}'); p.detail([(x - 30, FLOOR - 32), (x + 30, FLOOR - 32)], inside=f'r-column-{i}')
        p.add(f'r-capital-{i}', capital(x), MUSTARD); p.detail([(x - 54, YS + 13), (x + 54, YS + 13)], inside=f'r-capital-{i}'); [p.detail(bezier((x + d, YS + 48), (x + d * 1.1, YS + 36), (x + d * 1.4, YS + 30), (x + d * 1.8, YS + 24)), inside=f'r-capital-{i}') for d in (-16, 0, 16)]
    p.detail([(800, YC - 204), (800, 346)])
    p.add('r-lamp-top', smooth(full_dome(800, 398, 78, 50), 1.5), MUSTARD); seams(p, 'r-lamp-top', 800, 398, 78, 50, (0,))
    b = bezier((750, 394), (724, 430), (752, 480), (782, 484)) + [(786, 500), (814, 500)] + bezier((818, 484), (848, 480), (876, 430), (850, 394)); p.add('r-lamp', smooth(Polygon(b).buffer(0), 2), SUNFLOWER); [p.detail(bezier((800 + d, 398), (800 + d * 1.6, 430), (800 + d * 1.2, 470), (800 + d * .4, 484)), inside='r-lamp') for d in (-22, 22)]; p.detail([(782, 484), (818, 484)], inside='r-lamp')
    run = lambda x, y: (800 + (x - 800) * (y - VP[1]) / (FLOOR - VP[1]), y); xs = [-3000] + [800 + 240 * k for k in range(-2, 3)] + [4600]
    for i in range(6):
        t = poly(run(xs[i], FLOOR), run(xs[i + 1], FLOOR), run(xs[i + 1], H + 2), run(xs[i], H + 2)).intersection(box(0, FLOOR, W, H)); rid = f'r-tile-{i + 1}'; p.add(rid, t, SAND if i % 2 else WARM_CREAM)
        if 0 < i < 5: c = t.centroid; p.detail(list(diamond(c.x, c.y, 46, 20).exterior.coords), inside=rid)
    return p


def mosaic_wheel():
    p = Page(); p.add('r-wall', PAGE, PEACH); p.add('r-dado', rect(0, 590, W, 156), SAND)
    [p.detail([(0, y), (W, y)], inside='r-dado') for y in (606, 730)]; [p.detail([(x + sg * 31, 606), (x - sg * 31, 730)], inside='r-dado') for x in range(-31, W + 62, 62) for sg in (-1, 1)]
    p.add('r-floor', rect(0, 740, W, 160), CORAL); [p.detail([(800 + 130 * k, 740), (800 + 236 * k, H)], inside='r-floor') for k in range(-7, 8)]; [p.detail([(0, y), (W, y)], inside='r-floor') for y in (782, 842)]
    # A horseshoe arched niche either side, with a carved star and a lamp line
    for i, x in enumerate((236, 1364), 1):
        def horse(r, w, foot): return unary_union([disc(x, 262, r).intersection(box(0, 0, W, 262 + r * .5)), Polygon([(x - w, 262), (x + w, 262), (x + w, foot), (x - w, foot)]), poly((x - r * .5, 262 - r * .8), (x, 262 - r * 1.26), (x + r * .5, 262 - r * .8))])
        p.add(f'r-niche-{i}', smooth(horse(104, 88, 540), 2), TEAL); p.detail(list(smooth(horse(130, 114, 540), 2).exterior.coords), inside='r-wall'); rid = f'r-niche-{i}'
        p.detail([(x - 88, 494), (x + 88, 494)], inside=rid); p.detail(list(star8(x, 290, 62).exterior.coords), inside=rid); p.detail(list(rosette(x, 290, 32).exterior.coords), inside=rid)
        v = bezier((x - 16, 404), (x - 14, 424), (x - 40, 432), (x - 36, 462)) + bezier((x - 36, 462), (x - 32, 486), (x - 22, 490), (x - 20, 494))[1:]; p.detail(v + [(2 * x - a, b) for a, b in reversed(v)] + v[:1], inside=rid); p.detail([(x - 37, 458), (x + 37, 458)], inside=rid)
    cx, cy = 800, 345; fr = rect(475, 20, 650, 650); inner = rect(519, 64, 562, 562); p.add('r-frame', fr, FOREST)
    for a, b in (((484, 42), (1116, 42)), ((484, 648), (1116, 648)), ((497, 64), (497, 626)), ((1103, 64), (1103, 626))): zigzag(p, 'r-frame', *a, *b, 34, 8)
    for i, (sx, sy) in enumerate([(-1, -1), (1, -1), (-1, 1), (1, 1)], 1): p.add(f'r-corner-{i}', inner.intersection(box(min(cx, cx + sx * 400), min(cy, cy + sy * 400), max(cx, cx + sx * 400), max(cy, cy + sy * 400))), SKY_BLUE)
    for i, (sx, sy) in enumerate([(-1, -1), (1, -1), (-1, 1), (1, 1)], 1): x, y = cx + sx * 236, cy + sy * 236; p.add(f'r-corner-star-{i}', star8(x, y, 38), SUNFLOWER); p.detail(ring_pts(x, y, 13, n=20), inside=f'r-corner-star-{i}')
    R0, R1, R2, R3 = 80, 112, 202, 274; arc = lambda r, a0, a1: ring_pts(cx, cy, r, a0, a1, 8)
    for k in range(12):
        a = -90 + 30 * k
        g = Polygon(arc(R3, a, a + 30) + [at(cx, cy, R2, a + 15)]); p.add(f'r-rim-in-{k + 1}', g, WARM_CREAM); inset(p, f'r-rim-in-{k + 1}', g, 12)
        p.add(f'r-rim-out-{k + 1}', Polygon(arc(R2, a - 15, a + 15) + [at(cx, cy, R3, a)]), TEAL); p.detail([at(cx, cy, 216, a), at(cx, cy, 246, a)], inside=f'r-rim-out-{k + 1}')
        g = Polygon([at(cx, cy, R1, a)] + arc(R2, a + 15, a - 15)); p.add(f'r-dart-{k + 1}', g, SUNFLOWER); p.detail(ring_pts(*at(cx, cy, 176, a), 9, n=16), inside=f'r-dart-{k + 1}')
        p.add(f'r-kite-{k + 1}', Polygon([at(cx, cy, R0, a + 15), at(cx, cy, R1, a), at(cx, cy, R2, a + 15), at(cx, cy, R1, a + 30)]), NAVY); p.detail([at(cx, cy, 104, a + 15), at(cx, cy, 158, a + 15)], inside=f'r-kite-{k + 1}')
    p.add('r-star', ring_star(cx, cy, 12, R1, R0), ORANGE); p.detail(ring_pts(cx, cy, 66), inside='r-star'); p.add('r-centre', rosette(cx, cy, 50, 12), RED); heart_lines(p, 'r-centre', cx, cy, 50, 6)
    # Mint tea on a low table, with a leather pouffe either side
    legs = poly((636, 806), (964, 806), (936, 905), (664, 905)).difference(unary_union([arch_at(c, 906, 76, 70) for c in (722, 800, 878)])).intersection(PAGE); p.add('r-table', legs, BROWN); p.detail([(640, 826), (960, 826)], inside='r-table')
    p.add('r-tray', ellipse(800, 798, 212, 32), MUSTARD); p.detail(list(ellipse(800, 796, 186, 21).exterior.coords), inside='r-tray')
    B = lambda *q: bezier(*q)
    body = Polygon(B((772, 700), (738, 716), (730, 748), (756, 772)) + [(748, 794), (852, 794), (844, 772)] + B((844, 772), (870, 748), (862, 716), (828, 700))).buffer(0)
    spout = Polygon(B((836, 762), (884, 760), (886, 716), (914, 684)) + [(928, 694)] + B((928, 694), (914, 720), (908, 780), (836, 784))).buffer(0); handle = LineString(B((752, 762), (694, 770), (690, 700), (762, 712))).buffer(8)
    p.add('r-teapot', smooth(unary_union([body, spout, handle]), 2), LIGHT_GREY); p.detail([(756, 773), (844, 773)], inside='r-teapot'); [p.detail(B((800 + d, 706), (800 + d * 1.9, 724), (800 + d * 1.9, 750), (800 + d * 1.2, 768)), inside='r-teapot') for d in (-20, 0, 20)]
    p.add('r-teapot-lid', smooth(unary_union([Polygon(B((764, 704), (770, 676), (792, 672), (795, 650)) + B((805, 650), (808, 672), (830, 676), (836, 704))).buffer(0), circle(800, 645, 11)]), 1.5), SUNFLOWER); p.detail([(776, 686), (824, 686)], inside='r-teapot-lid')
    for i, x in enumerate((652, 976), 1):
        p.add(f'r-glass-{i}', smooth(Polygon(B((x - 26, 716), (x - 20, 744), (x - 16, 760), (x - 21, 792)) + B((x + 21, 792), (x + 16, 760), (x + 20, 744), (x + 26, 716))).buffer(0), 1.5), ORANGE); p.detail([(x - 24, 733), (x + 24, 733)], inside=f'r-glass-{i}'); p.detail([(x - 18, 768), (x - 9, 756), (x, 768), (x + 9, 756), (x + 18, 768)], inside=f'r-glass-{i}')
    for i, x in enumerate((232, 1368), 1):
        rid = f'r-pouffe-{i}'; g = smooth(unary_union([ellipse(x, 800, 146, 42), Polygon(B((x - 146, 800), (x - 176, 850), (x - 150, 884), (x - 120, 886)) + B((x + 120, 886), (x + 150, 884), (x + 176, 850), (x + 146, 800))).buffer(0)]), 3); p.add(rid, g, BERRY if i == 1 else INDIGO)
        p.detail(B((x - 146, 800), (x - 130, 856), (x + 130, 856), (x + 146, 800)), inside=rid); E = lambda r, a: (x + 134 * r * math.cos(math.radians(a)), 798 + 32 * r * math.sin(math.radians(a)))
        p.detail([E(.36, 15 * k) for k in range(25)], inside=rid); [p.detail([E(.36, 30 * k), E(.92, 30 * k)], inside=rid) for k in range(12)]; [p.detail([(x + d, 850 - abs(d) * .10), (x + d * 1.06, 886)], inside=rid) for d in (-110, -56, 0, 56, 110)]
    return p


def mashrabiya():
    p = Page(); p.add('r-wall', PAGE, SAND)
    def ogive(x, base, w, h, k=.8):
        r = k * w; rise = math.sqrt(r * r - (r - w / 2) ** 2); s = base - h + rise
        return unary_union([box(x, s, x + w, base), disc(x + r, s, r).intersection(disc(x + w - r, s, r)).intersection(box(x, s - rise - 2, x + w, s))])
    # A few big stones showing in the wall
    for x, y in ((90, 90), (330, 60), (60, 330), (400, 250), (150, 560), (330, 640), (90, 780), (400, 820), (1500, 70), (1240, 90), (1530, 340), (1200, 260), (1440, 580), (1280, 650), (1520, 800), (1210, 820), (760, 860)):
        p.detail([(x - 60, y), (x + 60, y)], inside='r-wall'); p.detail([(x + 20, y), (x + 20, y + 34)], inside='r-wall')
    for i, x in enumerate((236, 1364), 1): p.add(f'r-wall-tile-{i}', star8(x, 420, 104), TURQUOISE); inset(p, f'r-wall-tile-{i}', star8(x, 420, 104), 15); p.detail(list(rosette(x, 420, 48).exterior.coords), inside=f'r-wall-tile-{i}'); p.detail(ring_pts(x, 420, 14, n=20), inside=f'r-wall-tile-{i}')
    opening = ogive(550, 700, 500, 610); fr = ogive(484, 700, 632, 688); p.add('r-frame', fr, BROWN)
    for k in range(9, 172, 9):
        a = 180 + k; ln = LineString([at(800, 640, 200, a), at(800, 640, 900, a)]); sh = ln.intersection(fr.difference(opening)); [p.detail(list(l.coords), inside='r-frame') for l in parts(sh) if l.geom_type == 'LineString']
    p.add('r-sky', opening, BABY_BLUE); p.add('r-sun', disc(905, 290, 60), SUNFLOWER); p.add('r-cloud', soft_cloud(690, 392, 230), WARM_CREAM)
    bars, G = [], 84; xs, ys = [800 + G * k for k in range(-3, 4)], [652 - G * k for k in range(7)]
    for x in xs[1:-1]: bars += [box(x - 7, 0, x + 7, 700)] + [ellipse(x, y - G / 2, 13, 17) for y in ys] + [box(x - 11, y - G / 2 + d - 3, x + 11, y - G / 2 + d + 3) for y in ys for d in (-22, 22)]
    for y in ys: bars += [box(0, y - 7, W, y + 7)] + [ellipse(x + G / 2, y, 17, 13) for x in [xs[0] - G] + xs] + [box(x + G / 2 + d - 3, y - 11, x + G / 2 + d + 3, y + 11) for x in [xs[0] - G] + xs for d in (-22, 22)]
    p.add('r-lattice', unary_union(bars).intersection(opening), CHOCOLATE); plant = box(686, 420, 914, 712); k = 0
    for j, y in enumerate(ys):
        for i, x in enumerate(xs):
            even = (i + j) % 2 == 0; g = star8(x, y, 38) if even else disc(x, y, 25)
            if not opening.buffer(-12).contains(g) or g.intersects(plant): continue
            k += 1; p.add(f'r-piece-{k}', g, MUSTARD if even else ORANGE); p.detail(ring_pts(x, y, 15 if even else 11, n=20), inside=f'r-piece-{k}')
    for i, x in enumerate((520, 1080), 1):
        sg = 1 if i == 1 else -1; g = Polygon([(x - 58, 736), (x + 58, 736)] + bezier((x + 58, 764), (x + 40, 772), (x + 44, 806), (x + 22, 818)) + bezier((x + 22, 818), (x + 14, 842), (x - 14, 842), (x - 22, 818))[1:] + bezier((x - 22, 818), (x - 44, 806), (x - 40, 772), (x - 58, 764))[1:]).buffer(0); p.add(f'r-bracket-{i}', smooth(g, 2), CHOCOLATE)
        p.detail([(x - 58, 765), (x + 58, 765)], inside=f'r-bracket-{i}'); p.detail(ring_pts(x, 794, 13, n=20), inside=f'r-bracket-{i}')
    p.add('r-sill', rounded(424, 694, 752, 50, 12), BROWN); p.detail([(424, 712), (1176, 712)], inside='r-sill'); sparks(p, 'r-sill', [(x, 728) for x in range(470, 1150, 60)], 6)
    def leaves(rid, tips, wide, colour):
        g = [leaf_shape(800, 604, x, y, wide) for x, y in tips]; p.add(rid, smooth(unary_union([a for a, _ in g]), 1.5), colour); [p.detail(m, inside=rid) for _, m in g]
    leaves('r-leaves-back', [(700, 500), (900, 500), (746, 474), (854, 474)], 25, FOREST); leaves('r-leaves', [(676, 574), (924, 574), (800, 470)], 24, LEAF_GREEN)
    for i, (x, y, c, s) in enumerate([(722, 494, ROSE, 1.06), (800, 446, RED, 1.12), (878, 494, ROSE, 1.06)], 1): bloom(p, f'r-flower-{i}', x, y, s, c, (i - 2) * 14); p.detail(ring_pts(x, y, 5, n=10), inside=f'r-flower-{i}')
    p.add('r-pot', smooth(poly((736, 620), (864, 620), (842, 704), (758, 704)), 3), ORANGE); zigzag(p, 'r-pot', 742, 662, 858, 662, 8, 10); p.add('r-pot-rim', rounded(716, 584, 168, 44, 12), CORAL)
    return p


def iznik_tile():
    p = Page(); p.add('r-wall', PAGE, PEACH); bd = rect(170, 20, 1260, 684); p.add('r-border', bd, NAVY); fd = rect(236, 86, 1128, 552)
    for (x0, y0, x1, y1), n in (((236, 53, 1364, 53), 9), ((236, 671, 1364, 671), 9), ((203, 86, 203, 638), 5), ((1397, 86, 1397, 638), 5)):
        v = [(t / 90 * (x1 - x0) + x0, t / 90 * (y1 - y0) + y0) for t in range(91)]; h = [math.sin(math.pi * n * t / 90) * 13 for t in range(91)]
        p.detail([(x, y + d) if y0 == y1 else (x + d, y) for (x, y), d in zip(v, h)], inside='r-border')
        for k in range(n): t = (k + .5) / n; x, y = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t; d = -9 if k % 2 == 0 else 9; p.detail(ring_pts(x if y0 == y1 else x + d, y + d if y0 == y1 else y, 7, n=14), inside='r-border')
    p.add('r-field', fd, WARM_CREAM)
    for i, (x, y) in enumerate([(203, 53), (1397, 53), (203, 671), (1397, 671), (800, 53), (800, 671), (203, 362), (1397, 362)], 1):
        g = diamond(x, y, 35) if i > 4 else rounded(x - 30, y - 30, 60, 60, 4); p.add(f'r-border-tile-{i}', g, RED if i > 4 else TURQUOISE); inset(p, f'r-border-tile-{i}', g, 11) if i > 4 else p.detail(list(rosette(x, y, 20, 6).exterior.coords), inside=f'r-border-tile-{i}')
    # Everything grows out of the vase, the same on both sides
    L = lambda *q: LineString(bezier(*q)).buffer(6.5)
    st = [L((800, 460), (800, 400), (800, 340), (800, 250)), L((800, 470), (770, 400), (690, 360), (648, 288)), L((800, 470), (720, 420), (560, 430), (482, 346)), L((606, 412), (520, 400), (350, 350), (322, 236))]
    def saz():
        """A long leaf curling up at its tip, its lower edge toothed"""
        top = bezier((784, 480), (640, 470), (560, 560), (430, 556)) + bezier((430, 556), (340, 552), (286, 500), (282, 420))[1:]; low = bezier((282, 420), (262, 520), (320, 612), (440, 616)) + bezier((440, 616), (600, 618), (660, 530), (784, 480))[1:]
        teeth = [(x + (7 if k % 4 == 1 else 0), y + (9 if k % 4 == 1 else 0)) for k, (x, y) in enumerate(low)]; mid = [((a[0] + b[0]) / 2, (a[1] + b[1]) / 2) for a, b in zip(top, reversed(low))]
        return Polygon(top + teeth[1:]).buffer(0), Polygon(top + mid[::-1][1:]).buffer(0)
    for i, m in enumerate((lambda g: g, mirror), 1): a, b = saz(); p.add(f'r-saz-{i}', m(a), LEAF_GREEN); p.add(f'r-saz-{i}-top', m(a.intersection(b)), FOREST)
    p.add('r-stems', smooth(unary_union(st + [mirror(g) for g in st]), 1).intersection(fd), FOREST)
    top = bezier((772, 474), (700, 420), (610, 430), (560, 470)) + bezier((560, 470), (520, 500), (490, 500), (460, 470))[1:]; low = bezier((460, 470), (480, 540), (550, 540), (600, 506)) + bezier((600, 506), (650, 470), (700, 460), (772, 474))[1:]; g = smooth(Polygon(top + low[1:]).buffer(0), 1)
    for i, m in enumerate((lambda g: g, mirror), 1): p.add(f'r-saz-small-{i}', m(g), TEAL); p.detail(list(m(LineString(bezier((730, 462), (660, 440), (600, 480), (520, 510)))).coords), inside=f'r-saz-small-{i}')
    for i, sg in enumerate((-1, 1), 1): g, mid = leaf_shape(800, 372, 800 + sg * 84, 300, 19); p.add(f'r-leaf-{i}', g, LEAF_GREEN); p.detail(mid, inside=f'r-leaf-{i}')
    def tul(n, x, y, h, rot):
        side = Polygon(bezier((0, 0), (h * .34, -h * .06), (h * .34, -h * .5), (h * .46, -h * .98)) + bezier((h * .46, -h * .98), (h * .2, -h * .84), (h * .08, -h * .5), (0, -h * .2))[1:]).buffer(0)
        p.add(f'r-tulip-{n}', placed(smooth(unary_union([side, affinity.scale(side, -1, 1, origin=(0, 0)), ellipse(0, -h * .26, h * .22, h * .26)]), 1.5), x, y, rot), RED)
        m = Polygon(bezier((0, -h * .02), (h * .27, -h * .22), (h * .20, -h * .72), (0, -h)) + bezier((0, -h), (-h * .20, -h * .72), (-h * .27, -h * .22), (0, -h * .02))[1:]).buffer(0); p.add(f'r-tulip-{n}-middle', placed(m, x, y, rot), CORAL)
        for sg in (-1, 1): p.detail(list(placed(LineString(bezier((sg * h * .05, -h * .22), (sg * h * .10, -h * .4), (sg * h * .08, -h * .6), (0, -h * .76))), x, y, rot).coords), inside=f'r-tulip-{n}-middle')
    tul(1, 800, 262, 160, 0); tul(2, 482, 358, 150, -10); tul(3, 1118, 358, 150, 10)
    for i, sg in enumerate((-1, 1), 1):
        r = 80; rim = []
        for k in range(9): a0 = 196 + k * 148 / 9; rim += [at(0, -r * .55, r * .92, a0), at(0, -r * .55, r * 1.14, a0 + 4), at(0, -r * .55, r * 1.02, a0 + 8.2), at(0, -r * .55, r * 1.14, a0 + 12.4)]
        fan = Polygon([(0, -r * .1)] + rim + [at(0, -r * .55, r * .92, 344)]).buffer(0); rot = sg * 20; x, y = 800 + sg * 150, 296
        p.add(f'r-carnation-{i}', placed(fan, x, y, rot), SKY_BLUE); [p.detail(list(placed(LineString([at(0, -r * .2, r * .62, a), at(0, -r * .2, r * 1.12, a)]), x, y, rot).coords), inside=f'r-carnation-{i}') for a in (212, 233, 254, 270, 286, 307, 328)]
        cup = Polygon(bezier((-r * .16, 6), (-r * .42, -r * .1), (-r * .40, -r * .4), (-r * .50, -r * .66)) + [(-r * .22, -r * .5), (0, -r * .74), (r * .22, -r * .5)] + bezier((r * .50, -r * .66), (r * .40, -r * .4), (r * .42, -r * .1), (r * .16, 6))).buffer(0); p.add(f'r-carnation-{i}-cup', placed(cup, x, y, rot), LEAF_GREEN)
        x = 800 + sg * 478; p.add(f'r-rosette-{i}', rosette(x, 196, 70, 8), TURQUOISE); [p.detail([at(x, 196, 38, a), at(x, 196, 55, a)], inside=f'r-rosette-{i}') for a in range(-90, 270, 45)]; p.add(f'r-rosette-{i}-centre', disc(x, 196, 29), RED); p.detail(ring_pts(x, 196, 12, n=18), inside=f'r-rosette-{i}-centre')
    B = lambda *q: bezier(*q); half = B((752, 440), (766, 462), (776, 470), (772, 496)) + B((772, 496), (690, 512), (690, 600), (760, 612))[1:] + [(752, 636)]
    p.add('r-vase', smooth(Polygon(half + [(1600 - x, y) for x, y in reversed(half)]).buffer(0), 2), NAVY); p.detail([(772, 496), (828, 496)], inside='r-vase'); p.detail([(760, 612), (840, 612)], inside='r-vase'); p.detail([(758, 454), (842, 454)], inside='r-vase')
    v = p.regions[-1][1]; p.add('r-vase-band', v.intersection(box(0, 530, W, 584)), TURQUOISE); zigzag(p, 'r-vase-band', 710, 557, 890, 557, 12, 12)
    # A long cushioned bench in front
    p.add('r-floor', rect(0, 836, W, 64), SAND); p.add('r-seat', rounded(96, 770, 1408, 68, 28), RED); [p.detail(B((x - 60, 772), (x - 50, 806), (x + 50, 806), (x + 60, 772)), inside='r-seat') for x in range(160, 1500, 120)]; p.detail([(110, 818), (1490, 818)], inside='r-seat')
    for i, x in enumerate((420, 1180), 1):
        P = [(x - 122, 664), (x + 122, 664), (x + 122, 782), (x - 122, 782)]; g = Polygon(B(P[0], (x - 60, 678), (x + 60, 678), P[1]) + B(P[1], (x + 108, 700), (x + 108, 746), P[2])[1:] + B(P[2], (x + 60, 772), (x - 60, 772), P[3])[1:] + B(P[3], (x - 108, 746), (x - 108, 700), P[0])[1:]).buffer(0)
        rid = f'r-cushion-{i}'; p.add(rid, smooth(g, 4), TEAL if i == 1 else BERRY); p.detail(list(diamond(x, 724, 72, 36).exterior.coords), inside=rid); p.detail(list(rosette(x, 724, 20, 6).exterior.coords), inside=rid); sparks(p, rid, [(x - 82, 694), (x + 82, 694), (x - 82, 754), (x + 82, 754)], 9)
    p.add('r-bench', rect(124, 834, 1352, 66), BROWN); [p.detail([(x - 48 + a, 902 - b) for a, b in curve_arch(96, 54, 10)], inside='r-bench') for x in range(192, 1450, 110) if x < 1440]
    return p


def dome_ceiling():
    p = Page(); cx, cy = 800, 450
    for i, x0 in enumerate((0, 1250), 1):
        m = 175 if i == 1 else 1425; rid = f'r-vault-{i}'; p.add(rid, rect(x0, 0, 350, H), PEACH); p.detail(list(box(m - 146, 30, m + 146, 870).exterior.coords), inside=rid)
        for y in (150, 750): p.detail(list(star8(m, y, 62).exterior.coords), inside=rid); p.detail(list(rosette(m, y, 30, 8).exterior.coords), inside=rid)
        for sg in (-1, 1): p.detail([(m - 146, cy + sg * 200), (m, cy + sg * 232), (m + 146, cy + sg * 200)], inside=rid)
        s = star8(m, cy, 136); p.add(f'{rid}-star', s, MINT); inset(p, f'{rid}-star', s, 16); p.detail(list(rosette(m, cy, 64).exterior.coords), inside=f'{rid}-star'); heart_lines(p, f'{rid}-star', m, cy, 64)
    # The corners of the square room, a shell tucked into each
    for k, (x, y) in enumerate([(350, 0), (1250, 0), (350, H), (1250, H)], 1):
        q = box(min(x, cx), min(y, cy), max(x, cx), max(y, cy)); p.add(f'r-corner-{k}', q, LAVENDER); a0 = math.degrees(math.atan2(cy - y, cx - x)) - 45
        for j in range(3):
            a = a0 + 30 * j; c = at(x, y, 162, a + 15); g = unary_union([sector(x, y, 166, a, a + 30), circle(*c, 43)]).intersection(sector(x, y, 230, a, a + 30)).intersection(q); rid = f'r-squinch-{k}-{j + 1}'; p.add(rid, g, BLUSH_PINK if j % 2 else ROSE)
            for t in (10, 20): p.detail([at(x, y, 92, a + t), at(x, y, 168, a + t)], inside=rid)
    p.add('r-drum', disc(cx, cy, 452), SAND); p.detail(ring_pts(cx, cy, 440, n=120), inside='r-drum')
    for i in range(12):
        a = -90 + 30 * i; p.add(f'r-window-{i + 1}', placed(Polygon([(b - 27, 32 - c) for b, c in curve_arch(54, 64)]), *at(cx, cy, 408, a + 15), a + 105), BABY_BLUE); p.detail([at(cx, cy, 376, a + 15), at(cx, cy, 440, a + 15)], inside=f'r-window-{i + 1}')
        c = at(cx, cy, 408, a); p.detail(list(placed(diamond(0, 0, 18, 24), *c, a + 90).exterior.coords), inside='r-drum')
    for i in range(12): a = -90 + 30 * i; p.add(f'r-panel-{i + 1}', sector(cx, cy, 372, a, a + 30), TURQUOISE if i % 2 else WARM_CREAM)
    for i in range(12):
        a = -90 + 30 * i + 15; rid = f'r-petal-{i + 1}'
        half = bezier((0, 0), (34, 6), (62, 34), (52, 78)) + bezier((52, 78), (46, 112), (16, 128), (0, 158))[1:]; g = Polygon(half + [(-x, y) for x, y in reversed(half)]).buffer(0)
        f = placed(affinity.rotate(g, 180, origin=(0, 0)), *at(cx, cy, 212, a), a + 90).intersection(sector(cx, cy, 366, a - 14.2, a + 14.2)); p.add(rid, f, SKY_BLUE if i % 2 else PEACH); inset(p, rid, f, 15); p.detail([at(cx, cy, 262, a), at(cx, cy, 322, a)], inside=rid); [p.detail([at(cx, cy, 276, a), at(cx, cy, 296, a + d)], inside=rid) for d in (-4, 4)]
    s = ring_star(cx, cy, 12, 130, 92); p.add('r-star', s, SUNFLOWER); p.detail(ring_pts(cx, cy, 80), inside='r-star'); [p.detail([at(cx, cy, 92, 30 * k - 90), at(cx, cy, 116, 30 * k - 90)], inside='r-star') for k in range(12)]
    p.add('r-star-centre', rosette(cx, cy, 64, 12), NAVY); heart_lines(p, 'r-star-centre', cx, cy, 64, 12)
    for i in range(12): a = -75 + 30 * i; p.detail([at(cx, cy, 100, a), at(cx, cy, 160, a)])
    p.add('r-lamp-ring', disc(cx, cy, 203).difference(disc(cx, cy, 173)), BROWN)
    for i in range(12): c = at(cx, cy, 188, -75 + 30 * i); p.add(f'r-lamp-{i + 1}', disc(*c, 30), BUTTER_YELLOW); p.detail(ring_pts(*c, 17, n=24), inside=f'r-lamp-{i + 1}'); p.detail(ring_pts(*c, 5, n=10), inside=f'r-lamp-{i + 1}')
    return p


PAGES = {'prayer-mat': prayer_mat, 'star-tile': star_tile, 'the-arch': the_arch, 'lantern': lantern, 'fountain': fountain, 'cordoba-arches': cordoba_arches, 'mosaic-wheel': mosaic_wheel, 'mashrabiya': mashrabiya, 'iznik-tile': iznik_tile, 'dome-ceiling': dome_ceiling}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        if sys.argv[1:] and name not in sys.argv[1:]:
            continue
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
