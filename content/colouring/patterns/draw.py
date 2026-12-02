# Draws the ten pages of "Patterns and prayer mats" into this folder: prayer-mat.svg, star-tile.svg, the-arch.svg,
# lantern.svg, fountain.svg, cordoba-arches.svg, mosaic-wheel.svg, mashrabiya.svg, iznik-tile.svg and dome-ceiling.svg.
# Calm geometric pages with large shapes, for older children especially. No people, faces or words.
#
#   python3 -B draw.py        (needs shapely; -B keeps Python's cache folder out of content/)
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from draw_lib import *  # noqa: E402,F401,F403
from shapely import affinity  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))


def star8(cx, cy, r_out, r_in=None):
    """An eight-pointed star: two squares, one turned 45 degrees (or, with r_in, a sharper eight-point star)"""
    if r_in is None:
        sq = box(cx - r_out * 0.72, cy - r_out * 0.72, cx + r_out * 0.72, cy + r_out * 0.72)
        return unary_union([sq, affinity.rotate(sq, 45, origin=(cx, cy))])
    pts = []
    for k in range(16):
        r = r_out if k % 2 == 0 else r_in
        a = math.pi / 8 * k - math.pi / 2
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    return Polygon(pts)

def octagon(cx, cy, r, turn=22.5):
    return Polygon([(cx + r * math.cos(math.radians(turn + 45 * k)), cy + r * math.sin(math.radians(turn + 45 * k))) for k in range(8)])

def diamond(cx, cy, rx, ry=None):
    ry = rx if ry is None else ry
    return poly((cx, cy - ry), (cx + rx, cy), (cx, cy + ry), (cx - rx, cy))

def parts(g):
    return list(g.geoms) if hasattr(g, 'geoms') else [g]

def flower4(cx, cy, r):
    """A four-petal flower"""
    return smooth(unary_union([circle(cx + r * 0.55 * math.cos(a), cy + r * 0.55 * math.sin(a), r * 0.5) for a in (0, math.pi / 2, math.pi, 3 * math.pi / 2)]), 3)


def prayer_mat():
    p = Page()
    # The floor, and the mat lying across it with its tassels at each end
    p.add('r-floor', box(0, 0, W, H), PEACH)
    for y in (90, 810):
        p.detail([(0, y), (W, y)], inside='r-floor')
    p.add('r-tassels-left', rect(96, 196, 84, 508), WARM_CREAM)
    p.add('r-tassels-right', rect(1420, 196, 84, 508), WARM_CREAM)
    for y in range(212, 700, 22):
        p.detail([(104, y), (172, y)], inside='r-tassels-left')
        p.detail([(1428, y), (1496, y)], inside='r-tassels-right')
    p.add('r-border', rounded(150, 150, 1300, 600, 24), ROSE)
    # Diamonds all the way round the border
    k = 0
    for x in range(250, 1400, 150):
        for y in (190, 710):
            k += 1
            p.add(f'r-border-diamond-{k}', diamond(x, y, 30), SUNFLOWER)
    for y in (330, 450, 570):
        for x in (190, 1410):
            k += 1
            p.add(f'r-border-diamond-{k}', diamond(x, y, 30), SUNFLOWER)
    # The field, its four corners, the arch pointing the way of prayer, its lamp, and a star medallion
    p.add('r-field', rounded(232, 232, 1136, 436, 14), LAVENDER)
    for i, (x, y, dx, dy) in enumerate([(232, 232, 1, 1), (1368, 232, -1, 1), (232, 668, 1, -1), (1368, 668, -1, -1)], 1):
        p.add(f'r-corner-{i}', poly((x, y), (x + dx * 140, y), (x, y + dy * 140)), BLUSH_PINK)
    def sideways(w, h, left):
        """An arch lying on its side with its point to the left, its point at `left`, centred on the mat"""
        a = affinity.rotate(pointed_arch(0, 0, w, h), -90, origin=(0, 0))
        minx, miny, maxx, maxy = a.bounds
        return affinity.translate(a, left - minx, 450 - (miny + maxy) / 2)
    p.add('r-arch', sideways(360, 560, 262), PURPLE)
    p.add('r-arch-inner', sideways(250, 450, 312), BABY_BLUE)
    # The lamp hangs from the arch's point on its chain
    p.add('r-lamp', smooth(unary_union([poly((470, 450), (506, 422), (506, 478)), circle(540, 450, 36), poly((566, 424), (612, 450), (566, 476))]), 4), SUNFLOWER)
    p.detail([(326, 450), (472, 450)], inside='r-arch-inner')
    p.add('r-medallion', star8(1060, 450, 150), MINT)
    p.add('r-medallion-ring', octagon(1060, 450, 92), SKY_BLUE)
    p.add('r-medallion-centre', flower4(1060, 450, 62), BLUSH_PINK)
    return p


def star_tile():
    p = Page()
    # A frame, and inside it a tiling of large eight-pointed stars with crosses between them
    panel = box(60, 60, W - 60, H - 60)
    step = 290
    xs = [W / 2 + step * k for k in range(-3, 4)]
    ys = [H / 2 + step * k for k in range(-2, 3)]
    stars = [star8(x, y, 150).intersection(panel) for x in xs for y in ys]
    stars = [s for s in stars if not s.is_empty and s.area > 4000]
    ground = panel.difference(unary_union(stars))
    small = [g for g in parts(ground) if g.area < 5000 or min(g.bounds[2] - g.bounds[0], g.bounds[3] - g.bounds[1]) < 50]
    big = [g for g in parts(ground) if g not in small]
    frame = unary_union([box(0, 0, W, H).difference(panel)] + small)
    for i, g in enumerate(sorted(big, key=lambda g: (round(g.centroid.y / 50), g.centroid.x)), 1):
        p.add(f'r-cross-{i}', g, BUTTER_YELLOW if i % 2 else PEACH)
    n = 0
    for x in xs:
        for y in ys:
            s = star8(x, y, 150).intersection(panel)
            if s.is_empty or s.area <= 4000:
                continue
            n += 1
            p.add(f'r-star-{n}', s, SKY_BLUE if n % 2 else PURPLE)
            centre = octagon(x, y, 66).intersection(panel)
            if centre.area > 2500:
                p.add(f'r-star-{n}-centre', centre, MINT if n % 2 else LAVENDER)
    p.add('r-frame', frame, ROSE)
    return p


def the_arch():
    p = Page()
    # The wall, a frieze of diamonds along the top, the floor
    p.add('r-wall', box(0, 0, W, H), WARM_CREAM)
    p.add('r-frieze', rect(0, 40, W, 80), SKY_BLUE)
    for i, x in enumerate(range(80, W, 160), 1):
        p.add(f'r-frieze-tile-{i}', diamond(x, 80, 34), SUNFLOWER)
    p.add('r-floor', rect(0, 790, W, 110), PEACH)
    # Two columns with their capitals and bases
    for i, x in enumerate([392, 1128], 1):
        p.add(f'r-column-{i}', rect(x, 360, 80, 430), LAVENDER)
        p.add(f'r-capital-{i}', rounded(x - 22, 320, 124, 52, 12), PURPLE)
        p.add(f'r-base-{i}', rounded(x - 22, 724, 124, 54, 12), PURPLE)
    # The arch: the tiled border round it in alternating tiles, the spandrels with a star each, the opening
    outer = pointed_arch(472, 790, 656, 600)
    inner = pointed_arch(546, 790, 508, 500)
    band = outer.difference(inner)
    cx = 800
    # Cut the band into tiles with rays from a point low in the opening
    origin = (cx, 760)
    tiles = []
    angles = [math.radians(a) for a in range(180, 361, 15)]
    for a0, a1 in zip(angles[:-1], angles[1:]):
        wedge = Polygon([origin, (origin[0] + 2000 * math.cos(a0), origin[1] + 2000 * math.sin(a0)), (origin[0] + 2000 * math.cos(a1), origin[1] + 2000 * math.sin(a1))])
        t = band.intersection(wedge)
        if not t.is_empty and t.area > 800:
            tiles.append(t)
    for i, t in enumerate(tiles, 1):
        p.add(f'r-arch-tile-{i}', t, ROSE if i % 2 else BLUSH_PINK)
    p.add('r-opening', inner, BABY_BLUE)
    p.add('r-lamp', smooth(unary_union([circle(cx, 470, 40), poly((760, 470), (cx, 420), (840, 470)), poly((768, 494), (832, 494), (cx, 548))]), 4), SUNFLOWER)
    p.detail([(cx, 300), (cx, 426)], inside='r-opening')
    # A star in each spandrel, between the arch and the frieze
    for i, x in enumerate([250, 1350], 1):
        p.add(f'r-wall-star-{i}', star8(x, 300, 80), MINT)
        p.add(f'r-wall-star-{i}-centre', octagon(x, 300, 34), ROSE)
    p.add('r-step', rounded(360, 776, 880, 40, 10), BROWN)
    return p


def lantern():
    p = Page()
    # Night: the sky, a soft glow round the lantern, a few stars, and the crescent moon
    p.add('r-night', box(0, 0, W, H), PURPLE)
    p.add('r-glow', circle(800, 480, 360), LAVENDER)
    for i, (x, y) in enumerate([(160, 140), (320, 360), (190, 640), (1440, 160), (1300, 380), (1430, 660)], 1):
        p.add(f'r-sky-star-{i}', star8(x, y, 34, 16), SUNFLOWER)
    p.add('r-moon', circle(1460, 420, 64).difference(circle(1490, 400, 56)), BUTTER_YELLOW)
    # The chain and the ring at the top
    p.detail([(800, 0), (800, 92)])
    p.add('r-ring', circle(800, 116, 34).difference(circle(800, 116, 15)), SUNFLOWER)
    # The lantern: its cap, the band under it, three glass panels with star cut-outs, and its base
    p.add('r-cap', onion_dome(800, 268, 300, 130), SKY_BLUE)
    p.add('r-cap-band', rounded(630, 260, 340, 46, 14), SUNFLOWER)
    p.add('r-panel-left', poly((640, 306), (700, 306), (700, 640), (660, 640)), BUTTER_YELLOW)
    p.add('r-panel-right', poly((900, 306), (960, 306), (940, 640), (900, 640)), BUTTER_YELLOW)
    p.add('r-panel-front', rect(700, 306, 200, 334), BUTTER_YELLOW)
    p.add('r-cutout-1', star8(800, 400, 56, 26), ORANGE)
    p.add('r-cutout-2', star8(800, 548, 56, 26), ORANGE)
    p.add('r-cutout-3', star8(672, 470, 22, 12).buffer(10), ORANGE)
    p.add('r-cutout-4', star8(928, 470, 22, 12).buffer(10), ORANGE)
    p.add('r-base-band', rounded(640, 636, 320, 44, 14), SUNFLOWER)
    p.add('r-base', poly((660, 680), (940, 680), (880, 760), (720, 760)), SKY_BLUE)
    p.add('r-foot', rounded(740, 756, 120, 40, 12), SUNFLOWER)
    return p


def fountain():
    p = Page()
    # The courtyard seen from above, laid in big tiles
    p.add('r-courtyard', box(0, 0, W, H), WARM_CREAM)
    for i, (x, y) in enumerate([(x, y) for y in (150, 450, 750) for x in (150, 400, 1200, 1450)], 1):
        p.add(f'r-floor-tile-{i}', diamond(x, y, 90), BLUSH_PINK if i % 2 else PEACH)
    # Four planters with little trees, seen from above
    for i, (x, y) in enumerate([(560, 130), (1040, 130), (560, 770), (1040, 770)], 1):
        p.add(f'r-planter-{i}', rounded(x - 60, y - 60, 120, 120, 16), BROWN)
        p.add(f'r-tree-{i}', flower4(x, y, 70), LEAF_GREEN)
    # The fountain: an eight-sided rim in alternating mosaic tiles, the water, ripples, and the spout in the middle
    rim_out = octagon(800, 450, 330)
    rim_in = octagon(800, 450, 262)
    ring = rim_out.difference(rim_in)
    for k in range(8):
        a0, a1 = math.radians(22.5 + 45 * k - 22.5), math.radians(22.5 + 45 * k + 22.5)
        wedge = Polygon([(800, 450), (800 + 900 * math.cos(a0), 450 + 900 * math.sin(a0)), (800 + 900 * math.cos(a1), 450 + 900 * math.sin(a1))])
        p.add(f'r-rim-{k + 1}', ring.intersection(wedge), SKY_BLUE if k % 2 else MINT)
    p.add('r-water', rim_in, BABY_BLUE)
    p.add('r-ripple', circle(800, 450, 190).difference(circle(800, 450, 150)), SKY_BLUE)
    p.add('r-basin', star8(800, 450, 120), LAVENDER)
    p.add('r-spout', octagon(800, 450, 50), WARM_CREAM)
    return p


# ---- helpers for pages 6 to 10 ----

# More of the palette's solid colours (docs/colouring-page-format.md)
RED, CORAL, TEAL, TURQUOISE, NAVY, INDIGO = '#E05555', '#F28C7A', '#3FAFA6', '#7FD3D0', '#3A5BA0', '#6C63C9'
FOREST, LIME, MUSTARD, SAND, LIGHT_GREY, CHOCOLATE = '#3E8E4F', '#B5CC52', '#E0A82E', '#E3C9A0', '#D3D0CA', '#6E4A33'
BERRY = '#C2508F'

def at(cx, cy, r, deg):
    """The point `r` from (cx, cy) at `deg` degrees (0 is to the right, 90 is down)"""
    a = math.radians(deg)
    return (cx + r * math.cos(a), cy + r * math.sin(a))

def disc(cx, cy, r):
    """A circle with enough points to stay round when it's big"""
    return Point(cx, cy).buffer(r, resolution=64)

def sector(cx, cy, r, a0, a1):
    """A pie slice from `a0` to `a1` degrees"""
    n = max(4, int(abs(a1 - a0) / 2))
    return Polygon([(cx, cy)] + [at(cx, cy, r, a0 + (a1 - a0) * i / n) for i in range(n + 1)])

def ring_star(cx, cy, n, r_out, r_in, turn=-90):
    """An n-pointed star with its first point at `turn` degrees"""
    return Polygon([at(cx, cy, r_out if k % 2 == 0 else r_in, turn + 180 / n * k) for k in range(2 * n)])

def spline(pts, n=14, closed=False):
    """A smooth curve through the points (Catmull-Rom)"""
    p = list(pts)
    p = ([p[-1]] + p + [p[0], p[1]]) if closed else ([p[0]] + p + [p[-1]])
    out = []
    for i in range(1, len(p) - 2):
        p0, p1, p2, p3 = p[i - 1], p[i], p[i + 1], p[i + 2]
        for k in range(n):
            t = k / n
            t2, t3 = t * t, t * t * t
            out.append(tuple(0.5 * ((2 * p1[j]) + (-p0[j] + p2[j]) * t + (2 * p0[j] - 5 * p1[j] + 4 * p2[j] - p3[j]) * t2
                                    + (-p0[j] + 3 * p1[j] - 3 * p2[j] + p3[j]) * t3) for j in (0, 1)))
    out.append(p[-2])
    return out

def blob(pts):
    """A smooth closed shape through the points"""
    return Polygon(spline(pts, closed=True)).buffer(0)

def leaf(centre, maxw, n=20):
    """A long leaf along a smooth centre line: a point at its tip, widest in the middle"""
    line = spline(centre, n=n)
    left, right = [], []
    for i, (x, y) in enumerate(line):
        a, b = line[max(i - 1, 0)], line[min(i + 1, len(line) - 1)]
        dx, dy = b[0] - a[0], b[1] - a[1]
        d = math.hypot(dx, dy) or 1
        t = i / (len(line) - 1)
        w = max(maxw * math.sin(math.pi * min(t, 1)) ** 0.8, maxw * 0.35 * (1 - t) ** 2) / 2
        left.append((x - dy / d * w, y + dx / d * w))
        right.append((x + dy / d * w, y - dx / d * w))
    return Polygon(left + right[::-1]).buffer(0)

def stalk(pts, w):
    """A stem `w` wide along a smooth line"""
    return LineString(spline(pts)).buffer(w / 2, resolution=8)

def ogive(x, base, w, h, k=0.8):
    """A pointed arch `w` wide and `h` tall standing on `base`: two circle arcs of radius k*w meeting at a sharp point"""
    r = k * w
    rise = math.sqrt(r * r - (r - w / 2) ** 2)
    spring = base - h + rise
    cap = disc(x + r, spring, r).intersection(disc(x + w - r, spring, r)).intersection(box(x, spring - rise - 2, x + w, spring))
    return unary_union([box(x, spring, x + w, base), cap])

def mirror_x(g, cx=800):
    return affinity.scale(g, -1, 1, origin=(cx, 0))


def cordoba_arches():
    p = Page()
    # Standing in the prayer hall of the Great Mosque of Cordoba, looking down an aisle: a front row of double arches,
    # and behind it the same rows again, smaller and smaller, towards the far end
    VP = (800, 470)
    FLOOR, YC, BAY = 800, 505, 480
    YS, YU = YC + 58, YC - 187          # where the lower and the upper arches spring
    COLS = [560 + BAY * k for k in range(-9, 10)]
    BAYS = [(COLS[i] + COLS[i + 1]) / 2 for i in range(len(COLS) - 1)]

    def lower(cx):
        """The lower horseshoe arch: its opening and its band of stones"""
        opening = disc(cx, YC, 204).intersection(box(cx - 300, 0, cx + 300, YS))
        outer = disc(cx, YC - 25, 254).intersection(box(cx - BAY / 2, 0, cx + BAY / 2, YS))
        return opening, outer.difference(opening)

    def upper(cx):
        """The upper round arch above it"""
        opening = unary_union([disc(cx, YU, 196), box(cx - 196, YU, cx + 196, YS)])
        outer = disc(cx, YU - 30, 242).intersection(box(cx - BAY / 2, -100, cx + BAY / 2, YU))
        return opening, outer.difference(disc(cx, YU, 196))

    def wall(front=False):
        g = box(-5000, 0, W + 5000, YS)
        for cx in BAYS:
            if not front or 0 < cx < W:
                g = g.difference(lower(cx)[0]).difference(upper(cx)[0])
        return g

    def column(x):
        return unary_union([box(x - 22, YS + 40, x + 22, FLOOR - 30), rounded(x - 36, FLOOR - 36, 72, 36, 8)])

    def capital(x):
        return poly((x - 50, YS), (x + 50, YS), (x + 30, YS + 44), (x - 30, YS + 44))

    def voussoirs(cx, band, centre, a0, a1, n):
        cuts = [a0 + (a1 - a0) * k / n for k in range(n + 1)]
        cuts[0], cuts[-1] = a0 - 60, a1 + 60
        return [band.intersection(sector(cx, centre, 600, cuts[k], cuts[k + 1])) for k in range(n)]

    def far(g, s):
        return affinity.scale(g, s, s, origin=VP).intersection(box(0, 0, W, H))

    # The far end of the hall, the wooden ceiling and the floor
    FAR = 0.18
    p.add('r-far-wall', box(0, 0, W, H), BUTTER_YELLOW)
    ceiling_line = VP[1] - FAR * VP[1]
    floor_line = VP[1] + FAR * (FLOOR - VP[1])
    p.add('r-ceiling', box(0, 0, W, ceiling_line), BROWN)
    p.add('r-floor', box(0, floor_line, W, FLOOR), LIGHT_GREY)
    # Beams overhead and joints in the floor run along the aisles, lined up with the columns
    for k in range(-5, 6):
        x = 800 + 240 * k
        p.detail([VP, (VP[0] + (x - VP[0]) * VP[1] / (FLOOR - VP[1]) * -1, 0)], inside='r-ceiling')
        p.detail([VP, (VP[0] + (x - VP[0]) * (H - VP[1]) / (FLOOR - VP[1]), H)], inside='r-floor')

    # Two rows further back, each one smaller, drawn as stone and arches
    stone = unary_union([wall()] + [column(x) for x in COLS] + [capital(x) for x in COLS])
    p.add('r-back-stone', far(stone, 0.32), WARM_CREAM)
    p.add('r-back-arches', far(unary_union([lower(cx)[1] for cx in BAYS] + [upper(cx)[1] for cx in BAYS]), 0.32), CORAL)
    # Arches that only peek in at the page's edges are part of the stone
    edge = [g for cx in BAYS if not 0 < VP[0] + (cx - VP[0]) * 0.58 < W for g in (lower(cx)[1], upper(cx)[1])]
    p.add('r-mid-stone', far(unary_union([stone] + edge), 0.58), SAND)
    for i, cx in enumerate(BAYS, 1):
        for part, g, colour in (('arch', lower(cx)[1], RED), ('upper', upper(cx)[1], WARM_CREAM)):
            g = far(g, 0.58)
            if 0 < VP[0] + (cx - VP[0]) * 0.58 < W:
                p.add(f'r-mid-{part}-{i}', g, colour)

    # The front row: the wall and its piers, then each bay's two arches in red and cream stones, then the columns
    p.add('r-front-wall', wall(front=True).intersection(box(0, 0, W, H)), PEACH)
    k = 0
    for cx in BAYS:
        if not (0 < cx < W):
            continue
        k += 1
        for j, v in enumerate(voussoirs(cx, lower(cx)[1], YC, 163.5, 376.5, 7), 1):
            p.add(f'r-arch-{k}-stone-{j}', v, RED if j % 2 else WARM_CREAM)
        for j, v in enumerate(voussoirs(cx, upper(cx)[1], YU, 180, 360, 5), 1):
            p.add(f'r-upper-{k}-stone-{j}', v, RED if j % 2 else WARM_CREAM)
    for i, x in enumerate([x for x in COLS if 0 <= x <= W], 1):
        p.add(f'r-column-{i}', column(x), BABY_BLUE if i % 2 else BLUSH_PINK)
        p.add(f'r-capital-{i}', capital(x), MUSTARD)
    # A lamp hanging in the middle arch
    p.detail([(800, YC - 204), (800, 352)])
    p.add('r-lamp-top', onion_dome(800, 392, 84, 46), MUSTARD)
    p.add('r-lamp', smooth(unary_union([rounded(752, 388, 96, 52, 10), poly((764, 436), (836, 436), (800, 478))]), 4), SUNFLOWER)
    # The floor at the front, in big tiles that run away towards the far end
    def run(x, y):
        return (VP[0] + (x - VP[0]) * (y - VP[1]) / (FLOOR - VP[1]), y)
    xs = [-3000] + [800 + 240 * k for k in range(-2, 3)] + [4600]
    for i in range(len(xs) - 1):
        t = poly(run(xs[i], FLOOR), run(xs[i + 1], FLOOR), run(xs[i + 1], H + 2), run(xs[i], H + 2)).intersection(box(0, FLOOR, W, H))
        if not t.is_empty:
            p.add(f'r-tile-{i + 1}', t, SAND if i % 2 else WARM_CREAM)
    return p


def mosaic_wheel():
    p = Page()
    # A courtyard wall in Morocco with a zellige panel: a twelve-point star wheel whose pieces lock together as they
    # radiate out, in a square frame
    p.add('r-wall', box(0, 0, W, H), PEACH)
    p.add('r-dado', rect(0, 600, W, 150), SAND)
    p.add('r-floor', rect(0, 740, W, 160), CORAL)
    for k in range(-5, 6):
        p.detail([(800 + 120 * k, 740), (800 + 120 * k / 0.55, H)], inside='r-floor')
    # A horseshoe-arched niche either side of the panel
    for i, x in enumerate((240, 1360), 1):
        p.add(f'r-niche-{i}', unary_union([disc(x, 300, 96).intersection(box(0, 0, W, 360)), rect(x - 84, 290, 168, 250)]), TEAL)
    p.detail([(0, 812), (W, 812)], inside='r-floor')
    cx, cy = 800, 345
    p.add('r-frame', rect(475, 20, 650, 650), FOREST)
    inner = rect(519, 64, 562, 562)
    # The four corners between the wheel and the frame, each with a star
    for i, (sx, sy) in enumerate([(-1, -1), (1, -1), (-1, 1), (1, 1)], 1):
        quarter = box(min(cx, cx + sx * 400), min(cy, cy + sy * 400), max(cx, cx + sx * 400), max(cy, cy + sy * 400))
        p.add(f'r-corner-{i}', inner.intersection(quarter), SKY_BLUE)
    R0, R1, R2, R3 = 80, 110, 200, 272
    for i, (sx, sy) in enumerate([(-1, -1), (1, -1), (-1, 1), (1, 1)], 1):
        p.add(f'r-corner-star-{i}', star8(cx + sx * 238, cy + sy * 238, 40, 19), SUNFLOWER)
    def arc(r, a0, a1, n=8):
        return [at(cx, cy, r, a0 + (a1 - a0) * i / n) for i in range(n + 1)]
    for k in range(12):
        a = -90 + 30 * k
        # Pointing in, from the rim to a kite's tip; pointing out, from a dart's end to the rim
        p.add(f'r-rim-in-{k + 1}', Polygon(arc(R3, a, a + 30) + [at(cx, cy, R2, a + 15)]), WARM_CREAM)
        p.add(f'r-rim-out-{k + 1}', Polygon(arc(R2, a - 15, a + 15) + [at(cx, cy, R3, a)]), TEAL)
        p.add(f'r-dart-{k + 1}', Polygon([at(cx, cy, R1, a)] + arc(R2, a + 15, a - 15)), SUNFLOWER)
        p.add(f'r-kite-{k + 1}', Polygon([at(cx, cy, R0, a + 15), at(cx, cy, R1, a), at(cx, cy, R2, a + 15), at(cx, cy, R1, a + 30)]), NAVY)
    p.add('r-star', ring_star(cx, cy, 12, R1, R0), MUSTARD)
    p.add('r-centre', disc(cx, cy, 46), RED)

    # On the floor: a low table with a tray of mint tea, and a leather pouffe either side
    p.add('r-table', poly((640, 800), (960, 800), (930, 900), (670, 900)).difference(pointed_arch(740, 902, 120, 70)), BROWN)
    p.add('r-tray', ellipse(800, 796, 210, 30), MUSTARD)
    pot = unary_union([ellipse(800, 732, 60, 46).intersection(box(700, 600, 900, 770)), rounded(764, 760, 72, 24, 8),
                       stalk([(846, 744), (878, 724), (898, 690)], 18), disc(738, 728, 34).difference(disc(738, 728, 20))])
    p.add('r-teapot', pot, LIGHT_GREY)
    p.add('r-teapot-lid', onion_dome(800, 692, 72, 52), SUNFLOWER)
    for i, x in enumerate((660, 940), 1):
        p.add(f'r-glass-{i}', poly((x - 24, 712), (x + 24, 712), (x + 18, 784), (x - 18, 784)), ORANGE)
    for i, x in enumerate((230, 1370), 1):
        p.add(f'r-pouffe-{i}', ellipse(x, 826, 156, 66), CHOCOLATE if i == 1 else BROWN)
        p.detail(spline([(x - 150, 812), (x - 80, 836), (x, 842), (x + 80, 836), (x + 150, 812)]), inside=f'r-pouffe-{i}')
        for dx in (-90, -30, 30, 90):
            p.detail([(x + dx * 0.95, 842 - abs(dx) * 0.06), (x + dx * 1.08, 900)], inside=f'r-pouffe-{i}')
    return p

def mashrabiya():
    p = Page()
    # A carved wooden lattice window in an old house: turned beads and star pieces on a grid of spindles, in a pointed
    # arch, with the sky peeping through and a plant pot on the sill
    p.add('r-wall', box(0, 0, W, H), SAND)
    # Big stones in the wall
    for row, y in enumerate(range(-30, H, 140)):
        p.detail([(0, y + 140), (W, y + 140)], inside='r-wall')
        for x in range(-160 if row % 2 else 0, W, 320):
            p.detail([(x, y), (x, y + 140)], inside='r-wall')
    opening = ogive(550, 700, 500, 610)
    p.add('r-frame', ogive(490, 700, 620, 680), BROWN)
    p.add('r-sky', opening, BABY_BLUE)
    p.add('r-sun', disc(905, 290, 58), SUNFLOWER)
    p.add('r-cloud', cloud(700, 340, 210), WARM_CREAM)
    # The lattice: spindles along a grid, each with a bulge where it was turned on the lathe
    bars = []
    G = 84
    xs, ys = [800 + G * k for k in range(-3, 4)], [652 - G * k for k in range(7)]
    for x in xs[1:-1]:
        bars.append(box(x - 8, 0, x + 8, 700))
        bars += [ellipse(x, y - G / 2, 12, 22) for y in ys]
    for y in ys:
        bars.append(box(0, y - 8, W, y + 8))
        bars += [ellipse(x + G / 2, y, 22, 12) for x in [xs[0] - G] + xs]
    p.add('r-lattice', unary_union(bars).intersection(opening), CHOCOLATE)
    plant = box(686, 420, 914, 712)
    k = 0
    for j, y in enumerate(ys):
        for i, x in enumerate(xs):
            piece = star8(x, y, 38) if (i + j) % 2 == 0 else disc(x, y, 25)
            if not opening.buffer(-12).contains(piece) or piece.intersects(plant):
                continue
            k += 1
            p.add(f'r-piece-{k}', piece, MUSTARD if (i + j) % 2 == 0 else ORANGE)
    # The sill, the stepped wooden corbels under it, and the plant pot standing on it
    p.add('r-sill', rounded(430, 694, 740, 48, 12), BROWN)
    for i, x in enumerate((520, 1080), 1):
        steps = unary_union([rect(x - 54, 740, 108, 34), rect(x - 40, 772, 80, 32), rect(x - 26, 802, 52, 32)])
        p.add(f'r-bracket-{i}', smooth(steps, 3), CHOCOLATE)
    p.add('r-leaves-back', unary_union([leaf([(800, 598), (764, 540), (708, 506)], 52), leaf([(800, 598), (836, 540), (892, 506)], 52)]), FOREST)
    p.add('r-leaves', unary_union([leaf([(800, 600), (740, 572), (688, 580)], 46), leaf([(800, 600), (860, 572), (912, 580)], 46),
                                    leaf([(800, 600), (797, 540), (800, 488)], 46)]), LEAF_GREEN)
    for i, (x, y, c) in enumerate([(730, 500, ROSE), (800, 462, RED), (870, 500, ROSE)], 1):
        p.add(f'r-flower-{i}', flower4(x, y, 46), c)
    p.add('r-pot', poly((734, 622), (866, 622), (846, 716), (754, 716)), ORANGE)
    p.add('r-pot-rim', rounded(716, 584, 168, 46, 12), CORAL)
    return p

def placed(g, x, y, rot=0):
    """A shape drawn upright at (0, 0), turned by `rot` degrees and moved to (x, y)"""
    return affinity.translate(affinity.rotate(g, rot, origin=(0, 0)), x, y)

def ottoman_tulip(h):
    """A slender tulip standing on (0, 0), `h` tall: its two outer petals as one shape, and its middle petal"""
    outer = unary_union([leaf([(0, 0), (-h * 0.22, -h * 0.5), (-h * 0.34, -h * 0.96)], h * 0.4),
                         leaf([(0, 0), (h * 0.22, -h * 0.5), (h * 0.34, -h * 0.96)], h * 0.4), ellipse(0, -h * 0.3, h * 0.26, h * 0.3)])
    return smooth(outer, 3), leaf([(0, -h * 0.05), (0, -h * 0.5), (0, -h)], h * 0.36)

def pillow(x, y, w, h, puff=12):
    """A cushion seen from the front, its sides puffed out a little and its corners pointed"""
    c = [(x - w / 2, y - h / 2), (x + w / 2, y - h / 2), (x + w / 2, y + h / 2), (x - w / 2, y + h / 2)]
    pts = []
    for i in range(4):
        (ax, ay), (bx, by) = c[i], c[(i + 1) % 4]
        mx, my = (ax + bx) / 2, (ay + by) / 2
        ox, oy = mx + (mx - x) / math.hypot(mx - x, my - y) * puff, my + (my - y) / math.hypot(mx - x, my - y) * puff
        pts += bezier((ax, ay), (ox, oy), (ox, oy), (bx, by), 12)[:-1]
    return Polygon(pts)

def carnation(r):
    """A carnation seen from the side, on (0, 0): its fan of frilled petals, and the cup under it"""
    fan = unary_union([sector(0, -r * 0.9, r, 180, 360)] + [disc(*at(0, -r * 0.9, r * 0.9, a), r * 0.3) for a in range(192, 349, 26)])
    cup = smooth(poly((-r * 0.3, 0), (r * 0.3, 0), (r * 0.48, -r), (-r * 0.48, -r)), 4)
    return smooth(fan, 4), cup


def iznik_tile():
    p = Page()
    # A panel of Iznik tiles on a palace wall: a vase in the middle with tulips, carnations and long curling saz leaves
    # growing out of it, the same on both sides, inside a tile border. A cushioned bench stands in front.
    p.add('r-wall', box(0, 0, W, H), PEACH)
    p.add('r-border', rect(170, 24, 1260, 676), NAVY)
    field = rect(234, 88, 1132, 548)
    p.add('r-field', field, WARM_CREAM)
    for i, (x, y) in enumerate([(202, 56), (1398, 56), (202, 668), (1398, 668), (800, 56), (800, 668), (202, 362), (1398, 362)], 1):
        p.add(f'r-border-tile-{i}', diamond(x, y, 34) if i > 4 else rounded(x - 30, y - 30, 60, 60, 8), RED if i > 4 else TURQUOISE)
    # The stems, all one colour, coming out of the vase's mouth
    left_stems = [[(800, 430), (764, 350), (690, 290), (650, 262)],
                  [(800, 436), (700, 424), (590, 386), (514, 340)],
                  [(700, 300), (590, 236), (470, 206)]]
    stems = [stalk([(800, 440), (800, 340), (800, 262)], 16)]
    for s in left_stems:
        stems += [stalk(s, 14), mirror_x(stalk(s, 14))]
    # The big saz leaves sweep out low on both sides, with a smaller one curling above each
    saz = leaf([(784, 452), (690, 478), (560, 528), (420, 556), (316, 530), (282, 478)], 84)
    # Each big leaf is in two halves, split along its vein, as on the tiles
    vein = spline([(820, 440), (770, 456), (600, 518), (420, 548), (300, 500), (262, 440)])
    top_half = Polygon(vein + [(262, -100), (820, -100)])
    saz2 = leaf([(770, 420), (690, 404), (600, 420), (520, 470), (470, 520)], 52)
    for i, (g, cut) in enumerate([(saz, top_half), (mirror_x(saz), mirror_x(top_half))], 1):
        p.add(f'r-saz-{i}', g, LEAF_GREEN)
        p.add(f'r-saz-{i}-top', g.intersection(cut), FOREST)
    p.add('r-stems', unary_union(stems), FOREST)
    for i, g in enumerate([saz2, mirror_x(saz2)], 1):
        p.add(f'r-saz-small-{i}', g, TEAL)
    # Little leaves on the middle stem
    for i, side in enumerate((-1, 1), 1):
        p.add(f'r-leaf-{i}', leaf([(800, 352), (800 + side * 34, 318), (800 + side * 70, 300)], 34), LEAF_GREEN)
    # The flowers: a tulip at the top, then carnations, then tulips leaning out, and a rosette at each upper corner
    outer, middle = ottoman_tulip(150)
    p.add('r-tulip-1', placed(outer, 800, 270), RED)
    p.add('r-tulip-1-middle', placed(middle, 800, 270), CORAL)
    n = 1
    for side in (-1, 1):
        n += 1
        p.add(f'r-tulip-{n}', placed(outer, 800 + side * 290, 344, side * 42), RED)
        p.add(f'r-tulip-{n}-middle', placed(middle, 800 + side * 290, 344, side * 42), CORAL)
    fan, cup = carnation(60)
    for i, side in enumerate((-1, 1), 1):
        p.add(f'r-carnation-{i}', placed(fan, 800 + side * 154, 268, side * 24), SKY_BLUE)
        p.add(f'r-carnation-{i}-cup', placed(cup, 800 + side * 154, 268, side * 24), LEAF_GREEN)
    for i, side in enumerate((-1, 1), 1):
        x = 800 + side * 340
        p.add(f'r-rosette-{i}', smooth(unary_union([disc(*at(x, 196, 34, a), 28) for a in range(-90, 270, 60)]), 3), TURQUOISE)
        p.add(f'r-rosette-{i}-centre', disc(x, 196, 26), RED)
    # The vase
    vase = unary_union([ellipse(800, 548, 92, 74), rect(774, 432, 52, 70), ellipse(800, 432, 60, 16), rounded(756, 604, 88, 30, 8)])
    p.add('r-vase', smooth(vase, 4), NAVY)
    p.add('r-vase-band', ellipse(800, 548, 92, 74).intersection(box(0, 526, W, 572)), TURQUOISE)

    # In front: a long cushioned bench, two cushions against the wall, and the floor
    p.add('r-floor', rect(0, 840, W, 60), SAND)
    p.add('r-seat', rounded(100, 776, 1400, 64, 26), RED)
    for i, x in enumerate((420, 1180), 1):
        p.add(f'r-cushion-{i}', smooth(pillow(x, 724, 250, 112, 10), 3), TEAL if i == 1 else BERRY)
    p.add('r-bench', rect(120, 836, 1360, 64), BROWN)
    for x in range(220, 1400, 160):
        p.detail([(x, 836), (x, 900)], inside='r-bench')
    return p

def dome_ceiling():
    p = Page()
    # Lying on the masjid carpet and looking straight up into the dome: windows round its rim, ribs running to a star
    # in the middle, a shell-like squinch in each corner of the square room, and the big ring of lamps hanging below
    cx, cy = 800, 450
    for i, x0 in enumerate((0, 1250), 1):
        mid = x0 + 175
        p.add(f'r-vault-{i}', rect(x0, 0, 350, H), PEACH)
        p.add(f'r-vault-{i}-star', star8(mid, cy, 130), MINT)
    # The corners of the square room, each with a squinch: a fan of three ribs tucked into the corner
    k = 0
    for (x, y) in [(350, 0), (1250, 0), (350, H), (1250, H)]:
        k += 1
        quarter = box(min(x, cx), min(y, cy), max(x, cx), max(y, cy))
        p.add(f'r-corner-{k}', quarter, LAVENDER)
        a0 = math.degrees(math.atan2(cy - y, cx - x)) - 45
        for j in range(3):
            fan = sector(x, y, 190, a0 + 30 * j, a0 + 30 * (j + 1)).intersection(quarter)
            p.add(f'r-squinch-{k}-{j + 1}', fan, ROSE if j % 2 == 0 else BLUSH_PINK)
    # The dome: the drum with its windows, the curved panels between its ribs with a pointed arch in each, then the
    # star at the top
    p.add('r-drum', disc(cx, cy, 452), SAND)
    for i in range(12):
        a = -90 + 30 * i + 15
        p.add(f'r-window-{i + 1}', placed(arch(-24, 28, 48, 58), *at(cx, cy, 412, a), a - 90), BABY_BLUE)
    for i in range(12):
        a = -90 + 30 * i
        p.add(f'r-panel-{i + 1}', sector(cx, cy, 372, a, a + 30), TURQUOISE if i % 2 else WARM_CREAM)
    for i in range(12):
        a = -90 + 30 * i + 15
        p.add(f'r-petal-{i + 1}', placed(ogive(-46, 0, 92, 144, k=1.0), *at(cx, cy, 380, a), a - 90).intersection(disc(cx, cy, 372)), SKY_BLUE if i % 2 else PEACH)
    p.add('r-star', ring_star(cx, cy, 12, 128, 92), SUNFLOWER)
    p.add('r-star-centre', disc(cx, cy, 58), NAVY)
    # The ring of lamps, hanging on chains from the middle
    for i in range(12):
        a = -90 + 30 * i + 15
        p.detail([at(cx, cy, 132, a), at(cx, cy, 172, a)])
    p.add('r-lamp-ring', disc(cx, cy, 204).difference(disc(cx, cy, 172)), BROWN)
    for i in range(12):
        a = -90 + 30 * i + 15
        p.add(f'r-lamp-{i + 1}', disc(*at(cx, cy, 188, a), 29), BUTTER_YELLOW)
    return p

PAGES = {'prayer-mat': prayer_mat, 'star-tile': star_tile, 'the-arch': the_arch, 'lantern': lantern, 'fountain': fountain,
         'cordoba-arches': cordoba_arches, 'mosaic-wheel': mosaic_wheel,
         'mashrabiya': mashrabiya, 'iznik-tile': iznik_tile,
         'dome-ceiling': dome_ceiling}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
