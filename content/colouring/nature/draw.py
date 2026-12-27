# Draws the ten pages of "Nature" into this folder. The masjids, trees, hills and flowers come from scenery.py, the
# sheep, camels, bees and palms from creatures.py, the rest from draw_lib.py and shapes.py. Animals have faces; nothing
# else does. No people and no words.
#
#   python3 -B draw.py          every page (needs shapely; -B keeps Python's cache folder out of content/)
#   python3 -B draw.py oasis    just the pages named
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from creatures import *  # noqa: E402,F401,F403

HERE = os.path.dirname(os.path.abspath(__file__))

def sky(sun, clouds, colour=BABY_BLUE, sun_colour=None):
    p = Page(); p.add('r-sky', PAGE, colour)
    if sun: sunshine(p, *sun, 50)
    for i, c in enumerate(clouds, 1): p.add(f'r-cloud-{i}', soft_cloud(*c[:3], 1 if i % 2 else -1), c[3] if len(c) > 3 else WARM_CREAM)
    return p

def grass_marks(p, rid, spots):
    for x, y in spots: [p.detail([(x + a, y), (x + a * 1.7, y - 15 + abs(a) * .5)], inside=rid) for a in (-7, 0, 7)]

def tiny_flowers(p, rid, spots, r=9):
    for x, y in spots: [p.detail([(x + r * math.cos(math.radians(a)), y + r * math.sin(math.radians(a))), (x + 2 * math.cos(math.radians(a)), y + 2 * math.sin(math.radians(a)))], inside=rid) for a in range(0, 360, 72)]

def by_the_sea():
    p = sky((1470, 116), ((300, 160, 240), (900, 130, 220), (1200, 250, 250)), SKY_BLUE)
    birds(p, [(930, 250, 1.1), (1010, 214, .9), (1390, 330, 1.0)])
    p.add('r-sea-far', box(0, 470, W, 620), SKY_BLUE); w = []
    for k in range(-1, 14): x = k * 130; w += bezier((x, 590), (x + 32, 572), (x + 64, 572), (x + 96, 590), 8) + bezier((x + 96, 590), (x + 106, 597), (x + 120, 597), (x + 130, 590), 5)
    p.add('r-sea', Polygon(w + [(1900, 960), (-200, 960)]).buffer(0).intersection(PAGE), NAVY)
    for x, y, l in ((1160, 530, 28), (1530, 520, 28), (1300, 500, 20)): ripple(p, 'r-sea-far', x, y, l)
    for x, y, l in ((1230, 640, 34), (1540, 650, 34), (1250, 800, 38), (1500, 850, 40), (1190, 720, 28), (1360, 860, 30)): ripple(p, 'r-sea', x, y, l)
    bx, by = 1380, 740
    p.detail([(bx, by - 40), (bx, by - 350)]); p.detail([(bx, by - 350), (bx + 44, by - 334), (bx, by - 316)])
    p.add('r-boat-sail', smooth(Polygon([(bx - 9, by - 306), (bx - 9, by - 74)] + bezier((bx - 9, by - 74), (bx - 60, by - 62), (bx - 110, by - 62), (bx - 150, by - 74)) + bezier((bx - 150, by - 74), (bx - 90, by - 130), (bx - 40, by - 220), (bx - 9, by - 306))), 2), WARM_CREAM)
    p.add('r-boat-jib', smooth(Polygon(bezier((bx + 9, by - 290), (bx + 70, by - 220), (bx + 104, by - 140), (bx + 116, by - 74)) + bezier((bx + 116, by - 74), (bx + 80, by - 64), (bx + 40, by - 64), (bx + 9, by - 74))), 2), BUTTER_YELLOW)
    p.detail(bezier((bx - 96, by - 128), (bx - 60, by - 116), (bx - 30, by - 116), (bx - 9, by - 124)), inside='r-boat-sail'); p.detail(bezier((bx - 48, by - 206), (bx - 34, by - 200), (bx - 20, by - 200), (bx - 9, by - 204)), inside='r-boat-sail'); p.detail(bezier((bx + 9, by - 150), (bx + 40, by - 142), (bx + 70, by - 142), (bx + 97, by - 150)), inside='r-boat-jib')
    p.add('r-boat-hull', smooth(Polygon([(bx - 164, by - 48), (bx + 172, by - 48)] + bezier((bx + 172, by - 48), (bx + 150, by + 20), (bx + 110, by + 34), (bx, by + 34)) + bezier((bx, by + 34), (bx - 90, by + 34), (bx - 136, by + 18), (bx - 164, by - 48))[1:]).buffer(0), 3), CORAL); p.detail([(bx - 156, by - 22), (bx + 164, by - 22)], inside='r-boat-hull'); [p.detail(list(circle(bx + a, by + 4, 6).exterior.coords), inside='r-boat-hull') for a in (-60, 0, 60)]
    p.add('r-woods', smooth(unary_union([ellipse(20 + k * 92, 420 - (k % 3) * 14 + max(0, k - 7) * 14, 62, 62) for k in range(10)] + [box(-20, 420, 850, 560)]), 5).intersection(PAGE), FOREST); leaf_marks(p, 'r-woods', [(60, 420), (180, 396), (300, 430), (790, 470), (830, 520)])
    p.add('r-hill', land([(0, 500), (300, 462), (640, 476), (930, 560)]).intersection(box(0, 0, 960, H)), LEAF_GREEN)
    p.add('r-cliff-shade', smooth(Polygon([(930, 590), (1040, 612), (1064, 680), (1040, 740), (1086, 810), (1090, 905), (860, 905)]), 6).intersection(PAGE), CORAL)
    p.add('r-cliff', smooth(Polygon([(700, 560), (980, 600), (984, 680), (950, 740), (974, 830), (960, 905), (700, 905)]), 6).intersection(PAGE), PEACH)
    for l in ([(1010, 650), (1030, 690)], [(1000, 770), (1030, 800), (1030, 840)], [(1060, 850), (1064, 880)]): p.detail(l, inside='r-cliff-shade')
    for l in ([(916, 690), (944, 706)], [(890, 780), (930, 790), (936, 820)], [(880, 856), (912, 866)], [(950, 650), (960, 680)]): p.detail(l, inside='r-cliff')
    p.add('r-grass', Polygon([(-5, 905), (-5, 560)] + curve([(-5, 560), (300, 534), (640, 546), (900, 578), (1000, 612), (930, 646), (870, 720), (850, 810), (820, 905)])).buffer(0).intersection(PAGE), SOFT_GREEN)
    p.add('r-cliff-flowers', smooth(unary_union([circle(x, y, q) for x, y, q in ((744, 566, 26), (786, 556, 32), (832, 562, 32), (878, 572, 30), (920, 588, 26), (956, 602, 20))] + [Polygon([(720, 566), (970, 604), (960, 622), (720, 592)])]), 3), SUNFLOWER); tiny_flowers(p, 'r-cliff-flowers', [(750, 566), (786, 552), (830, 566), (874, 566), (916, 588)])
    p.add('r-path', flow([(556, 492, 548), (620, 520, 590), (690, 420, 520), (770, 400, 540), (840, 500, 670), (910, 560, 760)]), SAND); [p.detail(list(ellipse(x, y, 10, 5).exterior.coords), inside='r-path') for x, y in ((530, 600), (486, 676), (456, 740), (510, 790), (590, 830), (640, 876))]
    little_masjid(p, 'r-masjid', 520, 560, 1.2, WARM_CREAM, SKY_BLUE, BUTTER_YELLOW, SKY_BLUE)
    leafy(p, 'r-tree', 130, 800, 330, 470, FOREST); big_bush(p, 'r-bush', 300, 896, 200, 110)
    for i, (x, t, z, c, l) in enumerate(((70, 60, .9, ROSE, -.04), (440, 60, .88, ORANGE, .05), (640, 158, .84, BUBBLEGUM, -.04), (766, 70, .92, SUNFLOWER, .04)), 1): tulip(p, f'r-flower-{i}', x, 888 if i != 3 else 800, t if i != 3 else 70, z, c, l)
    grass_marks(p, 'r-grass', [(330, 620), (260, 740), (720, 660), (780, 740)])
    return p

def kite(p, name, cx, cy, s):
    p.add(name, smooth(poly((cx, cy - 74 * s), (cx + 52 * s, cy - 14 * s), (cx, cy + 74 * s), (cx - 52 * s, cy - 14 * s)), 2), ROSE); p.detail([(cx, cy - 74 * s), (cx, cy + 74 * s)], inside=name); p.detail([(cx - 52 * s, cy - 14 * s), (cx + 52 * s, cy - 14 * s)], inside=name)
    t = bezier((cx, cy + 74 * s), (cx - 40, cy + 120 * s), (cx + 50, cy + 150 * s), (cx + 6, cy + 210 * s), 24); p.detail(t)
    for k in (8, 16, 23): x, y = t[k]; [p.detail([(x, y), (x + d * 13, y - 8), (x + d * 13, y + 8), (x, y)]) for d in (-1, 1)]

def river_valley():
    p = sky((800, 124), ((250, 190, 270), (560, 130, 200), (1430, 170, 260)), MINT)
    p.add('r-far-hill', land([(0, 420), (420, 400), (760, 430), (1150, 366), (1600, 384)]), SOFT_GREEN)
    for i, x in enumerate((850, 926, 1002, 1078, 1182, 1414, 1562)): spire(p, f'r-cypress-{i + 1}', x, 436 + (i % 2) * 12, 62, 140 + (i * 37) % 46, LEAF_GREEN)
    for i, (x, b, w, h, c) in enumerate(((120, 500, 190, 230, LIME), (330, 486, 170, 200, LEAF_GREEN), (560, 500, 160, 180, LIME)), 1): leafy(p, f'r-tree-{i}', x, b, w, h, c)
    p.add('r-fields', land([(0, 508), (420, 480), (800, 492), (1200, 470), (1600, 480)]), LIME); [p.detail(bezier((a, b), (a + 120, b - 16), (a + 240, b - 14), (a + 330, b + 2)), inside='r-fields') for a, b in ((560, 560), (1240, 690), (1230, 640))]
    p.add('r-river', flow([(486, 742, 782), (540, 690, 760), (590, 760, 880), (650, 930, 1100), (730, 1010, 1270), (820, 1080, 1480), (920, 1120, 1720)]), BABY_BLUE)
    for x, y, l in ((760, 566, 16), (960, 640, 24), (1130, 700, 28), (1240, 830, 34), (1420, 860, 34), (1200, 780, 24)): ripple(p, 'r-river', x, y, l)
    p.add('r-island', smooth(ellipse(1336, 772, 90, 26), 1), SOFT_GREEN); grass_marks(p, 'r-island', [(1306, 776), (1366, 780)])
    little_masjid(p, 'r-masjid', 1300, 600, 1.12, WARM_CREAM, ROSE, BUTTER_YELLOW, SKY_BLUE); kite(p, 'r-kite', 1124, 150, .84)
    p.add('r-near-hill', land([(0, 580), (380, 596), (760, 730), (1010, 905)]).intersection(box(0, 0, 1010, H)), SOFT_GREEN); p.add('r-near-front', land([(0, 780), (300, 780), (560, 838), (720, 905)]).intersection(box(0, 0, 720, H)), LEAF_GREEN)
    sheep(p, 'r-sheep-1', 170, 736, 1.18, 1); sheep(p, 'r-sheep-2', 440, 810, 1.22, -1, True); sheep(p, 'r-sheep-3', 820, 880, .98, -1)
    for i, (x, b, t) in enumerate(((330, 640, 62), (590, 700, 60), (630, 888, 70), (976, 888, 60)), 1): tulip(p, f'r-flower-{i}', x, b, t, .84, ORANGE, .04 if i % 2 else -.04)
    p.add('r-leaves-1', tuft(80, 905, 150, 5, 100).intersection(PAGE), FOREST); p.add('r-leaves-2', tuft(500, 905, 100, 5, 60).intersection(PAGE), FOREST)
    grass_marks(p, 'r-near-hill', [(60, 640), (700, 800)]); return p

def mountain(p, n, x, peak, foot, l, r_, lit, dark):
    """A mountain with a lit and a shady side and snow on top"""
    lside = bezier((x - l, foot), (x - l * .62, foot - (foot - peak) * .42), (x - l * .26, foot - (foot - peak) * .92), (x - 14, peak + 4)) + bezier((x - 14, peak + 4), (x - 4, peak - 5), (x + 6, peak - 5), (x + 16, peak + 4), 6)[1:]
    rside = bezier((x + 16, peak + 4), (x + r_ * .28, foot - (foot - peak) * .92), (x + r_ * .62, foot - (foot - peak) * .42), (x + r_, foot)); m = Polygon(lside + rside[1:]).buffer(0); H_ = foot - peak
    ridge = [(x, peak - 10), (x - 14, peak + H_ * .18), (x + 22, peak + H_ * .34), (x - 6, peak + H_ * .50), (x + 34, peak + H_ * .68), (x + 14, peak + H_ * .84), (x + 40, foot)]
    N = f'r-mountain-{n}'; p.add(N, m, lit); p.add(f'{N}-shade', smooth(m.intersection(Polygon(ridge + [(x + r_ + 50, foot), (x + r_ + 50, peak - 10)]).buffer(0)), 1), dark)
    z = peak + H_ * .30; k = [(x - 400, peak - 30), (x + 400, peak - 30), (x + 400, z)] + [(x + a, z + b) for a, b in ((92, -4), (66, 30), (40, 2), (14, 40), (-12, 4), (-38, 34), (-64, 0), (-94, 20))] + [(x - 400, z)]
    p.add(f'{N}-snow', smooth(m.intersection(Polygon(k).buffer(0)), 1.5), WARM_CREAM)
    for a, b in ((-.30, .62), (-.44, .80)): p.detail([(x + a * l, peak + b * H_), (x + a * l + 26, peak + b * H_ + 34)], inside=N)
    for a, b in ((.34, .62), (.52, .80)): p.detail([(x + a * r_, peak + b * H_), (x + a * r_ - 24, peak + b * H_ + 34)], inside=f'{N}-shade')

def mountain_lake():
    p = sky((1470, 110), ((190, 170, 250, BLUSH_PINK), (560, 150, 230), (1200, 140, 220)))
    birds(p, [(1130, 230, 1.0), (1200, 200, .8)])
    mountain(p, 1, 330, 230, 560, 400, 420, SOFT_GREEN, LEAF_GREEN); mountain(p, 2, 1290, 210, 560, 400, 430, SOFT_GREEN, LEAF_GREEN); mountain(p, 3, 800, 130, 560, 390, 400, MINT, TEAL)
    p.add('r-lake', box(0, 548, W, 760), TURQUOISE)
    p.add('r-forest', smooth(unary_union([poly((20 + k * 58, 590), (52 + k * 58, 462 - (k * 29) % 38), (84 + k * 58, 590)) for k in range(11)] + [box(-10, 566, 660, 600)]), 4).intersection(PAGE), FOREST)
    for x, y, l in ((900, 590, 30), (1100, 612, 34), (1330, 586, 30), (1500, 626, 34), (1240, 650, 30), (1010, 650, 26)): ripple(p, 'r-lake', x, y, l)
    p.add('r-meadow', land([(0, 598), (420, 604), (800, 640), (1160, 706), (1600, 690)]), LIME)
    little_masjid(p, 'r-masjid', 560, 628, 1.0, PEACH, ROSE, BUTTER_YELLOW, None, False, -1)
    p.add('r-meadow-near', land([(0, 730), (460, 712), (900, 770), (1600, 740)]), SOFT_GREEN)
    p.add('r-road', flow([(626, 544, 582), (660, 520, 578), (704, 420, 500), (752, 440, 560), (806, 620, 780), (850, 640, 840), (910, 560, 820)]), WARM_CREAM)
    for i, (x, b, w, h, c) in enumerate(((980, 730, 200, 360, FOREST), (1126, 750, 176, 310, LEAF_GREEN)), 1): fir(p, f'r-fir-{i}', x, b, w, h, c)
    sheep(p, 'r-sheep-1', 220, 716, .86, 1); sheep(p, 'r-sheep-2', 1340, 806, .98, -1)
    for i, (x, t, s, c, l) in enumerate(((90, 130, 1.15, BUBBLEGUM, -.05), (300, 80, 1.0, BLUSH_PINK, .05), (1100, 74, 1.0, BUBBLEGUM, -.05), (1270, 56, .92, BLUSH_PINK, .04), (1500, 128, 1.15, BUBBLEGUM, .05)), 1): tulip(p, f'r-tulip-{i}', x, 888, t, s, c, l)
    tiny_flowers(p, 'r-meadow', [(80, 660), (330, 660), (860, 690), (1230, 750), (1480, 726)]); tiny_flowers(p, 'r-meadow-near', [(190, 790), (410, 800), (930, 830), (1000, 800), (1400, 860)]); return p

def wheat(cx, base, h, n=5, spread=150):
    """Stalks of wheat with full ears"""
    out, marks = [], []
    for k in range(n):
        t = (k / (n - 1) - .5) * 2; x1, y1 = cx + t * spread, base - h * (1 - .22 * abs(t) - .10 * (k % 2)); l = bezier((cx + t * spread * .4, base), (cx + t * spread * .5, base - h * .4), (x1 - t * 10, y1 + 80), (x1, y1 + 50)); out.append(LineString(l).buffer(6))
        a = t * 16; e = unary_union([affinity.rotate(ellipse(x1 + sg * 11, y1 + 46 - j * 19, 11, 15), sg * 26) for j in range(5) for sg in (-1, 1)] + [ellipse(x1, y1 - 48, 10, 18)]); out.append(affinity.rotate(e, a, origin=(x1, y1 + 50)))
        marks.append(list(affinity.rotate(LineString([(x1, y1 + 50), (x1, y1 - 44)]), a, origin=(x1, y1 + 50)).coords)); marks += [list(affinity.rotate(LineString([(x1 + sg * 18, y1 + 38 - j * 19), (x1, y1 + 50 - j * 19)]), a, origin=(x1, y1 + 50)).coords) for j in range(5) for sg in (-1, 1)]
    return smooth(unary_union(out), 1), marks

def golden_hill():
    p = sky(None, ((590, 190, 250), (930, 130, 220), (1220, 250, 260), (1470, 150, 220)), SKY_BLUE)
    birds(p, [(760, 270, 1.1), (840, 236, .9)])
    p.add('r-far-hills', land([(700, 560), (1000, 560), (1300, 510), (1600, 480)]), SOFT_GREEN); p.add('r-far-trees', smooth(unary_union([ellipse(1330 + k * 74, 462 - (k % 2) * 14, 52, 58) for k in range(5)] + [box(1290, 470, 1700, 540)]), 5).intersection(PAGE), FOREST); leaf_marks(p, 'r-far-trees', [(1340, 470), (1430, 450), (1530, 478)])
    p.add('r-hillside', land([(0, 420), (300, 430), (700, 500), (1100, 580), (1600, 610)]), SUNFLOWER); [p.detail(bezier((a, b), (a + 90, b + 6), (a + 190, b + 22), (a + 270, b + 44)), inside='r-hillside') for a, b in ((500, 530), (760, 570), (520, 620), (1220, 640))]
    p.add('r-hillside-near', land([(0, 730), (420, 716), (900, 780), (1600, 800)]), BUTTER_YELLOW)
    p.add('r-path', flow([(446, 252, 300), (500, 270, 340), (560, 300, 390), (620, 250, 370), (690, 240, 390), (770, 300, 480), (850, 330, 540), (920, 310, 560)]), LIGHT_GREY); [p.detail(list(ellipse(x, y, 12, 6).exterior.coords), inside='r-path') for x, y in ((302, 510), (350, 560), (310, 630), (300, 690), (370, 740), (410, 800), (450, 860), (390, 850))]
    little_masjid(p, 'r-masjid', 300, 450, 1.22, BUTTER_YELLOW, SKY_BLUE, ORANGE, SKY_BLUE, True, -1); leafy(p, 'r-tree', 610, 560, 260, 330)
    for i, (x, g, s, f, z) in enumerate(((790, 610, .80, 1, False), (1010, 660, .84, -1, True), (1236, 676, .84, 1, False), (690, 740, 1.02, -1, False), (1256, 812, .96, -1, False), (920, 856, 1.2, 1, False)), 1): sheep(p, f'r-sheep-{i}', x, g, s, f, z)
    for i, (x, h) in enumerate(((60, 300), (190, 210), (1430, 200), (1545, 300)), 1): g, m = wheat(x, 905, h, 5 if h > 250 else 4, 96 if h > 250 else 74); p.add(f'r-tall-grass-{i}', g.intersection(PAGE), ORANGE); [p.detail(l, inside=f'r-tall-grass-{i}') for l in m]
    return p

def sunset_hills():
    p = Page(); p.add('r-sky', PAGE, BLUSH_PINK)
    band = lambda y, k: Polygon(curve([(0, y), (300, y - 16 * k), (700, y + 12 * k), (1150, y - 14 * k), (1600, y + 8 * k)]) + [(W, H), (0, H)]).buffer(0)
    p.add('r-sky-middle', band(190, 1), PEACH); p.add('r-sky-low', band(350, -1), BUTTER_YELLOW)
    for i, (x, y, w, c) in enumerate(((300, 160, 250, PEACH), (180, 336, 220, BLUSH_PINK), (1290, 150, 260, PEACH), (1080, 290, 200, BLUSH_PINK)), 1): p.add(f'r-cloud-{i}', soft_cloud(x, y, w, 1 if i % 2 else -1), c)
    birds(p, [(560, 120, 1.1), (640, 88, .9), (960, 130, 1.0)])
    sx, sy = 730, 560; p.add('r-glow', circle(sx, sy, 226), WARM_CREAM); p.add('r-sun', circle(sx, sy, 146), SUNFLOWER)
    for a in range(-168, 0, 24): c_, s_ = math.cos(math.radians(a + 12)), math.sin(math.radians(a + 12)); p.detail([(sx + 166 * c_, sy + 166 * s_), (sx + 204 * c_, sy + 204 * s_)], inside='r-glow')
    p.add('r-far-hills', land([(0, 510), (360, 462), (760, 530), (1200, 470), (1600, 500)]), LAVENDER); p.add('r-far-hills-2', land([(0, 556), (420, 552), (860, 580), (1260, 530), (1600, 552)]), PURPLE)
    p.add('r-hill-back', land([(0, 566), (400, 600), (800, 640), (1200, 604), (1600, 600)]), MINT)
    p.add('r-hill-right', land([(700, 760), (960, 664), (1260, 616), (1600, 626)]).intersection(box(700, 0, W, H)), SOFT_GREEN)
    p.add('r-river', flow([(642, 812, 846), (672, 800, 880), (710, 730, 850), (770, 650, 850), (830, 640, 960), (920, 700, 1200)]), BABY_BLUE)
    for x, y, l in ((806, 726, 26), (740, 780, 30), (830, 826, 34), (920, 872, 34)): ripple(p, 'r-river', x, y, l)
    p.add('r-hill-left', land([(0, 660), (300, 650), (600, 716), (760, 905)]).intersection(box(0, 0, 760, H)), SOFT_GREEN)
    little_masjid(p, 'r-masjid', 1160, 664, 1.12, WARM_CREAM, ROSE, SUNFLOWER, None); leafy(p, 'r-tree', 1486, 720, 240, 330)
    spire(p, 'r-cypress-1', 130, 742, 104, 330, FOREST); spire(p, 'r-cypress-2', 258, 756, 118, 390, FOREST)
    p.add('r-meadow', land([(0, 786), (320, 780), (600, 838), (760, 905)]).intersection(box(0, 0, 760, H)), LEAF_GREEN)
    p.add('r-grass-1', tuft(470, 905, 130, 5, 90).intersection(PAGE), FOREST); p.add('r-grass-2', tuft(1520, 905, 170, 5, 110).intersection(PAGE), LEAF_GREEN)
    for i, (x, t, c, l) in enumerate(((90, 84, SUNFLOWER, -.04), (270, 60, CORAL, .05), (1350, 76, BUBBLEGUM, -.05)), 1): tulip(p, f'r-flower-{i}', x, 888, t, .98, c, l)
    grass_marks(p, 'r-hill-right', [(1060, 760), (1240, 740), (1180, 830)]); grass_marks(p, 'r-hill-left', [(420, 740), (60, 720)]); return p

def oasis():
    p = sky((112, 108), ((580, 124, 200), (1480, 140, 200)))
    p.add('r-dune-far', land([(0, 440), (330, 400), (760, 450), (1150, 396), (1600, 430)]), PEACH); little_masjid(p, 'r-masjid', 1474, 500, .94, WARM_CREAM, SKY_BLUE, BUTTER_YELLOW, None, False, -1)
    p.add('r-dune-mid', land([(0, 520), (420, 486), (860, 520), (1240, 490), (1600, 506)]), SAND); [p.detail(bezier((a, b), (a + 40, b - 16), (a + 90, b - 14), (a + 130, b)), inside='r-dune-mid') for a, b in ((40, 580), (1210, 560), (1400, 550))]
    p.add('r-oasis-grass', smooth(ellipse(730, 606, 500, 100), 1), SOFT_GREEN)
    oasis_palm(p, 2, 770, 256, 760, 560, .86, BROWN, ORANGE); oasis_palm(p, 1, 372, 236, 400, 632, 1.02, ORANGE, MUSTARD); oasis_palm(p, 3, 1070, 246, 1050, 632, .98, MUSTARD, ORANGE)
    p.add('r-pool', smooth(Polygon(curve([(450, 634), (560, 588), (760, 576), (960, 592), (1030, 630), (940, 672), (740, 684), (540, 672), (450, 634)])).buffer(0), 2), TURQUOISE); [ripple(p, 'r-pool', x, y, l) for x, y, l in ((620, 620, 30), (800, 610, 34), (880, 646, 30), (720, 652, 28))]
    p.add('r-reeds-1', tuft(590, 690, 104, 5, 50), FOREST); p.add('r-reeds-2', tuft(980, 676, 116, 5, 54), FOREST)
    p.add('r-sand', land([(0, 700), (440, 722), (900, 716), (1300, 690), (1600, 700)]), BUTTER_YELLOW); [p.detail(bezier((a, b), (a + 30, b - 10), (a + 60, b - 10), (a + 90, b)), inside='r-sand') for a, b in ((30, 760), (640, 770), (600, 850), (1180, 860), (1480, 880), (1120, 740))]
    wx, wy = 1420, 850
    p.add('r-well-frame', unary_union([rect(wx - 104, wy - 268, 24, 180), rect(wx + 80, wy - 268, 24, 180), rounded(wx - 110, wy - 262, 220, 26, 8)]), BROWN); p.detail([(wx, wy - 238), (wx, wy - 196)])
    p.add('r-well-bucket', smooth(Polygon([(wx - 34, wy - 180), (wx + 34, wy - 180), (wx + 24, wy - 124), (wx - 24, wy - 124)]), 3), SKY_BLUE); p.detail(bezier((wx - 28, wy - 180), (wx - 22, wy - 204), (wx + 22, wy - 204), (wx + 28, wy - 180))); p.detail([(wx - 32, wy - 164), (wx + 32, wy - 164)], inside='r-well-bucket')
    roof_tiles(p, 'r-well-roof', wx - 62, wx + 62, wy - 366, wx - 156, wx + 156, wy - 272, 2, CORAL)
    p.add('r-well', smooth(Polygon([(wx - 112, wy - 90), (wx + 112, wy - 90)] + bezier((wx + 104, wy), (wx + 60, wy + 26), (wx - 60, wy + 26), (wx - 104, wy))), 4), LIGHT_GREY)
    for r_, y in enumerate((-62, -32, -2)):
        p.detail(bezier((wx - 110, wy + y), (wx - 60, wy + y + 20), (wx + 60, wy + y + 20), (wx + 110, wy + y)), inside='r-well')
        for k in range(-2, 3): x = wx + (k + (r_ % 2) * .5) * 46; p.detail([(x, wy + y - 14), (x, wy + y + 15)], inside='r-well')
    p.add('r-well-rim', smooth(ellipse(wx, wy - 94, 126, 26), 1), GREY); p.details.append(('r-well-rim', ellipse(wx, wy - 96, 96, 14).exterior))
    camel(p, 'r-camel-1', 290, 868, 1.04, SAND, ROSE, 1); camel(p, 'r-camel-2', 890, 868, 1.0, MUSTARD, SKY_BLUE, -1)
    p.add('r-stone-1', rock_shape(584, 892, 80, 50, 0), GREY); p.add('r-stone-2', rock_shape(1180, 890, 90, 56, 1), GREY); p.detail([(568, 866), (580, 858)], inside='r-stone-1'); p.detail([(1164, 862), (1178, 852)], inside='r-stone-2'); return p

def flower_meadow():
    p = sky((1130, 112), ((330, 176, 260), (820, 116, 190), (1420, 200, 240)))
    birds(p, [(600, 220, 1.1), (520, 250, .9), (450, 300, 1.0)])
    p.add('r-far-hills', land([(0, 460), (300, 410), (800, 470), (1300, 410), (1600, 440)]), SOFT_GREEN); p.add('r-hill', land([(260, 700), (520, 520), (800, 480), (1080, 520), (1340, 700)]).intersection(box(260, 0, 1340, 760)), LEAF_GREEN)
    leafy(p, 'r-tree-1', 570, 560, 160, 200, FOREST); leafy(p, 'r-tree-2', 1062, 560, 160, 200, FOREST); little_masjid(p, 'r-masjid', 786, 500, 1.06, WARM_CREAM, WARM_CREAM, LIGHT_GREY, SKY_BLUE, False)
    p.add('r-meadow', land([(0, 600), (420, 640), (800, 652), (1180, 640), (1600, 600)]), LIME)
    F = [(1, 460, 610, 84, LAVENDER, SUNFLOWER, 5, 12), (4, 1470, 480, 126, PURPLE, SUNFLOWER, 5, 0), (3, 130, 500, 122, SKY_BLUE, BUTTER_YELLOW, 5, 8), (7, 1130, 610, 84, BABY_BLUE, SUNFLOWER, 5, -10), (5, 640, 722, 82, BLUSH_PINK, SUNFLOWER, 8, 0), (11, 950, 730, 84, SKY_BLUE, SUNFLOWER, 5, 20), (2, 320, 716, 132, BABY_BLUE, SUNFLOWER, 5, -8), (8, 1272, 716, 134, LAVENDER, SUNFLOWER, 5, 10), (9, 70, 800, 96, PURPLE, BUTTER_YELLOW, 8, 10), (10, 800, 812, 98, BUBBLEGUM, SUNFLOWER, 5, 4), (6, 1524, 776, 88, SKY_BLUE, BUTTER_YELLOW, 5, -14)]
    D = {i: (x, y, r_, c, m, n, a) for i, x, y, r_, c, m, n, a in F}
    for i, x, y, r_, c, m, n, a in F: stem(p, f'r-flower-{i}-stem', x, y, x + (14 if i % 2 else -14), 905, FOREST if i % 2 else LEAF_GREEN, [(.55, -112, 60, 26), (.62, 112, 64, 26)] if y < 740 else [(.5, -118, 40, 24), (.5, 118, 40, 24)], 10)
    for i, x, y, r_, c, m, n, a in F: petals(p, f'r-flower-{i}', x, y, r_, c, n, a, veins=2 if r_ > 110 else 1); heart(p, f'r-flower-{i}-middle', x, y, max(23, r_ * .27), m)
    return p

def seedling(p, rid, x, base, s, colour, sg=1):
    st = LineString(bezier((x, base + 6), (x, base - 20 * s), (x + 4 * sg, base - 34 * s), (x, base - 50 * s))).buffer(6); a, m = leaf_shape(x, base - 46 * s, x - 44 * s, base - 74 * s, 17 * s); b, n = leaf_shape(x, base - 46 * s, x + 44 * s, base - 74 * s, 17 * s)
    p.add(rid, smooth(unary_union([st, a, b]), 1.5), colour); p.detail(m, inside=rid); p.detail(n, inside=rid)

def raised_bed(p, n, x, y, w, h, count):
    """A wooden bed of soil seen from the front and a little above"""
    N = f'r-bed-{n}'; d = 56; p.add(f'{N}-soil', Polygon([(x, y), (x + d, y - 48), (x + w + d, y - 48), (x + w, y)]), CHOCOLATE); [p.detail([(x + 40 + k * 46, y - 14 - (k % 3) * 11), (x + 44 + k * 46, y - 14 - (k % 3) * 11)], inside=f'{N}-soil') for k in range(int(w / 46))]
    for k in range(count): seedling(p, f'{N}-seedling-{k + 1}', x + 30 + (k + .5) * w / count, y - 18, 1.0, [LEAF_GREEN, LIME][(k + n + 1) % 2], 1 if k % 2 else -1)
    p.add(f'{N}-end', Polygon([(x + w, y), (x + w + d, y - 48), (x + w + d, y + h - 48), (x + w, y + h)]), CHOCOLATE); p.add(N, rect(x, y, w, h), BROWN); m = h / 3
    for k in (1, 2): p.detail([(x, y + k * m), (x + w, y + k * m)], inside=N); p.detail([(x + w, y + k * m), (x + w + d, y + k * m - 48)], inside=f'{N}-end')
    for a in (22, w - 22): [p.detail([(x + a - 1, y + (k + .5) * m), (x + a + 1, y + (k + .5) * m)], inside=N) for k in range(3)]
    for a, k in ((.3, 0), (.62, 1), (.4, 2)): p.detail([(x + w * a, y + (k + .5) * m), (x + w * a + 40, y + (k + .5) * m)], inside=N)

def blossom_masjid():
    p = sky((1470, 110), ((800, 180, 250), (1130, 130, 210)))
    p.add('r-far-hills', land([(0, 470), (500, 430), (1000, 470), (1600, 420)]), SOFT_GREEN)
    p.add('r-far-tree-1', smooth(unary_union([ellipse(700, 440, 54, 60), rect(690, 480, 20, 60)]), 2), LEAF_GREEN); leaf_marks(p, 'r-far-tree-1', [(690, 420), (716, 450)], 12); p.add('r-far-tree-3', smooth(unary_union([ellipse(946, 446, 50, 56), rect(936, 480, 20, 60)]), 2), LEAF_GREEN); leaf_marks(p, 'r-far-tree-3', [(936, 430), (960, 456)], 12); leafy(p, 'r-far-tree-2', 824, 540, 160, 210, FOREST)
    p.add('r-grass', land([(0, 540), (500, 520), (1000, 536), (1600, 520)]), LIME)
    p.add('r-path', flow([(618, 1210, 1310), (670, 1170, 1300), (730, 1010, 1180), (800, 880, 1090), (905, 800, 1040)]), SAND); [p.detail(list(ellipse(x, y, 11, 6).exterior.coords), inside='r-path') for x, y in ((1230, 670), (1150, 710), (1060, 750), (980, 810), (920, 860), (1010, 880))]
    x, b = 1260, 600
    p.add('r-masjid-dome', smooth(full_dome(x, b - 246, 190, 144), 2), SKY_BLUE); seams(p, 'r-masjid-dome', x, b - 246, 190, 144, (-.6, -.2, .2, .6)); finial(p, x, b - 396, 1.0)
    p.add('r-masjid-drum', rect(x - 78, b - 254, 156, 56), BUTTER_YELLOW); [p.detail([(x + k * 26, b - 238), (x + k * 26, b - 222)], inside='r-masjid-drum') for k in (-2, -1, 0, 1, 2)]
    p.add('r-masjid-roof', merlons(x - 186, x + 186, b - 200, 15, 18, 48), BUTTER_YELLOW); p.detail([(x - 186, b - 172), (x + 186, b - 172)], inside='r-masjid-roof'); p.add('r-masjid', rect(x - 170, b - 154, 340, 156), WARM_CREAM)
    window(p, 'r-masjid-door', x, b, 78, 122, LEAF_GREEN, 'r-masjid', 12); p.detail([(x, b - 120), (x, b)], inside='r-masjid-door'); [p.detail([(x + a - 1, b - 54), (x + a + 1, b - 54)], inside='r-masjid-door') for a in (-10, 10)]
    for i, a in ((1, -112), (2, 112)): window(p, f'r-masjid-window-{i}', x + a, b - 40, 52, 88, SKY_BLUE, 'r-masjid', 9); p.detail([(x + a, b - 126), (x + a, b - 40)], inside=f'r-masjid-window-{i}'); p.detail([(x + a - 26, b - 78), (x + a + 26, b - 78)], inside=f'r-masjid-window-{i}')
    p.add('r-masjid-step', rounded(x - 72, b - 4, 144, 44, 6), LIGHT_GREY); p.detail([(x - 72, b + 16), (x + 72, b + 16)], inside='r-masjid-step'); big_bush(p, 'r-bush-1', 1030, 632, 170, 100); big_bush(p, 'r-bush-2', 1500, 632, 180, 106, FOREST)
    t = Polygon(bezier((230, 380), (250, 520), (246, 620), (196, 700)) + bezier((366, 700), (320, 620), (316, 520), (340, 380))).buffer(0); br = [LineString(bezier((280, 480), (230, 420), (190, 390), (150, 360))).buffer(15), LineString(bezier((290, 470), (350, 410), (400, 390), (440, 350))).buffer(15)]
    p.add('r-tree-trunk', smooth(unary_union([t] + br), 3), BROWN); [p.detail(l, inside='r-tree-trunk') for l in ([(268, 560), (264, 640)], [(296, 520), (298, 590)], [(284, 620), (282, 670)])]
    for i, (x_, y_, q, c) in enumerate(((290, 130, 1.12, BLUSH_PINK), (120, 250, 1.0, BUBBLEGUM), (470, 236, 1.04, BLUSH_PINK), (190, 370, .98, BUBBLEGUM), (400, 372, 1.0, BLUSH_PINK)), 1):
        n = f'r-tree-blossom-{i}'; p.add(n, smooth(unary_union([circle(x_ + a * q, y_ + b_ * q, e * q) for a, b_, e in ((-74, 14, 54), (74, 14, 54), (-36, -34, 58), (38, -36, 58), (0, 34, 60), (-46, 42, 44), (48, 42, 44))]), 4).intersection(PAGE), c)
        for a, b_, g in ((-56, 6, 0), (4, -44, 20), (58, 4, 40), (0, 26, 10)):
            u, v = x_ + a * q, y_ + b_ * q; p.detail([(u + (6.5 + 13 * abs(math.cos(2.5 * w_))) * math.cos(w_ + g), v + (6.5 + 13 * abs(math.cos(2.5 * w_))) * math.sin(w_ + g)) for w_ in [k * math.pi / 30 for k in range(61)]], inside=n)
    for x_, y_, g in ((80, 640, 0), (440, 610, 30), (560, 640, 10), (650, 600, 50)): p.detail([(x_ + (5 + 11 * abs(math.cos(2.5 * w_))) * math.cos(w_ + g), y_ + (5 + 11 * abs(math.cos(2.5 * w_))) * math.sin(w_ + g)) for w_ in [k * math.pi / 30 for k in range(61)]], inside='r-grass')
    raised_bed(p, 1, 50, 792, 470, 100, 4); raised_bed(p, 2, 1180, 798, 330, 96, 3)
    T = lambda q: affinity.translate(q, 690, 806); can = unary_union([smooth(Polygon([(-50, -30), (50, -30), (58, 76), (-58, 76)]), 5), Polygon([(-44, 24), (-44, 52), (-128, -20), (-114, -38)]), affinity.rotate(poly((-108, -54), (-150, -60), (-150, -8), (-108, -20)), 38, origin=(-128, -34)), LineString(bezier((46, -14), (104, -60), (104, 50), (52, 44))).buffer(8), LineString(bezier((-40, -28), (-30, -84), (30, -84), (40, -28))).buffer(8)])
    p.add('r-can', smooth(T(can), 2), SKY_BLUE); p.detail([(638, 836), (744, 836)], inside='r-can'); p.detail([(640, 776), (740, 776)], inside='r-can'); return p

def pomegranate(p, rid, x, y, s, c=RED):
    s = max(s, .78); p.add(rid, smooth(unary_union([circle(x, y, 28 * s), Polygon([(x - 13 * s, y - 20 * s), (x - 17 * s, y - 42 * s), (x - 6 * s, y - 34 * s), (x, y - 44 * s), (x + 6 * s, y - 34 * s), (x + 17 * s, y - 42 * s), (x + 13 * s, y - 20 * s)])]), 1.2), c); p.detail(bezier((x - 17 * s, y + 2 * s), (x - 16 * s, y + 10 * s), (x - 10 * s, y + 16 * s), (x - 4 * s, y + 18 * s)), inside=rid)

def fig(p, rid, x, y, s, c=PURPLE):
    s = max(s, .84); p.add(rid, smooth(Polygon(bezier((x - 5 * s, y - 42 * s), (x - 6 * s, y - 18 * s), (x - 32 * s, y - 10 * s), (x - 28 * s, y + 10 * s)) + bezier((x - 28 * s, y + 10 * s), (x - 22 * s, y + 32 * s), (x + 22 * s, y + 32 * s), (x + 28 * s, y + 10 * s))[1:] + bezier((x + 28 * s, y + 10 * s), (x + 32 * s, y - 10 * s), (x + 6 * s, y - 18 * s), (x + 5 * s, y - 42 * s))[1:]).buffer(0), 1), c); [p.detail(bezier((x + a * s * .3, y - 14 * s), (x + a * s, y - 4 * s), (x + a * s, y + 8 * s), (x + a * s * .7, y + 16 * s)), inside=rid) for a in (-13, 13)]

def olive(p, rid, x, y, s, c=LEAF_GREEN): s = max(s, .86); p.add(rid, affinity.rotate(ellipse(x, y, 23.5 * s, 29 * s), 14), c); p.detail([(x - 9 * s, y - 8 * s), (x - 10 * s, y + 2 * s)], inside=rid)

def orchard():
    p = sky((112, 104), ((470, 160, 230), (850, 130, 200)))
    p.add('r-far-hills', land([(0, 430), (500, 400), (1000, 440), (1600, 390)]), SOFT_GREEN); little_masjid(p, 'r-masjid', 1016, 474, .98, WARM_CREAM, LEAF_GREEN, BUTTER_YELLOW, None, False)
    p.add('r-field', land([(0, 480), (500, 466), (1000, 486), (1600, 460)]), LIME)
    top = []; 
    for k in range(17): x = -20 + k * 100; top += bezier((x, 560), (x + 14, 536 - (k % 2) * 8), (x + 86, 536 - (k % 3) * 6), (x + 100, 560), 8)
    p.add('r-wall', Polygon(top + [(1700, 660), (-20, 660)]).buffer(0).intersection(PAGE), LIGHT_GREY); [p.detail([(0, y), (W, y)], inside='r-wall') for y in (590, 624)]
    [p.detail([(x, 540), (x, 590)], inside='r-wall') for x in range(80, W, 100)]; [p.detail([(x, 590), (x + 6, 624)], inside='r-wall') for x in range(40, W, 116)]; [p.detail([(x, 624), (x - 4, 660)], inside='r-wall') for x in range(96, W, 108)]
    p.add('r-grass', land([(0, 650), (500, 640), (1000, 654), (1600, 640)]), SOFT_GREEN)
    leafy(p, 'r-pomegranate-tree', 240, 730, 400, 560, LEAF_GREEN, False); leafy(p, 'r-fig-tree', 700, 716, 400, 540, FOREST, False)
    for rid, L in (('r-pomegranate-tree', [(70, 480), (200, 370), (320, 370), (330, 500), (220, 230), (330, 240), (90, 370), (180, 474)]), ('r-fig-tree', [(560, 470), (640, 380), (720, 350), (780, 490), (720, 230), (620, 480), (780, 390), (590, 300)])):
        for k, (x, y) in enumerate(L): p.details.append((rid, leaf_shape(x, y, x + 34, y - (22 if k % 2 else -14), 10)[0].exterior))
    q = Page()
    tr = Polygon(bezier((1290, 720), (1360, 660), (1300, 580), (1300, 480)) + bezier((1410, 480), (1390, 560), (1430, 640), (1470, 720))).buffer(0); q.add('r-olive-tree-trunk', smooth(unary_union([tr, LineString(bezier((1350, 560), (1300, 500), (1260, 480), (1220, 450))).buffer(18), LineString(bezier((1370, 550), (1430, 500), (1470, 480), (1500, 450))).buffer(18)]), 4), GREY); [q.detail(bezier((1352 + a, 700), (1366 + a, 650), (1338 + a, 610), (1350 + a, 560)), inside='r-olive-tree-trunk') for a in (-12, 22)]
    q.add('r-olive-tree', smooth(unary_union([ellipse(1360 + a, 380 + b, c, d) for a, b, c, d in ((-160, 40, 96, 74), (160, 40, 100, 74), (-90, -40, 100, 84), (90, -40, 104, 84), (0, -76, 92, 74), (0, 50, 150, 76))]), 5).intersection(PAGE), SOFT_GREEN)
    for x, y in ((1220, 400), (1300, 300), (1400, 290), (1330, 440), (1430, 460), (1250, 340), (1450, 320)): g, m = leaf_shape(x, y, x + 38, y - 22, 9); q.details.append(('r-olive-tree', g.exterior))
    mv = lambda g: affinity.translate(g, 50, 0)
    for t_ in q.regions: p.add(t_[0], mv(t_[1]).intersection(PAGE), t_[2])
    p.details += [(a, mv(l)) for a, l in q.details]
    for i, (x, y) in enumerate(((130, 432), (290, 300), (366, 440), (256, 446), (170, 310)), 1): pomegranate(p, f'r-pomegranate-{i}', x, y, 1.05)
    for i, (x, y) in enumerate(((574, 420), (650, 300), (790, 290), (838, 440), (704, 424)), 1): fig(p, f'r-fig-{i}', x, y, 1.08)
    for i, (x, y) in enumerate(((1260, 450), (1350, 370), (1440, 350), (1550, 380), (1440, 440), (1540, 460)), 1): olive(p, f'r-olive-{i}', x, y, .96, FOREST if i % 2 else LEAF_GREEN)
    basket(p, 'r-basket-1', 440, 876, .98, MUSTARD, lambda r_, x, y, s: pomegranate(p, r_, x, y, s * 1.16)); basket(p, 'r-basket-2', 960, 880, .98, SAND, lambda r_, x, y, s: fig(p, r_, x, y - 4, s * 1.2))
    basket(p, 'r-basket-3', 1470, 884, 1.0, MUSTARD, lambda r_, x, y, s: olive(p, r_, x, y - 4, s * 1.3, {'1': FOREST, '2': LEAF_GREEN, '3': LIME}[r_[-1]]))
    pomegranate(p, 'r-fallen-1', 110, 840, 1.05); fig(p, 'r-fallen-2', 700, 850, 1.05); grass_marks(p, 'r-grass', [(60, 740), (220, 800), (620, 770), (560, 880), (820, 800), (1170, 780), (1270, 850), (1120, 860)]); return p

def honey_bees():
    p = sky(None, ((520, 124, 200), (770, 106, 150)))
    p.add('r-far-hills', land([(0, 520), (420, 480), (900, 530), (1600, 470)]), SOFT_GREEN); p.add('r-meadow', land([(0, 620), (500, 590), (1000, 620), (1600, 580)]), LIME)
    hx, hy = 1250, 250; hive = Polygon(bezier((hx - 96, hy - 160), (hx - 200, hy - 60), (hx - 150, hy + 150), (hx, hy + 214)) + bezier((hx, hy + 214), (hx + 150, hy + 150), (hx + 200, hy - 60), (hx + 96, hy - 160))[1:]).buffer(0)
    p.add('r-comb', smooth(hive, 4), MUSTARD); R = 31; cells = {}
    for a in range(-4, 5):
        for b in range(-5, 7): x, y = hx + (a + (b % 2) * .5) * R * 1.732, hy + b * R * 1.5; h = Polygon([(x + R * math.cos(math.radians(30 + 60 * k)), y + R * math.sin(math.radians(30 + 60 * k))) for k in range(6)]); cells[a, b] = h; p.details.append(('r-comb', h.exterior))
    for i, k in ((3, (-1, -1)), (5, (1, 0)), (1, (-2, 1)), (2, (0, 3)), (4, (1, 2))): p.add(f'r-comb-honey-{i}', cells[k], ORANGE); c = cells[k].centroid; p.detail([(c.x - 10, c.y - 4), (c.x - 4, c.y - 12)], inside=f'r-comb-honey-{i}')
    p.add('r-comb-drip', smooth(Polygon(bezier((hx - 26, hy + 188), (hx - 10, hy + 220), (hx - 34, hy + 236), (hx - 27, hy + 262)) + bezier((hx - 27, hy + 262), (hx - 20, hy + 288), (hx + 20, hy + 288), (hx + 27, hy + 262))[1:] + bezier((hx + 27, hy + 262), (hx + 34, hy + 236), (hx + 10, hy + 220), (hx + 26, hy + 188))[1:]).buffer(0), 2), ORANGE)
    p.add('r-branch', Polygon(bezier((860, 96), (1080, 66), (1300, 84), (1605, 20)) + bezier((1605, 84), (1320, 136), (1080, 120), (870, 126))).buffer(0).intersection(PAGE), BROWN); [p.detail(bezier((a, b), (a + 40, b - 4), (a + 80, b - 4), (a + 120, b - 10)), inside='r-branch') for a, b in ((960, 104), (1180, 104), (1420, 80))]
    for i, (a, b, c, d, w_, q) in enumerate(((1000, 86, 1080, 10, 28, LEAF_GREEN), (940, 116, 880, 214, 30, FOREST), (1420, 96, 1500, 196, 32, LEAF_GREEN), (1480, 60, 1410, 2, 26, FOREST)), 1): g, m = leaf_shape(a, b, c, d, w_); p.add(f'r-leaf-{i}', g.intersection(PAGE), q); p.detail(m, inside=f'r-leaf-{i}')
    def sunf(n, x, y, r_, foot, lv):
        N = f'r-sunflower-{n}'; stem(p, f'{N}-stem', x, y, foot, 905, LEAF_GREEN, lv, 13)
        ring = lambda rr, w_, o: smooth(unary_union([leaf_shape(x + r_ * .3 * math.cos(a), y + r_ * .3 * math.sin(a), x + rr * math.cos(a), y + rr * math.sin(a), w_)[0] for a in [math.radians(o + k * 360 / 16) for k in range(16)]] + [circle(x, y, r_ * .5)]), 1).intersection(PAGE)
        p.add(f'{N}-petals-back', ring(r_ * 1.1, r_ * .22, 11.25), ORANGE); p.add(f'{N}-petals', ring(r_ * .98, r_ * .20, 0), SUNFLOWER); m = f'{N}-middle'; p.add(m, circle(x, y, r_ * .42), BROWN)
        for k in range(16): a = math.radians(k * 22.5); p.detail([(x + r_ * .56 * math.cos(a), y + r_ * .56 * math.sin(a)), (x + r_ * .74 * math.cos(a), y + r_ * .74 * math.sin(a))], inside=f'{N}-petals')
        p.details.append((m, circle(x, y, r_ * .29).exterior)); [p.detail([(x + d_ * r_ * math.cos(a) - 1, y + d_ * r_ * math.sin(a)), (x + d_ * r_ * math.cos(a) + 1, y + d_ * r_ * math.sin(a))], inside=m) for d_, c_ in ((.355, 14), (.19, 8), (.07, 3)) for a in [j * 2 * math.pi / c_ for j in range(c_)]]
    sunf(1, 240, 280, 172, 290, [(.42, 170, 60, 44), (.56, -180, 40, 44)]); sunf(2, 580, 500, 116, 560, [(.44, -140, 30, 34), (.52, 150, 40, 36)])
    for n, x, y, r_, c, m, k, lv in (('cosmos-2', 790, 616, 88, LAVENDER, SUNFLOWER, 8, [(.5, 110, 40, 28)]), ('daisy-1', 1000, 670, 100, WARM_CREAM, SUNFLOWER, 12, [(.55, -110, 30, 28)]), ('cosmos-1', 1476, 610, 118, BUBBLEGUM, SUNFLOWER, 8, [(.5, 130, 50, 32), (.5, -130, 50, 32)])): stem(p, f'r-{n}-stem', x, y, x + 10, 905, LEAF_GREEN, lv, 11); petals(p, f'r-{n}', x, y, r_, c, k, 0, veins=1); heart(p, f'r-{n}-middle', x, y, r_ * .28, m)
    for i, (a, c, d, w_, q) in enumerate(((60, 20, 690, 58, FOREST), (400, 450, 720, 54, LEAF_GREEN), (700, 680, 740, 50, FOREST), (900, 890, 770, 48, LEAF_GREEN), (1260, 1220, 770, 54, FOREST), (1560, 1580, 730, 54, LEAF_GREEN)), 1): g, m = leaf_shape(a, 905, c, d, w_); p.add(f'r-big-leaf-{i}', g.intersection(PAGE), q); p.detail(m, inside=f'r-big-leaf-{i}'); [p.detail([(a + (c - a) * t, 905 + (d - 905) * t), (a + (c - a) * t + sg * w_ * .5, 905 + (d - 905) * (t + .12))], inside=f'r-big-leaf-{i}') for t in (.34, .54) for sg in (-1, 1)]
    p.add('r-grass', land([(0, 864), (300, 850), (700, 862), (1150, 848), (1600, 862)]), SOFT_GREEN); grass_marks(p, 'r-grass', [(150, 890), (520, 888), (980, 888), (1380, 886)])
    dash = lambda l: [p.detail(l[k:k + 4]) for k in range(0, len(l) - 3, 7)]; dash(bezier((560, 330), (520, 400), (460, 380), (430, 330), 36)); dash(bezier((1040, 560), (1060, 520), (1110, 520), (1130, 580), 30))
    bee(p, 'r-bee-1', 700, 290, 1.12, 1); bee(p, 'r-bee-2', 960, 410, 1.02, -1); bee(p, 'r-bee-3', 1226, 690, .98, 1); return p

PAGES = {'by-the-sea': by_the_sea, 'river-valley': river_valley, 'mountain-lake': mountain_lake, 'golden-hill': golden_hill, 'sunset-hills': sunset_hills, 'oasis': oasis, 'flower-meadow': flower_meadow, 'blossom-masjid': blossom_masjid, 'orchard': orchard, 'honey-bees': honey_bees}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        if sys.argv[1:] and name not in sys.argv[1:]:
            continue
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
