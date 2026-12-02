# More true-to-life trees for the Sunnah garden, replacing the first round ones.
import math, random, sys; sys.argv = ["x", "svg"]
exec(open('art.py').read().split("A = {}")[0])
rnd = random.Random(9)
T = {}
def leafy(cx, cy, n, spread, l, w, cols, rot=None):
    o = ''
    for _ in range(n):
        a = rnd.uniform(0, 2 * math.pi); r = spread * math.sqrt(rnd.random())
        x, y = cx + r * math.cos(a), cy + r * .75 * math.sin(a)
        o += el(x, y, l, w, rnd.choice(cols), rot if rot is not None else rnd.uniform(-70, 70))
    return o

# Olive: a short, twisted, silver-grey trunk that splits low, and a wide, airy crown of narrow
# silver-green leaves, with small dark and green olives.
def olive():
    s = shadow(170)
    s += pa('M226 470 Q214 420 236 390 Q252 360 230 330 Q214 300 238 276 L262 280 Q246 300 262 326 Q284 356 266 392 Q252 430 270 470 Z', '#8C8478')
    s += pa('M268 470 Q282 420 262 384 Q248 350 272 320 Q290 296 276 270 L298 274 Q312 300 292 330 Q276 356 290 392 Q302 432 294 470 Z', '#A39A8C')
    s += ln('M240 300 Q200 270 170 250', '#8C8478', 16) + ln('M286 290 Q330 262 360 246', '#A39A8C', 16) + ln('M262 290 Q262 240 256 210', '#8C8478', 14)
    s += ln('M236 410 Q246 400 240 380 M276 420 Q266 404 278 388', '#6E675E', 4)
    for cx, cy, sp in ((170, 220, 70), (256, 180, 90), (350, 214, 74), (210, 150, 60), (310, 146, 60), (256, 250, 60)):
        s += leafy(cx, cy, 70, sp, 15, 4.5, ('#7E9670', '#93AA84', '#A9BE9A', '#BCCDAE'))
    for x, y, c in ((176, 236, '#3A3326'), (196, 246, '#55602F'), (240, 196, '#3A3326'), (300, 222, '#55602F'), (322, 236, '#3A3326'), (270, 150, '#55602F'), (360, 228, '#3A3326'), (226, 262, '#55602F')):
        s += el(x, y, 8, 10, c) + el(x - 2, y - 3, 2, 3, '#FFFFFF', 0, .5)
    return s
T['plant_olive'] = olive()

# Fig: a smooth pale-grey trunk branching low into a broad crown of big, deeply lobed leaves,
# with pear-shaped purple and green figs.
def fig_leaf(cx, cy, s, a, c, vein):
    pts = []
    for k, (ang, r) in enumerate(((0, 1), (30, .55), (55, .95), (85, .5), (110, .85), (140, .45), (165, .7))):
        pass
    # a five-lobed leaf drawn as five round lobes around a centre, with veins
    o = ''
    for ang, r in ((-90, 1.0), (-35, .85), (-145, .85), (20, .6), (-200, .6)):
        rad = math.radians(ang + a)
        o += el(cx + s * .55 * r * math.cos(rad), cy + s * .55 * r * math.sin(rad), s * .36 * r, s * .26 * r, c, ang + a + 90)
    o += el(cx, cy, s * .34, s * .3, c)
    for ang in (-90, -35, -145, 20, -200):
        rad = math.radians(ang + a)
        o += ln(f'M{cx:.0f} {cy:.0f} L{cx + s * .62 * math.cos(rad):.0f} {cy + s * .62 * math.sin(rad):.0f}', vein, 3)
    return o
def fig():
    s = shadow(180) + ln('M256 470 Q250 400 256 330', '#B8B0A2', 34) + ln('M254 350 Q206 310 176 280', '#B8B0A2', 20) + ln('M258 344 Q308 306 338 276', '#B8B0A2', 20) + ln('M256 330 Q258 280 252 240', '#B8B0A2', 16)
    for x, y, sz, a, c in ((170, 250, 82, -20, '#4E8F48'), (340, 250, 82, 20, '#4E8F48'), (256, 170, 92, 0, '#5EA654'), (200, 180, 78, -30, '#5EA654'), (312, 180, 78, 30, '#5EA654'),
                           (120, 300, 66, -40, '#5EA654'), (392, 300, 66, 40, '#5EA654'), (256, 250, 80, 10, '#6CB862'), (190, 300, 62, -10, '#6CB862'), (322, 300, 62, 10, '#6CB862')):
        s += fig_leaf(x, y, sz, a, c, '#3F7F3A')
    for x, y, c in ((214, 300, '#7A4A8C'), (300, 290, '#8FAE5A'), (256, 220, '#7A4A8C'), (166, 220, '#8FAE5A'), (346, 226, '#7A4A8C')):
        s += pa(f'M{x} {y-24} Q{x+20} {y-4} {x+16} {y+12} Q{x} {y+24} {x-16} {y+12} Q{x-20} {y-4} {x} {y-24} Z', c) + el(x - 5, y - 2, 4, 7, '#FFFFFF', 0, .35) + ln(f'M{x} {y-24} L{x} {y-32}', '#4E8F48', 4)
    return s
T['plant_fig'] = fig()

# Pomegranate: a small, shrubby tree with several thin stems, glossy narrow leaves, orange-red
# flowers, and round red fruits with their little crowns.
def pomegranate():
    s = shadow(160)
    for x1, y1 in ((190, 250), (232, 210), (276, 206), (322, 246), (256, 270)):
        s += ln(f'M256 470 Q{(256+x1)/2:.0f} {(470+y1)/2+20:.0f} {x1} {y1}', '#8E6A4A', 11)
    for cx, cy, sp in ((190, 230, 60), (240, 180, 70), (300, 190, 66), (330, 250, 54), (180, 290, 46), (256, 250, 60)):
        s += leafy(cx, cy, 55, sp, 15, 6, ('#3F8A3E', '#4E9E4A', '#5FB058', '#2F7A34'))
    for x, y in ((210, 196, ), (310, 214), (276, 150)):
        s += ''.join(el(x + 9 * math.cos(math.radians(a)), y + 9 * math.sin(math.radians(a)), 7, 4, '#F2683A', a) for a in range(0, 360, 60)) + ci(x, y, 4, '#F7C948')
    for x, y, r in ((186, 270, 26), (262, 230, 30), (330, 270, 24), (230, 300, 22)):
        s += ci(x, y, r, '#C9303A') + ci(x - r * .3, y - r * .32, r * .3, '#F08A8E') + pa(f'M{x-r*.35:.0f} {y-r*.9:.0f} L{x-r*.42:.0f} {y-r*1.3:.0f} L{x-r*.12:.0f} {y-r*1.05:.0f} L{x:.0f} {y-r*1.36:.0f} L{x+r*.12:.0f} {y-r*1.05:.0f} L{x+r*.42:.0f} {y-r*1.3:.0f} L{x+r*.35:.0f} {y-r*.9:.0f} Z', '#9E2530')
    return s
T['plant_pomegranate'] = pomegranate()

# Lote (sidr): a tough desert tree with a dark, zigzagging trunk and branches, a spreading crown of
# small round leaves, and small round yellow-orange fruits.
def lote():
    s = shadow(180) + ln('M256 470 L250 420 L262 380 L248 340 L258 300', '#6E5236', 30)
    for path in ('M254 320 L222 300 L230 276 L196 256 L190 230', 'M258 316 L292 296 L284 270 L320 252 L330 226', 'M256 300 L262 260 L248 230 L256 196', 'M232 290 L180 280 L156 296', 'M282 286 L336 282 L360 300'):
        s += ln(path, '#6E5236', 12)
    for cx, cy, sp in ((180, 230, 66), (256, 170, 80), (334, 226, 66), (140, 290, 46), (372, 292, 46), (256, 240, 70)):
        s += leafy(cx, cy, 80, sp, 8, 7, ('#5E8A4A', '#6E9A56', '#7FAA62', '#4E7A40'))
    for x, y in ((170, 250), (210, 200), (290, 190), (340, 246), (256, 150), (150, 300), (370, 300), (236, 260), (300, 270)):
        s += ci(x, y, 9, '#E8A93A') + ci(x - 3, y - 3, 3, '#FFE0A0')
    return s
T['plant_lote'] = lote()

# Arak (the miswak tree): a low, bushy shrub with many drooping branches, pale grey-green leaves
# and clusters of small red berries.
def arak():
    s = shadow(190)
    for x1, y1, x2, y2 in ((150, 230, 110, 330), (200, 170, 150, 270), (256, 150, 256, 250), (312, 170, 362, 270), (362, 230, 402, 330), (230, 250, 196, 340), (282, 250, 316, 340)):
        s += ln(f'M256 470 Q{(256+x1)/2:.0f} {(470+y1)/2:.0f} {x1} {y1} Q{(x1+x2)/2:.0f} {min(y1,y2)-20:.0f} {x2} {y2}', '#9A7A56', 8)
    for cx, cy, sp in ((150, 260, 56), (200, 200, 60), (256, 180, 66), (312, 200, 60), (362, 260, 56), (120, 320, 40), (392, 320, 40), (256, 270, 60)):
        s += leafy(cx, cy, 50, sp, 13, 5, ('#A9C29A', '#97B488', '#BCD0AE', '#86A678'))
    for bx, by in ((140, 300), (210, 230), (300, 236), (370, 300), (256, 290)):
        s += ''.join(ci(bx + dx, by + dy, 6, '#C9466A') for dx, dy in ((0, 0), (10, 6), (-8, 8), (4, 14), (-2, -8)))
    return s
T['plant_arak'] = arak()

for name, body in T.items():
    open(f'svg/{name}.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">{body}</svg>')
names = ['plant_olive', 'plant_fig', 'plant_pomegranate', 'plant_lote', 'plant_arak', 'plant_date_palm']
sheet = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1550 520" width="1550" height="520"><rect width="1550" height="520" fill="#CFE6C8"/>']
for i, n in enumerate(names):
    body = open(f'svg/{n}.svg').read()
    import re
    sheet.append(f'<svg x="{10+i*256}" y="10" width="250" height="250" viewBox="0 0 512 512">{re.sub(r"^<svg[^>]*>|</svg>$", "", body)}</svg>')
open('trees_sheet.svg', 'w').write(''.join(sheet) + '</svg>')
print('ok')
