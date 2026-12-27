# The Kaaba page of Holy places, drawn by draw.py. Every region id of the first drawing (September to December 2026) is
# kept, so a child's saved colours still land on the same things. The Kaaba, its door and the floor are laid out in
# metres and seen through one camera, so everything stands on the same ground. The door is where it really is: high
# off the ground, just right of the Black Stone corner.
import math
from draw_lib import *  # noqa: F401,F403
from shapes import *  # noqa: F401,F403

KISWA, GOLD = '#1F1F24', '#E8B33A'
SAND, LIGHT_GREY, TURQUOISE, CORNFLOWER, LILAC = '#E3C9A0', '#D3D0CA', '#7FD3D0', '#8CC0EA', '#BBA5E3'
PAGE = box(0, 0, W, H)

# ---- camera: eye 9.4 m up, looking level, a little to the left of the door wall ----
EYE = (-15.5, -36.0, 9.4)
AIM = math.atan2(0.0 - EYE[1], 1.2 - EYE[0])           # looking at the Kaaba
F, X0, HORIZON = 1190, 800, 398
def cam(x, y, z=0.0):
    dx, dy = x - EYE[0], y - EYE[1]
    depth = dx * math.cos(AIM) + dy * math.sin(AIM)
    side = dx * math.sin(AIM) - dy * math.cos(AIM)
    depth = max(depth, 1.5)
    return X0 + F * side / depth, HORIZON - F * (z - EYE[2]) / depth
def face(pts):
    return Polygon([cam(*p) for p in pts])
HW, HD, TALL = 5.9, 5.3, 13.0                           # half width (door wall), half depth, height
def door_wall(u, z): return cam(-HW + u, -HD, z)        # u: metres to the right of the Black Stone corner
def left_wall(v, z): return cam(-HW, -HD + v, z)        # v: metres back from the Black Stone corner
def on(wall, u0, u1, z0, z1): return Polygon([wall(u0, z0), wall(u1, z0), wall(u1, z1), wall(u0, z1)])
def ring(r):
    return Polygon([cam(r * math.cos(a), r * math.sin(a)) for a in [k * 2 * math.pi / 180 for k in range(180)]]).buffer(0)


def kaaba():
    p = Page()
    p.add('r-sky', PAGE, BABY_BLUE)
    sx, sy = 1476, 116
    for k in range(12):
        a = k * math.pi / 6
        far = 98 if k % 2 == 0 else 84
        p.detail([(sx + math.cos(a) * 68, sy + math.sin(a) * 68), (sx + math.cos(a) * far, sy + math.sin(a) * far)])
    p.add('r-sun', circle(sx, sy, 50), SUNFLOWER)
    p.add('r-cloud-1', soft_cloud(470, 196, 300), WARM_CREAM)
    p.add('r-cloud-2', soft_cloud(862, 134, 206, -1), WARM_CREAM)
    p.add('r-cloud-3', soft_cloud(1108, 214, 280, -1), WARM_CREAM)
    # The hills of Makkah
    p.add('r-hill-1', Polygon([(0, 640), (0, 262)] + bezier((0, 262), (110, 226), (250, 246), (400, 326))[1:] + bezier((400, 330), (520, 372), (640, 350), (760, 400))[1:] + [(760, 640)]), LILAC)
    p.add('r-hill-2', Polygon([(700, 640), (700, 380)] + bezier((700, 380), (900, 350), (1060, 262), (1240, 278))[1:] + bezier((1240, 278), (1380, 290), (1480, 228), (1600, 248))[1:] + [(1600, 640)]), LAVENDER)

    # ---- the colonnade: a gently curved wall, nearer (so taller) at the sides ----
    def base(x): u = (x - 800) / 800; return 540 + 34 * u * u
    def tall(x): u = (x - 800) / 800; return 128 + 46 * u * u
    def bend(x, h): return x, base(x) - tall(x) * h            # h: 0 the ground, 1 the top of the wall
    def bent(pts): return Polygon([bend(x, h) for x, h in pts]).buffer(0)
    def run(x0, x1, h, n=80): return [(x0 + (x1 - x0) * i / n, h) for i in range(n + 1)]

    # Two pairs of minarets rising behind it
    for i, cx in enumerate([232, 1322], 1):
        foot = base(cx) - 60
        p.add(f'r-minaret-{i}-cap', smooth(onion_dome(cx, 120, 52, 66), 2), MINT)
        p.add(f'r-minaret-{i}', unary_union([rect(cx - 21, 112, 42, 70), rect(cx - 26, 170, 52, 120), rect(cx - 31, 280, 62, foot - 280)]), WARM_CREAM)
        p.add(f'r-minaret-{i}-balconies', unary_union([smooth(poly((cx - 38, 162), (cx + 38, 162), (cx + 27, 204), (cx - 27, 204)), 3), smooth(poly((cx - 47, 272), (cx + 47, 272), (cx + 32, 318), (cx - 32, 318)), 3)]), PEACH)
        finial(p, cx, 56, .8)
        p.detail([(cx, 126), (cx, 150)], inside=f'r-minaret-{i}')
        for dx in (-9, 9): p.detail([(cx + dx, 224), (cx + dx, 256)], inside=f'r-minaret-{i}')

    # Its domes, each on a low drum
    for i, cx in enumerate([92, 402, 1160, 1504], 1):
        y = bend(cx, 1.0)[1]
        k = tall(cx) / 150
        d = onion_dome(cx, y - 6, 132 * k, 84 * k).union(rect(cx - 66 * k, y - 8, 132 * k, 30))
        p.add(f'r-colonnade-dome-{i}', smooth(d, 3), TURQUOISE)
        for t in (-.24, .24):
            p.detail(bezier((cx + t * 128 * k * .95, y - 24), (cx + t * 150 * k, y - 50 * k), (cx + t * 60 * k, y - 66 * k), (cx + t * 20 * k, y - 76 * k)), inside=f'r-colonnade-dome-{i}')
        finial(p, cx, y - 6 - 84 * k, .8)
    p.add('r-colonnade', bent([(-5, -.02)] + run(-5, 1605, 1.0) + [(1605, -.02)] + run(1605, -5, -.02)), WARM_CREAM)
    p.add('r-parapet', bent(run(-5, 1605, 1.06) + run(1605, -5, .80)), PEACH)
    x = 22
    while x < 1600:
        c = bend(x, .93); p.detail([(c[0] - 9, c[1]), (c[0], c[1] - 9), (c[0] + 9, c[1]), (c[0], c[1] + 9), (c[0] - 9, c[1])], inside='r-parapet'); x += 44
    # Eight tall arches we can see, each in its own surround
    feet = [18, 146, 274, 402, 1076, 1204, 1332, 1460]
    for i, x0 in enumerate(feet, 1):
        w = 122
        outer = [(x0 + a, b) for a, b in curve_arch(w, .74 * 150)]
        inner = [(x0 + 15 + a, b) for a, b in curve_arch(w - 30, .74 * 150 - 15)]
        p.detail([bend(a, b / 150) for a, b in outer], inside='r-colonnade')
        p.add(f'r-arch-{i}', bent([(a, b / 150) for a, b in inner]), SKY_BLUE)

    # ---- the marble floor, with the rings pilgrims walk round ----
    floor = Polygon([(-5, H + 5)] + [(x, base(x)) for x in range(-5, 1606, 15)] + [(1605, H + 5)])
    p.add('r-courtyard', floor.intersection(PAGE), WARM_CREAM)
    for i, (r1, r0, c) in enumerate([(34.5, 29.0, PEACH), (23.5, 18.6, BUTTER_YELLOW), (13.6, 0, PEACH)], 1):
        band = ring(r1) if not r0 else ring(r1).difference(ring(r0))
        p.add(f'r-ring-{i}', band.intersection(floor).intersection(PAGE), c)

    # Hijr Isma'il: the low curved wall beside the Kaaba
    c0, R, T, HZ = HW + 2.6, 5.4, 1.5, 1.45
    arc = [math.radians(a) for a in range(-90, 91, 5)]
    o = [(c0 + R * math.cos(a), R * math.sin(a)) for a in arc]; n = [(c0 + (R - T) * math.cos(a), (R - T) * math.sin(a)) for a in arc]
    low = unary_union([face([(*o[k], 0), (*o[k + 1], 0), (*o[k + 1], HZ), (*o[k], HZ)]) for k in range(len(o) - 1)]
                      + [face([(*n[k], 0), (*n[k + 1], 0), (*n[k + 1], HZ), (*n[k], HZ)]) for k in range(len(n) - 1)]
                      + [face([(*o[0], 0), (*n[0], 0), (*n[0], HZ), (*o[0], HZ)])])
    top = Polygon([cam(*q, HZ) for q in o] + [cam(*q, HZ) for q in reversed(n)]).buffer(0)
    p.add('r-hijr', unary_union([low, top]).buffer(.3).buffer(-.3), LIGHT_GREY)
    p.add('r-hijr-top', top, WHITE)

    # ---- the Kaaba ----
    note = 'The Kaaba is always dressed in black and gold.'
    w2, d2 = HW * 2, HD * 2
    ex, zb = .55, 1.25
    A, B, C = (-HW - ex, -HD - ex), (HW + ex, -HD - ex), (-HW - ex, HD + ex)
    p.add('r-base-side', unary_union([face([(*A, 0), (*C, 0), (*C, zb), (*A, zb)]), face([(*A, zb), (*C, zb), (-HW, HD, zb), (-HW, -HD, zb)])]).buffer(.3), SAND)
    p.add('r-base', unary_union([face([(*A, 0), (*B, 0), (*B, zb), (*A, zb)]), face([(*A, zb), (*B, zb), (HW, -HD, zb), (-HW, -HD, zb)])]).buffer(.3), SAND)
    p.lock('r-kiswa-side', on(left_wall, 0, d2, zb, TALL), KISWA, note)
    p.lock('r-kiswa', on(door_wall, 0, w2, zb, TALL), KISWA, note)
    z0, z1 = 8.75, 10.45
    p.lock('r-band-side', on(left_wall, 0, d2, z0, z1), GOLD, note)
    p.lock('r-band', on(door_wall, 0, w2, z0, z1), GOLD, note)
    zm, hz = (z0 + z1) / 2, .46
    def diamonds(wall, length, rid, n):
        for k in range(n):
            c = length * (k + .5) / n; hu = length / n * .30
            p.detail([wall(c - hu, zm), wall(c, zm + hz), wall(c + hu, zm), wall(c, zm - hz), wall(c - hu, zm)], inside=rid)
            if k: e = length * k / n; p.detail([wall(e, zm - .1), wall(e, zm + .1)], inside=rid)
    diamonds(door_wall, w2, 'r-band', 7); diamonds(left_wall, d2, 'r-band-side', 3)
    # The door stands high off the ground, near the Black Stone corner
    u0, u1, b0, b1 = 2.5, 5.3, 2.35, 6.3
    p.lock('r-door', smooth(on(door_wall, u0, u1, b0, b1), 5), GOLD, note)
    um = (u0 + u1) / 2
    p.detail([door_wall(um, b0), door_wall(um, b1)], inside='r-door')
    for a, b in ((u0 + .42, um - .34), (um + .34, u1 - .42)):
        for lo, hi in ((2.85, 4.1), (4.6, 5.85)):
            p.detail([door_wall(a, lo), door_wall(b, lo), door_wall(b, hi), door_wall(a, hi), door_wall(a, lo)], inside='r-door')
    # Gold medallions below the band, as on the real cloth
    for i, u in enumerate([1.35, 3.9, 6.95, 10.0], 1):
        q = 0.86
        p.lock(f'r-medallion-{i}', Polygon([door_wall(u - q, 7.55), door_wall(u, 7.55 + q), door_wall(u + q, 7.55), door_wall(u, 7.55 - q)]), GOLD, note)
    # The Black Stone, in its silver frame, on the near corner
    cx, cy = cam(-HW, -HD, 2.35)
    p.lock('r-black-stone', ellipse(cx, cy, 27, 33), LIGHT_GREY, 'The Black Stone, in its silver frame.')
    for k in (12, 9, 6, 3): p.detail(list(ellipse(cx, cy, k, k * 1.5).exterior.coords), inside='r-black-stone')

    # ---- pigeons of the Haram ----
    flying(p, 'r-dove-1', 688, 214, .70, WHITE, 1)
    pigeon(p, 'r-pigeon-1', 1086, 812, .82, LIGHT_GREY, CORNFLOWER, -1)
    pigeon(p, 'r-pigeon-2', 1262, 738, .70, WHITE, LAVENDER, -1, peck=True)
    pigeon(p, 'r-pigeon-3', 506, 806, .78, CORNFLOWER, LIGHT_GREY, 1, peck=True)

    # ---- the flowers framing the view, tallest in the corners ----
    lawn = [(x, 872 - 66 * abs((x - 800) / 800) ** 2.2 + 5 * math.sin(x / 70)) for x in range(-5, 1606, 12)]
    p.add('r-grass', Polygon([(-5, H + 5)] + lawn + [(1605, H + 5)]).intersection(PAGE), SOFT_GREEN)
    beds = [(74, 176, 1.12, ROSE, -.08), (176, 116, .98, SUNFLOWER, .06), (292, 146, 1.0, PURPLE, .04), (392, 76, .86, BLUSH_PINK, .10), (664, 62, .80, ORANGE, -.04),
            (890, 58, .80, ROSE, .05), (1336, 100, .94, SUNFLOWER, -.08), (1440, 150, 1.02, PURPLE, .02), (1540, 112, 1.06, BLUSH_PINK, .06)]
    order = [1, 3, 6, 0, 2, 4, 5, 7, 8]
    for k in order:
        cx, t, s, c, lean = beds[k]
        tulip(p, f'r-tulip-{k + 1}', cx, 888, t, s, c, lean)
    return p
