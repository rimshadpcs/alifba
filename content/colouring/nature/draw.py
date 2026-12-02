# Draws the ten pages of "Nature" into this folder: by-the-sea.svg, river-valley.svg, mountain-lake.svg,
# golden-hill.svg, sunset-hills.svg, oasis.svg, flower-meadow.svg, blossom-masjid.svg, orchard.svg and honey-bees.svg.
# Pretty, layered landscapes in the manner of a picture book, each with a little masjid where a picture book would put a
# house or a lighthouse: hills in layers with their lit and shady sides, modest clouds, leafy trees, firs and cypresses,
# rivers and paths that widen as they come near, cliffs and sea, woolly sheep, big flowers in front. The second five
# show more of Allah's creation: a desert oasis with date palms, a well and resting camels; giant forget-me-nots; a
# blossom tree by a village masjid with raised garden beds; an orchard of the fruits named in the Quran; and honey bees
# from Surah An-Nahl. Each has its own foreground. Animals have calm faces (sheep and camels) or one eye (bees), and
# there are no people or words. Clouds and white walls use warm cream, so filling them shows.
#
#   python3 -B draw.py        (needs shapely; -B keeps Python's cache folder out of content/)
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from draw_lib import *  # noqa: E402,F401,F403
from shapely import affinity  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
# From the palette's more colours
CORAL, BUBBLEGUM, TURQUOISE, TEAL, NAVY = '#F28C7A', '#F29CC0', '#7FD3D0', '#3FAFA6', '#3A5BA0'
RED = '#E05555'
FOREST, LIME, MUSTARD, SAND, LIGHT_GREY, CHOCOLATE = '#3E8E4F', '#B5CC52', '#E0A82E', '#E3C9A0', '#D3D0CA', '#6E4A33'
CREAM = WARM_CREAM


# ---- shapes for landscapes ----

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

def land(top, bottom=H):
    """Land below a smooth top edge given left to right, down to `bottom`"""
    edge = spline(top)
    return Polygon([(edge[0][0], bottom)] + edge + [(edge[-1][0], bottom)]).buffer(0)

def blob(pts):
    """A smooth closed shape through the points"""
    return Polygon(spline(pts, closed=True)).buffer(0)

def ribbon(centre, w0, w1):
    """A river or path along a smooth centre line, `w0` wide at its start and `w1` at its end"""
    line = spline(centre, n=18)
    left, right = [], []
    for i, (x, y) in enumerate(line):
        a, b = line[max(i - 1, 0)], line[min(i + 1, len(line) - 1)]
        dx, dy = b[0] - a[0], b[1] - a[1]
        d = math.hypot(dx, dy) or 1
        t = i / (len(line) - 1)
        w = (w0 + (w1 - w0) * t * t) / 2
        left.append((x - dy / d * w, y + dx / d * w))
        right.append((x + dy / d * w, y - dx / d * w))
    # Tight bends can fold the edges over themselves; smoothing a little closes the folds
    return Polygon(left + right[::-1]).buffer(0).buffer(4).buffer(-4)

def treeline(x0, x1, base, height, bumps):
    """A wood seen from afar: a band with a top of rounded tree crowns"""
    step = (x1 - x0) / bumps
    crowns = [circle(x0 + step * (k + 0.5), base - height + (k % 3) * 8, step * 0.62) for k in range(bumps)]
    return smooth(unary_union(crowns + [box(x0, base - height, x1, base)]), 3)

def cumulus(cx, base, w, h=None):
    """A full cloud with a flat base, `w` wide"""
    h = h or w * 0.42
    puffs = [circle(cx - w * 0.32, base - h * 0.28, h * 0.42), circle(cx - w * 0.1, base - h * 0.55, h * 0.58),
             circle(cx + w * 0.16, base - h * 0.48, h * 0.5), circle(cx + w * 0.34, base - h * 0.22, h * 0.34),
             rounded(cx - w / 2, base - h * 0.32, w, h * 0.32, h * 0.16)]
    return smooth(unary_union(puffs).intersection(box(cx - w, base - h * 2, cx + w, base)), 4)

def wisp(cx, cy, w, h):
    return rounded(cx - w / 2, cy - h / 2, w, h, h / 2)

def cypress(cx, base, w, h):
    flame = bezier((cx - w / 2, base), (cx - w * 0.72, base - h * 0.45), (cx - w * 0.22, base - h * 0.86), (cx, base - h)) + \
        bezier((cx, base - h), (cx + w * 0.22, base - h * 0.86), (cx + w * 0.72, base - h * 0.45), (cx + w / 2, base))[1:]
    return smooth(Polygon(flame), 4)

def arc(cx, cy, r, a0, a1, n=12):
    """Points along a circle from angle a0 to a1 (degrees, 90 is straight down)"""
    return [(cx + r * math.cos(math.radians(a0 + (a1 - a0) * k / n)), cy + r * math.sin(math.radians(a0 + (a1 - a0) * k / n)))
            for k in range(n + 1)]

def trunk_or_line(page, name, shape, colour, w, shows):
    """A trunk to colour when enough of it shows. Otherwise it is drawn in once the crown is on, by `outline_below`,
    and this returns its shape for that."""
    if w >= 42 and shows >= 42:
        page.add(name, shape, colour)
        return None
    return shape

def outline_below(page, shape, *covers):
    """Draws in a shape's outline where nothing in `covers` hides it"""
    if shape is not None:
        page.details.append((None, shape.exterior.difference(unary_union(covers))))

def leafy_tree(page, name, cx, base, h, colour, trunk=BROWN):
    """A round leafy tree: a trunk that flares at its foot, and a crown of leaf clumps with their edges drawn in"""
    tw = max(0.13 * h, 44) if 0.3 * h >= 42 else 0.13 * h
    trunk_shape = smooth(Polygon([(cx - tw * 0.8, base + 6), (cx - tw * 0.5, base - 0.1 * h), (cx - tw * 0.42, base - 0.55 * h),
                                  (cx + tw * 0.42, base - 0.55 * h), (cx + tw * 0.5, base - 0.1 * h), (cx + tw * 0.8, base + 6)]), 3)
    small = trunk_or_line(page, f'{name}-trunk', trunk_shape, trunk, tw, 0.3 * h)
    clumps = [(0, -0.70, 0.24), (-0.25, -0.57, 0.19), (0.25, -0.59, 0.2), (-0.14, -0.84, 0.18), (0.15, -0.85, 0.17),
              (-0.07, -0.49, 0.19), (0.12, -0.49, 0.18)]
    crown = page.add(name, smooth(unary_union([circle(cx + dx * h, base + dy * h, r * h) for dx, dy, r in clumps]), 2), colour)
    outline_below(page, small, crown)
    # The lower edge of a few clumps, so the crown reads as bunches of leaves
    for dx, dy, r in (clumps[0], clumps[1], clumps[2], clumps[4]):
        page.detail(arc(cx + dx * h, base + dy * h, r * h * 0.72, 70, 150), inside=name)

def fir(page, name, cx, base, h, colour, trunk=BROWN):
    """A fir tree in three tiers with curved hems, on a short trunk"""
    tw = max(0.12 * h, 44)
    shows = 0.21 * h
    small = trunk_or_line(page, f'{name}-trunk', rect(cx - tw / 2, base - 0.3 * h, tw, 0.3 * h + 4), trunk, tw, shows)
    tiers, hems = [], []
    for k in range(3):
        ty, by, w = base - h + k * 0.18 * h, base - h + 0.43 * h + k * 0.18 * h, h * (0.2 + 0.09 * k)
        left = bezier((cx, ty), (cx - w * 0.25, ty + (by - ty) * 0.35), (cx - w * 0.75, by - (by - ty) * 0.25), (cx - w, by))
        hem = bezier((cx - w, by), (cx - w * 0.45, by - h * 0.06), (cx + w * 0.45, by - h * 0.06), (cx + w, by))
        right = bezier((cx + w, by), (cx + w * 0.75, by - (by - ty) * 0.25), (cx + w * 0.25, ty + (by - ty) * 0.35), (cx, ty))
        tiers.append(Polygon(left + hem[1:] + right[1:]))
        if k < 2:
            hems.append(hem)
    crown = page.add(name, smooth(unary_union(tiers), 2), colour)
    outline_below(page, small, crown)
    for hem in hems:
        page.detail(hem, inside=name)

def cypress_tree(page, name, cx, base, w, h, colour):
    """A tall cypress with a line of light drawn up its side"""
    page.add(name, cypress(cx, base, w, h), colour)
    # A soft line up one side, where the light catches it
    page.detail(spline([(cx + w * 0.16, base - h * 0.12), (cx + w * 0.2, base - h * 0.4), (cx + w * 0.12, base - h * 0.66),
                        (cx + w * 0.03, base - h * 0.82)]), inside=name)

def bush(cx, base, w):
    """A rounded bush sitting on the ground"""
    h = w * 0.55
    puffs = [circle(cx - w * 0.28, base - h * 0.35, h * 0.42), circle(cx + w * 0.02, base - h * 0.58, h * 0.5),
             circle(cx + w * 0.3, base - h * 0.36, h * 0.4), rect(cx - w * 0.42, base - h * 0.4, w * 0.84, h * 0.4 + 4)]
    return smooth(unary_union(puffs), 3)

def woods(page, name, x0, x1, base, height, bumps, colour):
    """A wood seen from afar, with a line down from between each pair of crowns so the trees read one by one"""
    page.add(name, treeline(x0, x1, base, height, bumps), colour)
    step = (x1 - x0) / bumps
    for k in range(1, bumps):
        vx = x0 + step * k
        top = base - height + step * 0.42
        page.detail([(vx, top), (vx - 3, top + step * 0.35), (vx + 2, top + step * 0.6)], inside=name)

def blades(cx, base, h, n=5, spread=70, lean=0):
    """A clump of long grass blades or leaves, as one shape"""
    out = []
    for k in range(n):
        t = k / max(n - 1, 1) - 0.5
        x = cx + t * spread
        tip = (x + t * h * 0.5 + lean, base - h * (0.75 + 0.25 * (1 - abs(t) * 2)))
        out.append(Polygon(bezier((x - 9, base), (x - 8, base - h * 0.4), (tip[0] - 6, tip[1] + h * 0.2), tip)
                           + bezier(tip, (tip[0] + 4, tip[1] + h * 0.22), (x + 9, base - h * 0.4), (x + 9, base))[1:]))
    return smooth(unary_union(out), 2)

def big_tulip(cx, top, base, s=1.0):
    """A tall tulip with long leaves, for the front of a picture: its flower, and its stem and leaves"""
    head = tulip_head(cx, top + 40 * s, 1.5 * s)
    stem = Polygon(bezier((cx - 6 * s, base), (cx - 10 * s, (top + base) / 2), (cx - 4 * s, top + 70 * s), (cx - 3 * s, top + 60 * s))
                   + bezier((cx + 5 * s, top + 60 * s), (cx + 6 * s, top + 70 * s), (cx + 10 * s, (top + base) / 2), (cx + 7 * s, base))[1:])
    leaves = [Polygon(bezier((cx, base), (cx - 70 * s, base - 70 * s), (cx - 90 * s, base - 150 * s), (cx - 60 * s, base - 220 * s))
                      + bezier((cx - 60 * s, base - 220 * s), (cx - 52 * s, base - 140 * s), (cx - 20 * s, base - 80 * s), (cx + 14, base))[1:]),
              Polygon(bezier((cx, base), (cx + 60 * s, base - 50 * s), (cx + 80 * s, base - 110 * s), (cx + 66 * s, base - 170 * s))
                      + bezier((cx + 66 * s, base - 170 * s), (cx + 50 * s, base - 110 * s), (cx + 20 * s, base - 60 * s), (cx - 14, base))[1:])]
    return head, smooth(unary_union([stem] + leaves), 2)

def daisies(page, inside, spots):
    """Little white flowers dotted in a meadow, drawn in"""
    for x, y in spots:
        page.detail([(x - 7, y), (x, y - 7), (x + 7, y), (x, y + 7), (x - 7, y)], inside=inside)

def grass_strokes(page, inside, spots, h=22):
    for x, y in spots:
        page.detail([(x - 6, y), (x - 2, y - h)], inside=inside)
        page.detail([(x + 4, y), (x + 8, y - h * 0.8)], inside=inside)

def birds(page, flock):
    for x, y, s in flock:
        page.detail([(x - 18 * s, y - 4 * s), (x - 8 * s, y - 11 * s), (x, y), (x + 8 * s, y - 11 * s), (x + 18 * s, y - 4 * s)])

def flower(page, name, x, y, s, colour):
    """A small tulip in the grass: its stem and two leaves, then its flower on top"""
    page.add(f'{name}-leaves', tulip_leaves(x, y + 20 * s, y + 118 * s, s), LEAF_GREEN)
    page.add(name, tulip_head(x, y, s), colour)

def sailboat(page, name, cx, water, s, hull_c, sail_c, jib_c):
    """A little sailing boat facing right: the hull with a stripe, the mast (drawn in) with a flag,
    the mainsail behind the mast and the jib in front of it"""
    deck = water - 46 * s
    hull = Polygon(bezier((cx - 120 * s, deck), (cx - 110 * s, water - 10 * s), (cx - 80 * s, water + 4 * s), (cx - 40 * s, water + 6 * s))
                   + bezier((cx + 60 * s, water + 6 * s), (cx + 110 * s, water), (cx + 140 * s, deck - 2 * s), (cx + 150 * s, deck - 14 * s))[0:]
                   + [(cx + 150 * s, deck - 14 * s), (cx - 120 * s, deck)])
    page.add(f'{name}-hull', smooth(hull.buffer(0), 4), hull_c)
    page.detail([(cx - 112 * s, deck + 16 * s), (cx + 136 * s, deck + 10 * s)], inside=f'{name}-hull')
    mast = cx + 6 * s
    top = water - 330 * s
    boom = deck - 18 * s
    # The mainsail, its back edge bellied out a little
    main = Polygon([(mast - 6 * s, top + 16 * s), (mast - 6 * s, boom)] + bezier((mast - 6 * s, boom), (mast - 70 * s, boom), (mast - 120 * s, boom - 20 * s), (mast - 126 * s, boom))[1:]
                   + bezier((mast - 126 * s, boom), (mast - 110 * s, boom - 120 * s), (mast - 60 * s, top + 90 * s), (mast - 6 * s, top + 16 * s))[1:])
    page.add(f'{name}-sail', smooth(main.buffer(0), 3), sail_c)
    jib = Polygon([(mast + 8 * s, top + 40 * s), (mast + 8 * s, boom)] + bezier((mast + 8 * s, boom), (mast + 50 * s, boom + 4 * s), (mast + 90 * s, boom + 6 * s), (mast + 112 * s, boom))[1:]
                  + bezier((mast + 112 * s, boom), (mast + 80 * s, boom - 90 * s), (mast + 40 * s, top + 110 * s), (mast + 8 * s, top + 40 * s))[1:])
    page.add(f'{name}-jib', smooth(jib.buffer(0), 3), jib_c)
    page.detail([(mast, deck + 2 * s), (mast, top - 6 * s)])
    page.detail([(mast, top - 6 * s), (mast + 40 * s, top + 6 * s), (mast, top + 18 * s)])


def masjid(page, name, cx, base, s, colours, minaret='left', side_domes=True):
    """A masjid: its hall with arched windows and a door, a dome on its drum, small side domes, and a minaret with a
    balcony and a cap. `colours`: hall, domes, trim (drum and balcony), windows and door."""
    hall_c, dome_c, trim_c, glass_c = colours
    w, h = 230 * s, 120 * s
    mx = cx - w / 2 - 30 * s if minaret == 'left' else cx + w / 2 + 30 * s
    mw = max(52 * s, 46)
    mh = 270 * s
    cap_h = max(64 * s, 48)
    # The minaret: its cap, shaft and balcony, and a crescent on top
    page.add(f'{name}-minaret-cap', onion_dome(mx, base - mh + 4, mw + 10, cap_h), dome_c)
    page.add(f'{name}-minaret', rect(mx - mw / 2, base - mh, mw, mh), hall_c)
    page.add(f'{name}-balcony', rounded(mx - mw / 2 - 12, base - mh * 0.62, mw + 24, max(26 * s, 40), 8), trim_c)
    page.detail([(mx, base - mh - cap_h + 6), (mx, base - mh - cap_h - 26 * s)])
    # Side domes, then the main dome on its drum, with its crescent
    if side_domes and s >= 0.7:
        for k, dx in enumerate((-w * 0.34, w * 0.34), 1):
            page.add(f'{name}-small-dome-{k}', dome(cx + dx, base - h + 4, max(70 * s, 64), max(40 * s, 46)), dome_c)
    drum_h = max(34 * s, 40)
    page.add(f'{name}-dome', onion_dome(cx, base - h - drum_h + 6, 132 * s, 104 * s), dome_c)
    page.add(f'{name}-drum', rect(cx - 56 * s, base - h - drum_h, 112 * s, drum_h), trim_c)
    top = base - h - drum_h - 104 * s + 6
    page.detail([(cx, top), (cx, top - 28 * s)])
    page.detail([(cx - 12 * s, top - 30 * s), (cx, top - 44 * s), (cx + 12 * s, top - 30 * s)])
    page.add(name, rect(cx - w / 2, base - h, w, h), hall_c)
    # The door and two arched windows: shapes to colour when big enough, otherwise drawn in
    for i, (x, ww, hh, b) in enumerate([(cx, 50 * s, 78 * s, base), (cx - 72 * s, 34 * s, 54 * s, base - 30 * s), (cx + 72 * s, 34 * s, 54 * s, base - 30 * s)]):
        shape = pointed_arch(x - ww / 2, b, ww, hh)
        if ww >= 40 and hh >= 40:
            page.add(f'{name}-door' if i == 0 else f'{name}-window-{i}', shape, glass_c)
        else:
            page.details.append((name, shape.exterior))


def sheep(page, name, cx, cy, s, facing=1, grazing=False, face=True, head_colour=SAND):
    """A woolly sheep standing side-on: four short legs, the fleece, and its head in front at the shoulder with an
    ear sticking out backwards, and a few tufts drawn in the wool. With `face`, a calm face is drawn on its light head:
    an open eye, and on a sheep big enough to show them, a nostril and a little smile."""
    f = facing
    rx, ry = 62 * s, 40 * s
    # Short legs under the fleece: a region of their own when they show enough, otherwise drawn in
    leg_w = max(13 * s, 10)
    legs = unary_union([rounded(cx + lx * s - leg_w / 2, cy + 18 * s, leg_w, 52 * s, leg_w / 2) for lx in (-40, -22, 24, 42)])
    big_legs = 20 * s >= 42
    if big_legs:
        page.add(f'{name}-legs', legs, CHOCOLATE)
    # The fleece: an oval with puffs all round its edge
    puffs = [ellipse(cx, cy, rx, ry)]
    for k in range(16):
        a = 2 * math.pi * k / 16
        puffs.append(circle(cx + rx * 0.93 * math.cos(a), cy + ry * 0.9 * math.sin(a), (14 + (k % 2) * 3) * s))
    fleece = page.add(name, smooth(unary_union(puffs), 1.5), CREAM)
    # The head, in front of the wool at the shoulder: a long soft oval pointing down to the nose (lower when grazing),
    # and an ear sticking out backwards from its top
    hx = cx + f * 70 * s
    hy = cy + (14 if grazing else -16) * s
    lean = f * (62 if grazing else 34)
    face_shape = ellipse(hx, hy, max(27 * s, 23), max(19 * s, 18), rot=lean)
    ear = ellipse(hx - f * 21 * s, hy - 12 * s, max(15 * s, 12), max(6 * s, 5), rot=-f * 14)
    head = page.add(f'{name}-head', unary_union([face_shape, ear]).buffer(1), head_colour)
    if face:
        # Drawn on the head as if it pointed straight ahead, then turned with it
        eye = Point(hx + f * 5 * s, hy - 6 * s).buffer(max(4.5 * s, 6)).exterior
        nostril = LineString([(hx + f * 22 * s, hy - 3 * s), (hx + f * 24 * s, hy + 1 * s)])
        smile = LineString(arc(hx + f * 17 * s, hy + 3 * s, 6 * s, 40 if f > 0 else 140, 110 if f > 0 else 70, 6))
        for g in (eye, nostril, smile) if s >= 0.9 else (eye,):
            page.detail(list(affinity.rotate(g, lean, origin=(hx, hy)).coords), inside=f'{name}-head')
    # A few tufts drawn in the wool
    for dx, dy in ((-26, -6), (6, 10)) if s >= 0.8 else ():
        tuft = []
        for k in range(3):
            tuft += arc(cx + (dx + (k - 1) * 13) * s, cy + dy * s, 7 * s, 200, 340, 6)
        page.detail(tuft, inside=name)
    if not big_legs:
        for g in legs.geoms:
            outline_below(page, g, fleece, head)


# ---- the pages ----
# Each page has one masjid, and its clouds stay modest: none wider than about 330.

def by_the_sea():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), SKY_BLUE)
    p.add('r-sun', circle(1460, 110, 66), BUTTER_YELLOW)
    p.add('r-cloud-1', cumulus(1180, 230, 320, 118), CREAM)
    p.add('r-cloud-2', cumulus(250, 300, 280, 104), CREAM)
    p.add('r-cloud-3', wisp(760, 110, 240, 50), CREAM)
    birds(p, [(560, 200, 1.3), (640, 165, 1.0), (720, 215, 1.15), (900, 260, 0.9)])
    # The sea: far and near, with a sailing boat on it
    p.add('r-sea-far', box(0, 500, W, 640), SKY_BLUE)
    p.add('r-sea', land([(800, 590), (1100, 600), (1600, 580)]), NAVY)
    for y in (630, 680, 740, 800, 860):
        p.detail([(1100, y), (1210, y)], inside='r-sea')
        p.detail([(1330, y + 24), (1470, y + 24)], inside='r-sea')
    # A little sailing boat out on the water
    sailboat(p, 'r-boat', 1330, 760, 1.0, CORAL, CREAM, BUTTER_YELLOW)
    # The headland: woods behind, the cliff with its sunny face and shady side, flowers along the top, the grass
    woods(p, 'r-woods', 0, 960, 560, 200, 10, FOREST)
    p.add('r-hill', land([(0, 470), (300, 420), (600, 440), (900, 470), (1060, 500)]), LEAF_GREEN)
    p.add('r-cliff', Polygon([(760, 520), (1060, 496), (1100, 620), (1080, 760), (1130, 900), (760, 900)]), PEACH)
    p.add('r-cliff-shade', Polygon([(960, 520), (1060, 496), (1100, 620), (1080, 760), (1130, 900), (1010, 900), (1030, 740), (990, 600)]), CORAL)
    for x0, y0 in ((830, 560), (900, 600), (1000, 560), (1060, 640)):
        crack = [(x0, y0), (x0 - 18, y0 + 120), (x0 + 6, y0 + 230), (x0 - 10, y0 + 330)]
        p.detail(crack, inside='r-cliff')
        p.detail(crack, inside='r-cliff-shade')
    flowers = unary_union([circle(x, 505 + (k % 2) * 6, 20) for k, x in enumerate(range(600, 1050, 30))] + [box(590, 505, 1040, 560)])
    p.add('r-cliff-flowers', smooth(flowers, 3).intersection(Polygon([(560, 470), (1060, 470), (1040, 560), (560, 560)])), SUNFLOWER)
    p.add('r-grass', land([(0, 560), (240, 520), (520, 520), (760, 540), (900, 600), (1000, 900)]), SOFT_GREEN)
    grass_strokes(p, 'r-grass', [(260, 720), (620, 620), (760, 700), (860, 780), (700, 840)])
    # The masjid on the clifftop, its minaret where a lighthouse would stand
    masjid(p, 'r-masjid', 470, 528, 1.0, (CREAM, SKY_BLUE, BUTTER_YELLOW, SKY_BLUE), minaret='right')
    # The path from its door, down and round to the front
    p.add('r-path', ribbon([(470, 530), (440, 600), (330, 650), (300, 730), (420, 800), (520, 900)], 40, 170), SAND)
    # A big leafy tree on the left, a bush, and wildflowers
    leafy_tree(p, 'r-tree', 110, 860, 380, FOREST)
    p.add('r-bush', bush(760, 905, 190), LEAF_GREEN)
    for i, (x, y, c) in enumerate([(215, 790, ROSE), (575, 800, ORANGE), (630, 640, BUBBLEGUM), (700, 740, SUNFLOWER)], 1):
        flower(p, f'r-flower-{i}', x, y, 0.7, c)
    return p


def river_valley():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), MINT)
    p.add('r-sun', circle(860, 120, 58), BUTTER_YELLOW)
    p.add('r-cloud-1', cumulus(300, 220, 320, 118), CREAM)
    p.add('r-cloud-2', cumulus(1260, 180, 300, 110), CREAM)
    p.add('r-cloud-3', wisp(600, 100, 200, 44), CREAM)
    # The far hills with a row of cypresses along the ridge on the right, and leafy trees on the left
    p.add('r-far-hill', land([(0, 440), (350, 400), (700, 430), (1050, 380), (1600, 390)]), SOFT_GREEN)
    for i, x in enumerate(range(1140, 1580, 70), 1):
        cypress_tree(p, f'r-cypress-{i}', x, 400 - (x - 1120) * 0.02, 48, 140 - (i % 2) * 20, LEAF_GREEN)
    for i, (x, base, h) in enumerate([(150, 470, 200), (330, 455, 160), (560, 470, 140)], 1):
        leafy_tree(p, f'r-tree-{i}', x, base, h, LIME if i % 2 else LEAF_GREEN)
    # The middle fields, the river winding down through them with a little island, and the masjid by the water
    p.add('r-fields', land([(0, 520), (400, 470), (800, 500), (1200, 480), (1600, 470)]), LIME)
    masjid(p, 'r-masjid', 1330, 600, 0.8, (CREAM, ROSE, BUTTER_YELLOW, SKY_BLUE), minaret='right')
    p.add('r-river', ribbon([(760, 470), (720, 540), (860, 620), (1080, 680), (1250, 780), (1500, 860), (1700, 900)], 14, 260), BABY_BLUE)
    p.add('r-island', blob([(1060, 700), (1130, 690), (1160, 710), (1100, 722), (1040, 720)]).buffer(6), SOFT_GREEN)
    for x, y in ((900, 640), (1180, 740), (1400, 840)):
        p.detail([(x, y), (x + 60, y + 14)], inside='r-river')
    # The big near hill sloping down to the river, with leafy plants, orange flowers and three sheep
    p.add('r-near-hill', land([(0, 560), (300, 600), (600, 680), (850, 800), (1000, 900)]), SOFT_GREEN)
    p.add('r-near-front', land([(0, 760), (300, 790), (600, 860), (700, 900)]), LEAF_GREEN)
    grass_strokes(p, 'r-near-hill', [(420, 690), (560, 640), (300, 650)])
    p.add('r-leaves-1', blades(620, 790, 150, n=4, spread=60, lean=20), FOREST)
    p.add('r-leaves-2', blades(60, 900, 150, n=5, spread=90), FOREST)
    for i, (x, y) in enumerate([(500, 600), (700, 690), (790, 760), (660, 570)], 1):
        flower(p, f'r-flower-{i}', x, y, 0.65, ORANGE)
    sheep(p, 'r-sheep-1', 200, 650, 1.35, facing=1)
    sheep(p, 'r-sheep-2', 440, 770, 1.3, facing=-1, grazing=True)
    sheep(p, 'r-sheep-3', 860, 840, 0.95, facing=-1)
    return p


def mountain_lake():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), BABY_BLUE)
    p.add('r-sun', circle(1440, 110, 60), SUNFLOWER)
    p.add('r-cloud-1', cumulus(250, 150, 300, 110), BLUSH_PINK)
    p.add('r-cloud-2', cumulus(760, 110, 260, 96), CREAM)
    p.add('r-cloud-3', wisp(1140, 90, 200, 40), CREAM)
    # Three mountains with soft ridges, each with its sunny side and its shady side
    def mountain(name, cx, top, w, base, lit, shade):
        outline = land([(cx - w / 2, base), (cx - w * 0.3, base - (base - top) * 0.45), (cx - w * 0.08, top + 26), (cx, top),
                        (cx + w * 0.1, top + 30), (cx + w * 0.3, base - (base - top) * 0.5), (cx + w / 2, base)], bottom=base + 2)
        p.add(name, outline, lit)
        ridge = [(cx, top + 2), (cx - w * 0.02, top + (base - top) * 0.4), (cx + w * 0.06, top + (base - top) * 0.75), (cx + w * 0.02, base)]
        side = spline([(cx, top), (cx + w * 0.1, top + 30), (cx + w * 0.3, base - (base - top) * 0.5), (cx + w / 2, base)])
        p.add(f'{name}-shade', smooth(Polygon(spline(ridge)[::-1] + side), 3).intersection(outline), shade)
    mountain('r-mountain-1', 1260, 200, 860, 560, SOFT_GREEN, LEAF_GREEN)
    mountain('r-mountain-2', 360, 220, 880, 560, SOFT_GREEN, LEAF_GREEN)
    mountain('r-mountain-3', 820, 140, 760, 560, MINT, TEAL)
    # The forest along the far shore, the lake with its curving shore, and the masjid on the shore
    woods(p, 'r-forest', 0, 1000, 570, 70, 17, FOREST)
    p.add('r-lake', land([(860, 640), (900, 560), (1000, 520), (1300, 510), (1600, 515)], bottom=700), TURQUOISE)
    for y in (560, 600, 640):
        p.detail([(1040, y), (1160, y)], inside='r-lake')
        p.detail([(1320, y + 14), (1480, y + 14)], inside='r-lake')
    masjid(p, 'r-masjid', 640, 570, 0.62, (PEACH, ROSE, BUTTER_YELLOW, SKY_BLUE), side_domes=False)
    # The meadows, near and far, two firs by the lake, and the road winding through
    p.add('r-meadow', land([(0, 590), (500, 572), (900, 610), (1300, 680), (1600, 660)]), LIME)
    fir(p, 'r-fir-1', 940, 650, 230, FOREST)
    fir(p, 'r-fir-2', 1050, 668, 210, LEAF_GREEN)
    p.add('r-meadow-near', land([(0, 720), (400, 700), (800, 740), (1200, 790), (1600, 770)]), SOFT_GREEN)
    p.add('r-road', ribbon([(640, 574), (560, 610), (420, 650), (480, 700), (660, 760), (620, 830), (480, 900)], 16, 170), CREAM)
    daisies(p, 'r-meadow', [(560, 620), (640, 650), (1180, 690), (1380, 690), (200, 640)])
    daisies(p, 'r-meadow-near', [(120, 740), (260, 780), (900, 780), (1100, 820)])
    sheep(p, 'r-sheep-1', 1260, 730, 0.75, facing=-1, grazing=True)
    sheep(p, 'r-sheep-2', 250, 680, 0.75, facing=1)
    # Pink tulips along the front, leaving the middle open
    for i, (x, top, s) in enumerate([(70, 720, 0.75), (220, 760, 0.65), (1120, 770, 0.65), (1340, 760, 0.7), (1500, 720, 0.8)], 1):
        head, leaves = big_tulip(x, top, 905, s)
        p.add(f'r-tulip-{i}-leaves', leaves, LEAF_GREEN)
        p.add(f'r-tulip-{i}', head, BUBBLEGUM if i % 2 else BLUSH_PINK)
    return p


def golden_hill():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), SKY_BLUE)
    p.add('r-cloud-1', cumulus(820, 220, 330, 120), CREAM)
    p.add('r-cloud-2', cumulus(300, 140, 240, 92), CREAM)
    p.add('r-cloud-3', cumulus(1300, 400, 260, 96), CREAM)
    p.add('r-cloud-4', cumulus(1400, 170, 220, 84), CREAM)
    # Far green hills with a clump of dark trees, then the golden hillside
    p.add('r-far-hills', land([(600, 640), (900, 590), (1200, 600), (1600, 560)]), SOFT_GREEN)
    woods(p, 'r-far-trees', 1340, 1600, 580, 60, 4, FOREST)
    p.add('r-hillside', land([(0, 380), (400, 450), (900, 560), (1300, 650), (1600, 690)]), SUNFLOWER)
    p.add('r-hillside-near', land([(0, 700), (500, 740), (1000, 800), (1600, 820)]), BUTTER_YELLOW)
    masjid(p, 'r-masjid', 280, 440, 0.95, (BUTTER_YELLOW, SKY_BLUE, ORANGE, SKY_BLUE))
    leafy_tree(p, 'r-tree', 590, 540, 240, LEAF_GREEN)
    p.add('r-path', ribbon([(280, 444), (380, 540), (330, 640), (420, 760), (380, 900)], 30, 180), LIGHT_GREY)
    grass_strokes(p, 'r-hillside', [(900, 610), (1100, 650), (1300, 690)])
    # A small flock across the hill, the nearer ones bigger
    for i, (x, y, s, f, g) in enumerate([(760, 590, 0.6, -1, True), (930, 625, 0.65, 1, False), (1110, 670, 0.7, -1, True),
                                         (1290, 715, 0.75, 1, False), (760, 720, 1.0, -1, False), (1030, 780, 1.1, 1, True)], 1):
        sheep(p, f'r-sheep-{i}', x, y, s, facing=f, grazing=g)
    # Tall orange grass in front, on both sides
    for i, (x, h, lean) in enumerate([(60, 260, 10), (200, 200, -10), (1420, 230, -12), (1560, 280, 8)], 1):
        p.add(f'r-tall-grass-{i}', blades(x, 905, h, n=6, spread=120, lean=lean), ORANGE)
    return p


def sunset_hills():
    p = Page()
    # The evening sky in three soft bands, long wisps of cloud, and the sun sinking with a glow round it
    p.add('r-sky', box(0, 0, W, H), BLUSH_PINK)
    p.add('r-sky-middle', box(0, 230, W, H), PEACH)
    p.add('r-sky-low', box(0, 420, W, H), BUTTER_YELLOW)
    for i, (x, y, w) in enumerate([(320, 140, 300), (1200, 110, 280), (1000, 300, 240), (200, 340, 220)], 1):
        p.add(f'r-cloud-{i}', wisp(x, y, w, 40), PEACH if i % 2 else BLUSH_PINK)
    p.add('r-glow', circle(820, 560, 230), CREAM)
    p.add('r-sun', circle(820, 560, 150), SUNFLOWER)
    # Hill behind hill: the far ones lavender in the evening light, coming nearer and greener
    p.add('r-far-hills', land([(0, 560), (300, 520), (620, 560), (900, 590), (1200, 520), (1600, 550)]), LAVENDER)
    p.add('r-far-hills-2', land([(560, 640), (800, 600), (1100, 566), (1400, 590), (1600, 580)]), PURPLE)
    p.add('r-hill-back', land([(0, 600), (400, 570), (800, 640), (1200, 620), (1600, 640)]), MINT)
    p.add('r-hill-right', land([(820, 720), (1100, 650), (1400, 640), (1600, 660)]), SOFT_GREEN)
    p.add('r-river', ribbon([(1000, 640), (930, 690), (800, 730), (830, 800), (1080, 860), (1300, 910)], 14, 260), BABY_BLUE)
    for x, y in ((880, 720), (900, 800), (1080, 850)):
        p.detail([(x, y), (x + 50, y + 8)], inside='r-river')
    p.add('r-hill-left', land([(0, 700), (300, 680), (600, 720), (760, 800), (840, 900)]), SOFT_GREEN)
    masjid(p, 'r-masjid', 1270, 660, 0.72, (CREAM, ROSE, SUNFLOWER, SKY_BLUE), minaret='right')
    leafy_tree(p, 'r-tree', 1490, 700, 220, LEAF_GREEN)
    # Two cypresses on the near hill, its grass, and flowers in front
    cypress_tree(p, 'r-cypress-1', 150, 790, 80, 270, FOREST)
    cypress_tree(p, 'r-cypress-2', 250, 800, 80, 300, FOREST)
    p.add('r-meadow', land([(0, 820), (300, 800), (600, 840), (840, 900)]), LEAF_GREEN)
    p.add('r-grass-1', blades(420, 905, 120, n=5, spread=80), FOREST)
    p.add('r-grass-2', blades(1500, 905, 140, n=5, spread=90), LEAF_GREEN)
    for i, (x, y, c) in enumerate([(560, 800, SUNFLOWER), (680, 812, CORAL), (1370, 790, BUBBLEGUM)], 1):
        flower(p, f'r-flower-{i}', x, y, 0.65, c)
    return p



# ---- the second five pages ----

def trimmed(p):
    """Trims every region to the page, so nothing that runs off an edge leaves a stub of outline there"""
    page = box(0, 0, W, H)
    p.regions = [(rid, shape.intersection(page), *rest) for rid, shape, *rest in p.regions]
    return p

def leaf(centre, maxw, n=20):
    """A long leaf or palm frond along a smooth centre line: a point at its tip, widest in the middle"""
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

def mirror(g, cx, facing):
    """A shape or line drawn facing right, turned to face left about x = cx when `facing` is -1"""
    return g if facing > 0 else affinity.scale(g, -1, 1, origin=(cx, 0))


def date_palm(page, name, bx, by, h, lean, dates=(ORANGE, MUSTARD), frond_c=LEAF_GREEN, back_c=FOREST):
    """A date palm: a curved ringed trunk, a crown of drooping fronds (the far ones darker) and two bunches of dates
    hanging under it"""
    tx, ty = bx + lean, by - h
    centre = [(tx, ty + 10), (bx + lean * 0.8, by - h * 0.66), (bx + lean * 0.35, by - h * 0.33), (bx, by + 6)]
    page.add(f'{name}-trunk', ribbon(centre, 34, 58), BROWN)
    line = spline(centre, n=18)
    for i in range(6, len(line) - 4, 7):
        (x, y), (x2, y2) = line[i], line[i + 1]
        d = math.hypot(x2 - x, y2 - y) or 1
        nx, ny = -(y2 - y) / d, (x2 - x) / d
        w = 17 + 12 * i / len(line)
        page.detail([(x - nx * w, y - ny * w - 6), (x, y + 4), (x + nx * w, y + ny * w - 6)], inside=f'{name}-trunk')
    L = h * 0.5

    def frond(ex, ey, lift, wide):
        return leaf([(tx, ty), (tx + ex * L * 0.45, ty + ey * L * 0.45 - lift * L), (tx + ex * L * 0.8, ty + ey * L * 0.8 - lift * L * 0.45),
                     (tx + ex * L, ty + ey * L)], wide * L)
    back = [frond(-0.95, 0.02, 0.2, 0.26), frond(0.95, 0.02, 0.2, 0.26), frond(0.35, -0.75, 0.05, 0.24), frond(-0.4, -0.7, 0.05, 0.24)]
    page.add(f'{name}-crown-back', smooth(unary_union(back), 2), back_c)
    fronts = [(-1.0, 0.42, 0.22, 0.28), (1.0, 0.42, 0.22, 0.28), (-0.78, -0.22, 0.12, 0.27), (0.8, -0.2, 0.12, 0.27),
              (-0.55, 0.72, 0.12, 0.25), (0.55, 0.72, 0.12, 0.25), (0.05, -0.6, 0.02, 0.24)]
    for k, (ex, ey, lift, wide) in enumerate(fronts, 1):
        page.add(f'{name}-frond-{k}', frond(ex, ey, lift, wide), frond_c)
        mid = spline([(tx + ex * L * 0.12, ty + ey * L * 0.12), (tx + ex * L * 0.45, ty + ey * L * 0.45 - lift * L),
                      (tx + ex * L * 0.8, ty + ey * L * 0.8 - lift * L * 0.45), (tx + ex * L * 0.93, ty + ey * L * 0.93)])
        page.detail(mid, inside=f'{name}-frond-{k}')
    # Two bunches of dates hanging under the crown, each date's lower edge drawn in
    r = max(h * 0.028, 10)
    for k, side in enumerate((-1, 1), 1):
        bx0, by0 = tx + side * L * 0.2, ty + r * 1.6
        dates_at = []
        for row, count in enumerate((4, 5, 4, 3, 2)):
            for j in range(count):
                dates_at.append((bx0 + (j - (count - 1) / 2) * r * 1.75, by0 + row * r * 1.5))
        bunch = smooth(unary_union([circle(x, y, r) for x, y in dates_at]), 2)
        page.add(f'{name}-dates-{k}', bunch, dates[(k - 1) % len(dates)])
        for x, y in dates_at:
            page.detail(arc(x, y, r * 0.95, 20, 160, 8), inside=f'{name}-dates-{k}')


def camel(page, name, cx, gy, s, facing=1, colour=SAND, blanket=ROSE):
    """A camel resting on the sand with its legs folded under it, its long neck up and a blanket over its hump. It
    has a calm eye, a nostril and a little mouth."""
    m = lambda g: mirror(g, cx, facing)
    # The body with its tall hump, the folded legs tucked under it and the neck rising from the chest, as one shape
    neck = ribbon([(cx + 90 * s, gy - 80 * s), (cx + 165 * s, gy - 110 * s), (cx + 198 * s, gy - 175 * s), (cx + 214 * s, gy - 214 * s)], 84 * s, 52 * s)
    body = unary_union([ellipse(cx, gy - 70 * s, 140 * s, 58 * s), ellipse(cx - 20 * s, gy - 120 * s, 86 * s, 68 * s),
                        rounded(cx - 136 * s, gy - 64 * s, 250 * s, 64 * s, 30 * s), neck])
    body = page.add(name, m(smooth(body, 8)), colour)
    # The blanket across its back below the top of the hump, with a scalloped hem
    hem = [(cx - 104 * s + k * 26 * s, gy - 74 * s + (13 * s if k % 2 else 0)) for k in range(8)]
    cover = Polygon([(cx - 104 * s, gy - 150 * s)] + hem + [(cx + 78 * s, gy - 150 * s)])
    page.add(f'{name}-blanket', m(smooth(cover.intersection(m(body)), 3)), blanket)
    page.detail(list(m(LineString([(cx - 90 * s, gy - 128 * s), (cx + 66 * s, gy - 128 * s)])).coords), inside=f'{name}-blanket')
    # The front legs folded under the chest
    page.add(f'{name}-legs', m(rounded(cx + 40 * s, gy - 54 * s, 140 * s, 56 * s, 26 * s)), colour)
    page.detail(list(m(LineString([(cx + 112 * s, gy - 48 * s), (cx + 106 * s, gy - 4 * s)])).coords), inside=f'{name}-legs')
    head = ellipse(cx + 244 * s, gy - 226 * s, 54 * s, 29 * s, rot=12)
    ear = ellipse(cx + 212 * s, gy - 254 * s, 9 * s, 16 * s, rot=-25)
    page.add(f'{name}-head', m(smooth(unary_union([head, ear]), 3)), colour)
    eye = Point(cx + 238 * s, gy - 236 * s).buffer(6.5 * s).exterior
    nostril = LineString([(cx + 284 * s, gy - 226 * s), (cx + 288 * s, gy - 219 * s)])
    mouth = LineString(arc(cx + 278 * s, gy - 212 * s, 12 * s, 30, 100, 6))
    for g in (eye, nostril, mouth):
        page.detail(list(m(g).coords), inside=f'{name}-head')
    # The folded legs and a little tail
    # The back leg's haunch drawn on the body
    page.detail(list(m(LineString(spline([(cx - 126 * s, gy - 22 * s), (cx - 100 * s, gy - 62 * s), (cx - 56 * s, gy - 58 * s), (cx - 34 * s, gy - 18 * s)]))).coords), inside=name)
    page.detail(list(m(LineString([(cx - 136 * s, gy - 84 * s), (cx - 160 * s, gy - 50 * s), (cx - 156 * s, gy - 34 * s)])).coords))


def well(page, name, wx, wy, s=1.0, roof=CORAL, bucket=SKY_BLUE):
    """A round stone well with a wooden frame, a little roof and a bucket on its rope"""
    rw, top = 100 * s, wy - 120 * s
    walls = page.add(name, unary_union([rect(wx - rw, top, 2 * rw, wy - top), ellipse(wx, wy, rw, 26 * s)]), LIGHT_GREY)
    # Stones in courses that follow the curve of the wall
    rows = 4
    for r in range(1, rows):
        y = top + (wy - top) * r / rows
        page.detail([(wx + rw * math.cos(math.radians(a)), y + 26 * s * math.sin(math.radians(a))) for a in range(0, 181, 15)], inside=name)
    for r in range(rows):
        y0 = top + (wy - top) * r / rows
        y1 = top + (wy - top) * (r + 1) / rows
        for k, u in enumerate((-0.62, -0.05, 0.55) if r % 2 == 0 else (-0.35, 0.28, 0.8)):
            x = wx + rw * u
            dy = 26 * s * math.sqrt(max(1 - u * u, 0))
            page.detail([(x, y0 + dy), (x, y1 + dy)], inside=name)
    page.add(f'{name}-rim', ellipse(wx, top, rw + 10 * s, 30 * s), GREY)
    page.detail(list(ellipse(wx, top, rw - 18 * s, 15 * s).exterior.coords), inside=f'{name}-rim')
    # The frame: two posts and a bar, then the rope, the bucket and the roof
    pw = 24 * s
    frame = unary_union([rect(wx - rw + 4 * s, top - 150 * s, pw, 150 * s + 8 * s), rect(wx + rw - 4 * s - pw, top - 150 * s, pw, 150 * s + 8 * s),
                         rect(wx - rw - 6 * s, top - 140 * s, 2 * rw + 12 * s, 20 * s)])
    page.add(f'{name}-frame', frame, BROWN)
    page.detail([(wx, top - 120 * s), (wx, top - 76 * s)])
    page.add(f'{name}-bucket', smooth(poly((wx - 32 * s, top - 76 * s), (wx + 32 * s, top - 76 * s), (wx + 24 * s, top - 22 * s), (wx - 24 * s, top - 22 * s)), 3), bucket)
    page.detail([(wx - 30 * s, top - 62 * s), (wx + 30 * s, top - 62 * s)], inside=f'{name}-bucket')
    page.add(f'{name}-roof', smooth(poly((wx - rw - 50 * s, top - 132 * s), (wx, top - 220 * s), (wx + rw + 50 * s, top - 132 * s)), 4), roof)


def stone(cx, cy, w, h):
    return blob([(cx - w / 2, cy), (cx - w * 0.3, cy - h * 0.48), (cx + w * 0.15, cy - h / 2), (cx + w / 2, cy - h * 0.1), (cx + w * 0.35, cy + h * 0.4),
                 (cx - w * 0.2, cy + h * 0.45)])


def oasis():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), BABY_BLUE)
    p.add('r-sun', circle(210, 120, 62), SUNFLOWER)
    for k in range(8):
        a = k * math.pi / 4 + math.pi / 8
        p.detail([(210 + math.cos(a) * 82, 120 + math.sin(a) * 82), (210 + math.cos(a) * 106, 120 + math.sin(a) * 106)])
    p.add('r-cloud-1', wisp(820, 100, 240, 46), CREAM)
    p.add('r-cloud-2', cumulus(1470, 170, 220, 84), CREAM)
    # Dunes far and near, each with a shady side
    p.add('r-dune-far', land([(0, 470), (300, 420), (650, 475), (1000, 430), (1350, 470), (1600, 440)]), PEACH)
    p.add('r-dune-mid', land([(0, 560), (420, 505), (820, 548), (1200, 500), (1600, 540)]), SAND)
    masjid(p, 'r-masjid', 1450, 478, 0.6, (CREAM, SKY_BLUE, BUTTER_YELLOW, SKY_BLUE), minaret='left', side_domes=False)
    # The oasis: grass round a pool, reeds at its edges, and the palms behind
    p.add('r-oasis-grass', blob([(330, 640), (500, 560), (800, 545), (1110, 565), (1260, 640), (1080, 720), (780, 735), (480, 720)]), SOFT_GREEN)
    date_palm(p, 'r-palm-1', 450, 610, 420, -60)
    date_palm(p, 'r-palm-2', 800, 575, 330, 25, dates=(BROWN, ORANGE))
    date_palm(p, 'r-palm-3', 1110, 615, 400, 40, dates=(MUSTARD, ORANGE))
    p.add('r-pool', blob([(470, 655), (620, 610), (800, 600), (1000, 612), (1130, 650), (980, 690), (790, 700), (600, 690)]), TURQUOISE)
    for x, y in ((620, 640), (820, 660), (980, 640)):
        p.detail([(x, y), (x + 80, y)], inside='r-pool')
    p.add('r-reeds-1', blades(400, 668, 110, n=5, spread=60, lean=-10), FOREST)
    p.add('r-reeds-2', blades(1150, 676, 100, n=4, spread=50, lean=10), FOREST)
    # The sand in front, with ripples, a few stones, the well and two camels resting together
    p.add('r-sand', land([(0, 735), (400, 712), (800, 745), (1200, 722), (1600, 705)]), BUTTER_YELLOW)
    for x, y in ((80, 800), (420, 880), (760, 790), (1120, 880), (1480, 790)):
        p.detail(spline([(x, y), (x + 40, y - 8), (x + 90, y - 4), (x + 140, y - 12)]), inside='r-sand')
    well(p, 'r-well', 1420, 830, 0.9)
    camel(p, 'r-camel-1', 300, 870, 0.85, facing=1, colour=SAND, blanket=ROSE)
    camel(p, 'r-camel-2', 960, 880, 0.85, facing=-1, colour=MUSTARD, blanket=SKY_BLUE)
    for i, (x, y, w, h) in enumerate([(640, 865, 80, 52), (1220, 880, 70, 46)], 1):
        p.add(f'r-stone-{i}', stone(x, y, w, h), GREY)
    return trimmed(p)



def forget_me_not(page, name, cx, cy, r, colour, middle=SUNFLOWER, rot=0):
    """A big forget-me-not: five round petals with a line between each pair, and a round middle"""
    angles = [math.radians(rot - 90 + 72 * k) for k in range(5)]
    petals = unary_union([circle(cx + 0.56 * r * math.cos(a), cy + 0.56 * r * math.sin(a), 0.47 * r) for a in angles])
    page.add(name, smooth(petals, 2), colour)
    for a in angles:
        b = a + math.radians(36)
        page.detail([(cx + 0.3 * r * math.cos(b), cy + 0.3 * r * math.sin(b)), (cx + 0.72 * r * math.cos(b), cy + 0.72 * r * math.sin(b))], inside=name)
    page.add(f'{name}-middle', circle(cx, cy, max(0.27 * r, 24)), middle)

def flower_stem(cx, cy, base, lean=0, leaves=((-1, 0.75), (1, 0.55)), s=1.0):
    """A flower's stem from its head down to the ground, with long leaves, as one shape"""
    stem = ribbon([(cx, cy), (cx + lean * 0.5, (cy + base) / 2), (cx + lean, base + 10)], 16 * s, 22 * s)
    parts = [stem]
    for side, t in leaves:
        y = cy + (base - cy) * t
        x = cx + lean * t * 0.9
        if not 40 < x + side * 190 * s < W - 40:
            continue
        parts.append(leaf([(x, y), (x + side * 60 * s, y - 50 * s), (x + side * 130 * s, y - 70 * s), (x + side * 190 * s, y - 120 * s)], 52 * s))
    return smooth(unary_union(parts), 2)


def flower_meadow():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), BABY_BLUE)
    p.add('r-sun', circle(1180, 120, 58), BUTTER_YELLOW)
    p.add('r-cloud-1', cumulus(440, 190, 300, 110), CREAM)
    p.add('r-cloud-2', cumulus(1420, 230, 260, 96), CREAM)
    p.add('r-cloud-3', wisp(860, 110, 210, 44), CREAM)
    birds(p, [(620, 250, 1.1), (690, 220, 0.9), (1000, 260, 1.0)])
    # Rolling hills, and the green hill in the middle with the little white masjid on top
    p.add('r-far-hills', land([(0, 470), (300, 430), (600, 480), (1000, 500), (1300, 440), (1600, 470)]), SOFT_GREEN)
    p.add('r-hill', land([(260, 640), (520, 520), (800, 478), (1080, 520), (1340, 640)]), LEAF_GREEN)
    leafy_tree(p, 'r-tree-1', 590, 530, 150, FOREST)
    leafy_tree(p, 'r-tree-2', 1010, 528, 140, FOREST)
    masjid(p, 'r-masjid', 800, 486, 0.85, (CREAM, CREAM, LIGHT_GREY, SKY_BLUE), minaret='right', side_domes=False)
    p.add('r-meadow', land([(0, 640), (400, 610), (800, 650), (1200, 615), (1600, 630)]), LIME)
    # The giant forget-me-nots, the far ones first
    flowers = [  # x, y, size, petals, lean of the stem
        (470, 560, 92, LAVENDER, -20), (1130, 570, 96, BABY_BLUE, 20),
        (120, 520, 130, SKY_BLUE, 30), (1480, 500, 135, PURPLE, -30),
        (650, 740, 86, BLUSH_PINK, 10), (960, 750, 90, SKY_BLUE, -10),
        (330, 700, 150, BABY_BLUE, -10), (1270, 690, 150, LAVENDER, 10),
        (80, 830, 110, PURPLE, 0), (800, 850, 110, BUBBLEGUM, 0), (1540, 830, 105, SKY_BLUE, 0),
    ]
    for i, (x, y, r, c, lean) in enumerate(flowers, 1):
        side = -1 if x > 800 else 1
        p.add(f'r-flower-{i}-stem', flower_stem(x, y, 905, lean, ((side, 0.7), (-side, 0.45)) if y < 800 else ((side, 0.5),), s=r / 130), FOREST if i % 2 else LEAF_GREEN)
        forget_me_not(p, f'r-flower-{i}', x, y, r, c, SUNFLOWER if i % 3 else BUTTER_YELLOW, rot=(i * 17) % 72)
    return trimmed(p)



def little_flower(page, inside, x, y, r=19):
    """A tiny five-petalled flower drawn in, like a blossom on a branch or a petal fallen in the grass"""
    page.detail([(x + r * (0.62 + 0.38 * math.cos(5 * t)) * math.cos(t), y + r * (0.62 + 0.38 * math.cos(5 * t)) * math.sin(t))
                 for t in [2 * math.pi * k / 40 - math.pi / 2 for k in range(41)]], inside=inside)

def blossom_tree(page, name, cx, base, clumps, colours, trunk=BROWN):
    """A big blossom tree: a trunk forking into branches, under clumps of blossom with little flowers drawn in"""
    top = base - 300
    parts = [ribbon([(cx, top), (cx - 4, base - 150), (cx + 6, base + 6)], 60, 96)]
    for x, y, r in clumps[3:]:
        parts.append(ribbon([(x, y), ((x + cx) / 2, (y + top) / 2 + 10), (cx, top + 40)], 22, 46))
    page.add(f'{name}-trunk', smooth(unary_union(parts), 4), trunk)
    page.detail(spline([(cx + 10, base - 30), (cx + 18, base - 120), (cx + 8, base - 230)]), inside=f'{name}-trunk')
    for k, (x, y, r) in enumerate(clumps, 1):
        puffs = unary_union([circle(x, y, r), circle(x - r * 0.72, y + r * 0.22, r * 0.66), circle(x + r * 0.72, y + r * 0.18, r * 0.68),
                             circle(x - r * 0.3, y - r * 0.5, r * 0.6), circle(x + r * 0.35, y - r * 0.45, r * 0.62)])
        rid = f'{name}-blossom-{k}'
        page.add(rid, smooth(puffs, 3), colours[(k - 1) % len(colours)])
        for dx, dy in ((-0.45, -0.05), (0.4, 0.3), (0.15, -0.6), (-0.2, 0.6)):
            little_flower(page, rid, x + dx * r, y + dy * r)


def village_masjid(page, name, cx, base, w, h, wall=CREAM, dome_c=SKY_BLUE, door=LEAF_GREEN, glass=SKY_BLUE, trim=BUTTER_YELLOW):
    """A small village masjid: a plain hall with one dome on a drum, an arched green door with a step, and two arched
    windows"""
    drum_h = 60
    dome_w = w * 0.5
    page.add(f'{name}-dome', onion_dome(cx, base - h - drum_h + 6, dome_w, dome_w * 0.78), dome_c)
    top = base - h - drum_h - dome_w * 0.78 + 6
    page.detail([(cx, top), (cx, top - 34)])
    page.detail([(cx - 14, top - 36), (cx, top - 52), (cx + 14, top - 36)])
    page.add(f'{name}-drum', rect(cx - dome_w * 0.4, base - h - drum_h, dome_w * 0.8, drum_h), trim)
    page.add(f'{name}-roof', rect(cx - w / 2 - 14, base - h - 10, w + 28, 44), trim)
    page.add(name, rect(cx - w / 2, base - h + 34, w, h - 34), wall)
    page.add(f'{name}-door', pointed_arch(cx - 40, base, 80, 130), door)
    page.detail([(cx, base - 92), (cx, base - 4)], inside=f'{name}-door')
    for k, dx in enumerate((-w * 0.3, w * 0.3), 1):
        page.add(f'{name}-window-{k}', pointed_arch(cx + dx - 26, base - 46, 52, 82), glass)
    page.add(f'{name}-step', rect(cx - 62, base - 4, 124, 40), LIGHT_GREY)


def raised_bed(page, name, x, y, w, h=100, depth=46, side=50, wood=BROWN, end=CHOCOLATE, soil=CHOCOLATE, sprouts=4, sprout_c=(LEAF_GREEN, LIME)):
    """A raised wooden garden bed seen from the front: its soil on top, the planks of its front and end, and little
    seedlings in a row"""
    page.add(f'{name}-soil', poly((x + side, y - depth), (x + w + side, y - depth), (x + w, y), (x, y)), soil)
    step = w / sprouts
    for k in range(sprouts):
        sx, sy = x + step * (k + 0.5) + side * 0.5, y - depth * 0.45
        stem = rect(sx - 5, sy - 46, 10, 50)
        pair = unary_union([stem, ellipse(sx - 24, sy - 52, 26, 13, rot=-28), ellipse(sx + 24, sy - 58, 26, 13, rot=26)])
        page.add(f'{name}-seedling-{k + 1}', smooth(pair, 2), sprout_c[k % len(sprout_c)])
    page.add(f'{name}-end', poly((x + w, y), (x + w + side, y - depth), (x + w + side, y - depth + h), (x + w, y + h)), end)
    page.add(name, rect(x, y, w, h), wood)
    for k in (1, 2):
        page.detail([(x, y + h * k / 3), (x + w, y + h * k / 3)], inside=name)
    for u in (0.33, 0.7):
        page.detail([(x + w * u, y + h * 0.66), (x + w * u, y + h)], inside=name)
        page.detail([(x + w * (u - 0.12), y), (x + w * (u - 0.12), y + h * 0.33)], inside=name)


def watering_can(page, name, x, base, colour=SKY_BLUE, facing=1):
    m = lambda g: mirror(g, x, facing)
    body = rounded(x - 50, base - 80, 100, 80, 14)
    spout = poly((x + 44, base - 30), (x + 118, base - 104), (x + 128, base - 92), (x + 50, base - 10))
    handle = rect(x - 40, base - 112, 80, 40).difference(rect(x - 24, base - 98, 48, 30))
    page.add(name, m(smooth(unary_union([body, spout, handle, rounded(x + 108, base - 116, 34, 28, 10)]), 2)), colour)
    page.detail(list(m(LineString([(x - 50, base - 56), (x + 46, base - 56)])).coords), inside=name)


def blossom_masjid():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), BABY_BLUE)
    p.add('r-sun', circle(1460, 110, 56), SUNFLOWER)
    p.add('r-cloud-1', cumulus(860, 170, 300, 110), CREAM)
    p.add('r-cloud-2', wisp(1180, 90, 200, 42), CREAM)
    p.add('r-far-hills', land([(0, 470), (300, 490), (520, 480), (800, 440), (1100, 470), (1400, 430), (1600, 450)]), SOFT_GREEN)
    for i, (x, base, h) in enumerate([(690, 520, 130), (820, 512, 150), (950, 522, 125)], 1):
        leafy_tree(p, f'r-far-tree-{i}', x, base, h, LEAF_GREEN if i % 2 else FOREST)
    p.add('r-grass', land([(0, 520), (400, 540), (800, 520), (1200, 570), (1600, 560)]), LIME)
    # The path from the door, winding down past the beds to the front
    path = ribbon([(1230, 612), (1222, 676), (1130, 740), (1010, 800), (950, 860), (930, 930)], 82, 220)
    p.add('r-path', path.buffer(-12).buffer(24).buffer(-12), SAND)
    village_masjid(p, 'r-masjid', 1230, 600, 320, 180)
    p.add('r-bush-1', bush(1030, 604, 140), LEAF_GREEN)
    p.add('r-bush-2', bush(1440, 606, 150), FOREST)
    # The blossom tree on the left, petals fallen in the grass under it
    blossom_tree(p, 'r-tree', 300, 640, [(310, 150, 110), (140, 260, 100), (480, 250, 105), (200, 380, 100), (430, 390, 100)],
                 (BLUSH_PINK, BUBBLEGUM, BLUSH_PINK, BUBBLEGUM, BLUSH_PINK))
    for x, y in ((110, 600), (190, 650), (480, 625), (660, 600), (560, 665), (45, 690)):
        little_flower(p, 'r-grass', x, y, 17)
    # The raised beds of seedlings either side of the path, and a watering can
    raised_bed(p, 'r-bed-1', 80, 770, 460, sprouts=4)
    raised_bed(p, 'r-bed-2', 1190, 790, 300, sprouts=3, sprout_c=(LIME, LEAF_GREEN))
    watering_can(p, 'r-can', 690, 885, SKY_BLUE, facing=-1)
    return trimmed(p)



def pomegranate(cx, cy, r):
    """A round pomegranate with its little crown on top"""
    crown = poly((cx - 0.34 * r, cy - 0.7 * r), (cx - 0.42 * r, cy - 1.22 * r), (cx - 0.14 * r, cy - 1.0 * r), (cx, cy - 1.28 * r),
                 (cx + 0.14 * r, cy - 1.0 * r), (cx + 0.42 * r, cy - 1.22 * r), (cx + 0.34 * r, cy - 0.7 * r))
    return smooth(unary_union([circle(cx, cy, r), crown]), 2)

def fig(cx, cy, r, tilt=0):
    """A fig: plump and round at the bottom, with a short soft neck at the top"""
    g = smooth(unary_union([circle(cx, cy, r), ellipse(cx, cy - 0.8 * r, 0.42 * r, 0.62 * r)]), 5)
    return affinity.rotate(g, tilt, origin=(cx, cy))

def basket(page, name, cx, base, w, fruits, wicker=MUSTARD, handle=BROWN):
    """A woven basket with a handle, heaped with fruit: `fruits` is a list of (shape, colour), drawn back to front"""
    h = w * 0.42
    top = base - h
    ring = ellipse(cx, top + 4, w * 0.42, w * 0.62).difference(ellipse(cx, top + 4, w * 0.42 - 20, w * 0.62 - 20))
    page.add(f'{name}-handle', ring.intersection(box(0, 0, W, top + 4)), handle)
    for k, (shape, colour) in enumerate(fruits, 1):
        page.add(f'{name}-fruit-{k}', shape, colour)
    body = smooth(poly((cx - w / 2, top), (cx + w / 2, top), (cx + w * 0.4, base), (cx - w * 0.4, base)), 8)
    page.add(name, body, wicker)
    page.add(f'{name}-rim', rounded(cx - w / 2 - 8, top - 14, w + 16, 40, 18), handle)
    for k in range(1, 3):
        y = top + 26 + (h - 26) * k / 3
        page.detail([(cx - w, y), (cx + w, y)], inside=name)
    for k in range(-3, 4):
        x = cx + k * w * 0.13
        page.detail([(x, top + 30), (x * 0.92 + cx * 0.08, base)], inside=name)

def olive_tree(page, name, cx, base, h, crown_c=SOFT_GREEN, trunk=GREY):
    """An olive tree: one stout, gnarled trunk that leans and forks near the top, with lines in its bark, under a
    broad crown of many small rounded clumps"""
    fork = base - h * 0.3
    stem = ribbon([(cx + 6, fork), (cx + 24, base - h * 0.2), (cx - 14, base - h * 0.1), (cx, base + 6)], 62, 104)
    left = ribbon([(cx - 70, base - h * 0.52), (cx - 34, base - h * 0.4), (cx - 4, fork + 10)], 30, 52)
    right = ribbon([(cx + 80, base - h * 0.54), (cx + 50, base - h * 0.42), (cx + 14, fork + 10)], 30, 52)
    foot = ellipse(cx, base - 6, 74, 18)
    page.add(f'{name}-trunk', smooth(unary_union([stem, left, right, foot]), 6), trunk)
    page.detail(spline([(cx - 20, base - 8), (cx - 26, base - h * 0.07), (cx - 10, base - h * 0.14)]), inside=f'{name}-trunk')
    page.detail(spline([(cx + 22, fork + 8), (cx + 26, base - h * 0.24), (cx + 16, base - h * 0.32)]), inside=f'{name}-trunk')
    clumps = [(-0.44, -0.6, 0.11), (-0.34, -0.72, 0.13), (-0.17, -0.82, 0.14), (0.02, -0.86, 0.15), (0.2, -0.82, 0.14),
              (0.36, -0.72, 0.13), (0.46, -0.6, 0.11), (0.33, -0.54, 0.12), (0.12, -0.55, 0.13), (-0.1, -0.55, 0.13),
              (-0.3, -0.54, 0.12), (0, -0.68, 0.2), (-0.22, -0.66, 0.16), (0.22, -0.66, 0.16)]
    crown = unary_union([circle(cx + dx * h, base + dy * h, r * h) for dx, dy, r in clumps])
    page.add(name, smooth(crown, 2), crown_c)

def fig_tree(page, name, cx, base, h, colour=FOREST, trunk=BROWN):
    """A fig tree: a short trunk under a wide crown of five big rounded lobes, like a fig leaf"""
    tw = 0.14 * h
    page.add(f'{name}-trunk', smooth(Polygon([(cx - tw * 0.85, base + 6), (cx - tw * 0.5, base - 0.1 * h), (cx - tw * 0.45, base - 0.5 * h),
                                              (cx + tw * 0.45, base - 0.5 * h), (cx + tw * 0.5, base - 0.1 * h), (cx + tw * 0.85, base + 6)]), 3), trunk)
    lobes = [(-0.46, -0.52, 0.17), (-0.27, -0.76, 0.19), (0, -0.86, 0.2), (0.27, -0.76, 0.19), (0.46, -0.52, 0.17)]
    middle = ellipse(cx, base - 0.58 * h, 0.4 * h, 0.2 * h)
    crown = unary_union([circle(cx + dx * h, base + dy * h, r * h) for dx, dy, r in lobes] + [middle])
    page.add(name, smooth(crown, 1.5), colour)


def orchard():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), BABY_BLUE)
    p.add('r-sun', circle(1470, 100, 56), SUNFLOWER)
    p.add('r-cloud-1', cumulus(250, 150, 280, 104), CREAM)
    p.add('r-cloud-2', cumulus(800, 110, 240, 90), CREAM)
    # Far hills with a little masjid, the field behind, and the low stone wall round the orchard
    p.add('r-far-hills', land([(0, 470), (350, 430), (700, 460), (1060, 400), (1400, 450), (1600, 430)]), SOFT_GREEN)
    masjid(p, 'r-masjid', 1050, 418, 0.62, (CREAM, LEAF_GREEN, BUTTER_YELLOW, SKY_BLUE), minaret='right', side_domes=False)
    p.add('r-field', land([(0, 530), (400, 515), (800, 530), (1200, 505), (1600, 520)]), LIME)
    top, bottom = 566, 664
    caps = [ellipse(x, top + 22, 52 + (k % 3) * 8, 26) for k, x in enumerate(range(20, 1660, 104))]
    p.add('r-wall', smooth(unary_union(caps + [box(0, top + 20, W, bottom)]), 2), LIGHT_GREY)
    for k, x in enumerate(range(20, 1660, 104)):
        p.detail([(x + 56 + (k % 3) * 8, top + 14), (x + 54, top + 46)], inside='r-wall')
    mid = top + 46 + (bottom - top - 46) / 2
    p.detail([(0, top + 46)] + [(x, top + 46 + (6 if k % 2 else 0)) for k, x in enumerate(range(60, 1640, 120))], inside='r-wall')
    p.detail([(0, mid + 4)] + [(x, mid + (5 if k % 2 else -2)) for k, x in enumerate(range(90, 1640, 150))], inside='r-wall')
    for k, x in enumerate(range(40, 1640, 92)):
        y0, y1 = (top + 46, mid) if k % 2 else (mid, bottom)
        p.detail([(x, y0), (x + 4, y1)], inside='r-wall')
    p.add('r-grass', land([(0, 650), (400, 660), (800, 648), (1200, 662), (1600, 650)]), SOFT_GREEN)
    # The three trees: pomegranate, fig and olive, each hung with its fruit
    leafy_tree(p, 'r-pomegranate-tree', 260, 700, 400, LEAF_GREEN)
    for i, (x, y) in enumerate([(170, 420), (300, 360), (370, 460), (200, 530), (270, 470)], 1):
        p.add(f'r-pomegranate-{i}', pomegranate(x, y, 28), RED)
    fig_tree(p, 'r-fig-tree', 790, 690, 400, FOREST)
    for i, (x, y, t) in enumerate([(650, 470, -12), (735, 400, -6), (860, 395, 8), (930, 470, 14), (790, 490, 0)], 1):
        p.add(f'r-fig-{i}', fig(x, y, 27, t), PURPLE)
        p.detail(list(affinity.rotate(LineString([(x, y - 27 * 1.38), (x + 5, y - 27 * 1.8)]), t, origin=(x, y)).coords))
    olive_tree(p, 'r-olive-tree', 1340, 700, 440)
    for i, (x, y) in enumerate([(1200, 430), (1300, 370), (1425, 395), (1385, 468), (1260, 460), (1500, 440)], 1):
        p.add(f'r-olive-{i}', ellipse(x, y, 21, 26, rot=(i % 3 - 1) * 18), FOREST if i % 2 else LEAF_GREEN)
        p.detail([(x, y - 26), (x + 4, y - 40)])
    # Baskets of fruit on the grass in front, and a fruit or two fallen in the grass
    basket(p, 'r-basket-1', 500, 875, 200, [(pomegranate(x, y, 30), RED) for x, y in ((455, 770), (545, 770), (500, 748))], wicker=MUSTARD)
    basket(p, 'r-basket-2', 1050, 880, 200, [(fig(x, y, 30, t), PURPLE) for x, y in ((1000, 776), (1100, 776), (1050, 756))
                                              for t in [(x - 1050) * 0.3]], wicker=SAND)
    basket(p, 'r-basket-3', 1480, 878, 184, [(ellipse(x, y, 27, 34, rot=r), c) for x, y, r, c in
                                              ((1432, 774, -24, FOREST), (1528, 774, 24, LEAF_GREEN), (1480, 756, 0, LIME))], wicker=MUSTARD)
    p.add('r-fallen-1', pomegranate(130, 840, 28), RED)
    p.add('r-fallen-2', fig(770, 850, 26, 70), PURPLE)
    grass_strokes(p, 'r-grass', [(300, 770), (660, 720), (880, 800), (1250, 760), (1330, 860), (110, 720)])
    return trimmed(p)



def petal_flower(page, name, cx, cy, r, n, petal_c, middle_c, middle=0.36, rot=0, petal_w=0.36):
    """A big flower with `n` long rounded petals in one ring, and a round middle"""
    petals = []
    for k in range(n):
        a = math.radians(rot + 360 * k / n)
        petals.append(ellipse(cx + 0.6 * r * math.cos(a), cy + 0.6 * r * math.sin(a), 0.42 * r, petal_w * r * math.pi / n * 2.2, rot=math.degrees(a)))
    page.add(name, smooth(unary_union(petals), 2), petal_c)
    for k in range(n):
        a = math.radians(rot + 360 * (k + 0.5) / n)
        page.detail([(cx + middle * r * math.cos(a), cy + middle * r * math.sin(a)), (cx + 0.78 * r * math.cos(a), cy + 0.78 * r * math.sin(a))], inside=name)
    page.add(f'{name}-middle', circle(cx, cy, middle * r), middle_c)

def sunflower(page, name, cx, cy, r, base, lean=0):
    """A tall sunflower: its stem and two broad leaves, two rings of petals, and a big seedy middle"""
    stem = ribbon([(cx, cy), (cx + lean * 0.5, (cy + base) / 2), (cx + lean, base + 10)], 26, 36)
    y1, y2 = cy + (base - cy) * 0.5, cy + (base - cy) * 0.72
    leaves = [leaf([(cx + lean * 0.5, y1), (cx + lean * 0.5 - 80, y1 - 40), (cx + lean * 0.5 - 170, y1 - 30), (cx + lean * 0.5 - 220, y1 - 80)], 90),
              leaf([(cx + lean * 0.7, y2), (cx + lean * 0.7 + 80, y2 - 40), (cx + lean * 0.7 + 170, y2 - 30), (cx + lean * 0.7 + 220, y2 - 80)], 90)]
    page.add(f'{name}-stem', smooth(unary_union([stem] + leaves), 2), LEAF_GREEN)
    for lf, sgn, y in ((leaves[0], -1, y1), (leaves[1], 1, y2)):
        x0 = cx + lean * (0.5 if sgn < 0 else 0.7)
        page.detail(spline([(x0 + sgn * 20, y - 6), (x0 + sgn * 90, y - 38), (x0 + sgn * 170, y - 34), (x0 + sgn * 205, y - 72)]), inside=f'{name}-stem')
    back = [ellipse(cx + 0.66 * r * math.cos(a), cy + 0.66 * r * math.sin(a), 0.4 * r, 0.16 * r, rot=math.degrees(a))
            for a in [math.radians(360 * (k + 0.5) / 14) for k in range(14)]]
    page.add(f'{name}-petals-back', smooth(unary_union(back), 2), ORANGE)
    front = [ellipse(cx + 0.62 * r * math.cos(a), cy + 0.62 * r * math.sin(a), 0.4 * r, 0.16 * r, rot=math.degrees(a))
             for a in [math.radians(360 * k / 14) for k in range(14)]]
    page.add(f'{name}-petals', smooth(unary_union(front), 2), SUNFLOWER)
    page.add(f'{name}-middle', circle(cx, cy, 0.42 * r), BROWN)
    # The seeds, in a criss-cross of gentle curves
    for k in range(-2, 3):
        d = k * 0.15 * r
        page.detail([(cx - 0.42 * r, cy + d - 0.2 * r), (cx + 0.42 * r, cy + d + 0.2 * r)], inside=f'{name}-middle')
        page.detail([(cx - 0.42 * r, cy + d + 0.2 * r), (cx + 0.42 * r, cy + d - 0.2 * r)], inside=f'{name}-middle')

def bee(page, name, cx, cy, s, facing=1, tilt=0):
    """A big friendly bee: two wings, a round striped body with a little sting, and a round head with one eye and two
    feelers"""
    m = lambda g: affinity.rotate(mirror(g, cx, facing), tilt * facing, origin=(cx, cy))
    page.add(f'{name}-wing-1', m(ellipse(cx - 34 * s, cy - 64 * s, 34 * s, 50 * s, rot=-24)), BABY_BLUE)
    page.add(f'{name}-wing-2', m(ellipse(cx + 12 * s, cy - 68 * s, 32 * s, 48 * s, rot=16)), BABY_BLUE)
    body = m(smooth(unary_union([ellipse(cx, cy, 88 * s, 54 * s), poly((cx - 80 * s, cy - 10 * s), (cx - 112 * s, cy + 4 * s), (cx - 80 * s, cy + 18 * s))]), 3))
    page.add(name, body, SUNFLOWER)
    for k, x in enumerate((-46, 34), 1):
        band = m(box(cx + x * s - 21, cy - 70 * s, cx + x * s + 21, cy + 70 * s)).intersection(body)
        page.add(f'{name}-stripe-{k}', band, BLACK)
    hx = cx + 94 * s
    page.add(f'{name}-head', m(circle(hx, cy - 8 * s, 36 * s)), SUNFLOWER)
    page.detail(list(m(Point(hx + 10 * s, cy - 16 * s).buffer(7 * s)).exterior.coords), inside=f'{name}-head')
    for dx, tip in ((-14, (-20, -90)), (8, (34, -88))):
        x0 = hx + dx * s
        page.detail(list(m(LineString(spline([(x0, cy - 38 * s), (x0 + tip[0] * s * 0.4, cy - 68 * s), (x0 + tip[0] * s, cy + tip[1] * s)]))).coords))
        page.detail(list(m(Point(x0 + tip[0] * s, cy + tip[1] * s).buffer(5 * s)).exterior.coords))

def flight_path(page, pts, dash=20, gap=18):
    """A dotted trail through the air behind a bee"""
    line = LineString(spline(pts, n=30))
    d = 0
    while d < line.length - dash:
        seg = [line.interpolate(d + t).coords[0] for t in (0, dash / 2, dash)]
        page.detail(seg)
        d += dash + gap

def honeycomb(page, name, cx, top, w, h, cells=()):
    """A wild honeycomb hanging from its top: six-sided cells drawn in, some of them full of honey, and a drip"""
    comb = smooth(unary_union([ellipse(cx, top + h * 0.5, w / 2, h / 2), rect(cx - w * 0.36, top, w * 0.72, h * 0.3)]), 6)
    page.add(name, comb, MUSTARD)
    a = 26
    grid = []
    for col in range(-6, 7):
        for row in range(-1, 12):
            x = cx + col * a * 1.5
            y = top + row * a * math.sqrt(3) + (a * math.sqrt(3) / 2 if col % 2 else 0)
            grid.append((col, row, x, y))
    for col, row, x, y in grid:
        hexagon = [(x + a * math.cos(math.radians(60 * k)), y + a * math.sin(math.radians(60 * k))) for k in range(7)]
        if (col, row) in cells:
            page.add(f'{name}-honey-{cells.index((col, row)) + 1}', Polygon(hexagon[:-1]).intersection(comb.buffer(-4)), ORANGE)
        else:
            page.detail(hexagon, inside=name)
    bottom = top + h
    drip = smooth(unary_union([circle(cx + 20, bottom + 42, 25), poly((cx + 6, bottom - 20), (cx + 34, bottom - 20), (cx + 42, bottom + 34), (cx - 2, bottom + 34))]), 8)
    page.add(f'{name}-drip', drip, ORANGE)


def honey_bees():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), BABY_BLUE)
    p.add('r-cloud-1', cumulus(560, 130, 250, 92), CREAM)
    p.add('r-cloud-2', wisp(880, 60, 180, 40), CREAM)
    p.add('r-far-hills', land([(0, 540), (300, 500), (650, 530), (1000, 490), (1300, 520), (1600, 500)]), SOFT_GREEN)
    p.add('r-meadow', land([(0, 600), (400, 580), (800, 610), (1200, 585), (1600, 600)]), LIME)
    # The branch reaching in from the top right, with its leaves, and the honeycomb hanging from it
    p.add('r-branch', ribbon([(1620, 90), (1400, 120), (1150, 140), (900, 120)], 56, 24), BROWN)
    for i, pts in enumerate([[(1000, 130), (980, 180), (930, 210), (880, 230)], [(1080, 136), (1110, 80), (1160, 50), (1210, 40)],
                             [(1340, 124), (1360, 180), (1410, 210), (1460, 220)], [(1480, 110), (1490, 60), (1530, 30), (1580, 20)]], 1):
        p.add(f'r-leaf-{i}', leaf(pts, 54), LEAF_GREEN if i % 2 else FOREST)
        p.detail(spline(pts[:3] + [pts[3]]), inside=f'r-leaf-{i}')
    honeycomb(p, 'r-comb', 1230, 140, 250, 330, cells=((0, 3), (1, 5), (-2, 6), (2, 2), (-1, 1)))
    # The big flowers
    sunflower(p, 'r-sunflower-1', 270, 300, 170, 900, lean=20)
    sunflower(p, 'r-sunflower-2', 560, 560, 100, 900, lean=-10)
    p.add('r-cosmos-2-stem', flower_stem(820, 560, 905, 0, ((1, 0.5),), s=0.8), LEAF_GREEN)
    petal_flower(p, 'r-cosmos-2', 820, 560, 92, 8, LAVENDER, SUNFLOWER, petal_w=0.5, rot=22)
    p.add('r-daisy-1-stem', flower_stem(1080, 620, 905, 10, ((1, 0.55),), s=0.9), LEAF_GREEN)
    petal_flower(p, 'r-daisy-1', 1080, 620, 110, 10, CREAM, SUNFLOWER)
    p.add('r-cosmos-1-stem', flower_stem(1450, 600, 905, -10, ((-1, 0.6),), s=0.9), LEAF_GREEN)
    petal_flower(p, 'r-cosmos-1', 1450, 600, 120, 8, BUBBLEGUM, SUNFLOWER, petal_w=0.5)
    # Big leaves along the bottom
    for i, (x, tip, c) in enumerate([(60, (220, 720), FOREST), (420, (300, 730), LEAF_GREEN), (760, (900, 740), FOREST),
                                     (1000, (820, 750), LEAF_GREEN), (1260, (1400, 735), FOREST), (1600, (1440, 720), LEAF_GREEN)], 1):
        mx, my = (x + tip[0]) / 2, (910 + tip[1]) / 2
        pts = [(x, 910), (mx - (tip[0] - x) * 0.05, my - 20), (tip[0] - (tip[0] - x) * 0.15, tip[1] + 20), tip]
        p.add(f'r-big-leaf-{i}', leaf(pts, 120), c)
        p.detail(spline(pts), inside=f'r-big-leaf-{i}')
    p.add('r-grass', wavy_band(860, 10, 4), SOFT_GREEN)
    # The bees, with dotted trails behind them
    flight_path(p, [(478, 330), (540, 372), (606, 318)])
    bee(p, 'r-bee-1', 720, 250, 1.1, facing=1, tilt=-8)
    bee(p, 'r-bee-2', 1000, 410, 1.0, facing=-1, tilt=6)
    flight_path(p, [(880, 650), (960, 770), (1110, 790)])
    bee(p, 'r-bee-3', 1240, 730, 1.0, facing=1, tilt=-10)
    return trimmed(p)


PAGES = {'by-the-sea': by_the_sea, 'river-valley': river_valley, 'mountain-lake': mountain_lake, 'golden-hill': golden_hill, 'sunset-hills': sunset_hills,
         'oasis': oasis, 'flower-meadow': flower_meadow, 'blossom-masjid': blossom_masjid,
         'orchard': orchard, 'honey-bees': honey_bees}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
