# The Madinah page of Holy places, drawn by draw.py. Every region id of the first drawing is kept, so a child's saved
# colours still land on the same things; the wall pillars and their caps are now the courtyard's big umbrellas
# (r-pillar-N the column, r-pillar-cap-N the canopy). The middle pillar, r-pillar-3, has gone, to leave the gate clear.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403

GREEN_DOME = '#6FAF5B'
SAND, LIGHT_GREY, TURQUOISE, CORAL, FOREST = '#E3C9A0', '#D3D0CA', '#7FD3D0', '#F28C7A', '#3E8E4F'
TEAL, LILAC, APRICOT, TAN = '#3FAFA6', '#BBA5E3', '#F5B47E', '#C99B6B'
PAGE = box(0, 0, W, H)


def madinah():
    p = Page()
    p.add('r-sky', PAGE, BABY_BLUE)
    sunshine(p, 112, 112)
    p.add('r-cloud-1', soft_cloud(262, 268, 196), WARM_CREAM)
    p.add('r-cloud-2', soft_cloud(1184, 164, 270, -1), WARM_CREAM)
    p.add('r-cloud-3', soft_cloud(1540, 150, 210), WARM_CREAM)

    # ---- behind the roof: a far minaret, the tall one, two small domes and the Green Dome ----
    cx = 1392
    p.add('r-minaret-2-cap', smooth(full_dome(cx, 152, 54, 56), 2), MINT)
    p.add('r-minaret-2', unary_union([rect(cx - 21, 148, 42, 60), rect(cx - 25, 190, 50, 90), rect(cx - 30, 290, 60, 140)]), WARM_CREAM)
    p.add('r-minaret-2-balconies', unary_union([smooth(poly((cx - 38, 190), (cx + 38, 190), (cx + 27, 230), (cx - 27, 230)), 3), smooth(poly((cx - 46, 282), (cx + 46, 282), (cx + 32, 326), (cx - 32, 326)), 3)]), LAVENDER)
    finial(p, cx, 95, .8)
    cx = 456
    p.add('r-minaret-cap', smooth(full_dome(cx, 98, 72, 58), 2), TURQUOISE)
    finial(p, cx, 38, .72)
    p.add('r-minaret-top', rect(cx - 29, 96, 58, 66), WARM_CREAM)
    for dx in (-12, 12): p.detail([(cx + dx, 146), (cx + dx, 120), (cx + dx, 112)], inside='r-minaret-top')
    p.add('r-minaret-upper', rect(cx - 36, 176, 72, 96), WARM_CREAM)
    p.add('r-minaret-shaft', rect(cx - 46, 288, 92, 150), WARM_CREAM)
    p.add('r-minaret-balcony-2', smooth(poly((cx - 54, 146), (cx + 54, 146), (cx + 54, 162), (cx + 38, 192), (cx - 38, 192), (cx - 54, 162)), 4), LAVENDER)
    p.add('r-minaret-balcony-1', smooth(poly((cx - 68, 252), (cx + 68, 252), (cx + 68, 272), (cx + 48, 304), (cx - 48, 304), (cx - 68, 272)), 4), LAVENDER)
    p.detail([(cx - 54, 165), (cx + 54, 165)], inside='r-minaret-balcony-2'); p.detail([(cx - 68, 274), (cx + 68, 274)], inside='r-minaret-balcony-1')
    for k in range(-2, 3): p.detail([(cx + k * 24, 256), (cx + k * 24, 272)], inside='r-minaret-balcony-1')
    for dx in (-18, 0, 18): p.detail([(cx + dx - 8, 236), (cx + dx - 8, 218), (cx + dx, 208), (cx + dx + 8, 218), (cx + dx + 8, 236)] if dx else [(cx - 6, 242), (cx - 6, 214), (cx, 206), (cx + 6, 214), (cx + 6, 242)], inside='r-minaret-upper') if dx == 0 else None
    p.add('r-minaret-window', Polygon([(cx - 21 + x, 372 - y) for x, y in curve_arch(42, 56)]).buffer(0), SKY_BLUE)
    for i, (dx, w, h) in enumerate([(228, 132, 78), (1172, 132, 78)], 1):
        p.add(f'r-roof-dome-{i}', smooth(full_dome(dx, 402, w, h), 2), MINT)
        seams(p, f'r-roof-dome-{i}', dx, 402, w, h, (-.5, .5)); finial(p, dx, 402 - h * 1.04, .8)
    cx = 800
    p.add('r-drum', rounded(cx - 150, 296, 300, 130, 6), WARM_CREAM)
    p.detail([(cx - 146, 312), (cx + 146, 312)], inside='r-drum')
    for i, x in enumerate([-128, -60, 8, 76], 1):
        p.add(f'r-drum-arch-{i}', Polygon([(cx + x + a, 374 - b) for a, b in curve_arch(52, 52)]).buffer(0), '#8CC0EA')
    p.lock('r-green-dome', smooth(full_dome(cx, 300, 320, 226), 2), GREEN_DOME, 'This is the Green Dome of Masjid an-Nabawi.')
    seams(p, 'r-green-dome', cx, 300, 320, 226, (-.78, -.4, 0, .4, .78))
    finial(p, cx, 300 - 226 * 1.04, 1.0)

    # ---- the masjid's front: crown-topped parapet, seven tall striped arches ----
    x0, x1 = 128, 1472
    p.add('r-masjid', rect(x0, 420, x1 - x0, 250), WARM_CREAM)
    crown = [(x0, 446)]
    pitch = (x1 - x0) / 32
    for k in range(32):
        a = x0 + k * pitch
        crown += [(a, 400), (a + pitch * .16, 400)] + bezier((a + pitch * .16, 400), (a + pitch * .10, 386), (a + pitch * .44, 384), (a + pitch * .5, 372), 8) + bezier((a + pitch * .5, 372), (a + pitch * .56, 384), (a + pitch * .90, 386), (a + pitch * .84, 400), 8)[1:]
    crown += [(x1, 400), (x1, 446)]
    p.add('r-parapet', Polygon(crown).buffer(0), PEACH)
    p.detail([(x0, 414), (x1, 414)], inside='r-parapet')
    for i, c in enumerate([240, 427, 1173, 1360, 613, 987], 1):
        w, h, foot = 104, 142, 622
        p.add(f'r-window-{i}', Polygon([(c - w / 2 + a, foot - b) for a, b in curve_arch(w, h)]).buffer(0), SKY_BLUE)
        inner, outer = curve_arch(w, h, 10), curve_arch(w + 40, h + 24, 10)
        p.detail([(c - w / 2 - 20 + a, foot - b) for a, b in outer], inside='r-masjid')
        for k in range(2, len(inner) - 2, 2):
            (a, b), (e, f) = inner[k], outer[k]
            if k != len(inner) // 2: p.detail([(c - w / 2 + a, foot - b), (c - w / 2 - 20 + e, foot - f)], inside='r-masjid')
    # the stone foot of the building
    p.add('r-wall', rect(x0, 622, x1 - x0, 130), SAND)
    for j, y in enumerate((664, 706)): p.detail([(x0, y), (x1, y)], inside='r-wall')
    for j, (a, b) in enumerate(((622, 664), (664, 706), (706, 752))):
        for x in range(x0 + (0 if j % 2 else 56), x1, 112): p.detail([(x, a), (x, b)], inside='r-wall')
    p.add('r-gate-arch', Polygon([(800 - 112 + a, 720 - b) for a, b in curve_arch(224, 300)]).buffer(0), MINT)
    p.add('r-gate', Polygon([(800 - 78 + a, 720 - b) for a, b in curve_arch(156, 262)]).buffer(0), TAN)
    p.detail([(800, 720), (800, 460)], inside='r-gate')
    for sg in (-1, 1): [p.detail([(800 + sg * 20, b), (800 + sg * 20, a), (800 + sg * 56, a), (800 + sg * 56, b), (800 + sg * 20, b)], inside='r-gate') for a, b in ((560, 618), (640, 698))]
    palm(p, 'r-palm-1', 64, 420, 760, .92, 1); palm(p, 'r-palm-2', 1536, 420, 760, .92, -1)

    # ---- the courtyard and its marble pattern ----
    p.add('r-ground', box(0, 744, W, H), BUTTER_YELLOW)
    vx, vy = 800, 470
    def gx(k, y): return vx + k * (y - vy) * .62
    p.add('r-path', Polygon([(gx(-1.02, 744), 744), (gx(1.02, 744), 744), (gx(1.02, H), H), (gx(-1.02, H), H)]), BLUSH_PINK)
    for y0, y1, yc in ((744, 806, 786), (806, 900, 850)):
        if y0 > 744: p.detail([(gx(-1.02, y0), y0), (gx(1.02, y0), y0)], inside='r-path')
        for q in ((.62, .30) if y0 > 744 else ()): p.detail([(gx(-q, yc), yc), (vx, yc - (yc - y0) * q * 1.25), (gx(q, yc), yc), (vx, yc + (y1 - yc) * q * 1.2), (gx(-q, yc), yc)], inside='r-path')
    for k in (-4.2, -2.6, 2.6, 4.2): p.detail([(gx(k, 744), 744), (gx(k, H), H)], inside='r-ground')
    p.detail([(0, 806), (gx(-1.02, 806), 806)], inside='r-ground'); p.detail([(gx(1.02, 806), 806), (W, 806)], inside='r-ground')

    p.add('r-gate-step', smooth(poly((672, 720), (928, 720), (952, 766), (648, 766)), 4), LIGHT_GREY)

    # ---- the big umbrellas that shade it, two on each side ----
    for i, c in ((1, 104), (2, 384), (4, 1216), (5, 1496)):
        p.add(f'r-pillar-{i}', unary_union([rect(c - 21, 640, 42, 140), smooth(poly((c - 34, 756), (c + 34, 756), (c + 40, 792), (c - 40, 792)), 3)]), WHITE)
        p.detail([(c - 40, 757), (c + 40, 757)], inside=f'r-pillar-{i}'); p.detail([(c - 21, 690), (c + 21, 690)], inside=f'r-pillar-{i}')
        hw, tip, edge = 136, 548, 640
        top = bezier((c, tip), (c + 34, tip + 16), (c + 104, tip + 44), (c + hw, edge))
        sc = []
        n = 6
        for k in range(n):
            a, b = c + hw - k * 2 * hw / n, c + hw - (k + 1) * 2 * hw / n
            sc += bezier((a, edge + 6), (a - 6, edge + 32), (b + 6, edge + 32), (b, edge + 6), 8)
        canopy = Polygon(top + sc + [(2 * c - x, y) for x, y in reversed(top)][:-1]).buffer(0)
        p.add(f'r-pillar-cap-{i}', smooth(canopy, 2), LAVENDER if i in (1, 5) else LILAC)
        for k in range(1, n):
            x = c - hw + k * 2 * hw / n; t = (x - c) / hw
            p.detail(bezier((c, tip + 4), (c + t * 34, tip + 20), (c + t * 104, tip + 48), (x, edge + 6)), inside=f'r-pillar-cap-{i}')
        p.detail([(c, tip), (c, tip - 14)])

    # ---- roses beside the path ----
    for i, c in enumerate([612, 988], 1):
        heads = [(c - 48, 792, .92), (c + 48, 792, .92), (c, 752, 1.04)]
        parts = [LineString(bezier((c + (x - c) * .2, 892), (c + (x - c) * .3, 850), (x, 850), (x, y))).buffer(6, cap_style=1) for x, y, _ in heads]
        mids = []
        for q in ((c - 14, 868, c - 88, 838, 17), (c + 14, 868, c + 88, 838, 17), (c - 8, 880, c - 62, 888, 13), (c + 8, 880, c + 62, 888, 13)):
            sh, mid = leaf_shape(*q); parts.append(sh); mids.append(mid)
        p.add(f'r-roses-{i}-leaves', smooth(unary_union(parts), 1.5), LEAF_GREEN)
        for m in mids: p.detail(m, inside=f'r-roses-{i}-leaves')
        for k, ((x, y, s), col) in enumerate(zip(heads, [ROSE, BLUSH_PINK, CORAL] if i == 1 else [BLUSH_PINK, ROSE, SUNFLOWER]), 1):
            big_rose(p, f'r-roses-{i}-rose-{k}', x, y, s, col)

    # ---- two big painted pots ----
    for i, (c, pot, band) in enumerate([(244, SKY_BLUE, SUNFLOWER), (1356, TEAL, CORAL)], 1):
        rim = 772
        if i == 2:
            puffs = [circle(c + x, rim + y, r) for x, y, r in ((-62, -34, 46), (62, -34, 46), (-34, -88, 46), (36, -90, 46), (0, -52, 56), (0, -122, 38))]
            p.add('r-pot-2-shrub', smooth(unary_union(puffs + [rect(c - 60, rim - 30, 120, 50)]), 5), LEAF_GREEN)
            for x, y in ((-66, -40), (-28, -92), (34, -98), (62, -36), (0, -48)):
                p.detail([(c + x + 11 * math.cos(math.radians(a)), rim + y + 9 * math.sin(math.radians(a))) for a in range(200, 341, 14)], inside='r-pot-2-shrub')
        else:
            for k, (ang, ln, wd) in enumerate([(-64, 124, 30), (64, 124, 30), (-33, 150, 32), (33, 150, 32), (0, 164, 34)], 1):
                t = math.radians(ang); sh, mid = leaf_shape(c + 14 * math.sin(t), rim + 16, c + ln * math.sin(t), rim + 10 - ln * math.cos(t), wd)
                p.add(f'r-pot-1-leaf-{k}', sh, LEAF_GREEN if k in (1, 2, 5) else SOFT_GREEN); p.detail(mid, inside=f'r-pot-1-leaf-{k}')
        side = bezier((c + 92, rim + 34), (c + 104, rim + 70), (c + 84, 868), (c + 56, 890))
        p.add(f'r-pot-{i}', Polygon(side + [(2 * c - x, y) for x, y in reversed(side)]).buffer(0), pot)
        p.add(f'r-pot-{i}-band', Polygon([(c - 130, 812), (c + 130, 812), (c + 130, 856), (c - 130, 856)]).intersection(Polygon(side + [(2 * c - x, y) for x, y in reversed(side)]).buffer(0)), band)
        p.detail([(c - 98 + k * 14, 822 if k % 2 else 846) for k in range(15)], inside=f'r-pot-{i}-band')
        p.add(f'r-pot-{i}-rim', rounded(c - 108, rim, 216, 42, 14), pot if i == 1 else band)
    return p
