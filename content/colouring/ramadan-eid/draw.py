# Draws the ten pages of "Ramadan and Eid" into this folder: ramadan-night.svg, iftar-table.svg, lanterns.svg,
# eid-morning.svg, eid-al-adha.svg, eid-street.svg, masjid-lights.svg, new-moon.svg, eid-prayer.svg and
# sharing-basket.svg. Warm, festive pictures in the style of the Nature book (its masjid, sheep, trees, flowers and hills
# are borrowed from nature/draw.py): crescents and stars, hanging lanterns, the food on an iftar table, an Eid gift with
# balloons, a calm sheep in a meadow, an old-town street hung with stars and crescents, a masjid strung with lights,
# rooftops at sunset watching for the new moon, prayer mats in rows on the Eid prayer ground at sunrise, and a basket
# of food to share before Eid. No people, faces or words.
#
#   python3 -B draw.py        (needs shapely; -B keeps Python's cache folder out of content/)
import importlib.util
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from draw_lib import *  # noqa: E402,F401,F403
from shapely import affinity  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
_spec = importlib.util.spec_from_file_location('nature_draw', os.path.join(HERE, '..', 'nature', 'draw.py'))
nat = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(nat)

# From the palette's more colours
CORAL, RED, BUBBLEGUM, BERRY, TURQUOISE, TEAL = '#F28C7A', '#E05555', '#F29CC0', '#C2508F', '#7FD3D0', '#3FAFA6'
NAVY, INDIGO, FOREST, LIME, MUSTARD, SAND, CHOCOLATE = '#3A5BA0', '#6C63C9', '#3E8E4F', '#B5CC52', '#E0A82E', '#E3C9A0', '#6E4A33'
CREAM = WARM_CREAM
LIGHT_GREY = '#D3D0CA'


# ---- shapes ----

def star5(cx, cy, r, turn=0):
    """A five-pointed star with softened points"""
    pts = []
    for k in range(10):
        rr = r if k % 2 == 0 else r * 0.48
        a = math.radians(-90 + turn + 36 * k)
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    return smooth(Polygon(pts), 2)

def crescent(cx, cy, r, bite=0.42, tilt=-35):
    """A crescent moon: a disc with a disc taken out of it, the bite towards `tilt` degrees"""
    a = math.radians(tilt)
    return circle(cx, cy, r).difference(circle(cx + r * bite * math.cos(a), cy + r * bite * math.sin(a), r * 0.86))

def twinkle(page, x, y, r):
    """A little four-pointed twinkle, drawn in"""
    page.detail([(x - r, y), (x + r, y)])
    page.detail([(x, y - r), (x, y + r)])

def palm(page, name, cx, base, lean, top):
    """A date palm: a bending trunk with rings drawn in, its fronds, and a bunch of dates"""
    trunk = LineString(bezier((cx + lean, base), (cx + lean * 0.6, base - (base - top) * 0.4), (cx - lean * 0.4, top + (base - top) * 0.3), (cx - lean * 0.2, top + 8))).buffer(24, cap_style=2)
    page.add(f'{name}-trunk', trunk, BROWN)
    for t in range(int(top) + 60, int(base) - 10, 52):
        page.detail([(cx - 70, t), (cx + 70, t + 10)], inside=f'{name}-trunk')
    tx, ty = cx - lean * 0.2, top
    fronds = unary_union([ellipse(tx + 82 * math.cos(math.radians(a)), ty + 46 * math.sin(math.radians(a)), 100, 25, rot=a) for a in (-160, -125, -60, -20, 20, 160)])
    page.add(f'{name}-fronds', smooth(fronds, 4), LEAF_GREEN)
    page.add(f'{name}-dates', smooth(unary_union([circle(tx + dx, ty + 34 + dy, 18) for dx, dy in ((-20, 0), (20, 0), (0, 20), (0, -10))]), 3), ORANGE)

def fanous(page, name, cx, top, s, cap_c, body_c, glass_c, trim_c, spire=False, star=False):
    """A hanging Ramadan lantern, from its ring down: the ring, a domed (or pointed) cap, a band, the body with its
    front window and two side panels, a band, and the base with its tip. `top` is where the cap begins."""
    side = max(30 * s, 42)
    half = 52 * s
    ring_r = max(20 * s, 24)
    page.add(f'{name}-ring', circle(cx, top - ring_r + 6, ring_r).difference(circle(cx, top - ring_r + 6, ring_r * 0.45)), trim_c)
    cap_h = (110 if spire else 74) * s
    band_h = max(26 * s, 46)
    if spire:
        cap = Polygon(bezier((cx - half - side * 0.6, top + cap_h), (cx - half * 0.6, top + cap_h * 0.55), (cx - 8 * s, top + cap_h * 0.3), (cx, top))
                      + bezier((cx, top), (cx + 8 * s, top + cap_h * 0.3), (cx + half * 0.6, top + cap_h * 0.55), (cx + half + side * 0.6, top + cap_h))[1:])
    else:
        cap = onion_dome(cx, top + cap_h, (half + side) * 2 - 10 * s, cap_h)
    page.add(f'{name}-cap', smooth(cap.buffer(0), 2), cap_c)
    b0 = top + cap_h - 4
    page.add(f'{name}-band', rounded(cx - half - side - 8, b0, (half + side) * 2 + 16, band_h, 12), trim_c)
    body_top = b0 + band_h - 2
    body_h = 200 * s
    b1 = body_top + body_h
    page.add(f'{name}-left', poly((cx - half - side, body_top), (cx - half, body_top), (cx - half, b1), (cx - half - side * 0.7, b1)), body_c)
    page.add(f'{name}-right', poly((cx + half, body_top), (cx + half + side, body_top), (cx + half + side * 0.7, b1), (cx + half, b1)), body_c)
    page.add(f'{name}-front', rect(cx - half, body_top, half * 2, body_h), body_c)
    if star:
        page.add(f'{name}-window', star5(cx, body_top + body_h * 0.5, half * 0.82), glass_c)
    else:
        page.add(f'{name}-window', pointed_arch(cx - half * 0.66, b1 - 22 * s, half * 1.32, body_h * 0.78), glass_c)
    page.add(f'{name}-band-2', rounded(cx - half - side * 0.7 - 6, b1 - 4, (half + side * 0.7) * 2 + 12, band_h, 12), trim_c)
    b2 = b1 + band_h - 6
    page.add(f'{name}-base', poly((cx - half - side * 0.4, b2), (cx + half + side * 0.4, b2), (cx + half * 0.5, b2 + 56 * s), (cx - half * 0.5, b2 + 56 * s)), cap_c)
    tip_r = max(20 * s, 21)
    page.add(f'{name}-tip', circle(cx, b2 + 56 * s + tip_r - 4, tip_r), trim_c)
    return b2 + 56 * s + tip_r * 2

def balloon(page, name, cx, cy, s, colour, tie):
    """A balloon with its knot, and its string curling down to `tie`"""
    body = ellipse(cx, cy, 58 * s, 72 * s)
    knot = poly((cx - 13 * s, cy + 82 * s), (cx + 13 * s, cy + 82 * s), (cx, cy + 66 * s))
    page.add(name, smooth(unary_union([body, knot]), 2), colour)
    # A shine drawn in near its top
    page.detail(nat.arc(cx - 6 * s, cy - 6 * s, 38 * s, 200, 250, 6), inside=name)
    start = (cx, cy + 82 * s)
    page.detail(nat.spline([start, (cx + (tie[0] - cx) * 0.25 + 22, start[1] + (tie[1] - start[1]) * 0.33),
                            (cx + (tie[0] - cx) * 0.6 - 22, start[1] + (tie[1] - start[1]) * 0.66), tie]))

def bunting(page, name, x0, x1, y0, sag, n, colours):
    """A string of little flags across the top"""
    line = [(x0 + (x1 - x0) * k / 40, y0 + sag * 4 * (k / 40) * (1 - k / 40)) for k in range(41)]
    page.detail(line)
    def at(x):
        t = (x - x0) / (x1 - x0)
        return y0 + sag * 4 * t * (1 - t)
    step = (x1 - x0) / n
    for k in range(n):
        a, b = x0 + step * (k + 0.12), x0 + step * (k + 0.88)
        mid = (a + b) / 2
        page.add(f'{name}-{k + 1}', smooth(poly((a, at(a)), (b, at(b)), (mid, at(mid) + step * 0.95)), 3), colours[k % len(colours)])


# ---- the pages ----

def ramadan_night():
    p = Page()
    # The night sky, a big crescent with its glow, and stars
    p.add('r-sky', box(0, 0, W, H), NAVY)
    p.add('r-glow', circle(1250, 200, 190), INDIGO)
    p.add('r-moon', crescent(1250, 200, 128, bite=0.45, tilt=-30), BUTTER_YELLOW)
    for i, (x, y, r) in enumerate([(150, 110, 36), (430, 70, 32), (660, 190, 34), (330, 290, 30), (920, 90, 32), (1560, 560, 30),
                                   (1020, 300, 30), (40, 560, 30), (1500, 80, 30)], 1):
        p.add(f'r-star-{i}', star5(x, y, r, turn=(i * 13) % 30 - 15), SUNFLOWER)
    for x, y in ((560, 110), (800, 240), (240, 220), (1110, 120), (1560, 260), (760, 60)):
        twinkle(p, x, y, 10)
    # Far dunes, the masjid with its windows lit, palms on either side, and the path to its door
    p.add('r-dunes', nat.land([(0, 640), (300, 600), (700, 640), (1100, 600), (1600, 630)]), PURPLE)
    nat.masjid(p, 'r-masjid', 820, 740, 1.5, (CREAM, TEAL, SUNFLOWER, BUTTER_YELLOW), minaret='left')
    palm(p, 'r-palm-1', 170, 820, 30, 380)
    palm(p, 'r-palm-2', 1430, 820, -30, 420)
    p.add('r-ground', nat.land([(0, 740), (400, 720), (800, 744), (1200, 724), (1600, 740)]), INDIGO)
    # The path straight down from the door, widening as it comes near, with its paving stones drawn in
    path = Polygon([(784, 736)] + bezier((784, 736), (760, 800), (700, 860), (650, 905))[1:] + [(990, 905)]
                   + bezier((990, 905), (940, 860), (880, 800), (856, 736))[1:])
    p.add('r-path', path, SAND)
    for y in (782, 830, 880):
        p.detail([(600, y), (1040, y)], inside='r-path')
    p.add('r-bush-1', nat.bush(470, 760, 170), FOREST)
    p.add('r-bush-2', nat.bush(1150, 760, 170), FOREST)
    return p


def iftar_table():
    p = Page()
    # The wall, a big arched window onto the evening sky with the crescent, and two lanterns hanging
    p.add('r-wall', box(0, 0, W, H), PEACH)
    outer = pointed_arch(590, 520, 420, 430)
    inner = pointed_arch(624, 520, 352, 384)
    p.add('r-window-frame', outer.difference(inner), CREAM)
    p.add('r-window', inner, LAVENDER)
    p.add('r-window-moon', crescent(860, 250, 52, bite=0.45, tilt=-30), BUTTER_YELLOW)
    for i, (x, y, r) in enumerate([(700, 220, 32), (720, 420, 30), (910, 410, 30)], 1):
        p.add(f'r-window-star-{i}', star5(x, y, r), SUNFLOWER)
    p.detail([(800, 140), (800, 516)], inside='r-window')
    p.detail([(626, 360), (974, 360)], inside='r-window')
    for name, x, colours in (('r-lantern-1', 260, (TEAL, BUTTER_YELLOW, SUNFLOWER, MUSTARD)), ('r-lantern-2', 1340, (BERRY, BUTTER_YELLOW, SUNFLOWER, MUSTARD))):
        p.detail([(x, 0), (x, 66)])
        fanous(p, name, x, 92, 0.72, colours[0], colours[1], colours[2], colours[3], star=name.endswith('2'))
    # The table and its cloth with a scalloped edge
    # The table: its top, and the cloth's plain hem along the front
    p.add('r-table', box(0, 540, W, H), MINT)
    p.add('r-cloth-edge', box(0, 540, W, 592), CREAM)
    # Dates on a plate
    p.add('r-plate', ellipse(270, 768, 200, 56), CREAM)
    p.detail(list(ellipse(270, 768, 170, 42).exterior.coords), inside='r-plate')
    for i, (dx, dy, rot) in enumerate([(-100, -30, 20), (-30, -40, -15), (40, -32, 25), (110, -22, -20), (-60, 4, -30), (20, -2, 10), (90, 8, 30)], 1):
        p.add(f'r-date-{i}', ellipse(270 + dx, 740 + dy, 36, 22, rot=rot), CHOCOLATE)
    # A jug of water and a glass
    jug = Polygon(bezier((470, 800), (440, 740), (446, 650), (480, 610)) + [(480, 560), (468, 540), (560, 540), (552, 560), (552, 610)]
                  + bezier((552, 610), (600, 650), (606, 740), (580, 800))[1:])
    p.add('r-jug', smooth(jug, 6), BABY_BLUE)
    p.add('r-jug-handle', ellipse(612, 670, 50, 64).difference(ellipse(612, 670, 26, 40)).difference(jug), SKY_BLUE)
    p.detail([(452, 690), (598, 690)], inside='r-jug')
    p.add('r-glass', poly((640, 690), (720, 690), (710, 806), (650, 806)), BABY_BLUE)
    p.detail([(644, 724), (716, 724)], inside='r-glass')
    # A bowl of soup with steam rising, and its spoon
    p.add('r-soup', ellipse(880, 690, 158, 50), ORANGE)
    p.add('r-bowl', Polygon(bezier((716, 690), (730, 790), (790, 816), (880, 816)) + bezier((880, 816), (970, 816), (1030, 790), (1044, 690))[1:]).buffer(0)
          .union(ellipse(880, 690, 166, 56).difference(ellipse(880, 690, 152, 46))), ROSE)
    p.add('r-bowl-foot', rounded(820, 806, 120, 44, 12), BERRY)
    for x in (830, 880, 930):
        p.detail(nat.spline([(x, 640), (x - 14, 610), (x + 12, 580), (x - 6, 550)]))
    # A bowl of fruit: grapes, an orange, an apple and a banana
    p.add('r-grapes', smooth(unary_union([circle(1150 + dx, 640 + dy, 22) for dx, dy in ((-30, 0), (0, -6), (30, 0), (-16, 30), (16, 30), (0, 58), (-44, 30), (44, 30))]), 1), PURPLE)
    p.add('r-orange', circle(1250, 650, 58), ORANGE)
    p.detail([(1250, 596), (1262, 606)], inside='r-orange')
    p.add('r-apple', smooth(unary_union([circle(1340, 664, 50), circle(1376, 664, 46)]), 4), RED)
    p.add('r-apple-leaf', ellipse(1388, 600, 36, 20, rot=-30), LEAF_GREEN)
    p.detail([(1358, 618), (1362, 596)], inside='r-apple')
    banana = Polygon(bezier((1080, 650), (1150, 720), (1300, 720), (1420, 640)) + bezier((1420, 640), (1310, 690), (1160, 690), (1080, 650))[1:]).buffer(0)
    p.add('r-banana', smooth(banana.buffer(14), 6), SUNFLOWER)
    p.add('r-fruit-bowl', Polygon(bezier((1060, 700), (1080, 800), (1160, 830), (1250, 830)) + bezier((1250, 830), (1340, 830), (1420, 800), (1440, 700))[1:]).buffer(0), SKY_BLUE)
    p.detail([(1080, 742), (1420, 742)], inside='r-fruit-bowl')
    return p


def lanterns():
    p = Page()
    # The night: a sky full of stars, the rope the lanterns hang from, and a row of domes and minarets at the bottom
    p.add('r-sky', box(0, 0, W, H), PURPLE)
    styles = [
        (180, 150, 0.86, SKY_BLUE, BUTTER_YELLOW, ORANGE, SUNFLOWER, False, False),
        (490, 250, 0.92, BERRY, PEACH, SUNFLOWER, BUTTER_YELLOW, True, True),
        (800, 170, 1.0, TEAL, BUTTER_YELLOW, CORAL, SUNFLOWER, False, False),
        (1110, 250, 0.92, ORANGE, MINT, SUNFLOWER, BUTTER_YELLOW, True, True),
        (1420, 150, 0.86, ROSE, BUTTER_YELLOW, SKY_BLUE, SUNFLOWER, False, False),
    ]
    # A soft glow round each lantern
    for i, (x, top, s, *_rest) in enumerate(styles, 1):
        p.add(f'r-glow-{i}', circle(x, top + 200 * s, 165 * s), LAVENDER)
    for i, (x, y, r) in enumerate([(330, 110, 30), (640, 90, 32), (960, 110, 30), (1270, 90, 32), (60, 560, 30), (330, 590, 32),
                                   (650, 640, 30), (960, 640, 30), (1270, 590, 32), (1545, 560, 30)], 1):
        p.add(f'r-star-{i}', star5(x, y, r, turn=(i * 17) % 30 - 15), SUNFLOWER)
    rope = [(x, 40 + 50 * math.sin(math.pi * x / 1600)) for x in range(0, 1601, 40)]
    p.detail(rope)
    for i, (x, top, s, cap, body, glass, trim, spire, star) in enumerate(styles, 1):
        hang = 40 + 50 * math.sin(math.pi * x / 1600)
        p.detail([(x, hang), (x, top - 40 * s)])
        fanous(p, f'r-lantern-{i}', x, top, s, cap, body, glass, trim, spire=spire, star=star)
    # The town below: domes and minarets against the sky
    town = [box(0, 790, W, H)]
    for x, w, h in ((120, 160, 70), (420, 220, 96), (780, 300, 120), (1150, 220, 96), (1460, 170, 72)):
        town.append(rect(x - w / 2, 790 - h * 0.4, w, h * 0.4 + 2))
        town.append(dome(x, 790 - h * 0.4 + 6, w * 0.7, h * 0.7))
    for x in (270, 600, 980, 1310):
        town.append(rect(x - 20, 690, 40, 110))
        town.append(onion_dome(x, 694, 52, 48))
    p.add('r-town', smooth(unary_union(town), 2), INDIGO)
    return p


def eid_morning():
    p = Page()
    # A bright morning, a pale crescent still in the sky, little clouds, and bunting across the top
    p.add('r-sky', box(0, 0, W, H), BABY_BLUE)
    p.add('r-moon', crescent(200, 220, 78, bite=0.45, tilt=-30), BUTTER_YELLOW)
    p.add('r-cloud-1', nat.cumulus(1200, 430, 200, 76), CREAM)
    p.add('r-cloud-2', nat.cumulus(1450, 330, 220, 84), CREAM)
    bunting(p, 'r-flag', -10, 1610, 20, 90, 11, [ROSE, SUNFLOWER, SKY_BLUE, MINT, ORANGE, LAVENDER])
    # The grass, a little masjid far off, and flowers
    p.add('r-hill', nat.land([(0, 700), (400, 680), (900, 700), (1300, 660), (1600, 670)]), SOFT_GREEN)
    nat.masjid(p, 'r-masjid', 1380, 690, 0.66, (CREAM, SKY_BLUE, BUTTER_YELLOW, SKY_BLUE), minaret='right', side_domes=False)
    p.add('r-grass', nat.land([(0, 780), (500, 760), (1000, 790), (1600, 770)]), LEAF_GREEN)
    # Balloons tied to the big gift's bow
    tie = (800, 470)
    for i, (x, y, c) in enumerate([(560, 260, RED), (720, 200, SKY_BLUE), (900, 210, SUNFLOWER), (1060, 280, PURPLE), (410, 380, ORANGE)], 1):
        balloon(p, f'r-balloon-{i}', x, y, 1.0, c, tie)
    # The big gift: its box, its lid, the ribbon over both, and a bow on top
    p.add('r-gift', rect(600, 560, 400, 270), ROSE)
    for x, y in ((650, 610), (950, 610), (650, 780), (950, 780), (680, 700), (920, 700)):
        p.detail([(x - 9, y), (x, y - 9), (x + 9, y), (x, y + 9), (x - 9, y)], inside='r-gift')
    p.add('r-gift-lid', rounded(576, 500, 448, 70, 10), BERRY)
    p.add('r-ribbon', rect(770, 500, 60, 330), SUNFLOWER)
    p.add('r-bow', smooth(unary_union([ellipse(740, 470, 64, 36, rot=-20).difference(ellipse(746, 472, 28, 13, rot=-20)),
                                       ellipse(860, 470, 64, 36, rot=20).difference(ellipse(854, 472, 28, 13, rot=20)),
                                       poly((780, 488), (740, 548), (764, 552), (800, 500)), poly((820, 488), (860, 548), (836, 552), (800, 500))]), 2), SUNFLOWER)
    p.add('r-bow-knot', circle(800, 480, 24), MUSTARD)
    # A little gift beside it
    p.add('r-small-gift', rect(220, 700, 210, 150), MINT)
    p.add('r-small-lid', rounded(206, 668, 238, 46, 8), TEAL)
    p.add('r-small-ribbon', rect(304, 668, 42, 182), ROSE)
    p.add('r-small-bow', smooth(unary_union([ellipse(298, 650, 36, 22, rot=-20), ellipse(352, 650, 36, 22, rot=20), circle(325, 656, 14)]), 2), ROSE)
    # Flowers in the grass
    for i, (x, y, c) in enumerate([(120, 740, SUNFLOWER), (1130, 750, BUBBLEGUM), (1250, 760, ORANGE), (1480, 740, ROSE)], 1):
        nat.flower(p, f'r-flower-{i}', x, y, 0.7, c)
    return p


def eid_al_adha():
    p = Page()
    # A calm, sunny morning
    p.add('r-sky', box(0, 0, W, H), SKY_BLUE)
    p.add('r-sun', circle(1450, 120, 62), SUNFLOWER)
    p.add('r-cloud-1', nat.cumulus(320, 200, 300, 110), CREAM)
    p.add('r-cloud-2', nat.cumulus(960, 150, 240, 90), CREAM)
    nat.birds(p, [(640, 230, 1.2), (720, 200, 0.9), (790, 240, 1.0)])
    # Far hills with a wood and a masjid in the distance
    p.add('r-far-hills', nat.land([(0, 470), (400, 430), (800, 460), (1200, 420), (1600, 450)]), SOFT_GREEN)
    nat.woods(p, 'r-woods', 0, 520, 480, 70, 7, FOREST)
    nat.masjid(p, 'r-masjid', 1200, 470, 0.62, (CREAM, SKY_BLUE, BUTTER_YELLOW, SKY_BLUE), minaret='right', side_domes=False)
    # The meadow, a tree giving shade, the sheep resting in the grass, and flowers
    p.add('r-meadow', nat.land([(0, 560), (500, 520),
                                (1000, 560), (1600, 530)]), LIME)
    nat.leafy_tree(p, 'r-tree', 180, 640, 330, LEAF_GREEN)
    p.add('r-meadow-near', nat.land([(0, 720), (600, 700), (1200, 730), (1600, 710)]), SOFT_GREEN)
    nat.sheep(p, 'r-sheep', 700, 640, 2.2, facing=1, face=True, head_colour=SAND)
    nat.grass_strokes(p, 'r-meadow', [(420, 600), (1000, 610), (1300, 600), (1450, 640)])
    for i, (x, y, c) in enumerate([(330, 760, ROSE), (1120, 770, SUNFLOWER), (1300, 760, BUBBLEGUM), (1460, 780, ORANGE)], 1):
        nat.flower(p, f'r-flower-{i}', x, y, 0.75, c)
    p.add('r-grass-1', nat.blades(80, 905, 150, n=5, spread=90), FOREST)
    p.add('r-grass-2', nat.blades(1540, 905, 140, n=5, spread=90), LEAF_GREEN)
    return p



# ---- helpers for the second five pages ----

def sag_y(x0, y0, x1, y1, sag, x):
    """How high a string hung from (x0, y0) to (x1, y1), sagging `sag` in the middle, is at `x`"""
    t = (x - x0) / (x1 - x0)
    return y0 + (y1 - y0) * t + sag * 4 * t * (1 - t)

def hang(page, x0, y0, x1, y1, sag):
    """A string hung between two points, drawn in"""
    page.detail([(x0 + (x1 - x0) * k / 40, sag_y(x0, y0, x1, y1, sag, x0 + (x1 - x0) * k / 40)) for k in range(41)])

def bow(cx, y, s):
    """A ribbon bow, its two loops and the knot, as one shape with its middle at (cx, y)"""
    return smooth(unary_union([ellipse(cx - 46 * s, y - 12 * s, 50 * s, 30 * s, rot=-22), ellipse(cx + 46 * s, y - 12 * s, 50 * s, 30 * s, rot=22),
                               circle(cx, y, 22 * s)]), 2)

def bow_loops(page, name, cx, y, s):
    """A crease drawn along each of a bow's loops (not holes, which could look like a pair of eyes)"""
    for side in (-1, 1):
        page.detail([(cx + side * 26 * s, y - 6 * s), (cx + side * 62 * s, y - 20 * s), (cx + side * 82 * s, y - 30 * s)], inside=name)

def gift(page, name, x, y, w, h, box_c, ribbon_c, lid_c=None, bow_c=None, band=True, s=1.0):
    """A wrapped box standing with its bottom at y + h: the box, a lid if `lid_c`, a ribbon down the middle (and
    across, with `band`), and a bow of size `s` on top if `bow_c`"""
    page.add(name, rect(x, y, w, h), box_c)
    if lid_c:
        page.add(f'{name}-lid', rounded(x - 12, y - 8, w + 24, 50, 8), lid_c)
    rw = 44
    rib = [rect(x + w / 2 - rw / 2, y - 8, rw, h + 8)]
    if band:
        rib.append(rect(x, y + h * 0.5 - rw / 2 + (25 if lid_c else 0), w, rw))
    page.add(f'{name}-ribbon', unary_union(rib), ribbon_c)
    if bow_c:
        page.add(f'{name}-bow', bow(x + w / 2, y - 22 * s, s), bow_c)
        bow_loops(page, f'{name}-bow', x + w / 2, y - 22 * s, s)

def ground_lantern(page, name, cx, base, cap_c, body_c, glass_c, trim_c, s=1.0, star=False):
    """A lantern standing on the ground: its foot, the body with a window, a domed cap and a ring to carry it by"""
    w = 96 * s
    page.add(f'{name}-ring', circle(cx, base - 236 * s, 24).difference(circle(cx, base - 236 * s, 11)), trim_c)
    page.add(f'{name}-cap', onion_dome(cx, base - 156 * s, w + 30 * s, 72 * s), cap_c)
    page.add(f'{name}-body', rect(cx - w / 2, base - 164 * s, w, 128 * s), body_c)
    if star:
        page.add(f'{name}-window', star5(cx, base - 100 * s, 40 * s), glass_c)
    else:
        page.add(f'{name}-window', pointed_arch(cx - w * 0.3, base - 52 * s, w * 0.6, 100 * s), glass_c)
    page.add(f'{name}-foot', poly((cx - w / 2 - 6, base - 42), (cx + w / 2 + 6, base - 42), (cx + w / 2 + 20, base), (cx - w / 2 - 20, base)), trim_c)

def olive_tree(page, name, cx, base, pot_c, leaf_c, s=0.85):
    """A little olive tree in a pot: the pot and its rim, a crooked trunk, and a soft crown in clumps"""
    page.add(f'{name}-trunk', Polygon(bezier((cx - 24, base - 100), (cx - 30, base - 160), (cx + 10, base - 190), (cx - 6, base - 250))
                                      + bezier((cx + 22, base - 250), (cx + 36, base - 190), (cx + 4, base - 160), (cx + 24, base - 100))[1:]), BROWN)
    clumps = ((-62, -40, 62, 40, -15), (52, -50, 64, 40, 15), (0, -100, 70, 44, 0), (-30, 0, 50, 30, 10), (40, -5, 50, 30, -10))
    top = base - 250
    crown = unary_union([ellipse(cx + dx * s, top + dy * s, rx * s, ry * s, rot=r) for dx, dy, rx, ry, r in clumps])
    # Filled solid, so no little gap between clumps shows (with no lines inside, nothing reads as a face)
    page.add(f'{name}-crown', Polygon(smooth(crown, 3).exterior), leaf_c)
    page.add(f'{name}-pot', poly((cx - 56, base - 104), (cx + 56, base - 104), (cx + 42, base), (cx - 42, base)), pot_c)
    page.add(f'{name}-rim', rounded(cx - 66, base - 128, 132, 44, 10), pot_c)

def house(page, name, x0, x1, top, base, wall_c, trim_c):
    """A town house's front with a flat roof and a ledge along its top"""
    page.add(name, rect(x0, top, x1 - x0, base - top), wall_c)
    page.add(f'{name}-ledge', rounded(x0 - 10, top - 12, x1 - x0 + 20, 44, 8), trim_c)

def diamond(cx, top, w, h):
    return poly((cx, top), (cx + w / 2, top + h / 2), (cx, top + h), (cx - w / 2, top + h / 2))

def light_string(page, name, x0, y0, x1, y1, sag, n, colours, w=46, h=62):
    """A string of diamond-shaped lights draped between two points"""
    hang(page, x0, y0, x1, y1, sag)
    for i in range(n):
        x = x0 + (x1 - x0) * (i + 0.5) / n
        page.add(f'{name}-{i + 1}', smooth(diamond(x, sag_y(x0, y0, x1, y1, sag, x) - 4, w, h), 3), colours[i % len(colours)])

def frond(cx, cy, length, angle, droop, width=110):
    """A palm frond from (cx, cy): a long curving leaf cut into pointed fingers along both sides, and its stem"""
    a = math.radians(angle)
    end = (cx + length * math.cos(a), cy + length * math.sin(a) + droop)
    mid = (cx + length * 0.5 * math.cos(a), cy + length * 0.5 * math.sin(a) - droop * 0.2)
    n = max(int(length / 14), 12)
    spine = bezier((cx, cy), mid, mid, end, n=n)
    sides = {1: [], -1: []}
    for i in range(1, n):
        (px, py), (nx, ny) = spine[i - 1], spine[i + 1]
        d = math.hypot(nx - px, ny - py) or 1
        tx, ty = (nx - px) / d, (ny - py) / d
        t = i / n
        w = width * math.sin(math.pi * min(t * 1.15, 1)) ** 0.6
        x, y = spine[i]
        for side in (1, -1):
            nxv, nyv = -ty * side, tx * side
            if i % 4 == 0:
                # A finger's point, reaching forward towards the tip
                sides[side].append((x + nxv * w + tx * 40, y + nyv * w + ty * 40))
            elif i % 4 == 2:
                sides[side].append((x + nxv * w * 0.22, y + nyv * w * 0.22))
    shape = Polygon([spine[0]] + sides[1] + [spine[-1]] + sides[-1][::-1]).buffer(0)
    return smooth(shape, 4), spine

def thin_crescent(cx, cy, r, bite, tilt):
    """A thin new moon: a disc with a slightly smaller disc taken out of it, the bite towards `tilt` degrees"""
    a = math.radians(tilt)
    return circle(cx, cy, r).difference(circle(cx + r * bite * math.cos(a), cy + r * bite * math.sin(a), r * 0.95))

def potted_plant(page, name, kind, cx, base, pot_c, plant_c, bloom_c=None):
    """A pot on a ledge with a plant in it: tall leaves, a flowering bush, a little lemon tree or a trailing ivy"""
    if kind == 'leaves':
        page.add(f'{name}-plant', nat.blades(cx, base - 80, 150, n=5, spread=60), plant_c)
        page.add(f'{name}-pot', poly((cx - 52, base - 96), (cx + 52, base - 96), (cx + 38, base), (cx - 38, base)), pot_c)
        page.detail([(cx - 50, base - 74), (cx + 50, base - 74)], inside=f'{name}-pot')
    elif kind == 'flowers':
        page.add(f'{name}-plant', nat.bush(cx, base - 60, 190), plant_c)
        for k, (dx, dy) in enumerate(((-48, -128), (14, -156), (60, -112)), 1):
            page.add(f'{name}-bloom-{k}', smooth(unary_union([circle(cx + dx + 13 * math.cos(math.radians(a)), base + dy + 13 * math.sin(math.radians(a)), 14)
                                                              for a in range(0, 360, 72)]), 2), bloom_c)
        page.add(f'{name}-pot', Polygon(bezier((cx - 76, base - 74), (cx - 72, base - 10), (cx - 40, base), (cx, base))
                                        + bezier((cx, base), (cx + 40, base), (cx + 72, base - 10), (cx + 76, base - 74))[1:]), pot_c)
    elif kind == 'lemon':
        page.add(f'{name}-trunk', poly((cx - 16, base - 160), (cx + 16, base - 160), (cx + 22, base - 80), (cx - 22, base - 80)), BROWN)
        page.add(f'{name}-plant', smooth(unary_union([circle(cx - 44, base - 190, 54), circle(cx + 44, base - 192, 52), circle(cx, base - 236, 56)]), 3), plant_c)
        for k, (dx, dy) in enumerate(((-50, -180), (40, -206), (-6, -248)), 1):
            page.add(f'{name}-lemon-{k}', ellipse(cx + dx, base + dy, 25, 22), bloom_c)
        page.add(f'{name}-pot', rect(cx - 62, base - 90, 124, 90), pot_c)
        page.detail([(cx - 62, base - 64), (cx + 62, base - 64)], inside=f'{name}-pot')
    elif kind == 'ivy':
        page.add(f'{name}-pot', Polygon(bezier((cx - 50, base - 120), (cx - 74, base - 70), (cx - 50, base), (cx, base))
                                        + bezier((cx, base), (cx + 50, base), (cx + 74, base - 70), (cx + 50, base - 120))[1:]), pot_c)
        leaves = [circle(cx + dx, base + dy, 26) for dx, dy in ((-40, -130), (0, -150), (40, -132), (-66, -100), (70, -96))]
        leaves += [circle(cx + 86 + 6 * math.sin(k), base - 60 + k * 34, 22) for k in range(4)]
        leaves += [LineString([(cx + 60, base - 110), (cx + 92, base - 60), (cx + 84, base + 50)]).buffer(10)]
        page.add(f'{name}-plant', smooth(unary_union(leaves), 3), plant_c)
        page.add(f'{name}-rim', rounded(cx - 58, base - 140, 116, 42, 10), pot_c)


# ---- the second five pages ----

def eid_street():
    p = Page()
    # The evening sky over the old town, the crescent, and little houses far down the street with a dome among them
    p.add('r-sky', box(0, 0, W, H), LAVENDER)
    p.add('r-moon', crescent(800, 86, 56, bite=0.45, tilt=-30), BUTTER_YELLOW)
    for x, y in ((640, 60), (960, 50), (1040, 120), (560, 120)):
        twinkle(p, x, y, 10)
    p.add('r-far-dome', dome(800, 470, 120, 74), TEAL)
    p.detail([(800, 396), (800, 372)])
    for i, (x0, x1, top, c) in enumerate([(500, 690, 500, PEACH), (680, 920, 466, BUTTER_YELLOW), (910, 1100, 506, BLUSH_PINK)], 1):
        p.add(f'r-far-house-{i}', rect(x0, top, x1 - x0, 610 - top), c)
        dx = (x0 + x1) / 2
        p.details.append((f'r-far-house-{i}', arch(dx - 22, 610, 44, 70).exterior))
    # The street going away between the houses, its cobbles drawn in, and the pavement in front of the houses
    p.add('r-pavement', box(0, 600, W, H), LIGHT_GREY)
    p.add('r-street', poly((680, 600), (920, 600), (1270, 905), (330, 905)), SAND)
    for y in (640, 690, 750, 820):
        t = (y - 600) / 300
        p.detail([(680 - 350 * t, y), (920 + 350 * t, y)], inside='r-street')
    for y0, y1, xs in ((600, 640, (760, 840)), (640, 690, (700, 800, 900)), (690, 750, (660, 750, 850, 940)),
                       (750, 820, (590, 700, 810, 920, 1020)), (820, 905, (520, 650, 800, 950, 1080))):
        for x in xs:
            p.detail([(x, y0 + 4), (800 + (x - 800) * 1.06, y1 - 4)], inside='r-street')
    # The houses, two each side, with arched doors and windows, and a wooden balcony
    house(p, 'r-house-1', 0, 290, 130, 745, BUTTER_YELLOW, ORANGE)
    p.add('r-house-1-window', arch(90, 340, 120, 150), SKY_BLUE)
    p.add('r-house-1-balcony', rect(40, 300, 220, 110), BROWN)
    for x in range(78, 260, 38):
        p.detail([(x, 316), (x, 410)], inside='r-house-1-balcony')
    p.add('r-house-1-balcony-floor', rounded(26, 400, 248, 44, 8), CHOCOLATE)
    p.add('r-house-1-door', arch(170, 745, 104, 220), TEAL)
    house(p, 'r-house-2', 290, 515, 280, 745, BLUSH_PINK, BERRY)
    p.add('r-house-2-window', arch(352, 480, 100, 120), BABY_BLUE)
    p.add('r-house-2-door', arch(330, 745, 100, 200), PURPLE)
    house(p, 'r-house-3', 1085, 1310, 270, 745, MINT, TEAL)
    p.add('r-house-3-window', arch(1148, 470, 100, 120), BUTTER_YELLOW)
    p.add('r-house-3-door', arch(1190, 745, 100, 200), ORANGE)
    house(p, 'r-house-4', 1310, 1600, 140, 745, BABY_BLUE, NAVY)
    for i, x in enumerate((1350, 1480), 1):
        p.add(f'r-house-4-window-{i}', arch(x, 380, 90, 140), SUNFLOWER)
    p.add('r-house-4-door', arch(1330, 745, 104, 220), RED)
    # Two strings of stars and crescents across the street
    upper = (290, 140, 1310, 150, 70)
    hang(p, *upper)
    for k in range(9):
        x = 290 + 1020 * (k + 1) / 10
        y = sag_y(*upper, x)
        drop = (14, 30)[k % 2] if k not in (0, 8) else 10
        p.detail([(x, y), (x, y + drop)])
        if k % 2 == 0:
            p.add(f'r-hang-a-{k + 1}', star5(x, y + drop + 30, 32, turn=(k * 11) % 20 - 10), SUNFLOWER)
        else:
            p.add(f'r-hang-a-{k + 1}', crescent(x, y + drop + 32, 34, bite=0.45, tilt=-30), [ROSE, SKY_BLUE, MINT, ORANGE][k // 2])
    lower = (515, 330, 1085, 320, 34)
    hang(p, *lower)
    for k, x in enumerate((610, 700, 900, 990)):
        y = sag_y(*lower, x)
        p.detail([(x, y), (x, y + 14)])
        if k in (1, 2):
            p.add(f'r-hang-b-{k + 1}', crescent(x, y + 14 + 32, 34, bite=0.45, tilt=-30), [BUBBLEGUM, TURQUOISE][k - 1])
        else:
            p.add(f'r-hang-b-{k + 1}', star5(x, y + 14 + 30, 32), SUNFLOWER)
    # In front: potted olive trees, a stack of gifts, and lanterns standing on the ground
    olive_tree(p, 'r-olive-1', 100, 885, ORANGE, SOFT_GREEN)
    olive_tree(p, 'r-olive-2', 1500, 885, CORAL, SOFT_GREEN)
    gift(p, 'r-gift-1', 400, 775, 220, 110, ROSE, SUNFLOWER)
    gift(p, 'r-gift-2', 435, 690, 150, 85, MINT, BERRY)
    gift(p, 'r-gift-3', 455, 620, 110, 70, SUNFLOWER, ROSE, bow_c=ROSE, band=False, s=0.7)
    ground_lantern(p, 'r-lantern-1', 1020, 885, TEAL, BUTTER_YELLOW, ORANGE, MUSTARD)
    ground_lantern(p, 'r-lantern-2', 1160, 885, BERRY, BUTTER_YELLOW, SUNFLOWER, MUSTARD, s=0.8, star=True)
    return p


def masjid_lights():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), INDIGO)
    for i, (x, y, r) in enumerate([(560, 70, 32), (1010, 70, 30), (1480, 90, 32), (1470, 450, 30), (240, 720, 30), (1480, 700, 30)], 1):
        p.add(f'r-star-{i}', star5(x, y, r, turn=(i * 13) % 30 - 15), SUNFLOWER)
    for x, y in ((460, 190), (1110, 190), (1550, 200), (130, 630), (330, 640)):
        twinkle(p, x, y, 10)
    # The masjid: its big dome on a drum, small corner domes, the hall with its arches, and a tall minaret
    cx = 760
    p.add('r-dome', onion_dome(cx, 440, 440, 300), CREAM)
    p.detail([(cx, 140), (cx, 100)])
    p.detail([(cx - 14, 98), (cx, 82), (cx + 14, 98)])
    p.add('r-drum', rect(cx - 180, 430, 360, 76), SKY_BLUE)
    for k, dx in enumerate((-110, 0, 110), 1):
        p.add(f'r-drum-window-{k}', arch(cx + dx - 22, 496, 44, 56), BUTTER_YELLOW)
    for k, dx in enumerate((-300, 300), 1):
        p.add(f'r-small-dome-{k}', onion_dome(cx + dx, 512, 120, 90), CREAM)
        p.detail([(cx + dx, 422), (cx + dx, 398)])
    p.add('r-hall', rect(cx - 340, 506, 680, 290), CREAM)
    p.add('r-hall-trim', rounded(cx - 352, 500, 704, 44, 8), SKY_BLUE)
    p.add('r-door', pointed_arch(cx - 70, 796, 140, 190), BUTTER_YELLOW)
    p.detail([(cx, 620), (cx, 796)], inside='r-door')
    for k, dx in enumerate((-250, -140, 140, 250), 1):
        p.add(f'r-window-{k}', pointed_arch(cx + dx - 36, 760, 72, 112), BUTTER_YELLOW)
    mx = 1290
    p.add('r-minaret-cap', onion_dome(mx, 200, 110, 110), CREAM)
    p.detail([(mx, 92), (mx, 62)])
    p.detail([(mx - 12, 60), (mx, 46), (mx + 12, 60)])
    p.add('r-minaret', rect(mx - 46, 196, 92, 600), CREAM)
    for k, y in enumerate((310, 540), 1):
        p.add(f'r-minaret-balcony-{k}', rounded(mx - 68, y, 136, 44, 8), SKY_BLUE)
    p.add('r-minaret-window', arch(mx - 20, 480, 40, 90), BUTTER_YELLOW)
    # Strings of lights: from the top of the dome down to the small domes, on to the minaret and the edge of the page,
    # and along the front of the hall
    cols = [SUNFLOWER, ROSE, TURQUOISE, ORANGE, LIME]
    light_string(p, 'r-light-a', cx - 4, 150, cx - 300, 400, 40, 4, cols)
    light_string(p, 'r-light-b', cx + 4, 150, cx + 300, 400, 40, 4, cols[2:] + cols[:2])
    light_string(p, 'r-light-c', cx - 300, 400, 0, 430, 50, 5, cols[1:] + cols[:1])
    light_string(p, 'r-light-d', cx + 300, 400, mx - 46, 330, 30, 2, cols[3:] + cols[:3])
    light_string(p, 'r-light-e', 0, 540, mx - 46, 550, 24, 12, cols[4:] + cols[:4])
    light_string(p, 'r-light-f', mx + 46, 330, W, 270, 50, 3, cols[1:] + cols[:1])
    light_string(p, 'r-light-g', mx + 46, 560, W, 510, 40, 3, cols[3:] + cols[:3])
    # A palm frond reaching in from the corner
    for k, (x, y, ln, ang, droop, c) in enumerate([(-40, 40, 560, 10, 150, LEAF_GREEN), (-50, 110, 360, 44, 30, FOREST)], 1):
        shape, spine = frond(x, y, ln, ang, droop)
        p.add(f'r-frond-{k}', shape, c)
        p.detail(spine[:-5], inside=f'r-frond-{k}')
    # The courtyard's tiles in front, and the steps up to the door
    tw = W / 9
    for k in (0, 1, 2, 3, 5, 6, 7, 8):
        x = k * tw
        p.add(f'r-tile-{k + 1}', rect(x, 796, tw, 104), (SKY_BLUE, BABY_BLUE)[k % 2])
        if k not in (3, 5):
            p.detail([(x + tw / 2, 808), (x + tw / 2 + 54, 848), (x + tw / 2, 888), (x + tw / 2 - 54, 848), (x + tw / 2, 808)], inside=f'r-tile-{k + 1}')
    p.add('r-step-1', rect(cx - 130, 796, 260, 48), LIGHT_GREY)
    p.add('r-step-2', rect(cx - 170, 844, 340, 56), GREY)
    return p


def scaled(page, s, origin, draw):
    """Draws with `draw(page)` into a scratch page, then adds its regions and lines grown `s` times about `origin`"""
    sub = Page()
    draw(sub)
    for rid, shape, colour, locked, note in sub.regions:
        page.add(rid, affinity.scale(shape, s, s, origin=origin), colour, locked, note)
    for inside, line in sub.details:
        page.details.append((inside, affinity.scale(line, s, s, origin=origin)))


def new_moon():
    p = Page()
    # The sunset sky in soft bands, a big thin new crescent low over the town with the evening star, and the sun just going down
    p.add('r-sky', box(0, 0, W, H), LAVENDER)
    p.add('r-sky-2', nat.land([(0, 150), (500, 170), (1000, 140), (1600, 160)]), BLUSH_PINK)
    p.add('r-sky-3', nat.land([(0, 280), (600, 260), (1100, 290), (1600, 270)]), PEACH)
    p.add('r-sky-4', nat.land([(0, 380), (500, 370), (1000, 390), (1600, 375)]), BUTTER_YELLOW)
    p.add('r-sun', circle(700, 500, 100), ORANGE)
    p.add('r-cloud-1', rounded(1150, 110, 300, 50, 25), BLUSH_PINK)
    p.add('r-cloud-2', rounded(80, 80, 260, 50, 25), BLUSH_PINK)
    p.add('r-moon', thin_crescent(560, 250, 125, 0.32, -112), CREAM)
    p.add('r-star', star5(800, 120, 36), SUNFLOWER)
    # The town far off in the gap between the roofs, and its minaret
    town = [box(0, 470, W, 620)]
    for x, w, h in ((480, 120, 50), (600, 110, 30), (760, 150, 60)):
        town.append(rect(x, 470 - h, w, h + 2))
    town.append(dome(835, 414, 100, 56))
    p.add('r-town', unary_union(town), PURPLE)
    mx = 1010
    p.add('r-minaret-cap', onion_dome(mx, 236, 80, 74), INDIGO)
    p.add('r-minaret', rect(mx - 28, 232, 56, 300), INDIGO)
    p.add('r-minaret-balcony', rounded(mx - 48, 320, 96, 44, 8), PURPLE)
    p.detail([(mx, 162), (mx, 134)])
    # Two neighbours' flat roofs, one with a big water tank on its stand
    p.add('r-roof-1', rect(0, 500, 520, 120), SAND)
    p.add('r-roof-1-ledge', rounded(-10, 486, 540, 44, 8), BLUSH_PINK)
    p.add('r-roof-2', rect(900, 460, 700, 160), LIGHT_GREY)
    p.add('r-roof-2-ledge', rounded(890, 446, 720, 44, 8), PEACH)
    tx, t = 1240, 446
    p.add('r-tank-stand', unary_union([rect(tx - 76, t - 80, 24, 82), rect(tx + 52, t - 80, 24, 82), rect(tx - 76, t - 56, 152, 22)]), GREY)
    p.add('r-tank', rounded(tx - 90, t - 220, 180, 146, 20), SKY_BLUE)
    p.add('r-tank-lid', dome(tx, t - 214, 180, 64), NAVY)
    p.detail([(tx - 90, t - 148), (tx + 90, t - 148)], inside='r-tank')
    # Our own rooftop: the low wall round its edge, big pots of plants and a lantern on it, and the tiled floor
    p.add('r-floor', box(0, 790, W, H), CORAL)
    for x in range(-40, 1760, 200):
        p.detail([(x, 790), (x - 50, 900)], inside='r-floor')
    p.add('r-wall', rect(0, 640, W, 160), CREAM)
    p.add('r-wall-top', rect(0, 604, W, 48), SAND)
    for x in range(160, 1600, 320):
        p.detail([(x - 24, 722), (x, 698), (x + 24, 722), (x, 746), (x - 24, 722)], inside='r-wall')
    scaled(p, 1.5, (150, 608), lambda q: potted_plant(q, 'r-pot-1', 'leaves', 150, 608, ORANGE, LEAF_GREEN))
    scaled(p, 1.35, (400, 608), lambda q: potted_plant(q, 'r-pot-2', 'ivy', 400, 608, MUSTARD, LEAF_GREEN))
    ground_lantern(p, 'r-lantern', 880, 608, TEAL, BUTTER_YELLOW, ORANGE, SUNFLOWER, star=True)
    scaled(p, 1.45, (1440, 608), lambda q: potted_plant(q, 'r-pot-3', 'flowers', 1440, 608, BROWN, FOREST, ROSE))
    return p


def mat(page, name, top_l, top_r, bot_r, bot_l, colour, motif=True):
    """A prayer mat seen from behind, its head towards the qibla: the mat, with a border and an arch drawn in"""
    page.add(name, poly(top_l, top_r, bot_r, bot_l), colour)
    if not motif:
        return
    def at(u, v):
        # A point on the mat: u across (0 to 1), v down (0 to 1)
        lx, ly = top_l[0] + (bot_l[0] - top_l[0]) * v, top_l[1] + (bot_l[1] - top_l[1]) * v
        rx, ry = top_r[0] + (bot_r[0] - top_r[0]) * v, top_r[1] + (bot_r[1] - top_r[1]) * v
        return (lx + (rx - lx) * u, ly + (ry - ly) * u)
    page.detail([at(0.14, 0.1), at(0.86, 0.1), at(0.86, 0.9), at(0.14, 0.9), at(0.14, 0.1)], inside=name)
    # The arch near its head
    arc_pts = [at(0.3, 0.62)] + [at(0.5 - 0.2 * math.cos(math.pi * k / 12), 0.38 - 0.18 * math.sin(math.pi * k / 12)) for k in range(13)] + [at(0.7, 0.62)]
    page.detail(arc_pts, inside=name)


def eid_prayer():
    p = Page()
    # Sunrise on Eid morning: a soft sky, the sun coming up, and two little clouds
    p.add('r-sky', box(0, 0, W, H), LAVENDER)
    p.add('r-sky-2', nat.land([(0, 140), (600, 160), (1100, 130), (1600, 150)]), PEACH)
    p.add('r-sky-3', nat.land([(0, 250), (500, 240), (1000, 260), (1600, 245)]), BUTTER_YELLOW)
    p.add('r-sun', circle(1170, 300, 110), SUNFLOWER)
    for k in range(1, 6):
        a = math.radians(-180 + k * 30)
        p.detail([(1170 + 135 * math.cos(a), 300 + 135 * math.sin(a)), (1170 + 165 * math.cos(a), 300 + 165 * math.sin(a))])
    p.add('r-cloud-1', nat.cumulus(620, 150, 220, 80), CREAM)
    p.add('r-cloud-2', nat.cumulus(900, 90, 180, 66), CREAM)
    palm(p, 'r-palm', 1405, 400, -20, 180)
    # The wall at the front of the prayer ground, with the mihrab in its middle, a minaret and a small minbar
    mx = 330
    p.add('r-minaret-cap', onion_dome(mx, 134, 100, 90), TEAL)
    p.detail([(mx, 44), (mx, 18)])
    p.add('r-minaret', rect(mx - 40, 130, 80, 280), CREAM)
    p.add('r-minaret-balcony', rounded(mx - 60, 220, 120, 44, 8), SUNFLOWER)
    p.add('r-wall', rect(140, 300, 1320, 116), CREAM)
    p.add('r-wall-top', rounded(130, 288, 1340, 40, 8), TEAL)
    p.add('r-mihrab', pointed_arch(740, 412, 120, 100), SKY_BLUE)
    p.add('r-mihrab-frame', pointed_arch(722, 412, 156, 120).difference(pointed_arch(740, 412, 120, 100)), SUNFLOWER)
    steps = poly((900, 412), (900, 382), (926, 382), (926, 352), (952, 352), (952, 322), (978, 322), (978, 260), (1010, 260), (1010, 412))
    p.add('r-minbar', steps, BROWN)
    p.add('r-minbar-dome', onion_dome(994, 262, 56, 56), SUNFLOWER)
    # The prayer ground: sand, and rows of mats laid out in lines towards the wall
    p.add('r-ground', box(0, 412, W, H), SAND)
    colours = [ROSE, TEAL, SKY_BLUE, BERRY, ORANGE, PURPLE, LEAF_GREEN, NAVY, CORAL]
    rows = [(438, 500, 8, 0), (530, 630, 7, 3), (668, 838, 6, 5)]
    for r, (y0, y1, n, shift) in enumerate(rows, 1):
        def span(y):
            k = 720 + (y - 430) * 0.22
            return 800 - k, 800 + k
        for i in range(n):
            pts = []
            for y in (y0, y1):
                l, rr = span(y)
                w = (rr - l) / n
                g = w * 0.2
                pts.append((l + w * i + g, l + w * (i + 1) - g))
            (a0, b0), (a1, b1) = pts
            mat(p, f'r-mat-{r}-{i + 1}', (a0, y0), (b0, y0), (b1, y1), (a1, y1), colours[(i + shift) % len(colours)], motif=r > 1)
    return p


def sharing_basket():
    p = Page()
    # The front of the house: its wall, the arched front door with a star wreath, a lantern beside it, and a window
    p.add('r-wall', box(0, 0, W, H), BUTTER_YELLOW)
    # The edge of the roof along the top, its tiles drawn in
    p.add('r-eave', smooth(unary_union([box(0, 0, W, 60)] + [circle(x, 60, 34) for x in range(34, W, 68)]), 2), CORAL)
    for x in range(68, W, 68):
        p.detail([(x, 0), (x, 70)], inside='r-eave')
    p.add('r-door-frame', arch(170, 780, 380, 560), SAND)
    door = arch(212, 780, 296, 520)
    p.add('r-door-left', door.intersection(box(212, 0, 360, 780)), BROWN)
    p.add('r-door-right', door.intersection(box(360, 0, 510, 780)), CHOCOLATE)
    for x0 in (236, 384):
        p.detail([(x0, 560), (x0 + 100, 560), (x0 + 100, 740), (x0, 740), (x0, 560)])
    p.detail([(346, 640), (346, 668)])
    p.detail([(374, 640), (374, 668)])
    # The wreath: a ring of leaves with little stars on it and a bow at the top, hanging from a nail
    p.detail([(360, 350), (360, 376)])
    p.add('r-wreath', circle(360, 450, 74).difference(circle(360, 450, 44)), LEAF_GREEN)
    for a in range(0, 360, 36):
        r = math.radians(a)
        p.detail([(360 + 50 * math.cos(r), 450 + 50 * math.sin(r)), (360 + 68 * math.cos(r + 0.2), 450 + 68 * math.sin(r + 0.2))], inside='r-wreath')
    for k, a in enumerate((150, 30, 90), 1):
        r = math.radians(a)
        p.add(f'r-wreath-star-{k}', star5(360 + 60 * math.cos(r), 450 + 60 * math.sin(r), 28), SUNFLOWER)
    p.add('r-wreath-bow', smooth(unary_union([ellipse(332, 376, 30, 18, rot=-20), ellipse(388, 376, 30, 18, rot=20), circle(360, 380, 14)]), 2), RED)
    p.detail([(560, 330), (640, 330), (640, 352)])
    ground_lantern(p, 'r-lantern', 640, 596, TEAL, BUTTER_YELLOW, ORANGE, MUSTARD, s=0.8)
    p.add('r-window-frame', arch(1310, 520, 240, 300), CREAM)
    p.add('r-window', arch(1334, 500, 192, 256), BABY_BLUE)
    p.detail([(1430, 250), (1430, 500)], inside='r-window')
    p.detail([(1334, 380), (1526, 380)], inside='r-window')
    p.add('r-window-sill', rounded(1290, 506, 280, 44, 8), SAND)
    # The ground: the doorstep with its mat, a pot of leaves, and flagstones down to the front
    p.add('r-ground', box(0, 780, W, H), SOFT_GREEN)
    p.add('r-step', rounded(140, 770, 440, 56, 6), LIGHT_GREY)
    p.add('r-mat', rounded(250, 778, 220, 42, 8), ROSE)
    p.detail([(276, 799), (444, 799)], inside='r-mat')
    for i, (x, y, w, h) in enumerate([(210, 842, 130, 58), (370, 846, 140, 54), (40, 852, 120, 48), (560, 850, 110, 50)], 1):
        p.add(f'r-stone-{i}', rounded(x, y, w, h, 20), GREY if i % 2 else LIGHT_GREY)
    potted_plant(p, 'r-pot', 'leaves', 80, 830, ORANGE, LEAF_GREEN)
    # The basket's handle, the food piled in it, and the basket in front
    bx = 1010
    p.add('r-basket-handle', ellipse(bx, 620, 272, 300).difference(ellipse(bx, 620, 228, 256)).intersection(box(0, 0, W, 620)), BROWN)
    # An open sack of rice, its top rolled down, the rice heaped up with a few grains drawn in
    p.add('r-rice-sack', Polygon(bezier((760, 650), (740, 560), (770, 480), (790, 450)) + bezier((920, 450), (940, 480), (970, 560), (950, 650))), SAND)
    p.add('r-rice', dome(855, 430, 160, 70), WARM_CREAM)
    for x, y, a in ((820, 400, 20), (850, 384, -10), (884, 404, 30), (838, 418, -30), (872, 420, 0), (800, 418, 40), (910, 418, -40), (856, 400, 60)):
        g = affinity.rotate(LineString([(x - 5, y), (x + 5, y)]), a)
        p.detail(list(g.coords), inside='r-rice')
    p.add('r-rice-sack-rim', rounded(766, 424, 178, 46, 18), PEACH)
    # A round loaf with slashes across its top, and a jar of honey
    p.add('r-bread', smooth(unary_union([ellipse(1060, 560, 100, 72).intersection(box(940, 470, 1180, 580)), rounded(960, 560, 200, 50, 20)]), 6), PEACH)
    for dx in (-44, 0, 44):
        p.detail([(1060 + dx - 16, 524), (1060 + dx + 16, 570)], inside='r-bread')
    p.add('r-jar', rounded(1160, 470, 110, 160, 24), BUTTER_YELLOW)
    p.add('r-jar-lid', rounded(1150, 440, 130, 48, 10), RED)
    p.detail([(1180, 536), (1250, 536)], inside='r-jar')
    p.add('r-orange', circle(990, 610, 50), ORANGE)
    p.detail([(990, 562), (1000, 572)], inside='r-orange')
    p.add('r-apple', smooth(unary_union([circle(1086, 612, 44), circle(1120, 612, 42)]), 4), RED)
    p.add('r-apple-leaf', ellipse(1128, 558, 30, 16, rot=-30), LEAF_GREEN)
    p.add('r-basket', Polygon(bezier((740, 640), (750, 760), (790, 870), (870, 880)) + bezier((1150, 880), (1230, 870), (1270, 760), (1280, 640))), MUSTARD)
    for y in (700, 760, 820):
        p.detail([(700, y), (1320, y)], inside='r-basket')
    for x in range(790, 1250, 52):
        p.detail([(x, 660), (x + (x - bx) * 0.1, 880)], inside='r-basket')
    p.add('r-basket-rim', rounded(720, 620, 580, 48, 22), BROWN)
    # A bunch of dates hanging over the front of the basket on its stalk, and grapes over the side
    p.detail(nat.spline([(836, 644), (850, 660), (856, 690)]))
    for i, (x, y) in enumerate([(806, 706), (856, 714), (906, 706), (830, 766), (880, 766)], 1):
        p.add(f'r-date-{i}', ellipse(x, y, 24, 34), CHOCOLATE)
    p.detail([(1250, 644), (1252, 670)])
    p.add('r-grapes', smooth(unary_union([circle(1252 + dx, 690 + dy, 22) for dx, dy in ((-40, 0), (0, 0), (40, 0), (-20, 34), (20, 34), (0, 68))]), 1), PURPLE)
    p.add('r-grape-leaf', ellipse(1290, 640, 36, 20, rot=-30), LEAF_GREEN)
    return p

PAGES = {'ramadan-night': ramadan_night, 'iftar-table': iftar_table, 'lanterns': lanterns, 'eid-morning': eid_morning, 'eid-al-adha': eid_al_adha,
         'eid-street': eid_street, 'masjid-lights': masjid_lights, 'new-moon': new_moon, 'eid-prayer': eid_prayer,
         'sharing-basket': sharing_basket}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
