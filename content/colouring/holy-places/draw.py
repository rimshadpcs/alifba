# Draws the ten pages of "Holy places" into this folder: kaaba.svg, madinah.svg, al-aqsa.svg, quba.svg,
# qiblatayn.svg, and five famous masjids of the world: blue-mosque.svg, djenne.svg, sheikh-zayed.svg, putra.svg and
# hassan-ii.svg. Soft, cute shapes, big enough for small fingers; the sacred colours locked. No people, faces or words.
# Each page has its own foreground: tulips at the Kaaba and Al-Aqsa, plant pots and roses in
# Madinah, stepping stones and flowering bushes at Quba, star tiles and urns of flowers at Qiblatayn, a garden fountain
# and tulip beds at the Blue Mosque, a sandy market with clay pots at Djenne, the reflecting pool and palm planters at
# Sheikh Zayed, the lake with lily pads and a boat at Putra, and waves and rocks at Hassan II.
#
#   python3 -B draw.py              every page (needs shapely; -B keeps Python's cache folder out of content/)
#   python3 -B draw.py qiblatayn    just the pages named
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from draw_lib import *  # noqa: E402,F401,F403

HERE = os.path.dirname(os.path.abspath(__file__))
KISWA, GOLD, GREEN_DOME = '#1F1F24', '#E8B33A', '#6FAF5B'
TULIPS = [ROSE, SUNFLOWER, PURPLE, BLUSH_PINK, ORANGE]
# From the palette's more colours
CORAL, RED, BUBBLEGUM, BERRY = '#F28C7A', '#E05555', '#F29CC0', '#C2508F'
TURQUOISE, TEAL, NAVY, INDIGO = '#7FD3D0', '#3FAFA6', '#3A5BA0', '#6C63C9'
FOREST, LIME, MUSTARD, SAND, LIGHT_GREY, CHOCOLATE = '#3E8E4F', '#B5CC52', '#E0A82E', '#E3C9A0', '#D3D0CA', '#6E4A33'


# ---- what grows and lives in front of the buildings, so each page has its own foreground ----

def daisy(page, name, cx, cy, s, petals, middle=SUNFLOWER):
    """A daisy: a ring of eight petals and a round middle"""
    ring = unary_union([ellipse(cx + 30 * s * math.cos(math.radians(a)), cy + 30 * s * math.sin(math.radians(a)), 21 * s, 13 * s, rot=a)
                        for a in range(0, 360, 45)])
    page.add(f'{name}-petals', smooth(ring, 2), petals)
    page.add(f'{name}-middle', circle(cx, cy, max(22, 21 * s)), middle)


def rose(page, name, cx, cy, s, colour):
    """A round rose: a scalloped head with one spiral of petals curling in to the middle"""
    head = unary_union([circle(cx, cy, 30 * s)] + [circle(cx + 26 * s * math.cos(a), cy + 26 * s * math.sin(a), 14 * s)
                                                   for a in [k * 2 * math.pi / 6 - math.pi / 2 for k in range(6)]])
    page.add(name, smooth(head, 3), colour)
    # One spiral, curling out from the middle
    spiral = [(cx + (3 + 21 * t) * s * math.cos(4.4 * math.pi * t + 1.2), cy + (3 + 21 * t) * s * math.sin(4.4 * math.pi * t + 1.2)) for t in [k / 40 for k in range(41)]]
    page.detail(spiral, inside=name)


def stems(heads, base, leaves=()):
    """Flower stems from `base` up to each head, with a few leaves, as one shape"""
    parts = [LineString([(x, y), (bx, base)]).buffer(6, cap_style=1) for (x, y), bx in heads]
    parts += [ellipse(x, y, 34, 15, rot=r) for x, y, r in leaves]
    return smooth(unary_union(parts), 2)



def blossom(page, name, cx, cy, colour):
    """A five-petal flower, with a little star in its middle"""
    petals = unary_union([circle(cx + 21 * math.cos(a), cy + 21 * math.sin(a), 20) for a in [k * 2 * math.pi / 5 - math.pi / 2 for k in range(5)]])
    page.add(name, smooth(petals, 3), colour)
    page.detail([(cx - 8, cy), (cx, cy - 8), (cx + 8, cy), (cx, cy + 8), (cx - 8, cy)], inside=name)


def bush(cx, base, w, h):
    """A round leafy bush, `w` wide and `h` tall, sitting on `base`"""
    puffs = [circle(cx - w * 0.3, base - h * 0.42, h * 0.42), circle(cx, base - h * 0.58, h * 0.48), circle(cx + w * 0.3, base - h * 0.42, h * 0.42),
             box(cx - w * 0.5 + h * 0.2, base - h * 0.4, cx + w * 0.5 - h * 0.2, base + 20)]
    return smooth(unary_union(puffs), 4).intersection(box(0, 0, W, H))


def star8(cx, cy, rx, ry):
    """An eight-point star, squashed to `rx` by `ry`, as it looks on a floor seen from the front"""
    sq = box(-1, -1, 1, 1)
    star = unary_union([sq, affinity.rotate(sq, 45, origin=(0, 0))])
    return affinity.translate(affinity.scale(star, rx / 1.4142, ry / 1.4142, origin=(0, 0)), cx, cy)


def kaaba():
    p = Page()
    sky_sun_clouds(p)
    # The colonnades: a long wall curving round behind the Kaaba, with arches and small domes along its top
    def top(x):
        return 400 + 55 * ((x - 800) / 800) ** 2
    wall = Polygon([(0, 640)] + [(x, top(x)) for x in range(0, W + 1, 20)] + [(W, 640)])
    for i, cx in enumerate([110, 330, 1270, 1490], 1):
        p.add(f'r-colonnade-dome-{i}', dome(cx, top(cx) + 4, 120, 70), LAVENDER)
    p.add('r-colonnade', wall, WARM_CREAM)
    arches = [70, 190, 310, 430, 1080, 1200, 1320, 1440]
    for i, x in enumerate(arches, 1):
        p.add(f'r-arch-{i}', pointed_arch(x, 615, 92, 150 - 10 * abs(((x + 46) - 800) / 800)), SKY_BLUE)
    # The courtyard around it
    p.add('r-courtyard', box(0, 600, W, H), PEACH)
    # The Kaaba: its front, its side seen a little, the gold band round it and the door
    note = 'The Kaaba is always dressed in black and gold.'
    p.lock('r-kiswa-side', poly((1010, 300), (1100, 330), (1100, 700), (1010, 712)), KISWA, note)
    p.lock('r-kiswa', rect(590, 300, 420, 412), KISWA, note)
    p.lock('r-band-side', poly((1010, 360), (1100, 386), (1100, 434), (1010, 410)), GOLD, note)
    p.lock('r-band', rect(590, 360, 420, 50), GOLD, note)
    p.lock('r-door', rounded(860, 500, 92, 190, 10), GOLD, note)
    # The door's two leaves and the band's pattern
    p.detail([(906, 512), (906, 688)], inside='r-door')
    for x in range(620, 1000, 46):
        p.detail([(x, 374), (x + 18, 396)], inside='r-band')
    tulip_row(p, TULIPS)
    return p


def madinah():
    p = Page()
    sky_sun_clouds(p, sun=(1460, 115), clouds=((520, 140, 250), (1140, 120, 230), (1310, 270, 200)))
    # The tall minaret on the left: shaft, two balconies, a little lantern and its pointed cap
    p.add('r-minaret-cap', onion_dome(200, 128, 86, 96), PURPLE)
    p.add('r-minaret-top', rect(166, 126, 68, 62), WARM_CREAM)
    p.add('r-minaret-upper', rect(160, 210, 80, 140), WARM_CREAM)
    p.add('r-minaret-balcony-2', rounded(134, 180, 132, 42, 12), LAVENDER)
    p.add('r-minaret-shaft', rect(150, 360, 100, 400), WARM_CREAM)
    p.add('r-minaret-balcony-1', rounded(126, 334, 148, 44, 12), LAVENDER)
    p.add('r-minaret-window', arch(176, 520, 48, 100), SKY_BLUE)
    # The masjid: its long body, its parapet, a row of arched windows and two small domes on the roof
    p.add('r-roof-dome-1', dome(470, 474, 140, 76), MINT)
    p.add('r-roof-dome-2', dome(1230, 474, 140, 76), MINT)
    p.add('r-masjid', rect(320, 470, 1100, 320), WARM_CREAM)
    p.add('r-parapet', rect(320, 452, 1100, 40), PEACH)
    for i, x in enumerate([380, 520, 1100, 1240], 1):
        p.add(f'r-window-{i}', pointed_arch(x, 640, 84, 130), SKY_BLUE)
    # The Green Dome on its drum, with the drum's ring of small arches
    p.add('r-drum', rect(690, 362, 280, 112), WARM_CREAM)
    for i, x in enumerate([712, 776, 840, 904], 1):
        p.add(f'r-drum-arch-{i}', arch(x, 456, 44, 74), BABY_BLUE)
    p.lock('r-green-dome', onion_dome(830, 366, 300, 236), GREEN_DOME, 'This is the Green Dome of Masjid an-Nabawi.')
    p.detail([(830, 132), (830, 92)])
    p.detail([(812, 84), (830, 70), (848, 84)])
    # The brick wall in front: pillars with brick panels between them
    p.add('r-wall', rect(0, 650, W, 190), ORANGE)
    for row in range(4):
        y = 678 + row * 38
        p.detail([(0, y), (W, y)], inside='r-wall')
        for x in range(0 if row % 2 else 40, W, 80):
            p.detail([(x, y), (x, y + 38)], inside='r-wall')
    for i, x in enumerate([60, 440, 780, 1120, 1480], 1):
        p.add(f'r-pillar-{i}', rect(x, 626, 70, 214), WARM_CREAM)
        p.add(f'r-pillar-cap-{i}', rounded(x - 12, 606, 94, 40, 10), LAVENDER)
    p.add('r-ground', box(0, 828, W, H), PEACH)
    # Roses growing between the pillars nearer the middle
    for i, cx in enumerate([645, 985], 1):
        heads = [(cx - 40, 798), (cx + 40, 798), (cx, 748)]
        p.add(f'r-roses-{i}-leaves', stems([(h, cx + (h[0] - cx) * 0.4) for h in heads], 870, [(cx - 52, 842, -24), (cx + 52, 842, 24), (cx - 22, 790, -60), (cx + 22, 790, 60)]), LEAF_GREEN)
        for k, ((x, y), c) in enumerate(zip(heads, [ROSE, BLUSH_PINK, ORANGE] if i == 1 else [BLUSH_PINK, ROSE, SUNFLOWER]), 1):
            rose(p, f'r-roses-{i}-rose-{k}', x, y, 1.0, c)
    # Two big plant pots, between the pillars at each end: a leafy plant and a round shrub
    for i, (cx, pot, band) in enumerate([(285, SKY_BLUE, SUNFLOWER), (1335, LAVENDER, MINT)], 1):
        rim = 752
        if i == 2:
            p.add(f'r-pot-{i}-shrub', bush(cx, rim + 20, 230, 170), LEAF_GREEN)
        else:
            for k, tilt in enumerate((-62, 62, -32, 32, 0), 1):
                a_ = math.radians(tilt)
                p.add(f'r-pot-{i}-leaf-{k}', ellipse(cx + 78 * math.sin(a_), rim + 10 - 78 * math.cos(a_), 24, 64, rot=tilt),
                      LEAF_GREEN if k % 2 else SOFT_GREEN)
                p.detail([(cx + 30 * math.sin(a_), rim + 10 - 30 * math.cos(a_)), (cx + 124 * math.sin(a_), rim + 10 - 124 * math.cos(a_))], inside=f'r-pot-{i}-leaf-{k}')
        p.add(f'r-pot-{i}', smooth(poly((cx - 100, rim + 30), (cx + 100, rim + 30), (cx + 74, 890), (cx - 74, 890)), 8), pot)
        p.add(f'r-pot-{i}-band', smooth(poly((cx - 94, 800), (cx + 94, 800), (cx + 88, 846), (cx - 88, 846)), 3), band)
        p.add(f'r-pot-{i}-rim', rounded(cx - 114, rim, 228, 46, 16), band)
    return p


def al_aqsa():
    p = Page()
    sky_sun_clouds(p, sun=(130, 120), clouds=((420, 150, 280), (1020, 100, 220)))
    # A blossom branch across the top-right corner
    branch = LineString(bezier((1610, 40), (1500, 70), (1400, 150), (1240, 210))).buffer(14, cap_style=1)
    twig = LineString(bezier((1450, 110), (1440, 170), (1420, 220), (1390, 260))).buffer(9, cap_style=1)
    p.add('r-branch', unary_union([branch, twig]), BROWN)
    for i, (x, y, rot) in enumerate([(1350, 112, -40), (1290, 238, 30), (1530, 92, 60), (1440, 220, -20)], 1):
        p.add(f'r-leaf-{i}', ellipse(x, y, 18, 40, rot=rot), SOFT_GREEN)
    for i, (x, y) in enumerate([(1255, 200), (1400, 150), (1520, 55), (1380, 270), (1585, 150)], 1):
        petals = unary_union([circle(x + 20 * math.cos(a), y + 20 * math.sin(a), 19) for a in [k * 2 * math.pi / 5 - math.pi / 2 for k in range(5)]])
        p.add(f'r-blossom-{i}', smooth(petals, 3), BLUSH_PINK)
        p.detail([(x - 7, y), (x, y - 7), (x + 7, y), (x, y + 7), (x - 7, y)], inside=f'r-blossom-{i}')
    # The plaza, and two tall cypress trees
    p.add('r-plaza', box(0, 700, W, H), WARM_CREAM)
    for i, cx in enumerate([300, 1300], 1):
        p.add(f'r-cypress-{i}-trunk', rect(cx - 22, 730, 44, 60), BROWN)
        flame = bezier((cx - 62, 740), (cx - 90, 560), (cx - 30, 380), (cx, 300)) + bezier((cx, 300), (cx + 30, 380), (cx + 90, 560), (cx + 62, 740))[1:]
        p.add(f'r-cypress-{i}', smooth(Polygon(flame), 6), LEAF_GREEN)
    # The Dome of the Rock: the octagon's three faces we can see, their windows, the drum and the golden dome
    p.add('r-face-left', poly((470, 500), (600, 474), (600, 760), (470, 738)), SKY_BLUE)
    p.add('r-face-right', poly((1000, 474), (1130, 500), (1130, 738), (1000, 760)), SKY_BLUE)
    p.add('r-face-front', rect(600, 474, 400, 286), SKY_BLUE)
    p.add('r-parapet', rect(600, 474, 400, 44), BABY_BLUE)
    p.add('r-parapet-left', poly((470, 500), (600, 474), (600, 518), (470, 542)), BABY_BLUE)
    p.add('r-parapet-right', poly((1000, 474), (1130, 500), (1130, 542), (1000, 518)), BABY_BLUE)
    for i, x in enumerate([640, 770, 900], 1):
        p.add(f'r-window-{i}', pointed_arch(x, 720, 64, 150), BUTTER_YELLOW)
    p.add('r-window-4', pointed_arch(506, 708, 56, 120), BUTTER_YELLOW)
    p.add('r-window-5', pointed_arch(1038, 708, 56, 120), BUTTER_YELLOW)
    p.add('r-drum', rect(650, 384, 300, 94), MINT)
    for i, x in enumerate([676, 744, 812, 880], 1):
        p.add(f'r-drum-arch-{i}', arch(x, 462, 44, 62), WARM_CREAM)
    p.lock('r-gold-dome', onion_dome(800, 388, 330, 214), GOLD, 'The golden Dome of the Rock.')
    p.detail([(800, 174), (800, 136)])
    tulip_row(p, [ROSE, PURPLE, SUNFLOWER, BLUSH_PINK, ORANGE])
    return p


def prayer_corner():
    p = Page()
    # The floor, seen from above, in wide boards
    p.add('r-floor', box(0, 0, W, H), PEACH)
    for y in range(110, H - 40, 130):
        p.detail([(0, y), (W, y)], inside='r-floor')
    # The prayer mat: fringes at each end, its border, the panel, the arch and a diamond
    p.add('r-fringe-top', rect(574, 66, 452, 64), WARM_CREAM)
    p.add('r-fringe-bottom', rect(574, 770, 452, 64), WARM_CREAM)
    for x in range(590, 1020, 22):
        p.detail([(x, 70), (x, 126)], inside='r-fringe-top')
        p.detail([(x, 774), (x, 830)], inside='r-fringe-bottom')
    p.add('r-mat-border', rounded(556, 118, 488, 664, 20), SUNFLOWER)
    p.add('r-mat', rounded(590, 152, 420, 596, 12), ROSE)
    p.add('r-mat-arch', pointed_arch(632, 540, 336, 350), PURPLE)
    p.add('r-mat-arch-inner', pointed_arch(686, 516, 228, 270), LAVENDER)
    p.add('r-mat-diamond', poly((800, 572), (872, 646), (800, 720), (728, 646)), BUTTER_YELLOW)
    # The lantern on the left
    p.add('r-lantern-cap', dome(300, 372, 170, 92), PURPLE)
    p.add('r-lantern-glass', rect(232, 370, 136, 214), SUNFLOWER)
    p.add('r-lantern-base', rounded(206, 576, 188, 56, 16), PURPLE)
    p.detail([(300, 280), (300, 252)])
    p.detail([(276, 252), (300, 232), (324, 252), (300, 272), (276, 252)])
    for x in (278, 322):
        p.detail([(x, 382), (x, 570)], inside='r-lantern-glass')
    # The tasbih on the right: a loop of beads, then its long bead and tassel
    cx, cy, rr = 1265, 560, 140
    n = 15
    for k in range(n):
        a = math.pi / 2 + math.radians(18) + k * math.radians(324) / (n - 1)
        bx, by = cx + rr * math.cos(a), cy + rr * math.sin(a)
        p.add(f'r-bead-{k + 1}', circle(bx, by, 25), PURPLE if k % 2 == 0 else LAVENDER)
    string = [(cx + rr * math.cos(t), cy + rr * math.sin(t)) for t in [math.radians(d) for d in range(0, 361, 6)]]
    p.detail(string, inside='r-floor')
    p.add('r-tasbih-bead', ellipse(cx, cy + rr + 36, 24, 40), SUNFLOWER)
    p.add('r-tasbih-tassel', smooth(poly((cx - 34, cy + rr + 150), (cx - 14, cy + rr + 70), (cx + 14, cy + rr + 70), (cx + 34, cy + rr + 150)), 6), ROSE)
    for dx in (-14, 0, 14):
        p.detail([(cx + dx * 0.5, cy + rr + 84), (cx + dx * 1.6, cy + rr + 140)], inside='r-tasbih-tassel')
    # A small vase of flowers, top right
    vx = 1400
    for i, (x, y, c) in enumerate([(vx - 56, 130, ROSE), (vx, 104, SUNFLOWER), (vx + 56, 134, BLUSH_PINK)], 1):
        p.add(f'r-vase-flower-{i}-leaves', tulip_leaves(x, y, 250, 0.8), LEAF_GREEN)
        p.add(f'r-vase-flower-{i}', tulip_head(x, y, 0.85), c)
    p.add('r-vase', smooth(unary_union([ellipse(vx, 300, 82, 74), rect(vx - 44, 222, 88, 40)]), 6), SKY_BLUE)
    return p


def quba():
    p = Page()
    sky_sun_clouds(p, sun=(1440, 110), clouds=((600, 140, 260), (980, 100, 230)))
    # Two palm trees, one on each side: a bending trunk, its fronds and a bunch of dates
    for i, (cx, lean) in enumerate([(130, 30), (1470, -30)], 1):
        trunk = LineString(bezier((cx + lean, 830), (cx + lean * 0.6, 650), (cx - lean * 0.4, 460), (cx - lean * 0.2, 330))).buffer(26, cap_style=2)
        p.add(f'r-palm-{i}-trunk', trunk, BROWN)
        for t in range(400, 820, 60):
            p.detail([(cx - 60, t), (cx + 60, t + 10)], inside=f'r-palm-{i}-trunk')
        tx, ty = cx - lean * 0.2, 322
        fronds = unary_union([ellipse(tx + 80 * math.cos(math.radians(a)), ty + 50 * math.sin(math.radians(a)), 100, 26, rot=a) for a in (-160, -120, -60, -20, 20, 160)])
        p.add(f'r-palm-{i}-fronds', smooth(fronds, 4), LEAF_GREEN)
        p.add(f'r-palm-{i}-dates', smooth(unary_union([circle(tx + dx, ty + 34 + dy, 19) for dx, dy in ((-22, 0), (22, 0), (0, 22), (0, -10))]), 3), ORANGE)
    # The two minarets
    for i, mx in enumerate([340, 1260], 1):
        p.add(f'r-minaret-{i}-cap', onion_dome(mx, 196, 80, 104), LAVENDER)
        p.add(f'r-minaret-{i}-top', rect(mx - 32, 194, 64, 100), WARM_CREAM)
        p.add(f'r-minaret-{i}', rect(mx - 42, 320, 84, 470), WARM_CREAM)
        p.add(f'r-minaret-{i}-balcony', rounded(mx - 62, 292, 124, 42, 12), MINT)
        p.detail([(mx, 92), (mx, 66)])
    # The masjid: small domes along the roof and a bigger one in the middle, its walls, windows and door
    for i, x in enumerate([520, 650, 950, 1080], 1):
        p.add(f'r-small-dome-{i}', dome(x, 474, 112, 62), MINT)
    p.add('r-big-dome', dome(800, 476, 270, 160), LAVENDER)
    p.add('r-masjid', rect(420, 470, 760, 330), WARM_CREAM)
    for i, x in enumerate([460, 580, 940, 1060], 1):
        p.add(f'r-window-{i}', pointed_arch(x, 650, 80, 130), SKY_BLUE)
    p.add('r-door', pointed_arch(730, 800, 140, 230), BROWN)
    p.detail([(800, 610), (800, 796)], inside='r-door')
    p.add('r-plaza', box(0, 760, W, H), PEACH)
    # Round bushes in flower on each side of the path
    for i, (cx, colours) in enumerate([(520, [ROSE, BLUSH_PINK, SUNFLOWER]), (1080, [BLUSH_PINK, SUNFLOWER, ROSE])], 1):
        p.add(f'r-bush-{i}', bush(cx, 900, 300, 200), LEAF_GREEN)
        for k, ((dx, dy), c) in enumerate(zip([(-86, -112), (8, -150), (92, -100)], colours), 1):
            blossom(p, f'r-bush-{i}-flower-{k}', cx + dx, 900 + dy, c)
    # Stepping stones leading up to the door
    for i, (x, y, rx, ry) in enumerate([(800, 786, 36, 21), (764, 826, 42, 23), (832, 866, 50, 26)], 1):
        p.add(f'r-stone-{i}', ellipse(x, y, rx, ry), GREY if i % 2 else WARM_CREAM)
    return p


def qiblatayn():
    p = Page()
    sky_sun_clouds(p, sun=(150, 115), clouds=((520, 118, 240), (1030, 116, 240)))
    # The two slender minarets, one at each end: shaft, two balconies, the upper part and a pointed cap
    for i, mx in enumerate([300, 1300], 1):
        p.add(f'r-minaret-{i}-cap', onion_dome(mx, 158, 78, 100), LAVENDER)
        p.add(f'r-minaret-{i}-top', rect(mx - 30, 156, 60, 130), WARM_CREAM)
        p.add(f'r-minaret-{i}-balcony-2', rounded(mx - 50, 146, 100, 40, 12), MINT)
        p.add(f'r-minaret-{i}', rect(mx - 40, 300, 80, 480), WARM_CREAM)
        p.add(f'r-minaret-{i}-balcony-1', rounded(mx - 60, 282, 120, 42, 12), MINT)
        p.add(f'r-minaret-{i}-window', arch(mx - 20, 520, 40, 96), SKY_BLUE)
        p.detail([(mx, 58), (mx, 34)])
    # The masjid: its two domes side by side, each on a drum with little arches
    for i, cx in enumerate([650, 950], 1):
        p.add(f'r-drum-{i}', rect(cx - 96, 392, 192, 92), MINT)
        for k, x in enumerate([cx - 74, cx - 22, cx + 30], 1):
            p.add(f'r-drum-{i}-arch-{k}', arch(x, 472, 44, 64), WARM_CREAM)
        p.add(f'r-dome-{i}', dome(cx, 396, 232, 150), LAVENDER)
        p.detail([(cx, 246), (cx, 212)])
        p.detail([(cx - 14, 222), (cx, 208), (cx + 14, 222)])
    # Its long white body, the band along its top, the arched windows and the big door
    p.add('r-masjid', rect(420, 478, 760, 312), WARM_CREAM)
    p.add('r-parapet', rect(420, 460, 760, 42), PEACH)
    for i, x in enumerate([456, 566, 954, 1064], 1):
        p.add(f'r-window-{i}', pointed_arch(x, 660, 80, 132), SKY_BLUE)
    p.add('r-door', pointed_arch(730, 790, 140, 230), BROWN)
    p.detail([(800, 600), (800, 786)], inside='r-door')
    p.add('r-plaza', box(0, 770, W, H), PEACH)
    # A band of star tiles set into the plaza, eight-point stars with little diamonds between them
    p.add('r-tile-band', rect(0, 812, W, 70), WARM_CREAM)
    for i, x in enumerate(range(70, W, 130), 1):
        p.add(f'r-star-{i}', star8(x, 847, 54, 32), ROSE if i % 2 else SKY_BLUE)
        if x + 65 < W - 20:
            p.add(f'r-diamond-{i}', poly((x + 65, 823), (x + 89, 847), (x + 65, 871), (x + 41, 847)), MINT)
    # An urn of roses and daisies at each end
    for i, cx in enumerate([128, 1472], 1):
        heads = [(cx - 50, 640), (cx + 50, 640), (cx, 590)]
        p.add(f'r-urn-{i}-stems', stems([(h, cx + (h[0] - cx) * 0.3) for h in heads], 700, [(cx - 40, 676, -34), (cx + 40, 676, 34)]), LEAF_GREEN)
        p.add(f'r-urn-{i}', smooth(unary_union([ellipse(cx, 752, 62, 48), rect(cx - 38, 760, 76, 44), rect(cx - 30, 690, 60, 40)]), 6), SKY_BLUE if i == 1 else ORANGE)
        p.add(f'r-urn-{i}-lip', rounded(cx - 52, 674, 104, 42, 14), SUNFLOWER)
        rose(p, f'r-urn-{i}-rose-1', heads[0][0], heads[0][1], 0.95, ROSE)
        rose(p, f'r-urn-{i}-rose-2', heads[1][0], heads[1][1], 0.95, BLUSH_PINK)
        daisy(p, f'r-urn-{i}-daisy', heads[2][0], heads[2][1], 0.9, WARM_CREAM if i == 1 else LAVENDER)
    return p


# ---- famous masjids of the world ----

def evening_sky(page, bands, sun, sun_r, wisps):
    """A soft sunset: bands of colour from the top down with gently wavy edges, a low sun and a few long wisps of
    cloud, each wisp (x, y, width, colour)"""
    page.add('r-sky', box(0, 0, W, H), bands[0])
    for i, (colour, top) in enumerate(bands[1:], 2):
        page.add(f'r-sky-{i}', wavy_band(top, 9, 1.5, phase=i), colour)
    page.add('r-sun', circle(sun[0], sun[1], sun_r), SUNFLOWER)
    for i, (x, y, w, colour) in enumerate(wisps, 1):
        page.add(f'r-cloud-{i}', rounded(x - w / 2, y - 23, w, 46, 23), colour)


def palm(page, name, cx, base, top, lean, s=1.0, dates=ORANGE):
    """A palm tree as at Quba: a bending ringed trunk, a crown of fronds and a bunch of dates"""
    h = base - top
    trunk = LineString(bezier((cx + lean, base), (cx + lean * 0.6, base - h * 0.36), (cx - lean * 0.4, base - h * 0.74),
                              (cx - lean * 0.2, top + 8))).buffer(24 * s, cap_style=2)
    page.add(f'{name}-trunk', trunk, BROWN)
    for t in range(int(top + 70 * s), int(base - 20), int(58 * s)):
        page.detail([(cx - 90, t), (cx + 90, t + 10)], inside=f'{name}-trunk')
    tx, ty = cx - lean * 0.2, top
    fronds = unary_union([ellipse(tx + 80 * s * math.cos(math.radians(a)), ty + 50 * s * math.sin(math.radians(a)), 100 * s, 26 * s, rot=a)
                          for a in (-160, -120, -60, -20, 20, 160)])
    page.add(f'{name}-fronds', smooth(fronds, 4), LEAF_GREEN)
    if dates:
        page.add(f'{name}-dates', smooth(unary_union([circle(tx + dx * s, ty + (34 + dy) * s, 19 * s)
                                                      for dx, dy in ((-22, 0), (22, 0), (0, 22), (0, -10))]), 3), dates)


def pencil_minaret(page, name, mx, tip, base, balconies, w=46, cap=LAVENDER, body=WARM_CREAM, balcony=MINT):
    """An Ottoman minaret: a slim shaft, balconies on little corbels, and a tall pencil-point cap"""
    cap_base = tip + 130
    page.add(f'{name}-cap', smooth(poly((mx - w / 2 - 7, cap_base + 4), (mx, tip), (mx + w / 2 + 7, cap_base + 4)), 3), cap)
    page.add(name, rect(mx - w / 2, cap_base, w, base - cap_base), body)
    for k, y in enumerate(balconies, 1):
        page.add(f'{name}-balcony-{k}', smooth(poly((mx - 40, y), (mx + 40, y), (mx + 40, y + 16), (mx + 24, y + 44),
                                                    (mx - 24, y + 44), (mx - 40, y + 16)), 4), balcony)
        page.detail([(mx - 38, y + 16), (mx + 38, y + 16)], inside=f'{name}-balcony-{k}')
    finial(page, mx, tip, 26)


def finial(page, x, top, h=30):
    """A masjid's finial: a short rod with a crescent cupped on top"""
    page.detail([(x, top), (x, top - h)])
    page.detail([(x + 13 * math.cos(math.radians(a)), top - h - 13 + 13 * math.sin(math.radians(a))) for a in range(15, 166, 15)])


def bulb_dome(cx, base, w, h):
    """A plump onion dome: it swells out past its base, rounds over and rises to a small soft point"""
    pts = bezier((cx - w * 0.4, base), (cx - w * 0.64, base - h * 0.42), (cx - w * 0.34, base - h * 0.86), (cx, base - h))
    pts += bezier((cx, base - h), (cx + w * 0.34, base - h * 0.86), (cx + w * 0.64, base - h * 0.42), (cx + w * 0.4, base))[1:]
    return Polygon(pts)


def spire(cx, base, w, h):
    """A rounded mud-brick pinnacle that rises to a point"""
    pts = bezier((cx - w / 2, base), (cx - w / 2, base - h * 0.55), (cx - w * 0.22, base - h * 0.85), (cx, base - h))
    pts += bezier((cx, base - h), (cx + w * 0.22, base - h * 0.85), (cx + w / 2, base - h * 0.55), (cx + w / 2, base))[1:]
    return smooth(Polygon(pts), 2)


def pinnacle(cx, base, w, h):
    """A mud-brick pinnacle with an ostrich egg set on its very tip"""
    return smooth(unary_union([spire(cx, base, w, h), ellipse(cx, base - h - 9, 11, 14)]), 2)


def clay_pot(page, name, cx, base, w, h, colour, lip):
    """A round clay pot with a short neck and a rolled lip, and a zigzag scratched round its shoulder"""
    body = unary_union([ellipse(cx, base - h * 0.35, w / 2, h * 0.35).intersection(box(0, 0, W, base)),
                        rect(cx - w * 0.17, base - h + 24, w * 0.34, h * 0.4)])
    page.add(name, smooth(body, 4), colour)
    page.add(f'{name}-lip', rounded(cx - w * 0.3, base - h, w * 0.6, 42, 14), lip)
    y = base - h * 0.5
    zig = [(cx - w * 0.36 + k * w * 0.09, y + (12 if k % 2 else 0)) for k in range(9)]
    page.detail(zig, inside=name)


def rock(page, name, cx, cy, w, h, colour, turn=0):
    """A boulder with a few soft facets and a crack across it, sitting on a flat-ish bottom"""
    bumps = [1.0, 0.93, 1.06, 0.97, 1.08, 0.94, 1.02, 0.96, 1.0]
    pts = [(cx + w / 2 * bumps[k] * math.cos(math.radians(180 + 22.5 * k)), cy + h * 0.55 * bumps[k] * math.sin(math.radians(180 + 22.5 * k)))
           for k in range(9)]
    g = Polygon(pts + [(cx + w / 2, cy + h * 0.45), (cx - w / 2, cy + h * 0.45)])
    crack = [(cx - w * 0.12, cy - h * 0.5), (cx - w * 0.02, cy - h * 0.2), (cx + w * 0.12, cy - h * 0.08)]
    if turn:
        g = affinity.scale(g, -1, 1, origin=(cx, cy))
        crack = [(2 * cx - x, y) for x, y in crack]
    page.add(name, smooth(g, min(w, h) * 0.12), colour)
    page.detail(crack, inside=name)


def blue_mosque():
    p = Page()
    sky_sun_clouds(p, sun=(565, 112), clouds=((1010, 118, 220),))
    # The six pencil minarets, three on each side, the far ones a little shorter
    for i, (mx, tip, balconies) in enumerate([(95, 170, (370, 540)), (235, 100, (300, 440, 580)), (370, 70, (270, 420, 570)),
                                              (1230, 70, (270, 420, 570)), (1365, 100, (300, 440, 580)), (1505, 170, (370, 540))], 1):
        pencil_minaret(p, f'r-minaret-{i}', mx, tip, 730, balconies)
    # The great dome on its drum of little windows, the four small turrets round it and the half domes cascading down
    p.add('r-dome', dome(800, 292, 380, 165), SKY_BLUE)
    finial(p, 800, 128, 30)
    p.add('r-drum', rect(628, 286, 344, 58), WARM_CREAM)
    for x in range(654, 960, 42):
        p.detail([(x, 334), (x, 312), (x + 9, 302), (x + 18, 312), (x + 18, 334)], inside='r-drum')
    for i, cx in enumerate([598, 1002], 1):
        p.add(f'r-turret-{i}', unary_union([rect(cx - 22, 296, 44, 90), dome(cx, 298, 52, 44)]), LAVENDER)
        finial(p, cx, 254, 14)
    p.add('r-half-dome-front', dome(800, 394, 300, 76), LAVENDER)
    for i, cx in enumerate([530, 1070], 1):
        p.add(f'r-half-dome-{i}', dome(cx, 402, 230, 96), LAVENDER)
    p.add('r-upper-wall', rect(440, 396, 720, 80), WARM_CREAM)
    for x in range(470, 1140, 56):
        p.detail([(x, 456), (x, 430), (x + 12, 418), (x + 24, 430), (x + 24, 456)], inside='r-upper-wall')
    for i, cx in enumerate([470, 1130], 1):
        p.add(f'r-small-dome-{i}', dome(cx, 468, 130, 72), SKY_BLUE)
    # The prayer hall with its row of arched windows
    p.add('r-masjid', rect(420, 464, 760, 270), WARM_CREAM)
    for i in range(7):
        p.add(f'r-window-{i + 1}', pointed_arch(455 + 105 * i, 640, 60, 116), SKY_BLUE)
    # The garden: the lawn, a round paved bit with a fountain basin in it, and two beds of tulips
    p.add('r-lawn', wavy_band(718, 6, 2), SOFT_GREEN)
    p.add('r-paving', ellipse(800, 836, 330, 74), PEACH)
    p.add('r-spray', onion_dome(800, 716, 70, 96), BABY_BLUE)
    p.detail(bezier((790, 712), (780, 690), (784, 660), (796, 636)), inside='r-spray')
    p.detail(bezier((810, 712), (820, 690), (816, 660), (804, 636)), inside='r-spray')
    p.add('r-basin', unary_union([ellipse(800, 790, 226, 44), rect(574, 790, 452, 52), ellipse(800, 842, 226, 44)]), LIGHT_GREY)
    p.add('r-water', ellipse(800, 790, 196, 30), TURQUOISE)
    p.add('r-bowl', unary_union([ellipse(800, 722, 64, 20), rect(784, 722, 32, 70)]), WARM_CREAM)
    for i, (cx, colours) in enumerate([(265, [ROSE, SUNFLOWER, PURPLE, BLUSH_PINK]), (1335, [ORANGE, ROSE, BLUSH_PINK, SUNFLOWER])], 1):
        p.add(f'r-bed-{i}', ellipse(cx, 858, 185, 48), BROWN)
        heads = [(cx - 108, 812, 0.85), (cx - 38, 778, 0.95), (cx + 38, 798, 0.9), (cx + 110, 822, 0.82)]
        p.add(f'r-bed-{i}-leaves', unary_union([tulip_leaves(x, y, 868, s) for x, y, s in heads]), LEAF_GREEN)
        for k, ((x, y, s), c) in enumerate(zip(heads, colours), 1):
            p.add(f'r-bed-{i}-tulip-{k}', tulip_head(x, y, s), c)
    return p


def djenne():
    p = Page()
    sky_sun_clouds(p, sun=(1450, 112), clouds=((190, 150, 230), (590, 130, 200), (1015, 120, 200)))
    # The long mud wall in one piece, its top edge gently uneven as hand-smoothed mud is
    def top(x):
        return 446 + 9 * math.sin(x / 97) + 6 * math.sin(x / 41 + 1)
    wall = Polygon([(150, 716)] + [(x, top(x)) for x in range(150, 1451, 10)] + [(1450, 716)])
    p.add('r-wall', smooth(wall, 6), PEACH)
    for x in range(200, 1440, 110):
        p.detail([(x, 600), (x + 20, 600)], inside='r-wall')
    # A few thick buttresses standing out from it, rising only a little above its top, each with a rounded cap
    for i, x in enumerate([240, 580, 1020, 1360], 1):
        t = top(x) - 6
        p.add(f'r-buttress-{i}', smooth(rect(x - 54, t, 108, 716 - t), 4), PEACH)
        p.add(f'r-buttress-{i}-cap', dome(x, t + 6, 84, 40), SAND)
        p.detail([(x - 12, 560), (x + 12, 560)], inside=f'r-buttress-{i}')
    # The three tall towers of the front, each topped with pinnacles and an ostrich egg on every point
    for i, (cx, half, topy, sw, sh, mw, mh) in enumerate([(400, 70, 330, 44, 74, 54, 104), (800, 112, 236, 52, 92, 64, 128),
                                                          (1200, 70, 330, 44, 74, 54, 104)], 1):
        pins = [(cx - half + sw / 2, sw, sh), (cx + half - sw / 2, sw, sh), (cx, mw, mh)]
        for k, (x, w, h) in enumerate(pins, 1):
            p.add(f'r-tower-{i}-pinnacle-{k}', pinnacle(x, topy + 14, w, h), SAND)
            p.detail([(x - 9, topy + 14 - h + 1), (x + 9, topy + 14 - h + 1)], inside=f'r-tower-{i}-pinnacle-{k}')
        p.add(f'r-tower-{i}', smooth(poly((cx - half - 14, 716), (cx + half + 14, 716), (cx + half, topy), (cx - half, topy)), 6), ORANGE)
        # Its ribs, and the rows of toron beams sticking out of it
        for dx in (-half / 3, half / 3):
            p.detail([(cx + dx * 1.1, 712), (cx + dx, topy + 40)], inside=f'r-tower-{i}')
        for y in range(topy + 70, 680, 78):
            for dx in [-half * 0.68, 0, half * 0.68]:
                p.detail([(cx + dx - 12, y), (cx + dx + 12, y)], inside=f'r-tower-{i}')
            p.detail([(cx - half - 34, y), (cx - half - 4, y)])
            p.detail([(cx + half + 4, y), (cx + half + 34, y)])
    p.add('r-door', arch(756, 716, 88, 132), CHOCOLATE)
    # The raised platform it stands on, and the sandy market square
    p.add('r-platform', rounded(70, 700, 1460, 56, 12), SAND)
    p.add('r-square', box(0, 742, W, H), BUTTER_YELLOW)
    # A woven mat with pots set out for market on the left, and a pair of water jars on the right
    p.add('r-mat', smooth(poly((340, 812), (720, 812), (750, 884), (310, 884)), 6), CORAL)
    for x in range(380, 720, 48):
        p.detail([(x, 816), (x - 10, 880)], inside='r-mat')
    p.add('r-mat-2', smooth(poly((980, 830), (1270, 830), (1290, 890), (960, 890)), 6), LAVENDER)
    for y in (850, 870):
        p.detail([(960, y), (1290, y)], inside='r-mat-2')
    clay_pot(p, 'r-pot-1', 440, 850, 130, 150, BROWN, ORANGE)
    clay_pot(p, 'r-pot-2', 590, 856, 104, 122, ORANGE, BROWN)
    clay_pot(p, 'r-pot-3', 1060, 868, 120, 150, BROWN, SAND)
    clay_pot(p, 'r-pot-4', 1185, 872, 96, 116, CORAL, BROWN)
    # A palm at each end
    palm(p, 'r-palm-1', 95, 850, 330, 34)
    palm(p, 'r-palm-2', 1505, 850, 330, -34)
    return p


def sheikh_zayed():
    p = Page()
    evening_sky(p, [LAVENDER, (BLUSH_PINK, 220), (PEACH, 390), (BUTTER_YELLOW, 520)], (1105, 218), 48,
                [(530, 168, 230, BLUSH_PINK), (1040, 86, 210, BLUSH_PINK)])
    # The two far minarets, behind the halls
    for i, mx in enumerate([380, 1220], 1):
        p.add(f'r-far-minaret-{i}-cap', bulb_dome(mx, 222, 52, 60), SUNFLOWER)
        p.add(f'r-far-minaret-{i}-top', rect(mx - 21, 218, 42, 52), WARM_CREAM)
        p.add(f'r-far-minaret-{i}', rect(mx - 28, 296, 56, 200), WARM_CREAM)
        p.add(f'r-far-minaret-{i}-balcony', rounded(mx - 38, 264, 76, 40, 12), BUTTER_YELLOW)
        finial(p, mx, 162, 16)
    # The white domes: the great one in the middle on its drum, two middle ones and two small ones
    for i, cx in enumerate([598, 1002], 1):
        p.add(f'r-mid-dome-{i}', bulb_dome(cx, 412, 160, 118), WARM_CREAM)
        finial(p, cx, 294, 18)
        p.add(f'r-mid-drum-{i}', rect(cx - 66, 404, 132, 50), LIGHT_GREY)
    p.add('r-drum', rect(668, 322, 264, 130), LIGHT_GREY)
    for x in range(690, 920, 44):
        p.detail([(x, 382), (x, 352), (x + 11, 340), (x + 22, 352), (x + 22, 382)], inside='r-drum')
    p.add('r-dome', bulb_dome(800, 330, 300, 208), WARM_CREAM)
    finial(p, 800, 122, 30)
    for i, cx in enumerate([455, 1145], 1):
        p.add(f'r-small-dome-{i}', bulb_dome(cx, 456, 106, 76), WARM_CREAM)
        finial(p, cx, 380, 14)
    # The long colonnade of arches, golden in the evening light
    p.add('r-parapet', rect(270, 446, 1060, 50), LIGHT_GREY)
    p.add('r-colonnade', rect(270, 490, 1060, 216), WARM_CREAM)
    for i in range(9):
        p.add(f'r-arch-{i + 1}', pointed_arch(316 + 112 * i, 690, 72, 156), BUTTER_YELLOW)
    # The two near minarets at the front corners, each with two balconies and a golden top
    for i, mx in enumerate([200, 1400], 1):
        p.add(f'r-minaret-{i}-cap', bulb_dome(mx, 128, 62, 70), SUNFLOWER)
        p.add(f'r-minaret-{i}-top', rect(mx - 25, 124, 50, 66), WARM_CREAM)
        p.add(f'r-minaret-{i}-upper', rect(mx - 31, 210, 62, 150), WARM_CREAM)
        p.add(f'r-minaret-{i}-balcony-2', rounded(mx - 44, 182, 88, 42, 12), BUTTER_YELLOW)
        p.add(f'r-minaret-{i}', rect(mx - 40, 380, 80, 330), WARM_CREAM)
        p.add(f'r-minaret-{i}-balcony-1', rounded(mx - 54, 352, 108, 42, 12), BUTTER_YELLOW)
        finial(p, mx, 58, 18)
        for y in (250, 450, 560):
            p.detail([(mx - 10, y + 60), (mx - 10, y + 20), (mx, y + 8), (mx + 10, y + 20), (mx + 10, y + 60)], inside=f'r-minaret-{i}' if y > 300 else f'r-minaret-{i}-upper')
    # The long reflecting pool in front, between its stone edges
    p.add('r-terrace', rect(0, 700, W, 42), LIGHT_GREY)
    p.add('r-pool', rect(0, 742, W, 100), TURQUOISE)
    for x, y in ((360, 770), (520, 808), (760, 778), (1000, 810), (1160, 772), (1290, 808)):
        p.detail([(x, y), (x + 70, y)], inside='r-pool')
    p.add('r-deck', box(0, 842, W, H), SAND)
    for x in range(300, 1400, 200):
        p.detail([(x, 846), (x, 900)], inside='r-deck')
    # Palms in big square planters at each end of the pool
    for i, (cx, lean) in enumerate([(92, 22), (1508, -22)], 1):
        palm(p, f'r-palm-{i}', cx, 800, 520, lean, s=0.85)
        p.add(f'r-planter-{i}', smooth(poly((cx - 68, 790), (cx + 68, 790), (cx + 56, 900), (cx - 56, 900)), 4), LAVENDER)
        p.add(f'r-planter-{i}-rim', rounded(cx - 82, 772, 164, 42, 10), WARM_CREAM)
    return p


def lily_pad(cx, cy, rx, ry, notch=1):
    """A round lily pad lying on the water, with its little notch"""
    pad = ellipse(cx, cy, rx, ry)
    cut = poly((cx, cy), (cx + notch * rx * 1.2, cy - ry * 0.55), (cx + notch * rx * 1.2, cy + ry * 0.15))
    return pad.difference(cut)


def petal(cx, base, angle, length, width):
    """One pointed petal standing up from (cx, base), leaning `angle` degrees"""
    pts = bezier((0, 0), (-width, -length * 0.3), (-width * 0.55, -length * 0.8), (0, -length))
    pts += bezier((0, -length), (width * 0.55, -length * 0.8), (width, -length * 0.3), (0, 0))[1:]
    return affinity.translate(affinity.rotate(Polygon(pts), angle, origin=(0, 0)), cx, base)


def water_lily(page, name, cx, base, colour, s=1.0):
    """A water lily standing up off its pad: a fan of pointed petals, the middle one in front"""
    order = [(-58, 40), (58, 40), (-29, 52), (29, 52), (0, 60)]   # back to front
    petals = [petal(cx, base, a, l * s, 21 * s) for a, l in order]
    page.add(name, smooth(unary_union(petals), 1), colour)
    for k, pt in enumerate(petals[:-1]):
        front = unary_union(petals[k + 1:])
        edge = pt.boundary.difference(front)
        for g in getattr(edge, 'geoms', [edge]):
            if g.length > 12:
                page.detail(list(g.coords), inside=name)


def putra():
    p = Page()
    sky_sun_clouds(p, sun=(150, 118), clouds=((420, 150, 220), (975, 110, 200), (1460, 190, 200)))
    # Leafy trees along the far bank
    for i, (cx, r) in enumerate([(95, 120), (1490, 110)], 1):
        p.add(f'r-tree-{i}-trunk', rect(cx - 22, 600, 44, 110), BROWN)
        crown = unary_union([circle(cx - r * 0.5, 590, r * 0.6), circle(cx, 520, r * 0.75), circle(cx + r * 0.5, 590, r * 0.6)])
        p.add(f'r-tree-{i}', smooth(crown, 4), LEAF_GREEN)
    # The great rose-pink dome on its drum of arched windows, with the pattern that runs round it
    p.add('r-drum', rect(540, 388, 320, 86), WARM_CREAM)
    for i, x in enumerate([566, 642, 714, 790], 1):
        p.add(f'r-drum-window-{i}', arch(x, 462, 44, 58), SKY_BLUE)
    p.add('r-dome', bulb_dome(700, 398, 390, 262), ROSE)
    for k in range(-2, 3):
        p.detail(bezier((700 + k * 62, 392), (700 + k * 84, 300), (700 + k * 46, 200), (700, 140)), inside='r-dome')
    finial(p, 700, 136, 32)
    # The small domes and the long pink hall with its arches
    for i, cx in enumerate([420, 980], 1):
        p.add(f'r-small-dome-{i}', bulb_dome(cx, 474, 132, 90), BLUSH_PINK)
        finial(p, cx, 384, 16)
    p.add('r-parapet', rect(230, 458, 1056, 46), WARM_CREAM)
    p.add('r-hall', rect(230, 500, 1056, 200), BLUSH_PINK)
    for i in range(8):
        p.add(f'r-arch-{i + 1}', pointed_arch(262 + 108 * i, 680, 70, 140), WARM_CREAM)
    # The tall square minaret in its tiers, each with a balcony, and a little dome on top
    mx = 1228
    p.add('r-minaret-cap', bulb_dome(mx, 114, 60, 56), ROSE)
    finial(p, mx, 58, 20)
    p.add('r-minaret-lantern', rect(mx - 23, 110, 46, 58), WARM_CREAM)
    p.add('r-minaret-tier-3', rect(mx - 34, 190, 68, 96), BLUSH_PINK)
    p.add('r-minaret-balcony-3', rounded(mx - 50, 160, 100, 40, 10), WARM_CREAM)
    p.add('r-minaret-tier-2', rect(mx - 45, 306, 90, 148), BLUSH_PINK)
    p.add('r-minaret-balcony-2', rounded(mx - 64, 276, 128, 42, 10), WARM_CREAM)
    p.add('r-minaret', rect(mx - 58, 470, 116, 230), BLUSH_PINK)
    p.add('r-minaret-balcony-1', rounded(mx - 78, 440, 156, 44, 10), WARM_CREAM)
    for name, y0, y1 in (('r-minaret-tier-3', 212, 276), ('r-minaret-tier-2', 330, 430), ('r-minaret', 500, 640)):
        hw = 11 if name.endswith('3') else 14
        p.detail([(mx - hw, y1), (mx - hw, y0 + hw), (mx, y0), (mx + hw, y0 + hw), (mx + hw, y1)], inside=name)
    # The lake: its stone edge, the water, lily pads in flower and a little boat
    p.add('r-bank', rect(0, 696, W, 46), LIGHT_GREY)
    for x in range(80, W, 160):
        p.detail([(x, 700), (x, 740)], inside='r-bank')
    p.add('r-lake', box(0, 742, W, H), SKY_BLUE)
    for x, y in ((300, 772), (660, 770), (720, 860), (1200, 778), (1260, 860), (40, 776)):
        p.detail([(x, y), (x + 80, y)], inside='r-lake')
    for i, (x, y, rx, ry, n) in enumerate([(150, 842, 90, 30, 1), (390, 874, 74, 24, -1), (1440, 856, 92, 30, -1), (560, 826, 60, 22, 1)], 1):
        p.add(f'r-lily-pad-{i}', lily_pad(x, y, rx, ry, n), LEAF_GREEN)
    water_lily(p, 'r-lily-1', 168, 848, BUBBLEGUM, 1.3)
    water_lily(p, 'r-lily-2', 1420, 862, BLUSH_PINK, 1.2)
    p.add('r-boat-roof', smooth(poly((898, 734), (1102, 734), (1086, 694), (914, 694)), 8), SUNFLOWER)
    for x in (930, 1070):
        p.detail([(x, 736), (x, 790)])
    hull = [(840, 768), (900, 790), (1100, 790), (1160, 768)] + bezier((1160, 768), (1130, 852), (870, 852), (840, 768))[1:-1]
    p.add('r-boat', smooth(Polygon(hull), 4), CORAL)
    p.detail([(880, 806), (1120, 806)], inside='r-boat')
    return p


def wave_top(x, top, amp, period, off):
    return top - amp * abs(math.sin(math.pi * (x + off) / period)) ** 0.7


def hassan_ii():
    p = Page()
    evening_sky(p, [LAVENDER, (BLUSH_PINK, 200), (PEACH, 370), (BUTTER_YELLOW, 510)], (1390, 600), 74,
                [(880, 120, 280, BLUSH_PINK), (1330, 270, 230, PEACH), (170, 290, 200, PEACH)])
    p.add('r-sea', box(0, 640, W, H), SKY_BLUE)
    for x, y in ((1480, 690), (1250, 676)):
        p.detail([(x, y), (x + 60, y)], inside='r-sea')
    # The prayer hall on the edge of the sea: its green-tiled roofs over a wall of arches
    p.add('r-roof-top', poly((740, 492), (1000, 492), (962, 436), (778, 436)), FOREST)
    p.add('r-roof', poly((470, 546), (1230, 546), (1188, 488), (512, 488)), LEAF_GREEN)
    for x in range(800, 950, 30):
        p.detail([(x, 440), (x - (x - 870) * 0.15, 490)], inside='r-roof-top')
    for x in range(540, 1180, 34):
        p.detail([(x, 492), (x - (x - 850) * 0.06, 544)], inside='r-roof')
    p.add('r-hall', rect(470, 542, 760, 118), WARM_CREAM)
    for i in range(6):
        p.add(f'r-arch-{i + 1}', pointed_arch(540 + 110 * i, 650, 70, 92), TEAL)
    # The long gallery on the left
    p.add('r-gallery-roof', poly((40, 592), (330, 592), (312, 546), (58, 546)), LEAF_GREEN)
    p.add('r-gallery', rect(40, 588, 300, 74), WARM_CREAM)
    for i, x in enumerate([66, 152, 238], 1):
        p.add(f'r-gallery-arch-{i}', pointed_arch(x, 656, 56, 58), TEAL)
    # The very tall square minaret: its lantern and green cap, the crenellated top, and its bands of zellige tiles
    mx = 410
    p.add('r-lantern-roof', unary_union([poly((mx - 46, 122), (mx + 46, 122), (mx + 22, 88), (mx - 22, 88)), bulb_dome(mx, 92, 46, 46)]), FOREST)
    p.detail([(mx, 46), (mx, 14)])
    p.detail([(mx + 8 * math.cos(math.radians(a)), 30 + 8 * math.sin(math.radians(a))) for a in range(0, 361, 30)])
    p.add('r-lantern', rect(mx - 38, 118, 76, 86), SAND)
    p.detail([(mx - 11, 194), (mx - 11, 150), (mx, 138), (mx + 11, 150), (mx + 11, 194)], inside='r-lantern')
    crown = unary_union([rect(mx - 84, 214, 168, 36)] + [rect(x, 194, 26, 26) for x in (mx - 84, mx - 37, mx + 11, mx + 58)])
    p.add('r-crown', crown, WARM_CREAM)
    p.add('r-minaret', rect(mx - 74, 246, 148, 418), SAND)
    p.add('r-zellige-1', rect(mx - 74, 260, 148, 60), TEAL)
    p.add('r-panel', pointed_arch(mx - 52, 540, 104, 202), MINT)
    p.add('r-zellige-2', rect(mx - 74, 558, 148, 48), TEAL)
    # The zellige patterns: diamonds in the top band, a lattice in the tall panel and a zigzag in the lower band
    for k in range(4):
        x = mx - 58 + k * 30
        p.detail([(x, 290), (x + 15, 270), (x + 30, 290), (x + 15, 310), (x, 290)], inside='r-zellige-1')
    for k in range(-6, 7):
        p.detail([(mx + k * 28 - 120, 560), (mx + k * 28 + 120, 320)], inside='r-panel')
        p.detail([(mx + k * 28 + 120, 560), (mx + k * 28 - 120, 320)], inside='r-panel')
    p.detail([(mx - 74 + k * 21, 571 + (22 if k % 2 else 0)) for k in range(9)], inside='r-zellige-2')
    # The terrace it all stands on, and the rocks at its end where the waves break
    p.add('r-terrace', rect(0, 656, 1250, 58), LIGHT_GREY)
    for x in range(90, 1250, 120):
        p.detail([(x, 660), (x, 712)], inside='r-terrace')
    for i, (x, y, w, h, c) in enumerate([(1300, 704, 160, 120, GREY), (1205, 748, 140, 84, BROWN), (1400, 748, 130, 76, LIGHT_GREY)], 1):
        rock(p, f'r-rock-{i}', x, y, w, h, c, i % 2)
    # Waves rolling in, each crest drawn over with a curl
    for i, (top, amp, period, colour) in enumerate([(772, 34, 200, TURQUOISE), (846, 30, 230, NAVY)], 1):
        off = 60 if i == 2 else 0
        pts = [(x, wave_top(x, top, amp, period, off)) for x in range(0, W + 1, 8)]
        p.add(f'r-wave-{i}', Polygon([(0, H)] + pts + [(W, H)]), colour)
        for k in range(-1, W // period + 2):
            cx = k * period + period / 2 - off
            p.detail([(x, wave_top(x, top, amp, period, off) + 15) for x in range(int(cx - period * 0.28), int(cx + period * 0.1), 6)], inside=f'r-wave-{i}')
    # Rocks in the near water on each side
    rock(p, 'r-rock-4', 110, 856, 250, 150, GREY)
    rock(p, 'r-rock-5', 285, 884, 160, 84, BROWN, 1)
    rock(p, 'r-rock-6', 1490, 852, 240, 160, GREY, 1)
    return p


# The prayer corner moved to the patterns book as "My prayer mat"; its drawing stays here for reference
PAGES = {'kaaba': kaaba, 'madinah': madinah, 'al-aqsa': al_aqsa, 'quba': quba, 'qiblatayn': qiblatayn,
         'blue-mosque': blue_mosque, 'djenne': djenne, 'sheikh-zayed': sheikh_zayed, 'putra': putra, 'hassan-ii': hassan_ii}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        if sys.argv[1:] and name not in sys.argv[1:]:
            continue
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
