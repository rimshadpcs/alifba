# Draws the ten pages of "Kind hearts" into this folder. The children come from children.py, the trees, houses, birds
# and cat from scenery.py, the rest from draw_lib.py and shapes.py. Children only, modestly dressed; no grown-ups and
# no words.
#
#   python3 -B draw.py          every page (needs shapely; -B keeps Python's cache folder out of content/)
#   python3 -B draw.py salam    just the pages named
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from children import *  # noqa: E402,F401,F403
from scenery import *  # noqa: E402,F401,F403

HERE = os.path.dirname(os.path.abspath(__file__))


def day(sun, clouds):
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE); sunshine(p, *sun, 48)
    for i, (x, y, w) in enumerate(clouds, 1): p.add(f'r-cloud-{i}', soft_cloud(x, y, w, 1 if i % 2 else -1), WARM_CREAM)
    return p

def bouquet(p, beds):
    for k, (x, t, s, c, l) in enumerate(beds, 1): tulip(p, f'r-tulip-{k}', x, 888, t, s, c, l)

def feeding_birds():
    p = day((1466, 108), ((330, 196, 270), (1090, 168, 240)))
    hedge_row(p, 'r-hedge', -20, 1620, 474, 720, LEAF_GREEN)
    for i, (x, y, s) in enumerate([(138, 372, 1.0), (330, 452, .88), (1276, 452, .88), (1466, 372, 1.0)], 1): sunflower(p, f'r-sunflower-{i}', x, y, 700, s, i * 9)
    p.add('r-lawn', land([(0, 668), (400, 650), (800, 672), (1200, 650), (1600, 668)]), SOFT_GREEN)
    cx, g, s = 790, 848, 1.26
    for x, y in ((986, 700), (1004, 730), (976, 748), (1016, 768), (992, 790), (1030, 806), (964, 822), (1000, 842), (930, 858), (1052, 846), (640, 868), (700, 878), (1096, 868)): p.detail([(x - 2, y), (x + 2, y)])
    def bowl(w):
        x, y = cx - 14, g - 152 * s
        p.add('r-seeds', smooth(ellipse(x, y - 4, 84, 34), 1), SAND); [p.detail([(x + a - 1, y + b), (x + a + 1, y + b)], inside='r-seeds') for a, b in ((-44, -16), (-20, -24), (8, -20), (36, -18), (-32, -6), (-4, -8), (24, -6), (52, -8))]
        p.add('r-bowl', smooth(Polygon([(x - 98, y)] + bezier((x - 98, y), (x - 90, y + 62), (x - 50, y + 82), (x, y + 82)) + bezier((x, y + 82), (x + 50, y + 82), (x + 90, y + 62), (x + 98, y))[1:] + bezier((x + 98, y), (x + 50, y + 16), (x - 50, y + 16), (x - 98, y))[1:]).buffer(0), 2), SKY_BLUE)
        p.detail([(x - 84 + k * 14, y + (34 if k % 2 else 50)) for k in range(13)], inside='r-bowl')
    girl(p, 'r-girl', cx, g, s, SKIN[1], LAVENDER, PEACH, ROSE, [((-122, -176), (-84, -118)), ((124, -248), (150, -164))], [('grip', -70, -1), ('mitt', 0, -1)], hold=bowl, tilt=5, look=8)
    for i, (x, y, f, k, c, w) in enumerate([(350, 782, 1, True, BABY_BLUE, SKY_BLUE), (560, 870, 1, False, BLUSH_PINK, ROSE), (1092, 846, -1, True, BUTTER_YELLOW, SUNFLOWER), (1288, 806, -1, False, LAVENDER, PURPLE)], 1): songbird(p, f'r-bird-{i}', x, y, 1.0, c, w, f, k)
    bouquet(p, [(74, 104, 1.0, ROSE, -.05), (212, 62, .88, ORANGE, .05), (1394, 62, .88, BUBBLEGUM, -.05), (1530, 104, 1.0, SUNFLOWER, .05)])
    return p

def helping_grandma():
    p = day((112, 108), ((392, 190, 250), (820, 150, 210)))
    p.add('r-hill', land([(0, 560), (420, 500), (900, 560), (1600, 500)]), MINT)
    p.add('r-chimney', unary_union([rect(1326, 128, 70, 150), rounded(1314, 112, 94, 34, 6)]), CORAL); p.detail([(1326, 146), (1396, 146)], inside='r-chimney'); p.detail([(1326, 186), (1396, 186)], inside='r-chimney')
    p.detail(bezier((1362, 96), (1346, 78), (1382, 66), (1364, 44)) + bezier((1364, 44), (1352, 28), (1378, 22), (1380, 14))[1:])
    p.add('r-house', rect(944, 350, 548, 360), PEACH); roof_tiles(p, 'r-roof', 1040, 1396, 184, 904, 1532, 346, 4, ROSE)
    for i, x in enumerate((986, 1340), 1):
        sill_window(p, f'r-window-{i}', x, 420, 112, 124); p.detail(bezier((x + 4, 424), (x + 8, 470), (x + 30, 480), (x + 50, 426)), inside=f'r-window-{i}'); p.detail(bezier((x + 108, 424), (x + 104, 470), (x + 82, 480), (x + 62, 426)), inside=f'r-window-{i}')
        p.add(f'r-flower-box-{i}', rounded(x - 14, 556, 140, 44, 8), BROWN); p.detail([(x - 14, 572), (x + 126, 572)], inside=f'r-flower-box-{i}')
        for k in range(3): c = x + 16 + k * 40; [p.detail([(c + 9 * math.cos(math.radians(a)), 541 + 9 * math.sin(math.radians(a))), (c + 2 * math.cos(math.radians(a)), 541 + 2 * math.sin(math.radians(a)))]) for a in range(0, 360, 72)]
    window(p, 'r-door', 1218, 712, 128, 252, SKY_BLUE, 'r-house', 15); [p.detail([(1218 + a, 640), (1218 + a, 540), (1218 + b, 540), (1218 + b, 640), (1218 + a, 640)], inside='r-door') for a, b in ((-44, -8), (8, 44))]; p.detail(list(circle(1262, 664, 5).exterior.coords), inside='r-door')
    p.add('r-lawn', land([(0, 690), (500, 676), (1000, 706), (1600, 690)]), SOFT_GREEN)
    p.add('r-path', Polygon(bezier((1156, 706), (1140, 780), (980, 820), (900, 905)) + bezier((1270, 905), (1310, 820), (1290, 770), (1280, 706))).buffer(0).intersection(PAGE), SAND)
    [p.detail(bezier((x - w, y), (x - w * .4, y - 7), (x + w * .4, y - 7), (x + w, y)), inside='r-path') for x, y, w in ((1200, 746, 26), (1140, 790, 30), (1230, 820, 30), (1090, 858, 34))]
    def pickets(xs, top, bot, wd=40): return [smooth(Polygon([(x, bot), (x, top + 24), (x + wd / 2, top), (x + wd, top + 24), (x + wd, bot)]), 2) for x in xs]
    p.add('r-fence', unary_union(pickets(range(8, 860, 66), 596, 760) + pickets(range(1452, 1620, 66), 654, 806) + [rect(-5, 636, 880, 28), rect(-5, 706, 880, 28), rect(1440, 694, 170, 28), rect(1440, 760, 170, 28)]).intersection(PAGE), WARM_CREAM)
    p.add('r-gate', unary_union(pickets((1346,), 670, 834, 42) + pickets((1290,), 680, 846, 42) + [Polygon([(1290, 726), (1398, 712), (1398, 740), (1290, 754)]), Polygon([(1290, 796), (1398, 780), (1398, 808), (1290, 824)])]), BUTTER_YELLOW)
    p.add('r-gate-post', unary_union([rect(1396, 650, 46, 196), rounded(1386, 630, 66, 32, 8)]), BROWN)
    cx, g, s = 476, 856, 1.26
    def bags(w):
        for k, ((x, y), c) in enumerate(zip(w, (LAVENDER, MINT)), 1):
            x += -8 if k == 1 else 8; top = y + 40
            if k == 1:
                p.add('r-bread', affinity.rotate(rounded(x - 52, top - 82, 46, 130, 23), -10), MUSTARD); [p.detail([(x - 52 + 8 + j * 3, top - 56 + j * 26), (x - 18 + j * 3, top - 66 + j * 26)], inside='r-bread') for j in range(3)]
                p.add('r-greens', smooth(unary_union([leaf_shape(x + 22, top + 20, x + a, top - b, 20)[0] for a, b in ((-2, 74), (28, 88), (58, 66))]), 1.5), LEAF_GREEN); [p.detail(leaf_shape(x + 22, top + 20, x + a, top - b, 20)[1], inside='r-greens') for a, b in ((-2, 74), (28, 88), (58, 66))]
            else:
                for j, (a, b) in enumerate(((-34, -34), (26, -40)), 1): p.add(f'r-apple-{j}', smooth(unary_union([circle(x + a - 10, top + b, 24), circle(x + a + 10, top + b, 24)]), 2), RED); p.detail([(x + a, top + b - 20), (x + a + 5, top + b - 36)])
            p.add(f'r-bag-{k}', smooth(Polygon([(x - 66, top), (x + 66, top), (x + 58, top + 108), (x - 58, top + 108)]), 4), c); p.detail(bezier((x - 34, top + 4), (x - 30, top - 44), (x + 30, top - 44), (x + 34, top + 4)))
            p.detail([(x - 64, top + 22), (x + 64, top + 22)], inside=f'r-bag-{k}')
    boy(p, 'r-boy', cx, g, s, SKIN[2], BROWN, [((-108, -206), (-110, -152)), ((108, -206), (110, -152))], [('grip', 0, -1), ('grip', 0, 1)], shirt=SKY_BLUE, trousers=NAVY, hair=CHOCOLATE, hold=bags, tilt=5, look=10)
    bouquet(p, [(70, 88, .96, ROSE, -.04), (212, 48, .84, SUNFLOWER, .05), (770, 50, .86, BUBBLEGUM, .04), (1540, 70, .96, ORANGE, .03)])
    return p

def smile():
    p = day((112, 108), ((416, 176, 240), (1230, 156, 260)))
    p.add('r-hills', land([(0, 540), (420, 486), (1100, 530), (1600, 476)]), MINT)
    for i, x in ((1, 566), (2, 1068)): big_bush(p, f'r-bush-{i}', x, 606, 250, 150)
    little_masjid(p, 'r-masjid', 790, 606, 1.22, WARM_CREAM, SKY_BLUE, BUTTER_YELLOW, SKY_BLUE)
    p.add('r-plaza', land([(0, 604), (800, 592), (1600, 604)]), PEACH)
    p.add('r-path', Polygon([(752, 594), (828, 594), (948, 905), (632, 905)]).intersection(PAGE), SAND)
    for y, d in ((640, 0), (694, 0), (760, 0), (834, 0)): k = (y - 594) / 311; p.detail([(752 - 120 * k, y), (828 + 120 * k, y)], inside='r-path')
    boy(p, 'r-boy', 330, 856, 1.24, SKIN[3], BROWN, [((-98, -190), (-88, -122)), ((116, -254), (136, -338))], ['mitt', 'open'], thobe=WARM_CREAM, kufi=MINT, tilt=5, look=10, mouth='open')
    girl(p, 'r-girl', 1262, 856, 1.24, SKIN[0], SKY_BLUE, LAVENDER, PURPLE, [((-118, -254), (-138, -338)), ((104, -190), (94, -122))], ['open', 'mitt'], tilt=-5, look=-10, drape=-1)
    bouquet(p, [(76, 92, .98, ROSE, -.04), (566, 62, .88, SUNFLOWER, -.05), (1014, 62, .88, ORANGE, .05), (1524, 92, .98, BUBBLEGUM, .04)])
    return p

def planting():
    p = day((112, 108), ((420, 186, 250), (940, 156, 230)))
    p.add('r-hills', land([(0, 560), (460, 496), (1000, 550), (1600, 480)]), MINT); leafy(p, 'r-tree', 1476, 660, 300, 420, FOREST)
    p.add('r-lawn', land([(0, 640), (500, 618), (1100, 648), (1600, 626)]), SOFT_GREEN)
    p.add('r-soil', smooth(Polygon(bezier((640, 852), (680, 790), (760, 772), (826, 772)) + bezier((826, 772), (892, 772), (972, 790), (1012, 852))[1:]).buffer(0), 3), BROWN); [p.detail([(x - 2, y), (x + 2, y)], inside='r-soil') for x, y in ((720, 826), (770, 806), (886, 810), (936, 832), (826, 836))]
    st = [LineString(bezier((826, 790), (820, 750), (832, 710), (826, 676))).buffer(8, cap_style=1)]; mid = []
    for a, b, c, d, w in ((826, 764, 748, 728, 21), (826, 744, 906, 712, 21), (826, 690, 790, 622, 20), (826, 690, 868, 626, 20)): sh, m = leaf_shape(a, b, c, d, w); st.append(sh); mid.append(m)
    p.add('r-sapling', smooth(unary_union(st), 1.5), LEAF_GREEN); [p.detail(m, inside='r-sapling') for m in mid]
    cx, g, s = 420, 852, 1.22
    def can(w):
        x, y = w[1]; x += -34; y += 44
        T = lambda q: affinity.translate(affinity.rotate(q, 14, origin=(0, 0)), x + 70, y + 26)
        p.add('r-can-handle', smooth(T(LineString(bezier((-44, -30), (-70, -92), (50, -96), (40, -34))).buffer(9)), 1), TEAL)
        p.add('r-can', smooth(T(unary_union([smooth(Polygon([(-58, -40), (54, -40), (64, 52), (-66, 52)]), 5), Polygon([(50, 6), (50, 34), (150, -46), (136, -64)])])), 2), TURQUOISE); p.detail(list(T(LineString([(-64, 26), (64, 26)])).coords), inside='r-can')
        p.add('r-can-rose', smooth(T(affinity.rotate(poly((130, -76), (174, -84), (174, -32), (130, -42)), -36, origin=(150, -58))), 2), TEAL)
        tip = T(Point(176, -74)); [p.detail(bezier((tip.x + a, tip.y + b), (tip.x + a - 7, tip.y + b + 14), (tip.x + a + 7, tip.y + b + 14), (tip.x + a, tip.y + b), 8)) for a, b in ((8, 14), (30, 30), (2, 46), (40, 66), (18, 78))]
    boy(p, 'r-boy', cx, g, s, SKIN[5], NAVY, [((-98, -190), (-88, -122)), ((112, -252), (150, -286))], ['mitt', ('grip', 0, 1)], thobe=MINT, kufi=WARM_CREAM, hold=can, tilt=5, look=10)
    gx = 1200
    def pot(w):
        y = g - 146 * s
        p.sprout = [LineString([(gx, y), (gx, y - 60)]).buffer(6)] + [leaf_shape(gx, y - 34, gx + a, y - 34 - b, 17)[0] for a, b in ((-50, 28), (50, 28))]
        p.add('r-pot-soil', ellipse(gx, y - 6, 78, 34), BROWN)
        p.add('r-pot', smooth(unary_union([Polygon([(gx - 74, y + 10), (gx + 74, y + 10), (gx + 54, y + 108), (gx - 54, y + 108)]), Polygon([(gx - 88, y - 4)] + bezier((gx - 88, y - 4), (gx - 40, y + 14), (gx + 40, y + 14), (gx + 88, y - 4))[1:] + [(gx + 84, y + 32), (gx - 84, y + 32)])]), 3), CORAL); p.detail([(gx - 84, y + 34), (gx + 84, y + 34)], inside='r-pot')
    girl(p, 'r-girl', gx, g, s, SKIN[1], BUBBLEGUM, MINT, ROSE, [((-122, -160), (-74, -96)), ((122, -160), (74, -96))], [('grip', -58, -1), ('grip', 58, 1)], hold=pot, tilt=-6, look=-10, mouth='open'); p.add('r-sprout', smooth(unary_union(p.sprout), 1.5), LEAF_GREEN)
    bouquet(p, [(82, 92, 1.0, SUNFLOWER, -.04), (1410, 54, .86, ROSE, -.04), (1530, 94, .98, ORANGE, .04)])
    return p

def dua_night():
    p = Page(); p.add('r-sky', PAGE, NAVY)
    mo = circle(1200, 166, 108).difference(circle(1248, 140, 94)); p.add('r-moon', smooth(mo, 3), BUTTER_YELLOW); [p.detail(list(circle(x, y, r).exterior.coords), inside='r-moon') for x, y, r in ((1124, 204, 8), (1150, 242, 6))]
    def star(cx, cy, r, t): return smooth(Polygon([(cx + (r if k % 2 == 0 else r * .5) * math.cos(math.radians(-90 + t + 36 * k)), cy + (r if k % 2 == 0 else r * .5) * math.sin(math.radians(-90 + t + 36 * k))) for k in range(10)]), 3)
    for i, (x, y, r) in enumerate([(132, 122, 40), (420, 86, 36), (640, 176, 34), (946, 92, 38), (1562, 330, 34), (286, 300, 36), (1080, 370, 34)], 1): p.add(f'r-star-{i}', star(x, y, r, (i * 13) % 30 - 15), SUNFLOWER)
    for x, y in ((548, 74), (214, 214), (1450, 78), (1400, 200), (470, 262), (90, 400), (1536, 180)): p.detail([(x - 11, y), (x + 11, y)]); p.detail([(x, y - 11), (x, y + 11)])
    p.add('r-hills', land([(0, 560), (460, 500), (1000, 556), (1600, 496)]), INDIGO)
    little_masjid(p, 'r-masjid', 1330, 590, .96, WARM_CREAM, TEAL, SUNFLOWER, BUTTER_YELLOW, side_domes=False)
    p.add('r-grass', land([(0, 616), (600, 590), (1200, 604), (1600, 590)]), TEAL)
    O, I = [(424, 654), (1176, 654), (1300, 872), (300, 872)], [(470, 684), (1130, 684), (1226, 840), (374, 840)]
    for k in range(27): x = 430 + k * 28.4; p.detail([(x, 652), (x + (x - 800) * .02, 632)], inside='r-grass')
    for k in range(34): x = 306 + k * 30; p.detail([(x, 874), (x + (x - 800) * .01, 892)], inside='r-grass')
    p.add('r-mat-border', Polygon(O), SUNFLOWER); p.add('r-mat', Polygon(I), ROSE)
    for sg in (-1, 1):
        for k in range(5): t = (k + .5) / 5; x, y = 800 + sg * (352 + 86 * t), 684 + 156 * t; p.detail([(x - 9, y), (x, y - 10), (x + 9, y), (x, y + 10), (x - 9, y)], inside='r-mat-border')
    girl(p, 'r-girl', 800, 838, 1.46, SKIN[3], LAVENDER, PEACH, None, [((-116, -140), (-36, -132)), ((116, -140), (36, -132))], [('cup', -96, -1), ('cup', 96, 1)], happy=True, sit=True, pattern='none')
    # a lantern glowing beside her
    lx = 244; p.detail(list(circle(lx, 664, 13).exterior.coords)); p.add('r-lantern-top', smooth(poly((lx, 672), (lx + 54, 722), (lx - 54, 722)), 3), PURPLE); p.add('r-lantern', smooth(poly((lx - 42, 720), (lx + 42, 720), (lx + 50, 812), (lx - 50, 812)), 3), BUTTER_YELLOW)
    p.detail([(lx - 16, 724), (lx - 19, 810)], inside='r-lantern'); p.detail([(lx + 16, 724), (lx + 19, 810)], inside='r-lantern'); p.add('r-lantern-foot', smooth(poly((lx - 54, 808), (lx + 54, 808), (lx + 64, 850), (lx - 64, 850)), 3), PURPLE)
    p.add('r-grass-1', tuft(80, 905, 170, 5, 130).intersection(PAGE), FOREST); p.add('r-grass-2', tuft(1500, 905, 180, 5, 140).intersection(PAGE), FOREST)
    return p


def water_for_cat():
    p = day((112, 104), ((420, 170, 230), (1180, 156, 230)))
    p.add('r-wall', rect(0, 252, W, 480), PEACH); p.add('r-coping', rounded(-20, 226, W + 40, 46, 8).intersection(PAGE), CORAL); [p.detail([(x, 228), (x, 270)], inside='r-coping') for x in range(100, W, 200)]
    for x, y in ((60, 640), (690, 420), (1110, 400), (1010, 350), (1560, 320)): p.detail([(x - 34, y), (x + 34, y), (x + 34, y + 26)], inside='r-wall'); p.detail([(x - 14, y), (x - 14, y - 22)], inside='r-wall')
    window(p, 'r-window', 200, 556, 176, 236, BABY_BLUE, 'r-wall', 16); [p.detail([(x, 372 if x != 200 else 322), (x, 556)], inside='r-window') for x in (156, 200, 244)]; p.detail([(112, 470), (288, 470)], inside='r-window')
    p.add('r-sill', rounded(82, 552, 236, 46, 10), WARM_CREAM); p.detail([(82, 570), (318, 570)], inside='r-sill')
    p.add('r-door-arch', arch_at(1360, 732, 300, 420), SAND); p.add('r-door', arch_at(1360, 732, 206, 352), TEAL); p.detail([(1360, 382), (1360, 732)], inside='r-door')
    for a in (1276, 1376): p.detail([(a, 640), (a, 520), (a + 68, 520), (a + 68, 640), (a, 640)], inside='r-door')
    [p.detail(list(circle(x, 600, 5).exterior.coords), inside='r-door') for x in (1352, 1368)]
    vines = [(760, 262, 60), (836, 246, 62), (916, 262, 58), (700, 252, 44), (978, 250, 40), (750, 324, 42), (830, 330, 48), (776, 384, 34), (910, 318, 36)]
    p.add('r-creeper', smooth(unary_union([circle(*v) for v in vines]), 4), LEAF_GREEN); leaf_marks(p, 'r-creeper', [(706, 250), (792, 296), (886, 300), (780, 392), (944, 250), (842, 348)])
    for i, (x, y) in enumerate(((760, 246), (850, 256), (928, 262), (770, 344)), 1): bloom(p, f'r-creeper-flower-{i}', x, y, .56, BUBBLEGUM, i * 20)
    p.add('r-floor', box(0, 732, W, H), WARM_CREAM); xat = lambda xb, y: 800 + (xb - 800) * (y - 120) / 780; k = 0; rows = (732, 806, 900)
    for r_ in (0, 1):
        for c in range(-4, 12):
            xb = 70 + c * 236; q = Polygon([(xat(xb, rows[r_]), rows[r_]), (xat(xb + 236, rows[r_]), rows[r_]), (xat(xb + 236, rows[r_ + 1]), rows[r_ + 1]), (xat(xb, rows[r_ + 1]), rows[r_ + 1])]).intersection(PAGE)
            if (c + r_) % 2 == 0 and q.area > 3000: k += 1; p.add(f'r-floor-tile-{k}', q, TURQUOISE)
    cx, g, s = 480, 858, 1.24; hx, hy = cx + 164 * s, g - 226 * s
    T = lambda q: affinity.translate(affinity.rotate(q, 48, origin=(0, 0)), hx + 48, hy + 78)
    def jug(w):
        p.add('r-jug-handle', smooth(T(LineString(bezier((-26, -62), (-92, -62), (-92, 20), (-44, 28))).buffer(10)), 1), SKY_BLUE)
        body = Polygon(bezier((-30, -84), (-20, -56), (-24, -44), (-46, -20)) + bezier((-46, -20), (-74, 16), (-54, 66), (-30, 70))[1:] + bezier((30, 70), (54, 66), (74, 16), (46, -20)) + bezier((46, -20), (24, -44), (22, -58), (56, -96))[1:]).buffer(0)
        p.add('r-jug', smooth(T(body), 2), SKY_BLUE); p.add('r-jug-band', T(rect(-90, 2, 180, 34).intersection(body)), SUNFLOWER); p.detail(list(T(LineString([(-26, -50), (24, -50)])).coords), inside='r-jug')
        p.detail(list(T(LineString([(-58 + j * 13, 12 if j % 2 else 26) for j in range(10)])).coords), inside='r-jug-band')
    girl(p, 'r-girl', cx, g, s, SKIN[4], SUNFLOWER, TEAL, CORAL, [((-98, -190), (-88, -122)), ((112, -232), (150, -224))], ['mitt', ('grip', 0, 1)], hold=jug, tilt=6, look=10, pattern='dots')
    tip = T(Point(50, -90)); bx, by = tip.x + 34, 838
    p.add('r-stream', smooth(Polygon(bezier((tip.x - 20, tip.y - 6), (tip.x + 4, tip.y + 20), (bx - 24, by - 150), (bx - 22, by - 40)) + bezier((bx + 22, by - 40), (bx + 24, by - 160), (tip.x + 40, tip.y + 10), (tip.x + 6, tip.y - 14))).buffer(0), 2), BABY_BLUE); p.detail([(bx, by - 130), (bx, by - 76)], inside='r-stream')
    p.add('r-bowl-water', ellipse(bx, by - 42, 90, 27), SKY_BLUE); [p.detail(bezier((bx + sg * 34, by - 48), (bx + sg * 44, by - 42), (bx + sg * 44, by - 38), (bx + sg * 32, by - 32)), inside='r-bowl-water') for sg in (-1, 1)]
    p.add('r-bowl', smooth(Polygon([(bx - 104, by - 42)] + bezier((bx - 104, by - 42), (bx - 92, by + 10), (bx - 62, by + 22), (bx, by + 22)) + bezier((bx, by + 22), (bx + 62, by + 22), (bx + 92, by + 10), (bx + 104, by - 42))[1:] + bezier((bx + 104, by - 42), (bx + 60, by - 2), (bx - 60, by - 2), (bx - 104, by - 42))[1:]).buffer(0), 1), ROSE)
    cat(p, 'r-cat', bx + 226, 856, 1.36, ORANGE, WARM_CREAM)
    p.add('r-pot-1-plant', tuft(124, 800, 200, 7, 120).intersection(PAGE), FOREST); pots_plant(p, 0, 'r-pot-1', 124, 776, 905, 156, 116, CORAL)
    big_bush(p, 'r-pot-2-plant', 1500, 776, 200, 130)
    for i, (x, y) in enumerate(((1444, 706), (1506, 668), (1552, 722)), 1): bloom(p, f'r-pot-2-flower-{i}', x, y, .56, RED, i * 24)
    pots_plant(p, 0, 'r-pot-2', 1500, 786, 905, 160, 120, SKY_BLUE); p.detail([(1430 + k * 14, 846 if k % 2 else 862) for k in range(11)], inside='r-pot-2')
    return p

def neighbour():
    p = day((112, 104), ((420, 170, 240), (790, 130, 200)))
    leafy(p, 'r-tree', 236, 612, 320, 390, LEAF_GREEN)
    hedge_row(p, 'r-hedge', -20, 1000, 560, 740, FOREST, 124)
    p.add('r-garden-wall', rect(0, 666, 1000, 130), WARM_CREAM); [p.detail([(0, y), (1000, y)], inside='r-garden-wall') for y in (690, 742)]
    for r_, (a, b) in enumerate(((690, 742), (742, 796))): [p.detail([(x, a), (x, b)], inside='r-garden-wall') for x in range(60 + r_ * 60, 1000, 120)]
    cols = [LIGHT_GREY, SAND, GREY]; p.add('r-pavement', box(0, 792, W, H), LIGHT_GREY); k = 0
    for r_, (a, b) in enumerate(((792, 844), (844, 900))):
        for c in range(8):
            q = box(-116 * r_ + c * 232, a, -116 * r_ + c * 232 + 232, b).intersection(PAGE)
            if q.area > 5000 and not (r_ == 0 and c == 5): k += 1; p.add(f'r-pavement-slab-{k}', q, cols[(c + r_) % 3])
    p.add('r-house', rect(990, 300, 620, 500).intersection(PAGE), BUTTER_YELLOW); roof_tiles(p, 'r-roof', 1090, 1640, 96, 944, 1700, 300, 4, CORAL)
    p.add('r-attic-window', circle(1320, 196, 52), BABY_BLUE); p.detail([(1320, 144), (1320, 248)], inside='r-attic-window'); p.detail([(1268, 196), (1372, 196)], inside='r-attic-window'); p.details.append(('r-roof', circle(1320, 196, 68).exterior))
    p.add('r-door-frame', arch_at(1172, 800, 214, 400), WARM_CREAM); p.add('r-door', arch_at(1172, 800, 148, 340), BERRY); p.detail([(1172, 462), (1172, 800)], inside='r-door')
    for a, b in ((1112, 1160), (1184, 1232)): [p.detail([(a, y1), (a, y0), (b, y0), (b, y1), (a, y1)], inside='r-door') for y0, y1 in ((570, 656), (684, 770))]
    p.detail(list(circle(1186, 670, 5).exterior.coords), inside='r-door')
    p.add('r-step', rounded(1034, 790, 276, 46, 8), GREY); p.detail([(1034, 806), (1310, 806)], inside='r-step')
    p.detail([(1022, 402), (1022, 380), (996, 380)]); p.detail(list(circle(1022, 410, 8).exterior.coords))
    p.add('r-lantern', smooth(unary_union([poly((1022, 414), (1052, 446), (992, 446)), poly((998, 444), (1046, 444), (1040, 514), (1004, 514)), rect(1000, 508, 44, 14)]), 2), SUNFLOWER); p.detail([(994, 446), (1050, 446)], inside='r-lantern'); p.detail([(1004, 508), (1040, 508)], inside='r-lantern'); p.detail([(1022, 446), (1022, 508)], inside='r-lantern')
    sill_window(p, 'r-window', 1386, 420, 132, 164); p.detail(bezier((1390, 424), (1396, 480), (1420, 490), (1446, 424)), inside='r-window'); p.detail(bezier((1514, 424), (1508, 480), (1484, 490), (1458, 424)), inside='r-window')
    for i, x in ((1, 1328), (2, 1518)): p.add(f'r-shutter-{i}', rounded(x, 410, 58, 184, 6), SKY_BLUE); [p.detail([(x + 14, y), (x + 44, y)], inside=f'r-shutter-{i}') for y in range(440, 580, 24)]
    p.add('r-flower-box', rounded(1372, 590, 160, 48, 8), BROWN); p.detail([(1372, 608), (1532, 608)], inside='r-flower-box')
    for i, x in enumerate((1400, 1452, 1504), 1): bloom(p, f'r-box-flower-{i}', x, 572, .58, (ROSE, SUNFLOWER, ROSE)[i - 1], i * 24)
    p.add('r-bay', smooth(unary_union([circle(1482 + a, 704 + b, 40) for a, b in ((-34, 6), (34, 6), (-20, -26), (22, -26), (0, 18))]), 4), LEAF_GREEN); leaf_marks(p, 'r-bay', [(1446, 716), (1470, 676), (1504, 706), (1474, 738), (1516, 726)], 10); [p.detail([(x, 762), (x, 784)]) for x in (1476, 1488)]
    pots_plant(p, 0, 'r-bay-pot', 1482, 796, 876, 104, 78, ORANGE)
    p.add('r-doormat', Polygon([(1078, 842), (1270, 842), (1290, 890), (1058, 890)]), MUSTARD); p.detail([(1090, 852), (1258, 852), (1272, 880), (1076, 880), (1090, 852)], inside='r-doormat')
    cx, g, s = 716, 852, 1.24
    def plate(w):
        x, y = cx + 8, g - 152 * s
        p.add('r-cover', smooth(Polygon([(x - 96, y)] + bezier((x - 96, y), (x - 96, y - 110), (x + 96, y - 110), (x + 96, y))).buffer(0), 2), LIGHT_GREY); p.detail(bezier((x - 70, y - 22), (x - 66, y - 52), (x - 44, y - 64), (x - 28, y - 68)), inside='r-cover')
        p.add('r-cover-knob', circle(x, y - 96, 23), SUNFLOWER)
        p.add('r-plate', smooth(Polygon([(x - 128, y - 6), (x + 128, y - 6)] + bezier((x + 128, y - 6), (x + 110, y + 34), (x + 60, y + 40), (x, y + 40)) + bezier((x, y + 40), (x - 60, y + 40), (x - 110, y + 34), (x - 128, y - 6))[1:]).buffer(0), 3), ROSE); p.detail([(x - 118, y + 10), (x + 118, y + 10)], inside='r-plate')
    boy(p, 'r-boy', cx, g, s, SKIN[0], NAVY, [((-122, -178), (-92, -120)), ((128, -178), (104, -120))], [('grip', -58, -1), ('grip', 58, 1)], thobe=SKY_BLUE, hair=BROWN, hold=plate, tilt=5, look=10)
    return p

def salam():
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE); [p.add(f'r-cloud-{i}', soft_cloud(x, y, w, 1 if i % 2 else -1), WARM_CREAM) for i, (x, y, w) in enumerate(((430, 176, 240), (800, 130, 220), (1260, 196, 270)), 1)]
    birds(p, [(1010, 230, 1.1), (1080, 196, .9), (1490, 120, 1.0)])
    p.add('r-hills', land([(0, 520), (420, 460), (1000, 520), (1600, 450)]), MINT)
    p.add('r-woods', smooth(unary_union([ellipse(300 + k * 92, 560 - (k % 3) * 12, 62, 66) for k in range(13)] + [box(260, 560, 1450, 640)]), 5), FOREST); leaf_marks(p, 'r-woods', [(320 + k * 112, 546 + (k % 2) * 26) for k in range(10)])
    leafy(p, 'r-tree', 176, 690, 360, 520, LEAF_GREEN)
    p.add('r-lawn', land([(0, 640), (500, 612), (1100, 632), (1600, 606)]), SOFT_GREEN)
    p.add('r-path', Polygon(bezier((752, 620), (800, 690), (560, 780), (500, 905)) + bezier((1130, 905), (1080, 780), (930, 700), (846, 622))).buffer(0).intersection(PAGE), SAND); [p.detail([(x - 2, y), (x + 2, y)], inside='r-path') for x, y in ((820, 660), (780, 720), (850, 740), (790, 800), (860, 850), (770, 870), (820, 780))]
    x0 = 1240
    p.add('r-bench-back', unary_union([rounded(x0, 590, 260, 44, 8)]), BROWN); [p.detail([(x, 634), (x, 672)]) for x in (x0 + 30, x0 + 230)]; [p.detail([(x, 712), (x + d, 764)]) for x, d in ((x0 + 26, -8), (x0 + 42, -6), (x0 + 218, 6), (x0 + 234, 8))]
    p.add('r-bench-seat', rounded(x0 - 14, 670, 288, 44, 8), BROWN); p.detail([(x0, 612), (x0 + 260, 612)], inside='r-bench-back'); p.detail([(x0 - 14, 692), (x0 + 274, 692)], inside='r-bench-seat')
    big_bush(p, 'r-bush', 1486, 896, 250, 150)
    boy(p, 'r-boy-1', 620, 856, 1.24, SKIN[5], BROWN, [((-98, -190), (-88, -122)), ((114, -250), (128, -334))], ['mitt', 'open'], thobe=LAVENDER, kufi=WARM_CREAM, tilt=5, look=10, mouth='open')
    boy(p, 'r-boy-2', 1054, 856, 1.24, SKIN[1], GREY, [((-114, -250), (-128, -334)), ((98, -190), (88, -122))], ['open', 'mitt'], shirt=ORANGE, trousers=NAVY, hair=BLACK, tilt=-5, look=-10, stripes=True)
    p.add('r-pond', smooth(Polygon([(-20, 905), (-20, 764)] + bezier((-20, 764), (110, 736), (330, 752), (420, 812)) + bezier((420, 812), (462, 842), (450, 880), (430, 905))[1:]).buffer(0), 3).intersection(PAGE), SKY_BLUE); ripple(p, 'r-pond', 350, 806, 30); ripple(p, 'r-pond', 60, 786, 28); ripple(p, 'r-pond', 250, 884, 30)
    for i, (x, y) in enumerate(((86, 866), (352, 854)), 1): p.add(f'r-lily-pad-{i}', smooth(ellipse(x, y, 62, 25).difference(poly((x, y), (x + 74, y - 24), (x + 74, y + 4))), 1.5), LEAF_GREEN); p.detail([(x - 34, y), (x - 6, y)], inside=f'r-lily-pad-{i}')
    x, y = 84, 858; pet = [leaf_shape(x, y, x + a, y - b, w)[0] for a, b, w in ((-46, 32, 13), (46, 32, 13), (-26, 54, 15), (26, 54, 15), (0, 64, 17))]; p.add('r-lotus', smooth(unary_union(pet), 1), BUBBLEGUM); p.details.append(('r-lotus', pet[4].exterior.difference(circle(x, y, 8))))
    duckling(p, 'r-duck', 226, 842, .98, SUNFLOWER)
    p.add('r-reeds', tuft(440, 900, 150, 5, 56), FOREST)
    return p

def duckling(p, name, cx, base, s, colour):
    """A duckling on the water, its wing drawn in"""
    T = lambda l: [(cx + x * s, base + y * s) for x, y in l]
    b = bezier((62, -92), (92, -92), (94, -58), (74, -48)) + bezier((74, -48), (92, -30), (76, 0), (30, 0))[1:] + bezier((30, 0), (-30, 0), (-66, -4), (-82, -48))[1:] + bezier((-82, -48), (-56, -34), (-20, -40), (22, -42))[1:] + bezier((22, -42), (40, -52), (24, -92), (62, -92))[1:]
    p.add(name, smooth(Polygon(T(b)).buffer(0), 2), colour); p.detail(T([(88, -76), (110, -68), (88, -60)])); p.detail(T([(66, -74), (68, -74)])); p.detail(T(bezier((34, -30), (20, -8), (-18, -6), (-44, -28)) + bezier((-44, -28), (-24, -24), (-18, -26), (-10, -32))[1:]), inside=name)

def clear_the_path():
    p = day((112, 104), ((400, 170, 230), (1130, 150, 230)))
    p.add('r-hills', land([(0, 480), (420, 420), (1000, 476), (1600, 410)]), MINT)
    p.add('r-wall', rect(0, 470, W, 150), WARM_CREAM); [p.detail([(0, y), (W, y)], inside='r-wall') for y in (496, 556)]
    for r_, (a, b) in enumerate(((496, 556), (556, 620))): [p.detail([(x, a), (x, b)], inside='r-wall') for x in range(40 + r_ * 70, W, 140)]
    A = arch_at(690, 640, 296, 400).difference(arch_at(690, 640, 184, 318)); p.add('r-arch', smooth(unary_union([A] + [circle(690 + a, 640 - b, 26) for a, b in ((-136, 60), (136, 90), (-138, 200), (134, 210), (-96, 316), (92, 324), (0, 392))]), 4), LEAF_GREEN); leaf_marks(p, 'r-arch', [(570, 520), (812, 560), (556, 612), (830, 470), (640, 270), (742, 290)], 11)
    for i, (x, y) in enumerate(((566, 566), (578, 400), (690, 262), (802, 392), (816, 520)), 1): big_rose(p, f'r-rose-{i}', x, y, .72, RED)
    p.add('r-lawn', land([(0, 630), (500, 612), (1100, 630), (1600, 606)]), SOFT_GREEN)
    fir(p, 'r-fir', 300, 690, 260, 400); leafy(p, 'r-tree', 1420, 680, 330, 430, LEAF_GREEN)
    p.add('r-path', Polygon(bezier((612, 622), (620, 720), (690, 790), (690, 905)) + bezier((1210, 905), (1150, 780), (800, 720), (768, 624))).buffer(0).intersection(PAGE), SAND); [p.detail(list(ellipse(x, y, 11, 6).exterior.coords), inside='r-path') for x, y in ((690, 660), (730, 700), (680, 720), (760, 760), (740, 830), (800, 870), (820, 800))]
    for i, (x, y, w, h, c) in enumerate(((1236, 836, 100, 70, GREY), (1336, 842, 96, 66, LIGHT_GREY), (1288, 790, 90, 62, GREY)), 1): p.add(f'r-stone-{i}', rock_shape(x, y, w, h, i % 2), c); p.detail([(x - w * .2, y - h * .5), (x - w * .06, y - h * .7)], inside=f'r-stone-{i}')
    cx, g, s = 990, 858, 1.24
    def branch(w):
        y = g - 150 * s; X = lambda a, b: (cx + a, y + b); st = [LineString([X(-210, 24), X(-60, 6), X(80, -4), X(230, -34)]).buffer(17, cap_style=1), LineString([X(120, -8), X(186, -78)]).buffer(11, cap_style=1), LineString([X(-128, 14), X(-176, -38)]).buffer(11, cap_style=1)]
        p.add('r-branch', smooth(unary_union(st), 2), BROWN); [p.detail([X(a, b), X(a + 34, b - 3)], inside='r-branch') for a, b in ((-30, 4), (20, 6), (-190, 24))]
        L = [leaf_shape(*X(*a), *X(*b), 21) for a, b in (((222, -34), (300, -74)), ((222, -32), (302, -10)), ((180, -72), (176, -152)), ((184, -72), (256, -126)), ((150, -40), (112, -104)))]
        p.add('r-branch-leaves', smooth(unary_union([a for a, _ in L]), 1.5), LEAF_GREEN); [p.detail(m, inside='r-branch-leaves') for _, m in L]
    girl(p, 'r-girl', cx, g, s, SKIN[2], PURPLE, BUTTER_YELLOW, ROSE, [((-124, -170), (-78, -124)), ((124, -170), (78, -130))], [('grip', -58, -1), ('grip', 58, 1)], hold=branch, tilt=-5, look=-8)
    big_bush(p, 'r-bush', 1486, 900, 280, 150, FOREST)
    for i, (x, y) in enumerate(((1410, 838), (1496, 798), (1560, 850)), 1): bloom(p, f'r-bush-flower-{i}', x, y, .62, WARM_CREAM if i % 2 else BUBBLEGUM, i * 20)
    p.add('r-bed-leaves', tuft(170, 800, 130, 8, 170).intersection(PAGE), LEAF_GREEN)
    for i, (x, y) in enumerate(((66, 716), (176, 672), (284, 720)), 1):
        n = f'r-bed-flower-{i}'; p.add(n, smooth(unary_union([leaf_shape(x + 12 * math.cos(a), y + 12 * math.sin(a), x + 58 * math.cos(a), y + 58 * math.sin(a), 21)[0] for a in [k * math.pi / 5 for k in range(10)]] + [circle(x, y, 24)]), 1), (ORANGE, BUBBLEGUM, SUNFLOWER)[i - 1]); p.add(f'{n}-middle', circle(x, y, 23), (SUNFLOWER, SUNFLOWER, ORANGE)[i - 1])
    p.add('r-bed', unary_union([rect(0, 790, 360, 115)]), CORAL); [p.detail([(0, y), (360, y)], inside='r-bed') for y in (826, 864)]
    for r_, (a, b) in enumerate(((790, 826), (826, 864), (864, 900))): [p.detail([(x, a), (x, b)], inside='r-bed') for x in range(60 if r_ % 2 else 110, 360, 100)]
    return p

def gift():
    p = Page(); p.add('r-wall', box(0, 0, W, 730), BLUSH_PINK)
    c = 262; glass = arch_at(c, 520, 230, 390); p.add('r-window-sky', glass, BABY_BLUE); p.add('r-window-cloud', soft_cloud(c - 6, 330, 170).intersection(glass.buffer(-6)), WARM_CREAM)
    p.add('r-window-frame', arch_at(c, 540, 290, 440).difference(glass), WARM_CREAM); p.detail([(c, 132), (c, 520)], inside='r-window-sky'); p.detail([(c - 115, 400), (c + 115, 400)], inside='r-window-sky')
    p.add('r-sill', rounded(c - 178, 532, 356, 44, 8), WARM_CREAM); p.detail([(c - 178, 550), (c + 178, 550)], inside='r-sill')
    for i, sg in ((1, -1), (2, 1)):
        o, n = c + sg * 210, c + sg * 60; q = Polygon([(o, 70), (n, 70)] + bezier((n, 70), (n + sg * 4, 250), (o - sg * 76, 330), (o - sg * 40, 400)) + bezier((o - sg * 40, 400), (o - sg * 70, 460), (o - sg * 80, 560), (o - sg * 76, 632))[1:] + bezier((o - sg * 76, 632), (o - sg * 50, 622), (o - sg * 24, 642), (o, 632))[1:]).buffer(0)
        p.add(f'r-curtain-{i}', smooth(q, 3), TEAL); [p.detail(bezier((o - sg * a, 92), (o - sg * a, 240), (o - sg * b, 330), (o - sg * b * .8, 386)), inside=f'r-curtain-{i}') for a, b in ((36, 14), (84, 30))]; p.detail([(o, 392), (o - sg * 40, 404)], inside=f'r-curtain-{i}'); p.detail([(o, 412), (o - sg * 42, 418)], inside=f'r-curtain-{i}'); [p.detail([(o - sg * a, 440), (o - sg * (a + 6), 616)], inside=f'r-curtain-{i}') for a in (24, 48)]
    p.add('r-rail', unary_union([rounded(c - 226, 46, 452, 40, 12), circle(c - 232, 66, 26), circle(c + 232, 66, 26)]), BROWN)
    rope = bezier((560, 24), (860, 118), (1290, 118), (1600, 34), 80); p.detail(rope)
    for i, t in enumerate((.09, .225, .36, .495, .63, .765, .90), 1):
        k = int(t * (len(rope) - 1)); (x, y), (x2, y2) = rope[k], rope[k + 1]; a = math.degrees(math.atan2(y2 - y, x2 - x)); p.add(f'r-flag-{i}', affinity.translate(affinity.rotate(smooth(Polygon([(-42, 0), (42, 0), (0, 82)]), 2), a, origin=(0, 0)), x, y), [SKY_BLUE, SUNFLOWER, LEAF_GREEN, ORANGE, PURPLE, ROSE, TURQUOISE][i - 1])
    p.add('r-plant', tuft(1290, 300, 96, 5, 78), LEAF_GREEN); pots_plant(p, 0, 'r-plant-pot', 1290, 296, 382, 82, 62, ORANGE)
    p.add('r-jar', rounded(1366, 284, 82, 98, 16), SKY_BLUE); p.add('r-jar-lid', rounded(1358, 246, 98, 44, 10), SUNFLOWER); p.details.append(('r-jar', rounded(1382, 316, 50, 40, 6).exterior))
    for i, (x, h, col) in enumerate(((1466, 128, PURPLE), (1512, 106, SUNFLOWER), (1558, 138, LEAF_GREEN)), 1): p.add(f'r-book-{i}', rect(x, 382 - h, 46, h).intersection(PAGE), col); [p.detail([(x, 382 - h + d), (x + 46, 382 - h + d)], inside=f'r-book-{i}') for d in (20, h - 20)]
    p.add('r-shelf', rounded(1236, 378, 420, 44, 6).intersection(PAGE), BROWN); [p.detail([(x, 422), (x, 462), (x + 34, 422)]) for x in (1262, 1530)]
    p.add('r-skirting', rect(0, 676, W, 50), WARM_CREAM); p.detail([(0, 690), (W, 690)], inside='r-skirting'); p.add('r-floor', box(0, 722, W, H), SAND)
    for y in (762, 818): p.detail([(0, y), (W, y)], inside='r-floor')
    for (a, b), o in (((722, 762), 90), ((762, 818), 260), ((818, 900), 60)): [p.detail([(x, a), (x, b)], inside='r-floor') for x in range(o, W, 330)]
    p.add('r-rug-border', ellipse(804, 832, 566, 74), PURPLE); p.add('r-rug', ellipse(804, 830, 506, 52), BUTTER_YELLOW)
    for k in range(30): a = math.radians(k * 12); p.detail([(804 + 530 * math.cos(a), 831 + 60 * math.sin(a)), (804 + 546 * math.cos(a), 831 + 66 * math.sin(a))], inside='r-rug-border')
    cx, g, s = 576, 850, 1.24; bx, by = cx + 62, g - 146 * s
    def present(w):
        b = rounded(bx - 86, by - 40, 172, 128, 6); p.add('r-present', b, SUNFLOWER); p.add('r-ribbon', unary_union([rect(bx - 22, by - 40, 44, 128), rect(bx - 86, by + 4, 172, 42)]).intersection(b), RED); p.detail([(bx - 86, by - 14), (bx - 22, by - 14)], inside='r-present'); p.detail([(bx + 22, by - 14), (bx + 86, by - 14)], inside='r-present')
    girl(p, 'r-girl-1', cx, g, s, SKIN[3], TURQUOISE, CORAL, PURPLE, [((-118, -178), (-40, -92)), ((132, -178), (138, -92))], [('grip', -58, -1), ('grip', 58, 1)], hold=present, tilt=6, look=10, pattern='none')
    y = by - 40; loops = [Polygon(bezier((bx, y), (bx + sg * 20, y - 58), (bx + sg * 84, y - 50), (bx + sg * 72, y - 12)) + bezier((bx + sg * 72, y - 12), (bx + sg * 58, y + 10), (bx + sg * 20, y + 2), (bx, y))[1:]).buffer(0) for sg in (-1, 1)]
    p.add('r-bow', smooth(unary_union(loops + [circle(bx, y - 4, 17)]), 1), RED); [p.detail(bezier((bx + sg * 20, y - 12), (bx + sg * 34, y - 28), (bx + sg * 48, y - 28), (bx + sg * 52, y - 20)), inside='r-bow') for sg in (-1, 1)]; p.detail(list(circle(bx, y - 4, 15).exterior.coords), inside='r-bow')
    girl(p, 'r-girl-2', 1024, g, s, SKIN[0], ROSE, MINT, SKY_BLUE, [((-116, -250), (-124, -330)), ((116, -250), (124, -330))], ['open', 'open'], tilt=-6, look=-10, mouth='open', drape=-1, pattern='diamonds')
    for i, (x, yy, col) in enumerate(((112, 726, ORANGE), (222, 726, ORANGE), (167, 698, RED)), 1):
        p.add(f'r-fruit-{i}', circle(x, yy, 38), col); p.detail([(x, yy - 24), (x + 2, yy - 20)], inside=f'r-fruit-{i}')
    p.detail(bezier((167, 662), (166, 650), (170, 644), (174, 638))); p.detail(leaf_loop(174, 650, 206, 634))
    p.add('r-bowl', smooth(Polygon([(58, 744)] + bezier((58, 744), (66, 800), (110, 816), (167, 816)) + bezier((167, 816), (224, 816), (268, 800), (276, 744))[1:]).buffer(0), 2), SKY_BLUE); p.detail([(66 + k * 16, 764 if k % 2 else 780) for k in range(13)], inside='r-bowl')
    p.add('r-table', rounded(-20, 806, 384, 44, 10).intersection(PAGE), BROWN); p.detail([(0, 828), (364, 828)], inside='r-table'); p.add('r-table-legs', unary_union([rect(28, 848, 48, 57), rect(280, 848, 48, 57)]).intersection(PAGE), CHOCOLATE)
    q = Polygon(bezier((1352, 780), (1440, 800), (1530, 800), (1616, 780)) + bezier((1616, 780), (1600, 820), (1600, 860), (1616, 905))[1:] + bezier((1616, 905), (1530, 892), (1440, 892), (1352, 905))[1:] + bezier((1352, 905), (1368, 860), (1368, 820), (1352, 780))[1:]).buffer(0)
    p.add('r-cushion', smooth(q, 5).intersection(PAGE), INDIGO); [p.detail([(x - 14, y_), (x, y_ - 14), (x + 14, y_), (x, y_ + 14), (x - 14, y_)], inside='r-cushion') for x, y_ in ((1420, 846), (1484, 846), (1548, 846))]
    return p

def leaf_loop(x0, y0, x1, y1): return list(leaf_shape(x0, y0, x1, y1, 9)[0].exterior.coords)


PAGES = {'feeding-birds': feeding_birds, 'helping-grandma': helping_grandma, 'smile': smile, 'planting': planting, 'dua-night': dua_night,
         'water-for-cat': water_for_cat, 'neighbour': neighbour, 'salam': salam, 'clear-the-path': clear_the_path, 'gift': gift}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        if sys.argv[1:] and name not in sys.argv[1:]:
            continue
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
