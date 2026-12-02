# One continuous landscape for the Quran zoo, 5 habitats wide, cut into five 1920x1080 scenes.
# Painted as one picture so the habitats run into each other with no seam.
import math, random, sys
out = sys.argv[1]
HW, H = 1920, 1080
N = 5
W = HW * N
rnd = random.Random(7)
ids = ['desert', 'farm', 'garden', 'sky', 'hills']
# Per habitat: sky top, sky low, far hills, mid hills, ground, ground deep
P = {
    'desert': ('#F6DEB8', '#FBEFDC', '#E9D2A8', '#E2C28C', '#EBD29E', '#DDBB80'),
    'farm':   ('#CFE6F2', '#EEF6EC', '#BCD8AA', '#A3CB87', '#B6D78C', '#9DC574'),
    'garden': ('#CDE7F2', '#EFF7EE', '#B2D6A2', '#90C47A', '#A4D485', '#8BC06C'),
    'sky':    ('#C6E2F2', '#ECF6F1', '#A8CEA4', '#83BC7E', '#99CC84', '#80B86C'),
    'hills':  ('#D3DDEA', '#EEF2F3', '#B4C0CB', '#9AAE9B', '#ADC49A', '#93AE82'),
}
def grad(gid, k):
    stops = [f'<stop offset="0" stop-color="{P[ids[0]][k]}"/>']
    for i, h in enumerate(ids):
        stops.append(f'<stop offset="{(i + 0.5) / N:.4f}" stop-color="{P[h][k]}"/>')
    stops.append(f'<stop offset="1" stop-color="{P[ids[-1]][k]}"/>')
    return f'<linearGradient id="{gid}" gradientUnits="userSpaceOnUse" x1="0" y1="0" x2="{W}" y2="0">{"".join(stops)}</linearGradient>'
defs = '<defs>' + ''.join(grad(g, k) for g, k in (('skyTop', 0), ('skyLow', 1), ('far', 2), ('mid', 3), ('ground', 4), ('deep', 5)))
defs += f'<linearGradient id="haze" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFFFFF" stop-opacity="0"/><stop offset="1" stop-color="#FFFFFF" stop-opacity="0.75"/></linearGradient>'
defs += f'<linearGradient id="shade" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#000000" stop-opacity="0"/><stop offset="1" stop-color="#3A4A2A" stop-opacity="0.16"/></linearGradient>'
defs += '<radialGradient id="sun"><stop offset="0" stop-color="#FFF4D2" stop-opacity="0.95"/><stop offset="0.45" stop-color="#FCE7B0" stop-opacity="0.55"/><stop offset="1" stop-color="#FCE7B0" stop-opacity="0"/></radialGradient></defs>'

def region(x):
    """How much of each habitat is at x: a smooth blend near the joins."""
    c = x / HW - 0.5
    return {h: max(0.0, 1 - abs(c - i)) for i, h in enumerate(ids)}
def weight(x, h): return region(x)[h]
def ridge(base, amps, x):
    return base - sum(a * math.sin(x / l + p) for a, l, p in amps)
def path_of(fn, step=24, bottom=H):
    pts = [(x, fn(x)) for x in range(-40, W + 41, step)]
    d = f'M-40 {bottom} ' + ' '.join(f'L{x} {y:.1f}' for x, y in pts) + f' L{W+40} {bottom} Z'
    return d
# Far hills: low and soft everywhere, rounder and taller over the hills
far = lambda x: ridge(500 - 70 * weight(x, 'hills') - 20 * weight(x, 'sky'), ((26, 260, 0.4), (18, 140, 1.7), (40 * (0.3 + weight(x, 'hills')), 520, 2.2)), x)
# Middle hills: gentle dunes in the desert, rolling green in the middle, rocky in the hills
mid = lambda x: ridge(585 - 40 * weight(x, 'hills'), ((22, 180, 0.9), (16, 90, 2.4), (34 * (0.4 + weight(x, 'hills')), 330, 0.2)), x)
# The near ground, where the animals stand
near = lambda x: ridge(650, ((10, 210, 1.1), (6, 97, 0.3)), x)

S = [defs]
S.append(f'<rect x="-40" y="0" width="{W+80}" height="{H}" fill="url(#skyTop)"/>')
for k in range(48):
    S.append(f'<rect x="-40" y="{k*14}" width="{W+80}" height="15" fill="url(#skyLow)" fill-opacity="{(k/47)**1.4:.3f}"/>')
S.append(f'<rect x="-40" y="672" width="{W+80}" height="{H-672}" fill="url(#skyLow)"/>')
S.append(f'<rect x="-40" y="0" width="{W+80}" height="640" fill="url(#haze)"/>')
# A soft low sun over the desert, and a paler one over the hills
S.append(f'<circle cx="1260" cy="330" r="300" fill="url(#sun)"/><circle cx="1260" cy="330" r="92" fill="#FFF3CF"/>')
S.append(f'<circle cx="8840" cy="300" r="240" fill="url(#sun)" opacity="0.7"/>')

def mix(a, b, t):
    a = [int(a[i:i + 2], 16) for i in (1, 3, 5)]; b = [int(b[i:i + 2], 16) for i in (1, 3, 5)]
    return '#' + ''.join(f'{round(a[i] + (b[i] - a[i]) * t):02X}' for i in range(3))
def faded(c, x, t=0.45): return mix(c, P[max(region(x).items(), key=lambda kv: kv[1])[0]][1], t)

def el(cx, cy, rx, ry, c, o=1): return f'<ellipse cx="{cx:.0f}" cy="{cy:.0f}" rx="{rx:.0f}" ry="{ry:.0f}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def ln(d, c, w): return f'<path d="{d}" stroke="{c}" stroke-width="{w:.0f}" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
def pa(d, c, o=1): return f'<path d="{d}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'

def tree(x, y, s, f=0.0, round_=True):
    """A round tree whose trunk stands at (x, y); s is its height. f fades it toward the sky."""
    trunk, d, m, l = (faded(c, x, f) for c in ('#8F6440', '#4E9A52', '#63B060', '#7FC678'))
    o = ln(f'M{x} {y} Q{x-s*.03} {y-s*.3} {x} {y-s*.55}', trunk, s * .09)
    o += ln(f'M{x} {y-s*.42} Q{x+s*.12} {y-s*.5} {x+s*.18} {y-s*.62}', trunk, s * .045)
    for dx, dy, r, c in ((-.2, -.66, .26, d), (.2, -.64, .27, d), (0, -.82, .32, m), (-.12, -.74, .22, m), (.14, -.86, .2, l), (-.05, -.96, .15, l)):
        o += el(x + dx * s, y + dy * s, r * s, r * s * .92, c)
    return o
def bigtree(x, y, s):
    """A broad old tree with a wide crown, for the birds to sit in."""
    trunk = '#86603F'
    o = ln(f'M{x} {y} Q{x+s*.04} {y-s*.3} {x-s*.02} {y-s*.5}', trunk, s * .12)
    o += ln(f'M{x-s*.01} {y-s*.42} Q{x-s*.2} {y-s*.55} {x-s*.32} {y-s*.6}', trunk, s * .06)
    o += ln(f'M{x} {y-s*.45} Q{x+s*.2} {y-s*.58} {x+s*.34} {y-s*.62}', trunk, s * .06)
    for dx, dy, rx, ry, c in ((-.34, -.66, .26, .2, '#4E9A52'), (.34, -.68, .26, .2, '#4E9A52'), (0, -.76, .42, .26, '#5BA85A'),
                              (-.18, -.86, .28, .2, '#6CB866'), (.2, -.88, .28, .2, '#6CB866'), (0, -.96, .22, .15, '#82C97A')):
        o += el(x + dx * s, y + dy * s, rx * s, ry * s, c)
    return o
def palm(x, y, s, f=0.0):
    trunk, d, l = (faded(c, x, f) for c in ('#A27852', '#3F9A52', '#62B966'))
    top = (x + s * .08, y - s)
    o = ln(f'M{x} {y} Q{x-s*.06} {y-s*.5} {top[0]} {top[1]}', trunk, s * .07)
    for a, c in ((200, d), (340, d), (160, l), (20, l), (235, l), (305, d)):
        ex, ey = top[0] + s * .42 * math.cos(math.radians(a)), top[1] + s * .42 * math.sin(math.radians(a)) + s * .1
        mx, my = top[0] + s * .22 * math.cos(math.radians(a - 18)), top[1] + s * .22 * math.sin(math.radians(a - 18)) - s * .1
        o += pa(f'M{top[0]:.0f} {top[1]:.0f} Q{mx:.0f} {my:.0f} {ex:.0f} {ey:.0f} Q{(mx+top[0])/2:.0f} {(my+top[1])/2+s*.06:.0f} {top[0]:.0f} {top[1]:.0f} Z', c)
    return o
def bush(x, y, s, f=0.0, berries=False):
    d, m = faded('#4E9A52', x, f), faded('#66B562', x, f)
    o = el(x - s * .3, y - s * .22, s * .32, s * .26, d) + el(x + s * .3, y - s * .22, s * .32, s * .26, d) + el(x, y - s * .36, s * .4, s * .34, m)
    if berries:
        for dx, dy in ((-.2, -.3), (.12, -.44), (.28, -.2)): o += el(x + dx * s, y + dy * s, s * .05, s * .05, '#E5484D')
    return o
def flowers(x, y, n, spread, cols=('#F28FB1', '#F7C948', '#FFFFFF', '#B79CE8')):
    o = ''
    for _ in range(n):
        fx, fy = x + rnd.uniform(-spread, spread), y + rnd.uniform(-spread * .25, spread * .25)
        c = rnd.choice(cols); r = rnd.uniform(6, 10)
        o += ln(f'M{fx:.0f} {fy:.0f} L{fx:.0f} {fy+18:.0f}', '#4E9A52', 3)
        o += ''.join(el(fx + r * .7 * math.cos(a), fy + r * .7 * math.sin(a), r * .55, r * .55, c) for a in (0, 1.26, 2.51, 3.77, 5.03)) + el(fx, fy, r * .4, r * .4, '#F2A65A')
    return o
def tufts(x, y, n, spread, c):
    o = ''
    for _ in range(n):
        tx, ty = x + rnd.uniform(-spread, spread), y + rnd.uniform(-spread * .2, spread * .2)
        u = rnd.uniform(10, 16)
        o += ''.join(pa(f'M{tx+(k-.35)*u:.0f} {ty:.0f} L{tx+k*u*1.4:.0f} {ty-u*(1.9 if k == 0 else 1.4):.0f} L{tx+(k+.35)*u:.0f} {ty:.0f} Z', c) for k in (-1, 0, 1))
    return o
def rock(x, y, s, f=0.0):
    return el(x, y - s * .28, s * .5, s * .3, faded('#9AA3AE', x, f)) + el(x - s * .12, y - s * .38, s * .26, s * .14, faded('#BCC4CE', x, f))
def hay(x, y, s, f=0.0):
    return el(x, y - s * .4, s * .5, s * .42, faded('#E3BE66', x, f)) + el(x + s * .34, y - s * .4, s * .14, s * .4, faded('#F0D58C', x, f)) + el(x + s * .34, y - s * .4, s * .06, s * .2, faded('#CFA448', x, f))
def fence(x0, x1, y, f=0.0):
    c = faded('#B88A5A', x0, f)
    o = ln(f'M{x0} {y-34} L{x1} {y-34}', c, 7) + ln(f'M{x0} {y-16} L{x1} {y-16}', c, 7)
    return o + ''.join(ln(f'M{x} {y} L{x} {y-48}', c, 9) for x in range(int(x0), int(x1) + 1, 46))
def field(x0, x1, y0, y1, c1, c2):
    o = ''
    for i, yy in enumerate(range(int(y0), int(y1), 14)):
        o += ln(f'M{x0 + (yy - y0) * .3:.0f} {yy} Q{(x0+x1)/2:.0f} {yy-6} {x1 - (yy - y0) * .3:.0f} {yy}', c1 if i % 2 else c2, 8)
    return o

# ---- far layer (pale, small, behind the far hills' crest)
S.append(pa(path_of(far), 'url(#far)'))
for x in range(80, W, 160):
    y = far(x) + 8
    w = region(x)
    r = rnd.random()
    if w['desert'] > .5 and r < .45: S.append(palm(x + rnd.uniform(-40, 40), y + 6, rnd.uniform(70, 100), .55))
    elif w['farm'] > .5 and r < .5: S.append(tree(x, y + 4, rnd.uniform(70, 96), .55))
    elif w['garden'] > .5 and r < .6: S.append(tree(x, y + 4, rnd.uniform(70, 100), .5))
    elif w['sky'] > .5 and r < .8: S.append(tree(x, y + 4, rnd.uniform(90, 130), .5))
    elif w['hills'] > .5 and r < .5: S.append(tree(x, y + 4, rnd.uniform(60, 90), .55))
S.append(f'<rect x="-40" y="380" width="{W+80}" height="260" fill="url(#haze)" opacity="0.55"/>')

# ---- middle layer
S.append(pa(path_of(mid), 'url(#mid)'))
# Farm fields on the middle hills
S.append(field(2250, 2900, mid(2580) + 20, mid(2580) + 70, '#C9DC8E', '#A9CB78'))
S.append(field(3060, 3500, mid(3280) + 18, mid(3280) + 62, '#E2D28E', '#CDBC72'))
for x in range(60, W, 120):
    y = mid(x) + 14
    w = region(x)
    r = rnd.random()
    if w['desert'] > .55:
        if r < .25: S.append(palm(x, y + 4, rnd.uniform(130, 170), .25))
        elif r < .4: S.append(rock(x, y + 10, rnd.uniform(40, 60), .2))
    elif w['farm'] > .55:
        if r < .3: S.append(tree(x, y + 6, rnd.uniform(120, 160), .2))
        elif r < .45: S.append(hay(x, y + 8, rnd.uniform(40, 54), .15))
    elif w['garden'] > .55:
        if r < .45: S.append(tree(x, y + 6, rnd.uniform(130, 170), .15))
        else: S.append(bush(x, y + 8, rnd.uniform(50, 70), .15))
    elif w['sky'] > .55:
        if r < .7: S.append(tree(x, y + 6, rnd.uniform(160, 220), .15))
    elif w['hills'] > .55:
        if r < .3: S.append(rock(x, y + 10, rnd.uniform(50, 80), .15))
        elif r < .5: S.append(tree(x, y + 6, rnd.uniform(110, 140), .2))
S.append(fence(2560, 2980, mid(2770) + 60, .15))

# ---- near ground
S.append(pa(path_of(near), 'url(#ground)'))
S.append(f'<rect x="-40" y="640" width="{W+80}" height="{H-640}" fill="url(#shade)"/>')
# Soft patches on the ground
for x in range(0, W, 260):
    S.append(el(x + rnd.uniform(-60, 60), rnd.uniform(800, 1000), rnd.uniform(160, 260), rnd.uniform(30, 50), faded('#FFFFFF', x, 0), 0.08))
# The trees the birds sit in (sky), and the tree the spider hangs in (garden)
S.append(bigtree(5760 + 0.17 * HW + 30, 700, 420))
S.append(bigtree(5760 + 0.63 * HW - 20, 700, 460))
S.append(bigtree(3840 + 0.43 * HW + 20, 700, 340))
# Decoration on the near ground, kept between the animals' places
places = [(['desert', 'farm', 'garden', 'sky', 'hills'].index(h), x) for h, x in (
    ('desert', .15), ('desert', .32), ('desert', .5), ('desert', .67), ('desert', .85), ('farm', .15), ('farm', .38), ('farm', .62), ('farm', .85),
    ('garden', .15), ('garden', .29), ('garden', .43), ('garden', .57), ('garden', .71), ('garden', .85), ('sky', .17), ('sky', .4), ('sky', .63), ('sky', .86),
    ('hills', .15), ('hills', .5), ('hills', .85))]
taken = [i * HW + x * HW for i, x in places]
def free(x, gap=120): return all(abs(x - t) > gap for t in taken)
for x in range(40, W, 70):
    w = region(x); r = rnd.random(); y = near(x) + rnd.uniform(40, 330)
    if w['desert'] > .5:
        if r < .25: S.append(tufts(x, y, 2, 30, '#C9A660'))
        elif r < .32 and free(x): S.append(rock(x, y, rnd.uniform(40, 70)))
    elif w['farm'] > .5:
        if r < .35: S.append(tufts(x, y, 2, 30, '#7FB860'))
        elif r < .45: S.append(flowers(x, y, 3, 30, ('#FFFFFF', '#F7C948')))
    elif w['garden'] > .5:
        if r < .4: S.append(flowers(x, y, 4, 34))
        elif r < .55: S.append(tufts(x, y, 2, 30, '#6FB65A'))
        elif r < .62 and free(x, 160) and y > 800: S.append(bush(x, y, rnd.uniform(70, 100), 0, True))
    elif w['sky'] > .5:
        if r < .35: S.append(tufts(x, y, 2, 30, '#6AAE58'))
        elif r < .45: S.append(flowers(x, y, 3, 30, ('#FFFFFF', '#F28FB1')))
    elif w['hills'] > .5:
        if r < .3: S.append(tufts(x, y, 2, 30, '#86A86E'))
        elif r < .38 and free(x): S.append(rock(x, y, rnd.uniform(50, 80)))
        elif r < .46: S.append(flowers(x, y, 3, 30, ('#B79CE8', '#FFFFFF')))
# A few trees and palms at the front edge, between places, for depth
for x in range(160, W, 380):
    if not free(x, 200): continue
    w = region(x)
    if w['desert'] > .5: S.append(palm(x, H + 40, 420))
    elif w['hills'] > .5: S.append(bush(x, H + 20, 160))
    else: S.append(bush(x, H + 20, 170, 0, True))

body = ''.join(S)
for i, h in enumerate(ids):
    open(f'{out}/{h}.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{i*HW} 0 {HW} {H}" width="{HW}" height="{H}">{body}</svg>')
open(f'{out}/../panorama.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W//5}" height="{H//5}">{body}</svg>')
print('ok')
