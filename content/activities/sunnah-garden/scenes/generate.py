# One continuous landscape for the Quran zoo, 5 habitats wide, cut into five 1920x1080 scenes.
# Painted as one picture so the habitats run into each other with no seam.
import math, random, sys
out = sys.argv[1]
HW, H = 1920, 1080
N = 4
W = HW * N
rnd = random.Random(7)
ids = ['trees', 'vines', 'herbs', 'field']
# Per habitat: sky top, sky low, far hills, mid hills, ground, ground deep
P = {
    'trees':  ('#CFE6F2', '#EEF6EC', '#B6D6A4', '#97C47E', '#A9D488', '#90C070'),
    'vines':  ('#D2E8F1', '#F0F7EC', '#BCD8A6', '#A0C984', '#B2D78C', '#98C274'),
    'herbs':  ('#D6EAF0', '#F2F8EE', '#C2DAAA', '#A6CB88', '#B9D990', '#9FC578'),
    'field':  ('#E6E9E6', '#F8F2E0', '#D6D6A6', '#C9C486', '#D7CC88', '#C2B46E'),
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
far = lambda x: ridge(500, ((26, 260, 0.4), (18, 140, 1.7), (16, 520, 2.2)), x)
# Middle hills: gentle dunes in the desert, rolling green in the middle, rocky in the hills
mid = lambda x: ridge(585, ((18, 180, 0.9), (12, 90, 2.4), (14, 330, 0.2)), x)
# The near ground, where the animals stand
near = lambda x: ridge(650, ((10, 210, 1.1), (6, 97, 0.3)), x)

S = [defs]
S.append(f'<rect x="-40" y="0" width="{W+80}" height="{H}" fill="url(#skyTop)"/>')
for k in range(48):
    S.append(f'<rect x="-40" y="{k*14}" width="{W+80}" height="15" fill="url(#skyLow)" fill-opacity="{(k/47)**1.4:.3f}"/>')
S.append(f'<rect x="-40" y="672" width="{W+80}" height="{H-672}" fill="url(#skyLow)"/>')
S.append(f'<rect x="-40" y="0" width="{W+80}" height="640" fill="url(#haze)"/>')
# A soft low sun over the desert, and a paler one over the hills
S.append(f'<circle cx="2900" cy="300" r="300" fill="url(#sun)" opacity="0.8"/>')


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

# ---- far layer
S.append(pa(path_of(far), 'url(#far)'))
for x in range(80, W, 150):
    y = far(x) + 8
    w = region(x)
    if w['field'] > .55: continue
    if rnd.random() < .7: S.append(tree(x + rnd.uniform(-30, 30), y + 4, rnd.uniform(70, 110), .5))
S.append(f'<rect x="-40" y="380" width="{W+80}" height="260" fill="url(#haze)" opacity="0.55"/>')
# ---- middle layer
S.append(pa(path_of(mid), 'url(#mid)'))
# The field: golden strips of wheat across the middle hills
S.append(field(5900, 7600, mid(6700) + 14, mid(6700) + 80, '#E8CF7A', '#D9B95A'))
S.append(field(6200, 7400, mid(6800) - 20, mid(6800) + 10, '#E2C870', '#CDB050'))
for x in range(60, W, 110):
    y = mid(x) + 14
    w = region(x); r = rnd.random()
    if w['trees'] > .55:
        if r < .55: S.append(tree(x, y + 6, rnd.uniform(140, 190), .2))
    elif w['vines'] > .55:
        if r < .3: S.append(tree(x, y + 6, rnd.uniform(110, 140), .25))
    elif w['herbs'] > .55:
        if r < .35: S.append(bush(x, y + 8, rnd.uniform(50, 70), .2))
        elif r < .5: S.append(tree(x, y + 6, rnd.uniform(110, 140), .25))
    elif w['field'] > .55:
        if r < .12: S.append(tree(x, y + 6, rnd.uniform(100, 130), .3))
# Trellis arches along the back of the vines
for x0 in range(2050, 3800, 320):
    yb = mid(x0 + 120) + 40
    S.append(ln(f'M{x0} {yb} L{x0} {yb-150} Q{x0+120} {yb-230} {x0+240} {yb-150} L{x0+240} {yb}', faded('#B88A5A', x0, .2), 12))
    S.append(''.join(el(x0 + 120 + 120 * math.cos(math.radians(a)), yb - 150 - 70 * math.sin(math.radians(a)), 24, 18, faded('#62B060', x0, .2)) for a in range(10, 180, 28)))
# A low stone path and hedges in the herb garden
S.append(pa(f'M3900 {H} Q4300 760 4800 700 Q5300 660 5700 690 L5760 {H} Z', '#E9DDBF', .55))
for x0 in range(3900, 5700, 260):
    S.append(el(x0 + 130, mid(x0) + 60, 120, 26, faded('#5E9A52', x0, .25)))
# ---- near ground
S.append(pa(path_of(near), 'url(#ground)'))
S.append(f'<rect x="-40" y="640" width="{W+80}" height="{H-640}" fill="url(#shade)"/>')
for x in range(0, W, 260):
    S.append(el(x + rnd.uniform(-60, 60), rnd.uniform(800, 1000), rnd.uniform(160, 260), rnd.uniform(30, 50), '#FFFFFF', 0.08))
places = [(['trees', 'vines', 'herbs', 'field'].index(b), x) for b, x in (('trees', .15), ('trees', .32), ('trees', .5), ('trees', .68), ('trees', .85), ('vines', .2), ('vines', .5), ('vines', .8), ('herbs', .15), ('herbs', .38), ('herbs', .62), ('herbs', .85), ('herbs', .5), ('field', .5))]
taken = [i * HW + x * HW for i, x in places]
def free(x, gap=140): return all(abs(x - t) > gap for t in taken)
for x in range(40, W, 64):
    w = region(x); r = rnd.random(); y = near(x) + rnd.uniform(60, 330)
    if w['field'] > .5:
        if r < .45: S.append(tufts(x, y, 2, 30, '#C9A74A'))
        elif r < .55: S.append(flowers(x, y, 3, 30, ('#F28FB1', '#FFFFFF')))
    else:
        if r < .38: S.append(flowers(x, y, 4, 34))
        elif r < .55: S.append(tufts(x, y, 2, 30, '#6FB65A'))
        elif r < .6 and free(x, 170) and y > 820: S.append(bush(x, y, rnd.uniform(70, 100), 0, True))
for x in range(160, W, 380):
    if free(x, 220): S.append(bush(x, H + 20, 170, 0, True))

body = ''.join(S)
for i, h in enumerate(ids):
    open(f'{out}/{h}.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{i*HW} 0 {HW} {H}" width="{HW}" height="{H}">{body}</svg>')
open(f'{out}/../panorama.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W//5}" height="{H//5}">{body}</svg>')
print('ok')
