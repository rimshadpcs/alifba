# Draws the ten pages of "Kind hearts" into this folder: feeding-birds.svg, helping-grandma.svg, smile.svg,
# planting.svg, dua-night.svg, water-for-cat.svg, neighbour.svg, salam.svg, clear-the-path.svg and gift.svg.
# Children doing small kind things, in the Holy places style: soft pastels, simple large shapes, a sky with clouds
# (or stars, or a room's wall) at the top and something different along the bottom of each page: flowers, a tiled
# floor, cobbles, a pond, a flower bed, a table. The children come from kit.py; the masjid, trees and hills from
# nature/draw.py. No locked regions, no grown-ups.
#
#   python3 -B draw.py        (needs shapely; -B keeps Python's cache folder out of content/)
import importlib.util
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from kit import *  # noqa: E402,F401,F403

_spec = importlib.util.spec_from_file_location('nature_draw', os.path.join(HERE, '..', 'nature', 'draw.py'))
nat = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(nat)


def sunflower(page, name, x, ground, h, s=1.0):
    """A tall sunflower: its stem and leaves, its petals and its middle"""
    top = ground - h
    page.add(f'{name}-leaves', tulip_leaves(x, top + 30, ground, 1.5 * s), LEAF_GREEN)
    petals = unary_union([ellipse(x + 44 * s * math.cos(math.radians(a)), top + 44 * s * math.sin(math.radians(a)), 30 * s, 15 * s, rot=a) for a in range(0, 360, 30)])
    page.add(f'{name}-petals', smooth(petals, 2), SUNFLOWER)
    page.add(f'{name}-middle', circle(x, top, 30 * s), BROWN)


def hedge(x0, x1, top, bottom, bump):
    """A garden hedge with a bumpy top"""
    n = max(int((x1 - x0) / bump), 1)
    return smooth(unary_union([circle(x0 + (k + 0.5) * (x1 - x0) / n, top + (k % 2) * 8, bump * 0.62) for k in range(n)] + [box(x0, top, x1, bottom)]), 3)


def feeding_birds():
    p = Page()
    sky_sun_clouds(p, sun=(1440, 120), clouds=((270, 150, 280), (800, 110, 240)))
    # The garden behind: a hedge, sunflowers, and the lawn
    p.add('r-hedge', hedge(-20, 1620, 520, 700, 120), LEAF_GREEN)
    for i, (x, h) in enumerate([(150, 330), (300, 280), (1300, 290), (1450, 340)], 1):
        sunflower(p, f'r-sunflower-{i}', x, 700, h)
    p.add('r-lawn', nat.land([(0, 660), (400, 640), (800, 670), (1200, 640), (1600, 660)]), SOFT_GREEN)
    # Seeds on the ground, drawn in
    for x, y in ((610, 870), (650, 852), (700, 880), (900, 876), (960, 856), (1010, 884), (760, 892), (840, 896)):
        p.detail(list(Point(x, y).buffer(3, resolution=6).exterior.coords), inside='r-lawn')
    # The girl with her bowl of seeds
    def bowl(hands):
        (lx, ly), (rx, ry) = hands
        cx, y = (lx + rx) / 2, ly - 6
        p.add('r-seeds', ellipse(cx, y - 8, 104, 44), SAND)
        for dx, dy in ((-40, -2), (-14, 4), (12, -6), (38, 3), (0, -12), (-28, -10), (26, -12)):
            p.detail(list(Point(cx + dx, y + dy).buffer(3, resolution=6).exterior.coords), inside='r-seeds')
        p.add('r-bowl', Polygon(bezier((cx - 108, y), (cx - 100, y + 80), (cx - 46, y + 96), (cx, y + 96)) + bezier((cx, y + 96), (cx + 46, y + 96), (cx + 100, y + 80), (cx + 108, y))[1:]).buffer(0)
              .union(ellipse(cx, y, 108, 24).difference(ellipse(cx, y - 2, 100, 18))), SKY_BLUE)
    girl(p, 'r-girl', 800, 846, 1.18, SKIN[1], LAVENDER, PEACH, ROSE, arms='front', hold=bowl)
    # Four little birds around her feet
    for i, (x, y, f, peck, c, w) in enumerate([(500, 790, 1, True, BABY_BLUE, SKY_BLUE), (610, 858, 1, False, BLUSH_PINK, ROSE),
                                                (1000, 858, -1, False, BUTTER_YELLOW, SUNFLOWER), (1110, 790, -1, True, LAVENDER, PURPLE)], 1):
        bird(p, f'r-bird-{i}', x, y, 1.1, c, w, facing=f, pecking=peck)
    tulips(p, [(80, 760), (210, 800), (1390, 800), (1520, 760)], [ROSE, ORANGE, BUBBLEGUM, SUNFLOWER])
    return p


def helping_grandma():
    p = Page()
    sky_sun_clouds(p, sun=(1460, 110), clouds=((300, 150, 260), (760, 100, 220)))
    # The cosy house: walls, roof and chimney, windows, the door, and the path up to it
    p.add('r-chimney', rect(1280, 190, 70, 140), CORAL)
    p.add('r-roof', smooth(poly((860, 380), (1170, 180), (1480, 380)), 8), ROSE)
    p.add('r-house', rect(900, 370, 540, 330), PEACH)
    for i, x in enumerate((960, 1300), 1):
        p.add(f'r-window-{i}', rounded(x, 430, 110, 110, 10), BABY_BLUE)
        p.detail([(x + 55, 432), (x + 55, 538)], inside=f'r-window-{i}')
        p.detail([(x + 2, 485), (x + 108, 485)], inside=f'r-window-{i}')
        p.add(f'r-flower-box-{i}', rounded(x - 10, 540, 130, 40, 8), BROWN)
    p.add('r-door', pointed_arch(1120, 700, 110, 190), SKY_BLUE)
    p.detail(list(Point(1206, 610).buffer(5, resolution=6).exterior.coords), inside='r-door')
    p.add('r-lawn', nat.land([(0, 690), (500, 670), (1000, 700), (1600, 680)]), SOFT_GREEN)
    p.add('r-path', Polygon([(1124, 700), (1226, 700), (1060, 905), (760, 905)]), SAND)
    # The garden fence, and its gate standing open by the path
    pickets = [rounded(x, 610, 40, 170, 18) for x in list(range(20, 640, 60)) + list(range(1300, 1600, 60))]
    rails = [box(0, 640, 660, 668), box(0, 730, 660, 758), box(1290, 640, W, 668), box(1290, 730, W, 758)]
    p.add('r-fence', smooth(unary_union(pickets + rails), 2), CREAM)
    p.add('r-gate', smooth(unary_union([rounded(x, 620, 40, 170, 18) for x in range(1300 - 230, 1300 - 40, 54)] + [box(1074, 650, 1250, 676), box(1074, 736, 1250, 762)]), 2), BUTTER_YELLOW)
    p.add('r-gate-post', rect(1250, 590, 50, 210), BROWN)
    # The boy with the two heavy shopping bags
    def bags(hands):
        for k, ((hx, hy), stuff) in enumerate(zip(hands, ('bread', 'apples')), 1):
            top = hy + 26
            if stuff == 'bread':
                p.add('r-bread', rounded(hx - 34, top - 70, 52, 110, 24).buffer(0), MUSTARD)
                p.add('r-greens', smooth(unary_union([ellipse(hx + 26, top - 50, 16, 46, rot=15), ellipse(hx + 44, top - 40, 16, 44, rot=30)]), 2), LEAF_GREEN)
            else:
                for j, (dx, dy) in enumerate(((-30, -26), (12, -32)), 1):
                    p.add(f'r-apple-{j}', circle(hx + dx, top + dy, 26), RED)
            p.add(f'r-bag-{k}', rounded(hx - 62, top, 124, 140, 14), [LAVENDER, MINT][k - 1])
            p.detail(nat.arc(hx, top + 4, 34, 200, 340, 10))
    boy(p, 'r-boy', 500, 866, 1.12, SKIN[2], shoes_c=BROWN, hair=CHOCOLATE, shirt=SKY_BLUE, trousers=NAVY, arms='out', hold=bags, look=6)
    tulips(p, [(80, 790), (230, 820), (1420, 820), (1540, 790)], [ROSE, SUNFLOWER, BUBBLEGUM, ORANGE])
    return p


def smile():
    p = Page()
    sky_sun_clouds(p, sun=(1460, 110), clouds=((260, 140, 260), (1060, 110, 240)))
    # The small masjid behind them, with trees on either side
    p.add('r-hills', nat.land([(0, 560), (500, 530), (1100, 550), (1600, 520)]), MINT)
    p.add('r-bush-1', nat.bush(560, 600, 200), LEAF_GREEN)
    p.add('r-bush-2', nat.bush(1040, 600, 200), LEAF_GREEN)
    nat.masjid(p, 'r-masjid', 800, 600, 1.1, (CREAM, SKY_BLUE, BUTTER_YELLOW, SKY_BLUE), minaret='right')
    p.add('r-plaza', nat.land([(0, 600), (800, 590), (1600, 600)]), PEACH)
    p.add('r-path', Polygon([(770, 598), (830, 598), (900, 905), (700, 905)]), SAND)
    # Two children waving to each other, smiling
    boy(p, 'r-boy', 370, 866, 1.15, SKIN[3], thobe=CREAM, shoes_c=BROWN, cap=MINT, arms='wave', look=8)
    girl(p, 'r-girl', 1230, 866, 1.15, SKIN[0], SKY_BLUE, LAVENDER, PURPLE, arms='wave-left', look=-8)
    tulips(p, [(70, 780), (640, 810), (960, 810), (1540, 780)], [ROSE, SUNFLOWER, ORANGE, BUBBLEGUM])
    return p


def planting():
    p = Page()
    sky_sun_clouds(p, sun=(1460, 110), clouds=((280, 150, 260), (760, 100, 230)))
    p.add('r-hills', nat.land([(0, 540), (500, 500), (1100, 530), (1600, 500)]), MINT)
    nat.leafy_tree(p, 'r-tree', 1450, 620, 380, FOREST)
    p.add('r-lawn', nat.land([(0, 620), (500, 600), (1100, 630), (1600, 610)]), SOFT_GREEN)
    # The sapling in its mound of soil
    p.add('r-soil', ellipse(800, 830, 150, 46), BROWN)
    sapling = unary_union([rect(792, 640, 16, 190)] + [ellipse(800 + dx, y, 40, 18, rot=r) for dx, y, r in ((-40, 690, -25), (40, 670, 25), (-36, 744, -20), (38, 724, 20))]
                          + [ellipse(800, 626, 18, 34)])
    p.add('r-sapling', smooth(sapling, 2), LEAF_GREEN)
    p.detail([(800, 650), (800, 820)], inside='r-sapling')
    # The boy watering it
    def can(hands):
        (lx, ly), (rx, ry) = hands
        body = rounded(rx + 10, ry - 20, 120, 110, 18)
        spout = Polygon([(rx + 120, ry + 20), (rx + 230, ry - 40), (rx + 244, ry - 24), (rx + 130, ry + 56)])
        p.add('r-can', smooth(unary_union([body, spout]), 3), TURQUOISE)
        p.add('r-can-handle', ellipse(rx + 70, ry - 34, 48, 32).difference(ellipse(rx + 70, ry - 34, 30, 16)).difference(body), TEAL)
        p.add('r-can-rose', ellipse(rx + 244, ry - 32, 18, 26, rot=-30), TEAL)
        for k in range(6):
            x0, y0 = rx + 262 + k * 9, ry - 20 + k * 22
            p.detail(nat.spline([(x0, y0), (x0 + 6, y0 + 12)]))
    boy(p, 'r-boy', 470, 850, 1.0, SKIN[5], thobe=MINT, shoes_c=NAVY, cap=CREAM, arms=[(370, 720), (590, 620)], hold=can, look=8)
    # The girl with a small pot of seeds, a sprout just showing
    def pot(hands):
        (lx, ly), (rx, ry) = hands
        cx, y = (lx + rx) / 2, ly - 30
        p.add('r-pot', Polygon([(cx - 76, y), (cx + 76, y), (cx + 56, y + 110), (cx - 56, y + 110)]).union(rounded(cx - 84, y - 14, 168, 40, 10)), CORAL)
        p.add('r-pot-soil', ellipse(cx, y - 14, 72, 22), BROWN)
        p.add('r-sprout', smooth(unary_union([rect(cx - 5, y - 84, 10, 70), ellipse(cx - 26, y - 84, 26, 13, rot=-20), ellipse(cx + 26, y - 88, 26, 13, rot=20)]), 2), LEAF_GREEN)
    girl(p, 'r-girl', 1130, 850, 1.0, SKIN[1], BUBBLEGUM, MINT, ROSE, arms='front', hold=pot, look=-6)
    tulips(p, [(80, 790), (1380, 820), (1520, 790)], [SUNFLOWER, ROSE, ORANGE])
    return p


def dua_night():
    p = Page()
    # The night sky, the crescent and the stars, and a small masjid on the hill far off
    p.add('r-sky', box(0, 0, W, H), NAVY)
    p.add('r-moon', crescent(1280, 170, 100), BUTTER_YELLOW)
    for i, (x, y, r) in enumerate([(140, 110, 34), (420, 70, 30), (680, 160, 32), (940, 80, 30), (1520, 330, 30), (300, 300, 30), (1060, 260, 30)], 1):
        p.add(f'r-star-{i}', star5(x, y, r, turn=(i * 13) % 30 - 15), SUNFLOWER)
    for x, y in ((560, 90), (820, 250), (220, 210), (1460, 70), (1150, 360)):
        p.detail([(x - 10, y), (x + 10, y)])
        p.detail([(x, y - 10), (x, y + 10)])
    p.add('r-hills', nat.land([(0, 560), (500, 520), (1000, 540), (1600, 500)]), INDIGO)
    nat.masjid(p, 'r-masjid', 1250, 540, 0.7, (CREAM, TEAL, SUNFLOWER, BUTTER_YELLOW), minaret='right', side_domes=False)
    p.add('r-grass', nat.land([(0, 620), (600, 600), (1200, 630), (1600, 610)]), TEAL)
    # The prayer mat on the grass: its border and its middle, with fringes at both ends
    outer = Polygon([(440, 630), (1160, 630), (1250, 880), (350, 880)])
    inner = Polygon([(480, 656), (1120, 656), (1196, 854), (404, 854)])
    p.add('r-mat-border', outer.difference(inner), SUNFLOWER)
    p.add('r-mat', inner, ROSE)
    for x in range(460, 1150, 28):
        p.detail([(x, 632), (x - 2, 612)], inside='r-grass')
    for x in range(366, 1240, 30):
        p.detail([(x, 878), (x + 2, 898)], inside='r-grass')
    # The girl, sitting on it with her hands raised in dua
    girl(p, 'r-girl', 800, 826, 1.4, SKIN[3], LAVENDER, PEACH, arms='dua', sit='floor', happy=True, cupped=True)
    # Grass along the bottom
    p.add('r-grass-1', nat.blades(90, 905, 150, n=5, spread=100), FOREST)
    p.add('r-grass-2', nat.blades(1510, 905, 150, n=5, spread=100), FOREST)
    return p


# ---- helpers for the pages after the first five ----

def flower5(x, y, r):
    """A small round flower of five petals"""
    return smooth(unary_union([circle(x + r * math.cos(math.radians(a)), y + r * math.sin(math.radians(a)), r) for a in range(-90, 270, 72)]), 2)


def cat(page, name, cx, ground, s, colour, chest, tail_c=None, facing=-1):
    """A little cat sitting up, turned towards `facing`: its tail curled round behind, its body and head with two
    ears, and a chest patch. One eye, a nose and whiskers are drawn in."""
    f = facing
    hx, hy = cx + f * 34 * s, ground - 172 * s
    tail = LineString(bezier((cx - f * 40 * s, ground - 16 * s), (cx - f * 120 * s, ground - 6 * s), (cx - f * 132 * s, ground - 90 * s),
                             (cx - f * 100 * s, ground - 140 * s))).buffer(16 * s, cap_style=1)
    page.add(f'{name}-tail', tail, tail_c or colour)
    body = unary_union([ellipse(cx, ground - 64 * s, 62 * s, 66 * s), ellipse(cx + f * 16 * s, ground - 112 * s, 44 * s, 50 * s),
                        rounded(cx + f * 34 * s - 22 * s, ground - 110 * s, 44 * s, 110 * s, 20 * s)])
    head = unary_union([ellipse(hx, hy, 52 * s, 44 * s),
                        poly((hx - 46 * s, hy - 10 * s), (hx - 42 * s, hy - 70 * s), (hx - 6 * s, hy - 38 * s)),
                        poly((hx + 46 * s, hy - 10 * s), (hx + 42 * s, hy - 70 * s), (hx + 6 * s, hy - 38 * s))])
    page.add(name, smooth(unary_union([body, head]), 3), colour)
    # The front leg's edge and the chin, where the head meets the body
    page.detail([(cx + f * 12 * s, ground - 96 * s), (cx + f * 12 * s, ground - 2 * s)], inside=name)
    page.detail([(hx + 52 * s * math.cos(math.radians(a)), hy + 44 * s * math.sin(math.radians(a))) for a in range(30, 151, 10)], inside=name)
    page.add(f'{name}-chest', ellipse(cx + f * 30 * s, ground - 118 * s, 24 * s, 36 * s), chest)
    # The face, turned to one side: one eye, a small nose, whiskers, and a line inside each ear
    page.details.append((name, ellipse(hx + f * 18 * s, hy - 4 * s, 3.2 * s, 5.2 * s).exterior))
    nx = hx + f * 42 * s
    page.detail([(nx - f * 8 * s, hy + 8 * s), (nx, hy + 10 * s), (nx - f * 5 * s, hy + 17 * s)], inside=name)
    for dy0, dy1 in ((14, 8), (20, 24)):
        page.detail([(nx - f * 10 * s, hy + dy0 * s), (nx + f * 26 * s, hy + dy1 * s)])
    for side in (-1, 1):
        page.detail([(hx + side * 36 * s, hy - 22 * s), (hx + side * 36 * s, hy - 52 * s), (hx + side * 18 * s, hy - 34 * s)], inside=name)


def floor_tiles(page, name, rows, colour, base_colour, vp=(800, 120), step=180, hide=None):
    """A courtyard floor of square tiles seen a little from above: the floor itself, then every other tile on it
    (leaving out any that will be mostly hidden under `hide`)"""
    page.add(name, box(0, rows[0], W, H), base_colour)
    def xat(xb, y):
        return vp[0] + (xb - vp[0]) * (y - vp[1]) / (H - vp[1])
    k = 0
    for r in range(len(rows) - 1):
        y0, y1 = rows[r], rows[r + 1]
        for c, xb in enumerate(range(-1780, 3400, step)):
            if (c + r) % 2:
                continue
            q = Polygon([(xat(xb, y0), y0), (xat(xb + step, y0), y0), (xat(xb + step, y1), y1), (xat(xb, y1), y1)]).intersection(box(0, 0, W, H))
            shows = q.difference(hide) if hide is not None else q
            if shows.area < 2400 or min(shows.bounds[2] - shows.bounds[0], shows.bounds[3] - shows.bounds[1]) < 50:
                continue
            k += 1
            page.add(f'{name}-tile-{k}', q, colour)


def water_for_cat():
    p = Page()
    sky_sun_clouds(p, sun=(1460, 100), clouds=((300, 110, 240), (860, 80, 200)))
    # The courtyard wall, with its coping, an arched window and a doorway
    p.add('r-wall', rect(0, 250, W, 480), PEACH)
    p.add('r-coping', rect(0, 228, W, 46), CORAL)
    p.add('r-window', pointed_arch(170, 560, 170, 240), BABY_BLUE)
    for x in (226, 284):
        p.detail([(x, 330), (x, 558)], inside='r-window')
    p.detail([(172, 450), (338, 450)], inside='r-window')
    p.add('r-sill', rounded(150, 550, 210, 46, 10), CREAM)
    p.add('r-door-arch', pointed_arch(1180, 730, 260, 410), SAND)
    p.add('r-door', pointed_arch(1210, 730, 200, 360), TEAL)
    p.detail([(1310, 392), (1310, 728)], inside='r-door')
    for x in (1290, 1330):
        p.detail(list(Point(x, 570).buffer(5, resolution=6).exterior.coords), inside='r-door')
    # A flowering creeper spilling over the top of the wall
    creeper = unary_union([circle(x, y, r) for x, y, r in ((470, 236, 40), (530, 214, 50), (600, 230, 46), (664, 214, 44), (724, 240, 40),
                                                          (560, 270, 36), (650, 270, 34), (604, 300, 30))])
    p.add('r-creeper', smooth(creeper, 3), LEAF_GREEN)
    for i, (x, y) in enumerate(((500, 230), (604, 214), (700, 238), (606, 288)), 1):
        p.add(f'r-creeper-flower-{i}', flower5(x, y, 14), BUBBLEGUM)
    # The tiled floor
    floor_tiles(p, 'r-floor', [730, 806, 905], TURQUOISE, CREAM, hide=unary_union([rect(20, 740, 220, 165), rect(1380, 680, 220, 225), rect(392, 600, 260, 260)]))
    # The girl pouring water from a jug, held out by its handle
    gx, gs = 500, 1.08
    sh = 862 - 298 * gs
    hand = (gx + 168 * gs, sh + 34 * gs)
    turn_by = 55
    body = unary_union([ellipse(0, 20, 54, 50), smooth(Polygon([(-32, -14), (-24, -50), (-40, -74), (40, -74), (24, -50), (32, -14)]), 3),
                        poly((24, -74), (80, -94), (72, -76), (30, -46))])
    handle = ellipse(-50, -14, 30, 42).difference(ellipse(-50, -14, 15, 27)).difference(body)
    grip = affinity.rotate(Point(-78, -14), turn_by, origin=(0, 0))
    jx, jy = hand[0] - grip.x, hand[1] - grip.y
    def turn(g):
        return affinity.translate(affinity.rotate(g, turn_by, origin=(0, 0)), jx, jy)
    def jug(hands):
        p.add('r-jug-handle', smooth(turn(handle), 2), SKY_BLUE)
        p.add('r-jug', smooth(turn(body), 3), SKY_BLUE)
        p.add('r-jug-band', turn(rect(-60, 6, 120, 28)).intersection(turn(body).buffer(-1)), SUNFLOWER)
    girl(p, 'r-girl', gx, 862, gs, SKIN[4], SUNFLOWER, TEAL, CORAL, arms=[(gx - 104 * gs, sh + 170 * gs), hand], hold=jug, look=10)
    # The stream of water, the bowl and the thirsty cat waiting by it
    tip = turn(Point(74, -88))
    sx, sy = tip.x, tip.y
    bx, by = sx + 44, 850
    p.add('r-stream', nat.ribbon([(sx - 6, sy - 6), (sx + 24, sy + 30), (sx + 38, sy + 90), (bx - 2, by - 44)], 30, 22), BABY_BLUE)
    p.add('r-bowl-water', ellipse(bx, by - 40, 86, 26), SKY_BLUE)
    p.add('r-bowl', Polygon(bezier((bx - 100, by - 40), (bx - 94, by + 4), (bx - 52, by + 14), (bx, by + 14)) + bezier((bx, by + 14), (bx + 52, by + 14), (bx + 94, by + 4), (bx + 100, by - 40))[1:])
          .union(ellipse(bx, by - 40, 100, 34)).difference(ellipse(bx, by - 40, 86, 26)), ROSE)
    p.detail([(bx - 30, by - 44), (bx - 50, by - 52)], inside='r-bowl-water')
    p.detail([(bx + 26, by - 44), (bx + 46, by - 52)], inside='r-bowl-water')
    cat(p, 'r-cat', bx + 230, 860, 1.15, ORANGE, CREAM, facing=-1)
    # Pots of plants in the front corners
    p.add('r-pot-1-plant', nat.blades(130, 770, 220, n=6, spread=120), FOREST)
    p.add('r-pot-1', smooth(Polygon([(40, 760), (220, 760), (196, 905), (64, 905)]).union(rounded(26, 740, 208, 44, 12)), 3), CORAL)
    p.add('r-pot-2-plant', smooth(unary_union([circle(1490 + dx, 730 + dy, 46) for dx, dy in ((-50, 10), (0, -26), (50, 8), (0, 30))]), 3), LEAF_GREEN)
    for i, (dx, dy) in enumerate(((-46, -12), (34, -36), (40, 24)), 1):
        p.add(f'r-pot-2-flower-{i}', flower5(1490 + dx, 730 + dy, 15), RED)
    p.add('r-pot-2', smooth(Polygon([(1400, 790), (1580, 790), (1556, 905), (1424, 905)]).union(rounded(1386, 770, 208, 44, 12)), 3), SKY_BLUE)
    return p


def paving(page, name, rows, colours, step=200, hide=None):
    """A pavement of long stone slabs, each row set half a slab along from the one above, every slab its own region
    (those that will be mostly hidden under `hide` are left to the pavement beneath)"""
    page.add(name, box(0, rows[0], W, H), colours[0])
    k = 0
    for r in range(len(rows) - 1):
        y0, y1 = rows[r], min(rows[r + 1], H)
        for c, x in enumerate(range(-step + (step // 2 if r % 2 else 0), W + step, step)):
            q = box(x, y0, x + step, y1).intersection(box(0, 0, W, H))
            shows = q.difference(hide) if hide is not None else q
            if shows.area < 2400 or shows.bounds[2] - shows.bounds[0] < 50:
                continue
            k += 1
            page.add(f'{name}-slab-{k}', q, colours[(c + r) % len(colours)])


def neighbour():
    p = Page()
    sky_sun_clouds(p, sun=(150, 110), clouds=((520, 140, 260), (980, 90, 220)))
    nat.leafy_tree(p, 'r-tree', 260, 610, 420, LEAF_GREEN)
    # The pavement, under everything that stands on it
    paving(p, 'r-pavement', [790, 846, 905], [LIGHT_GREY, SAND, GREY], step=230, hide=rect(1060, 780, 300, 70))
    # The low garden wall next door, with a hedge along its top
    p.add('r-hedge', hedge(-20, 990, 620, 680, 110), FOREST)
    p.add('r-garden-wall', rect(0, 664, 990, 136), CREAM)
    for y in (710, 756):
        p.detail([(4, y), (986, y)], inside='r-garden-wall')
    for row, y0 in enumerate((664, 710, 756)):
        for x in range(60 + row % 2 * 60, 990, 120):
            p.detail([(x, y0 + 2), (x, y0 + 44)], inside='r-garden-wall')
    # The neighbour's house: its roof with a round window, the wall, the door on its step, a lantern and a window
    p.add('r-roof', smooth(poly((930, 300), (1300, 100), (1680, 300)), 8), CORAL)
    p.add('r-attic-window', circle(1300, 216, 44), BABY_BLUE)
    p.detail([(1300, 174), (1300, 258)], inside='r-attic-window')
    p.detail([(1258, 216), (1342, 216)], inside='r-attic-window')
    p.add('r-house', rect(980, 290, 640, 510), BUTTER_YELLOW)
    p.add('r-door-frame', arch(1100, 800, 220, 360), CREAM)
    p.add('r-door', arch(1126, 800, 168, 322), BERRY)
    for y0, y1 in ((560, 660), (690, 780)):
        p.detail([(1152, y0), (1268, y0), (1268, y1), (1152, y1), (1152, y0)], inside='r-door')
    p.detail(arc(1210, 600, 12, 0, 360, 12), inside='r-door')
    p.add('r-step', rounded(1070, 792, 280, 48, 10), GREY)
    p.add('r-lantern', smooth(unary_union([rounded(1018, 452, 56, 74, 10), dome(1046, 456, 76, 34), rect(1038, 410, 16, 14)]), 3), SUNFLOWER)
    p.detail([(1046, 410), (1046, 396), (1000, 396)])
    p.detail([(1030, 470), (1030, 512)], inside='r-lantern')
    p.detail([(1062, 470), (1062, 512)], inside='r-lantern')
    p.add('r-window', rect(1410, 420, 140, 160), BABY_BLUE)
    p.detail([(1480, 422), (1480, 578)], inside='r-window')
    p.detail([(1412, 500), (1548, 500)], inside='r-window')
    p.add('r-shutter-1', rect(1360, 410, 50, 180), SKY_BLUE)
    p.add('r-shutter-2', rect(1550, 410, 50, 180), SKY_BLUE)
    p.add('r-flower-box', rounded(1390, 580, 180, 46, 8), BROWN)
    for i, x in enumerate((1428, 1480, 1532), 1):
        p.add(f'r-box-flower-{i}', flower5(x, 566, 14), [ROSE, SUNFLOWER, ROSE][i - 1])
    # A round bay tree in a pot by the door
    p.add('r-bay', circle(1470, 690, 62), LEAF_GREEN)
    p.detail([(1470, 752), (1470, 774)])
    p.add('r-bay-pot', smooth(Polygon([(1414, 770), (1526, 770), (1508, 850), (1432, 850)]).union(rounded(1404, 760, 132, 30, 8)), 3), ORANGE)
    p.add('r-doormat', rounded(1124, 846, 172, 48, 10), MUSTARD)
    for x in range(1146, 1290, 24):
        p.detail([(x, 852), (x, 888)], inside='r-doormat')
    # The boy carrying a covered plate of food to next door
    bx, py = 780, 680
    def plate(hands):
        p.add('r-plate', smooth(unary_union([ellipse(bx, py, 138, 20), Polygon([(bx - 138, py), (bx + 138, py), (bx + 100, py + 40), (bx - 100, py + 40)])]), 4), ROSE)
        p.add('r-cover', dome(bx, py - 2, 196, 106), LIGHT_GREY)
        p.add('r-cover-knob', circle(bx, py - 118, 22), SUNFLOWER)
        p.detail(arc(bx - 8, py - 6, 74, 205, 245, 6), inside='r-cover')
    boy(p, 'r-boy', bx, 834, 1.08, SKIN[0], thobe=SKY_BLUE, shoes_c=NAVY, hair=BROWN, arms=[(bx - 126, py + 6), (bx + 126, py + 6)], hold=plate, look=10)
    return p


def duck(page, name, cx, cy, s, colour, facing=1):
    """A duckling floating on the water: its body with a pointed tail, its head with a beak, a wing and an eye drawn in"""
    f = facing
    body = Polygon(bezier((cx + f * 50 * s, cy), (cx + f * 50 * s, cy + 40 * s), (cx - f * 40 * s, cy + 40 * s), (cx - f * 60 * s, cy - 6 * s))
                   + bezier((cx - f * 60 * s, cy - 6 * s), (cx - f * 74 * s, cy - 30 * s), (cx - f * 50 * s, cy - 14 * s), (cx - f * 30 * s, cy - 14 * s))[1:]
                   + [(cx + f * 30 * s, cy - 14 * s)])
    head = unary_union([circle(cx + f * 34 * s, cy - 40 * s, 26 * s),
                        smooth(poly((cx + f * 52 * s, cy - 46 * s), (cx + f * 80 * s, cy - 34 * s), (cx + f * 52 * s, cy - 26 * s)), 3)])
    page.add(name, smooth(unary_union([body, head]), 3), colour)
    page.detail([(cx + f * 56 * s, cy - 44 * s), (cx + f * 56 * s, cy - 28 * s)], inside=name)
    page.details.append((name, ellipse(cx + f * 40 * s, cy - 46 * s, 2.6 * s, 4 * s).exterior))
    page.detail(arc(cx - f * 4 * s, cy - 6 * s, 26 * s, 20, 160, 10), inside=name)


def bench(page, name, x, ground, w, colour):
    """A park bench: its back rail and seat to colour, its legs drawn in"""
    page.add(f'{name}-back', rounded(x, ground - 150, w, 50, 10), colour)
    page.add(f'{name}-seat', rounded(x - 14, ground - 80, w + 28, 44, 10), colour)
    for lx in (x + 30, x + w - 30):
        page.detail([(lx, ground - 100), (lx, ground - 80)])
        page.detail([(lx, ground - 36), (lx - 6, ground)])


def salam():
    p = Page()
    p.add('r-sky', box(0, 0, W, H), BABY_BLUE)
    cloud_row(p, ((220, 130, 260), (700, 90, 220), (1180, 140, 280)))
    nat.birds(p, [(930, 230, 1.2), (1000, 200, 1.0), (1500, 110, 1.1)])
    p.add('r-hills', nat.land([(0, 520), (500, 480), (1100, 510), (1600, 470)]), MINT)
    nat.woods(p, 'r-woods', 420, 1320, 600, 100, 7, FOREST)
    nat.leafy_tree(p, 'r-tree', 190, 640, 460, LEAF_GREEN)
    p.add('r-lawn', nat.land([(0, 600), (600, 580), (1200, 600), (1600, 580)]), SOFT_GREEN)
    bench(p, 'r-bench', 1230, 700, 220, BROWN)
    p.add('r-bush', nat.bush(1530, 730, 210), LEAF_GREEN)
    # The path through the park
    p.add('r-path', Polygon(bezier((780, 592), (760, 680), (560, 760), (470, 905)) + bezier((1170, 905), (1020, 780), (880, 690), (860, 592))[0:]), SAND)
    nat.grass_strokes(p, 'r-lawn', [(300, 700), (420, 650), (1180, 650), (1240, 800), (1420, 820), (1120, 720)])
    # Two friends meeting on the path, each saying salam with a wave
    boy(p, 'r-boy-1', 600, 860, 1.05, SKIN[5], thobe=LAVENDER, shoes_c=BROWN, cap=CREAM, arms='wave', look=8)
    boy(p, 'r-boy-2', 1010, 860, 1.05, SKIN[1], shoes_c=GREY, hair=BLACK, shirt=ORANGE, trousers=NAVY, arms='wave-left', look=-8)
    # The pond in the front corner, with lily pads, a lotus, a duckling and reeds
    p.add('r-pond', nat.blob([(-40, 760), (200, 740), (380, 790), (420, 860), (300, 940), (-40, 940)]), SKY_BLUE)
    for x, y in ((150, 820), (260, 870)):
        p.detail([(x - 40, y), (x + 40, y)], inside='r-pond')
    for i, (x, y, r) in enumerate(((90, 870, 46), (330, 820, 40)), 1):
        pad = ellipse(x, y, r * 1.3, r * 0.6).difference(poly((x, y), (x + r * 1.5, y - r * 0.4), (x + r * 1.5, y + r * 0.1)))
        p.add(f'r-lily-pad-{i}', smooth(pad, 2), LEAF_GREEN)
    p.add('r-lotus', smooth(unary_union([ellipse(90 + dx, 846, 14, 30, rot=dx) for dx in (-22, 0, 22)]), 2), BUBBLEGUM)
    duck(p, 'r-duck', 220, 800, 0.9, SUNFLOWER, facing=1)
    p.add('r-reeds', nat.blades(420, 860, 150, n=4, spread=60, lean=10), FOREST)
    return p


def clear_the_path():
    p = Page()
    sky_sun_clouds(p, sun=(1460, 110), clouds=((260, 120, 240), (1020, 90, 220)))
    p.add('r-hills', nat.land([(0, 470), (500, 440), (1100, 470), (1600, 440)]), MINT)
    # The garden wall at the back, with the arch of roses the path runs through
    p.add('r-wall', rect(0, 470, W, 100).difference(rect(712, 440, 176, 140)), CREAM)
    for x in range(80, W, 160):
        if not 700 < x < 900:
            p.detail([(x, 472), (x, 568)], inside='r-wall')
    p.detail([(4, 520), (W - 4, 520)], inside='r-wall')
    p.add('r-arch', arch(670, 600, 260, 300).difference(arch(712, 600, 176, 258)), LEAF_GREEN)
    for i, (x, y) in enumerate(((690, 520), (722, 380), (800, 320), (878, 380), (910, 520)), 1):
        p.add(f'r-rose-{i}', flower5(x, y, 16), RED)
    p.add('r-lawn', nat.land([(0, 600), (500, 590), (1100, 600), (1600, 590)]), SOFT_GREEN)
    nat.fir(p, 'r-fir', 470, 640, 310, FOREST)
    nat.leafy_tree(p, 'r-tree', 1420, 650, 420, LEAF_GREEN)
    # The garden path, sweeping down from the arch, with pebbles drawn in
    p.add('r-path', Polygon(bezier((730, 596), (700, 700), (420, 780), (330, 905)) + bezier((990, 905), (980, 780), (880, 700), (870, 596))), SAND)
    for x, y in ((760, 650), (820, 700), (700, 760), (560, 820), (650, 860), (860, 840), (900, 760), (480, 880), (780, 890)):
        p.detail(list(ellipse(x, y, 7, 4).exterior.coords), inside='r-path')
    # Stones she has already moved, in a tidy pile off the path
    for i, (x, y, r) in enumerate(((1250, 830, 34), (1320, 836, 30), (1286, 798, 28)), 1):
        p.add(f'r-stone-{i}', ellipse(x, y, r * 1.3, r), [GREY, LIGHT_GREY, GREY][i - 1])
    # The girl carrying a fallen branch off the path
    gx, gs = 1000, 1.05
    sh = 870 - 298 * gs
    def branch(hands):
        (lx, ly), (rx, ry) = hands
        stick = unary_union([LineString([(lx - 80, ly + 26), (rx + 110, ry - 34)]).buffer(15, cap_style=1),
                             LineString([(rx - 20, ry - 10), (rx + 50, ry - 100)]).buffer(11, cap_style=1)])
        p.add('r-branch', smooth(stick, 2), BROWN)
        sprigs = [(rx + 120, ry - 54, -30), (rx + 150, ry - 20, 10), (rx + 56, ry - 126, -70), (rx + 92, ry - 112, -20)]
        p.add('r-branch-leaves', smooth(unary_union([ellipse(x, y, 40, 22, rot=r) for x, y, r in sprigs]), 3), LEAF_GREEN)
        for x, y, r in sprigs:
            a = math.radians(r)
            p.detail([(x - 30 * math.cos(a), y - 30 * math.sin(a)), (x + 30 * math.cos(a), y + 30 * math.sin(a))], inside='r-branch-leaves')
    girl(p, 'r-girl', gx, 870, gs, SKIN[2], PURPLE, BUTTER_YELLOW, ROSE, arms=[(gx - 150 * gs, sh + 120 * gs), (gx + 150 * gs, sh + 104 * gs)], hold=branch, look=-4)
    p.add('r-bush', nat.bush(1500, 910, 280), FOREST)
    for i, (x, y) in enumerate(((1430, 820), (1530, 790), (1560, 860)), 1):
        p.add(f'r-bush-flower-{i}', flower5(x, y, 16), WARM_CREAM if i % 2 else BUBBLEGUM)
    # A raised flower bed with a brick edge in the front corner
    p.add('r-bed-leaves', nat.blades(150, 800, 170, n=7, spread=200), LEAF_GREEN)
    for i, (x, y) in enumerate(((70, 680), (150, 650), (232, 690)), 1):
        p.add(f'r-bed-flower-{i}', flower5(x, y, 22), [ORANGE, BUBBLEGUM, SUNFLOWER][i - 1])
        p.add(f'r-bed-flower-{i}-middle', circle(x, y, 20), [SUNFLOWER, SUNFLOWER, ORANGE][i - 1])
    p.add('r-bed', rect(0, 780, 330, 125), CORAL)
    for y in (822, 864):
        p.detail([(4, y), (326, y)], inside='r-bed')
    for row, y0 in enumerate((780, 822, 864)):
        for x in range(50 + row % 2 * 50, 330, 100):
            p.detail([(x, y0 + 2), (x, y0 + 40)], inside='r-bed')
    return p


def curtain(x, top, w, h, side):
    """A curtain hanging from the rail and tied back towards the side of the window"""
    o = x if side < 0 else x + w
    i = x + w if side < 0 else x
    pts = [(o, top), (i, top)] + bezier((i, top), (i, top + h * 0.35), (o - side * w * 0.1, top + h * 0.55), (o - side * w * 0.25, top + h * 0.62))[1:]
    pts += bezier((o - side * w * 0.25, top + h * 0.62), (o - side * w * 0.5, top + h * 0.75), (o - side * w * 0.6, top + h * 0.9), (o - side * w * 0.55, top + h))[1:]
    pts += [(o, top + h)]
    return smooth(Polygon(pts).buffer(0), 4)


def gift():
    p = Page()
    # The room: the wall, a window with the sky and a cloud outside, its curtains, a shelf, and the floor
    p.add('r-wall', box(0, 0, W, 720), BLUSH_PINK)
    p.add('r-window-sky', arch(190, 520, 300, 400), BABY_BLUE)
    p.add('r-window-cloud', cloud(330, 330, 170).intersection(arch(190, 520, 300, 400).buffer(-4)), WARM_CREAM)
    p.add('r-window-frame', arch(170, 540, 340, 440).difference(arch(190, 520, 300, 400)), CREAM)
    p.detail([(340, 122), (340, 518)], inside='r-window-sky')
    p.detail([(192, 330), (488, 330)], inside='r-window-sky')
    p.add('r-sill', rounded(150, 530, 380, 44, 10), CREAM)
    p.add('r-curtain-1', curtain(110, 70, 120, 520, -1), TEAL)
    p.add('r-curtain-2', curtain(450, 70, 120, 520, 1), TEAL)
    p.add('r-rail', rounded(90, 50, 500, 40, 18), BROWN)
    # Bunting across the wall, and the shelf with a plant, a jar and some books
    rope = bezier((640, 30), (900, 100), (1300, 100), (1600, 44))
    p.detail(rope)
    for i, t in enumerate((0.08, 0.22, 0.36, 0.5, 0.64, 0.78, 0.92), 1):
        k = int(t * (len(rope) - 1))
        (x0, y0), (x1, y1) = rope[k], rope[min(k + 3, len(rope) - 1)]
        d = math.hypot(x1 - x0, y1 - y0)
        ux, uy = (x1 - x0) / d, (y1 - y0) / d
        ax, ay = x0 - ux * 38, y0 - uy * 38
        bx_, by_ = x0 + ux * 38, y0 + uy * 38
        p.add(f'r-flag-{i}', smooth(poly((ax, ay), (bx_, by_), (x0 - uy * 76, y0 + ux * 76)), 3), [SKY_BLUE, SUNFLOWER, LEAF_GREEN, ORANGE, PURPLE, ROSE, TURQUOISE][i - 1])
    p.add('r-plant', nat.blades(1240, 290, 96, n=5, spread=70), LEAF_GREEN)
    p.add('r-plant-pot', smooth(Polygon([(1190, 270), (1290, 270), (1276, 350), (1204, 350)]), 3), ORANGE)
    p.add('r-jar', rounded(1330, 260, 74, 90, 16), SKY_BLUE)
    p.add('r-jar-lid', rounded(1324, 226, 86, 44, 10), SUNFLOWER)
    for i, (x, h, c) in enumerate(((1440, 124, PURPLE), (1488, 104, SUNFLOWER), (1536, 132, LEAF_GREEN)), 1):
        p.add(f'r-book-{i}', rect(x, 350 - h, 48, h), c)
    p.add('r-shelf', rounded(1150, 346, 450, 44, 8), BROWN)
    p.add('r-skirting', rect(0, 680, W, 46), WARM_CREAM)
    p.add('r-floor', box(0, 720, W, H), SAND)
    for y in (770, 830):
        p.detail([(4, y), (W - 4, y)], inside='r-floor')
    for row, (y0, y1) in enumerate(((720, 770), (770, 830), (830, 900))):
        for x in range(140 + row * 130, W, 400):
            p.detail([(x, y0 + 2), (x, y1 - 2)], inside='r-floor')
    # The rug the girls stand on
    p.add('r-rug-border', ellipse(800, 832, 560, 76), PURPLE)
    p.add('r-rug', ellipse(800, 832, 510, 56), BUTTER_YELLOW)
    for k in range(-3, 4):
        x = 800 + k * 130
        p.detail([(x - 22, 832), (x, 818), (x + 22, 832), (x, 846), (x - 22, 832)], inside='r-rug')
    # One girl giving her friend a wrapped present
    gx, gs = 590, 1.05
    sh = 856 - 298 * gs
    bx, by = gx + 130 * gs, sh + 120 * gs
    def present(hands):
        box_ = rounded(bx - 92, by - 62, 184, 124, 8)
        p.add('r-present', box_, SUNFLOWER)
        p.add('r-ribbon', unary_union([rect(bx - 21, by - 62, 42, 124), rect(bx - 92, by - 21, 184, 42)]).intersection(box_), RED)
        p.add('r-bow', smooth(unary_union([ellipse(bx - 36, by - 80, 36, 22, rot=-20), ellipse(bx + 36, by - 80, 36, 22, rot=20), circle(bx, by - 70, 18)]), 3), RED)
        p.detail([(bx, by - 70), (bx - 28, by - 84)], inside='r-bow')
        p.detail([(bx, by - 70), (bx + 28, by - 84)], inside='r-bow')
    girl(p, 'r-girl-1', gx, 856, gs, SKIN[3], TURQUOISE, CORAL, PURPLE, arms=[(bx - 88, by + 52), (bx + 70, by + 58)], hold=present, look=10)
    g2 = 1050
    girl(p, 'r-girl-2', g2, 856, gs, SKIN[0], ROSE, MINT, SKY_BLUE, arms=[(bx + 112, by + 4), (g2 + 104 * gs, sh + 170 * gs)], look=-10)
    # In front: a low table with a bowl of dates, and a floor cushion
    for i, (x, y, c) in enumerate(((122, 730, ORANGE), (218, 730, ORANGE), (170, 708, RED)), 1):
        p.add(f'r-fruit-{i}', circle(x, y, 32), c)
    p.detail([(170, 678), (176, 662)])
    p.detail(list(ellipse(194, 664, 14, 7, rot=-20).exterior.coords))
    p.add('r-bowl', Polygon(bezier((70, 746), (80, 800), (130, 810), (170, 810)) + bezier((170, 810), (210, 810), (260, 800), (270, 746))[1:]), SKY_BLUE)
    p.add('r-table', rounded(-20, 806, 380, 46, 12), BROWN)
    p.add('r-table-legs', unary_union([rect(30, 846, 46, 70), rect(270, 846, 46, 70)]), CHOCOLATE)
    p.add('r-cushion', smooth(rounded(1330, 770, 320, 170, 70), 4), INDIGO)
    p.details.append(('r-cushion', rounded(1356, 796, 268, 118, 52).exterior))
    return p


PAGES = {'feeding-birds': feeding_birds, 'helping-grandma': helping_grandma, 'smile': smile, 'planting': planting, 'dua-night': dua_night,
         'water-for-cat': water_for_cat, 'neighbour': neighbour, 'salam': salam, 'clear-the-path': clear_the_path, 'gift': gift}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
