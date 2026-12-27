# The Blue Mosque: cascading domes, six pencil minarets, a fountain and tulip beds. Drawn by draw.py.
# Every region id of the first drawing is kept, so a child's saved colours still land on the same things.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403


def blue_mosque():
    p = Page(); p.add('r-sky', PAGE, BABY_BLUE); sunshine(p, 462, 92, 40); p.add('r-cloud-1', soft_cloud(1100, 156, 210, -1), WARM_CREAM)
    birds(p, ((156, 76, 1), (286, 112, .8), (1430, 70, .9)))
    for i, (cx, top) in enumerate([(84, 196), (208, 112), (334, 60), (1266, 60), (1392, 112), (1516, 196)], 1):
        n = f'r-minaret-{i}'; cone = top + 116
        p.add(f'{n}-cap', smooth(Polygon([(cx, top)] + [(cx + 25, cone - 10), (cx + 30, cone), (cx + 22, cone + 8), (cx - 22, cone + 8), (cx - 30, cone), (cx - 25, cone - 10)]), 1.5), LAVENDER); finial(p, cx, top + 2, .72)
        p.add(n, unary_union([rect(cx - 21, cone + 2, 42, 760 - cone), rect(cx - 27, 640, 54, 122)]), WARM_CREAM)
        ys = [cone + 96, cone + 250] if i in (1, 6) else [cone + 84, cone + 220, cone + 356]
        for k, y in enumerate(ys, 1): p.add(f'{n}-balcony-{k}', collar(cx, y, 40, 22, 46), MINT); collar_lines(p, f'{n}-balcony-{k}', cx, y, 40, 46, 2)
        for y0 in [cone + 34] + [y + 78 for y in ys[:-1]]: p.detail([(cx, y0), (cx, y0 + 30)], inside=n)
        p.detail([(cx - 27, 642), (cx + 27, 642)], inside=n)
    p.add('r-dome', half_dome(800, 262, 420, 170), SKY_BLUE); ribs(p, 'r-dome', 800, 262, 420, 170, (-.78, -.42, 0, .42, .78)); finial(p, 800, 92, 1.0)
    p.add('r-drum', rounded(588, 256, 424, 84, 4), WARM_CREAM)
    for k in range(11): c = 800 + (k - 5) * 36; p.detail([(c - 9, 300), (c - 9, 284), (c, 273), (c + 9, 284), (c + 9, 300)], inside='r-drum')
    for i, cx in ((1, 548), (2, 1052)): p.add(f'r-turret-{i}', unary_union([smooth(full_dome(cx, 262, 58, 52), 1), rect(cx - 24, 256, 48, 90)]), LAVENDER); p.detail([(cx - 24, 266), (cx + 24, 266)], inside=f'r-turret-{i}'); finial(p, cx, 208, .7)
    for i, cx in ((1, 566), (2, 1034)): p.add(f'r-half-dome-{i}', half_dome(cx, 416, 260, 112), LAVENDER); ribs(p, f'r-half-dome-{i}', cx, 416, 260, 112, (-.55, 0, .55))
    p.add('r-half-dome-front', half_dome(800, 416, 330, 104), LILAC); ribs(p, 'r-half-dome-front', 800, 416, 330, 104, (-.66, -.24, .24, .66))
    p.add('r-upper-wall', rounded(438, 410, 724, 90, 4), WARM_CREAM)
    for k in range(13): c = 800 + (k - 6) * 47; p.detail([(c - 12, 480), (c - 12, 448), (c, 434), (c + 12, 448), (c + 12, 480), (c - 12, 480)], inside='r-upper-wall')
    for i, cx in ((1, 440), (2, 1160)): p.add(f'r-small-dome-{i}', smooth(half_dome(cx, 502, 148, 82), 1), SKY_BLUE); ribs(p, f'r-small-dome-{i}', cx, 502, 148, 82, (-.45, .45)); finial(p, cx, 420, .72)
    p.add('r-masjid', rect(384, 512, 832, 238), WARM_CREAM); p.add('r-cornice', smooth(rect(370, 496, 860, 44), 2), PEACH)
    for k in range(24): c = 392 + k * 35.5; p.detail(bezier((c - 13, 538), (c - 10, 516), (c + 10, 516), (c + 13, 538), 8), inside='r-cornice')
    for i, c in enumerate([446, 564, 682, 800, 918, 1036, 1154], 1): window(p, f'r-window-{i}', c, 700, 72, 124, SKY_BLUE, 'r-masjid', 14, bars=True)
    p.add('r-lawn', wavy_band(738, 5, 2.4), SOFT_GREEN)
    p.add('r-paving', ellipse(800, 856, 330, 76).intersection(PAGE), PEACH)
    for a in range(0, 360, 20): c, s_ = math.cos(math.radians(a)), math.sin(math.radians(a)); p.detail([(800 + 250 * c, 856 + 56 * s_), (800 + 325 * c, 856 + 75 * s_)], inside='r-paving')
    p.add('r-spray', smooth(unary_union([Polygon(bezier((800, 648), (786, 690), (780, 730), (782, 762)) + [(818, 762)] + bezier((818, 762), (820, 730), (814, 690), (800, 648))[1:])] + [Polygon(bezier((800 + sg * 4, 746), (800 + sg * 20, 676), (800 + sg * 62, 680), (800 + sg * 72, 742)) + bezier((800 + sg * 72, 742), (800 + sg * 50, 706), (800 + sg * 32, 712), (800 + sg * 16, 762))[1:]).buffer(0) for sg in (-1, 1)]), 1.5), AQUA)
    p.add('r-basin', unary_union([ellipse(800, 826, 214, 42), rect(586, 826, 428, 38), ellipse(800, 864, 214, 34)]), LIGHT_GREY)
    for a in range(20, 161, 20): c, s_ = math.cos(math.radians(a)), math.sin(math.radians(a)); p.detail([(800 + 214 * c, 832 + 42 * s_), (800 + 214 * c, 858 + 34 * s_)], inside='r-basin')
    p.add('r-water', ellipse(800, 824, 182, 29), TURQUOISE); ripple(p, 'r-water', 700, 828, 24); ripple(p, 'r-water', 900, 830, 24)
    p.add('r-bowl', smooth(Polygon([(706, 752), (894, 752)] + bezier((894, 752), (876, 786), (836, 790), (820, 792))[1:] + [(818, 820), (782, 820), (780, 792)] + bezier((780, 792), (764, 790), (724, 786), (706, 752))[1:]).buffer(0), 2), WARM_CREAM); p.detail([(712, 764), (888, 764)], inside='r-bowl')
    for b, (cx, cols) in enumerate([(236, [ROSE, SUNFLOWER, PURPLE, BLUSH_PINK]), (1364, [ORANGE, ROSE, BLUSH_PINK, SUNFLOWER])], 1):
        p.add(f'r-bed-{b}', ellipse(cx, 872, 214, 46).intersection(PAGE), BROWN)
        bits = [tulip_bits(cx + x, 862, t, s, l) for x, t, s, l in ((-126, 72, .90, -.10), (-42, 106, 1.0, -.03), (46, 82, .94, .04), (130, 62, .88, .10))]
        p.add(f'r-bed-{b}-leaves', unary_union([q[0] for q in bits]).intersection(PAGE), LEAF_GREEN)
        for q in bits: [p.detail(l, inside=f'r-bed-{b}-leaves') for l in q[3]]
        for k, q in enumerate(bits, 1): p.add(f'r-bed-{b}-tulip-{k}', q[1], cols[k - 1]); [p.detail(l, inside=f'r-bed-{b}-tulip-{k}') for l in q[2]]
    return p
