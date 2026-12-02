# Second pass: every remaining garden plant drawn closer to the real species.
import math, random, sys, re
sys.argv = ["x", "svg"]
src = open('trees.py').read().split("for name, body in T.items():")[0]
exec(src)          # brings helpers, leafy(), fig_leaf() and the five trees in T
rnd2 = random.Random(21)

# Olive again: fuller, rounder silver crown over the twisted trunk.
def olive2():
    s = shadow(180)
    s += pa('M222 472 Q206 420 232 386 Q252 356 226 324 Q212 300 236 272 L262 278 Q244 302 262 328 Q288 360 268 396 Q252 432 272 472 Z', '#857D70')
    s += pa('M262 472 Q282 420 260 380 Q244 344 272 314 Q290 292 274 266 L300 272 Q316 300 294 330 Q276 358 292 394 Q306 436 300 472 Z', '#A39A8C')
    s += ln('M236 410 Q248 398 240 376 M282 424 Q268 404 282 384 M250 450 Q262 436 256 420', '#6E675E', 4)
    s += ln('M240 296 Q196 268 160 250', '#857D70', 18) + ln('M288 288 Q336 258 372 246', '#A39A8C', 18) + ln('M262 286 Q264 230 250 196', '#857D70', 15)
    for cx, cy, sp in ((150, 230, 80), (256, 170, 110), (366, 222, 82), (200, 130, 70), (316, 126, 70), (256, 250, 80), (110, 270, 46), (404, 268, 46)):
        s += leafy(cx, cy, 120, sp, 16, 4.5, ('#6F8A62', '#86A078', '#9DB48E', '#B5C8A6', '#C9D8BC'))
    for x, y, c in ((150, 250, '#2F2A20'), (176, 262, '#5A6630'), (226, 200, '#2F2A20'), (296, 226, '#5A6630'), (330, 246, '#2F2A20'), (276, 140, '#5A6630'), (372, 236, '#2F2A20'), (212, 276, '#5A6630'), (190, 150, '#2F2A20'), (330, 150, '#2F2A20'), (256, 196, '#5A6630')):
        s += el(x, y, 8, 11, c) + el(x - 2, y - 4, 2, 3, '#FFFFFF', 0, .5)
    return s
T['plant_olive'] = olive2()

# Date palm: a tall trunk patterned with old leaf bases, a crown of feathery fronds, and heavy
# date bunches hanging on orange stalks.
def frond(x, y, ang, L, c, c2):
    a = math.radians(ang); bend = 0.0018 * L
    pts = []
    for k in range(21):
        t = k / 20
        px = x + L * t * math.cos(a); py = y + L * t * math.sin(a) + 0.45 * L * t * t * max(0.2, abs(math.cos(a)))
        pts.append((px, py))
    o = ln('M' + ' L'.join(f'{px:.0f} {py:.0f}' for px, py in pts), c2, 5)
    for k in range(2, 20):
        px, py = pts[k]; nx, ny = pts[k + 1]
        d = math.atan2(ny - py, nx - px); ll = 34 * (1 - k / 24)
        for side in (-1, 1):
            da = d + side * 1.05
            o += ln(f'M{px:.0f} {py:.0f} L{px + ll * math.cos(da):.0f} {py + ll * math.sin(da) + 6:.0f}', c if k % 2 else c2, 6)
    return o
def palm2():
    s = shadow(130)
    s += pa('M236 472 Q228 330 248 180 L276 180 Q260 330 278 472 Z', '#9A7450')
    for i in range(14):
        y = 452 - i * 20; x = 236 + i * 1.0
        s += ln(f'M{x:.0f} {y} L{x+22:.0f} {y-12} L{x+44:.0f} {y}', '#7E5C3C', 5)
    top = (262, 178)
    for ang, L, c, c2 in ((200, 210, '#3E8E4E', '#2F7A40'), (-20, 210, '#3E8E4E', '#2F7A40'), (160, 200, '#4FA45E', '#3E8E4E'), (20, 200, '#4FA45E', '#3E8E4E'), (230, 180, '#4FA45E', '#3E8E4E'), (-50, 180, '#4FA45E', '#3E8E4E'), (255, 150, '#62B870', '#4FA45E'), (-75, 150, '#62B870', '#4FA45E'), (-90, 130, '#74C67F', '#4FA45E')):
        s += frond(*top, ang, L, c, c2)
    for bx in (226, 298):
        s += ln(f'M262 196 Q{bx} 200 {bx} 236', '#E39A3A', 6)
        for k in range(16):
            x = bx - 22 + (k % 5) * 11 + (k // 5) * 2; y = 232 + (k // 5) * 16 + (k % 2) * 5
            s += el(x, y, 7, 10, '#9A3E1E') + el(x - 2, y - 3, 2, 3, '#D97A48')
    return s
T['plant_date_palm'] = palm2()

# Grapes on a wooden trellis: twisting vine, big lobed leaves, curly tendrils, cone-shaped bunches.
def grapes2():
    s = shadow(190) + ln('M110 470 L110 150', '#A07850', 16) + ln('M402 470 L402 150', '#A07850', 16) + ln('M90 156 L422 156', '#A07850', 16) + ln('M90 214 L422 214', '#A07850', 9)
    s += ln('M200 472 Q180 400 214 340 Q244 290 206 240 Q180 200 240 170 Q300 150 340 180', '#6E4E30', 16) + ln('M214 300 Q290 280 330 230', '#6E4E30', 9)
    for x, y, sz, a, c in ((140, 150, 70, -20, '#4E9046'), (210, 140, 74, 10, '#5EA654'), (290, 140, 74, -10, '#4E9046'), (370, 150, 70, 20, '#5EA654'), (170, 210, 62, 30, '#6CB862'), (340, 210, 62, -30, '#6CB862'), (260, 200, 60, 0, '#5EA654'), (250, 330, 54, 20, '#5EA654')):
        s += fig_leaf(x, y, sz, a, c, '#3F7F3A')
    for d in ('M130 200 q-14 10 -6 22 q10 6 12 -6', 'M390 196 q14 10 6 22 q-10 6 -12 -6', 'M300 300 q16 4 12 18 q-8 8 -14 -2'):
        s += ln(d, '#7FAE5A', 4)
    for bx, by, n in ((190, 236, 5), (300, 236, 5), (246, 262, 4)):
        s += ln(f'M{bx} {by-14} L{bx} {by}', '#6E4E30', 5)
        for r in range(n):
            for k in range(n - r):
                x = bx - (n - 1 - r) * 10 + k * 20; y = by + 8 + r * 18
                s += ci(x, y, 11, '#6A3E8E') + ci(x - 3, y - 4, 3, '#C2A2DC')
    return s
T['plant_grapes'] = grapes2()

# Bottle gourd (dubba, the Prophet's favourite): sprawling vine, soft round leaves, white
# flowers, and pale-green bottle-shaped gourds.
def gourd2():
    s = shadow(210) + ln('M70 450 Q170 380 260 420 Q360 470 450 390', '#4E8F48', 11) + ln('M190 410 Q220 320 300 300 Q340 290 360 250', '#4E8F48', 9)
    for d in ('M360 250 q20 -10 14 -28 q-10 -8 -16 4', 'M90 440 q-18 -10 -10 -26 q12 -4 14 8', 'M450 390 q12 -16 0 -28'):
        s += ln(d, '#7FAE5A', 4)
    for x, y, sz, a in ((120, 380, 100, 0), (240, 330, 110, 20), (360, 370, 96, -10), (310, 262, 80, 0), (440, 330, 70, 0)):
        s += fig_leaf(x, y, sz, a, '#5A9E50', '#3F7F3A')
    for x, y in ((290, 290), (150, 330), (410, 300)):
        s += ''.join(el(x + 12 * math.cos(math.radians(a)), y + 12 * math.sin(math.radians(a)), 11, 8, '#FFFFFF', a) for a in range(0, 360, 72)) + ci(x, y, 5, '#F2D25A')
    def bottle(x, y, sc, rot):
        b = f'M0 -120 Q14 -120 14 -96 Q14 -60 34 -40 Q64 -10 60 30 Q54 76 0 80 Q-54 76 -60 30 Q-64 -10 -34 -40 Q-14 -60 -14 -96 Q-14 -120 0 -120 Z'
        return (f'<g transform="translate({x} {y}) rotate({rot}) scale({sc})">' + pa(b, '#A9C978') + el(-22, 20, 14, 34, '#C9E0A0', 0) + el(-6, -80, 4, 16, '#C9E0A0') + ln('M0 -120 L4 -140', '#6E8A3E', 8) + '</g>')
    s += bottle(214, 410, .78, -12) + bottle(330, 420, .6, 20)
    return s
T['plant_gourd'] = gourd2()

# Cucumber: a climbing vine on a cane, rough heart-shaped leaves, five-petal yellow flowers and
# long bumpy cucumbers with a dried flower at the tip.
def cucumber2():
    s = shadow(180) + ln('M256 472 L256 120', '#B8935E', 9) + ln('M200 472 L230 140 M312 472 L282 140', '#B8935E', 6)
    s += ln('M256 470 Q190 400 222 320 Q250 250 212 200 Q200 160 236 132', '#4E8F48', 8) + ln('M256 460 Q330 380 296 300 Q272 230 310 180 Q326 150 290 126', '#4E8F48', 8)
    for x, y, sz, a in ((196, 186, 64, -20), (320, 170, 64, 20), (204, 286, 70, -10), (310, 280, 70, 10), (220, 380, 66, -20), (300, 390, 66, 20), (256, 230, 54, 0)):
        s += fig_leaf(x, y, sz, a, '#4E9A4A', '#2F6E30')
    for d in ('M236 132 q-20 -6 -16 -22 q12 -6 14 6', 'M290 126 q20 -4 18 -20 q-12 -8 -16 4'):
        s += ln(d, '#7FAE5A', 3)
    for x, y in ((236, 240), (282, 330), (180, 340)):
        s += ''.join(el(x + 10 * math.cos(math.radians(a)), y + 10 * math.sin(math.radians(a)), 9, 6, '#F7C948', a) for a in range(0, 360, 72)) + ci(x, y, 4, '#E8A93A')
    for x, y, a in ((176, 300, 8), (334, 312, -8), (262, 410, 0)):
        s += (f'<g transform="translate({x} {y}) rotate({a})">' + rr(-16, -58, 32, 116, 16, '#2F7A34') + rr(-9, -48, 8, 90, 4, '#6CB862')
              + ''.join(ci(dx, dy, 2.5, '#CFE6A8') for dx, dy in ((-8, -34), (6, -16), (-6, 4), (8, 22), (-4, 40))) + ln('M0 -58 L0 -68', '#4E8F48', 5) + ci(0, 60, 4, '#D9B04A') + '</g>')
    return s
T['plant_cucumber'] = cucumber2()

# Black seed (Nigella sativa): fine thread-like feathery leaves, pale blue-white five-petal
# flowers with a green crown of styles, and puffed, horned seed pods.
def nigella2():
    s = shadow(150)
    stems = ((176, 210), (220, 160), (256, 140), (294, 166), (336, 214), (240, 250), (286, 246))
    for i, (x1, y1) in enumerate(stems):
        s += ln(f'M256 472 Q{(256+x1)/2:.0f} {(472+y1)/2+30:.0f} {x1} {y1}', '#6AA05A', 5)
        for k in range(5):
            t = .3 + k * .13; px = 256 + (x1 - 256) * t; py = 472 + (y1 - 472) * t
            for side in (-1, 1):
                s += ln(f'M{px:.0f} {py:.0f} q{side*14} -6 {side*26} -22 M{px:.0f} {py:.0f} q{side*20} 2 {side*32} -6', '#8CC07A', 2)
    for x, y in stems[:5]:
        s += ''.join(el(x + 16 * math.cos(math.radians(a)), y + 16 * math.sin(math.radians(a)), 15, 10, '#D6E4F7', a) for a in range(-90, 270, 72))
        s += ''.join(el(x + 16 * math.cos(math.radians(a)), y + 16 * math.sin(math.radians(a)), 8, 4, '#A9C2EA', a) for a in range(-90, 270, 72))
        s += ci(x, y, 7, '#7EA36A') + ''.join(ln(f'M{x} {y} l{8*math.cos(math.radians(a)):.0f} {8*math.sin(math.radians(a)) - 6:.0f}', '#4E7A4A', 2) for a in (-150, -110, -70, -30))
    for x, y in stems[5:]:
        s += el(x, y, 16, 20, '#9CB86A') + ''.join(ln(f'M{x+dx} {y-16} l{dx*.6:.0f} -20', '#7E9A4E', 3) for dx in (-10, -4, 4, 10)) + ln(f'M{x} {y-18} L{x} {y+18}', '#7E9A4E', 2)
    return s
T['plant_black_seed'] = nigella2()

# Mustard: a tall, branching plant with big wavy leaves low down and loose sprays of small
# four-petal yellow flowers, with thin seed pods below them.
def mustard2():
    s = shadow(150)
    for x1, y1 in ((256, 130), (196, 170), (316, 176), (160, 230), (352, 236)):
        s += ln(f'M256 472 Q{(256+x1)/2:.0f} {(472+y1)/2+20:.0f} {x1} {y1}', '#6AA05A', 7)
        for k in range(4):
            t = .55 + k * .09; px = 256 + (x1 - 256) * t; py = 472 + (y1 - 472) * t
            s += ln(f'M{px:.0f} {py:.0f} l{(-1)**k*22} -10', '#8CB86A', 3)
        for k in range(9):
            a = math.radians(-90 + (k - 4) * 26); r = 14 + (k % 3) * 8
            x = x1 + r * math.cos(a); y = y1 + r * math.sin(a) + 10
            s += ''.join(ci(x + 5 * math.cos(math.radians(b)), y + 5 * math.sin(math.radians(b)), 4.5, '#F7D23A') for b in (45, 135, 225, 315)) + ci(x, y, 2, '#D99A2A')
    for x, y, a in ((196, 420, -30), (316, 420, 30), (216, 370, -40), (296, 372, 40)):
        s += leaf(x, y, 60, 30, a, '#5EA654', '#3F7F3A')
    return s
T['plant_mustard'] = mustard2()

# Ginger: knobbly tan rhizome at the soil with reed-like stems of long narrow leaves.
def ginger2():
    s = shadow(170) + pa('M140 470 Q132 436 168 428 Q182 400 214 414 Q236 392 262 412 Q290 396 312 414 Q346 404 362 432 Q384 470 344 476 Z', '#D9B07A')
    s += ''.join(el(x, y, 15, 10, '#C99A60') + ln(f'M{x-10} {y} q10 4 20 0', '#B8874E', 2) for x, y in ((184, 446), (246, 436), (306, 440), (340, 456)))
    for x, h, a in ((196, 300, -24), (230, 340, -8), (266, 360, 6), (304, 320, 22)):
        s += ln(f'M{x} 422 L{x+a} {422-h}', '#6E9A4E', 8)
        for k in range(6):
            t = (k + 1) / 7; px = x + a * t; py = 422 - h * t; side = (-1) ** k
            s += leaf(px + side * 40, py - 8, 50, 9, side * 18, '#5E9A4E', '#3F7A3A')
    return s
T['plant_ginger'] = ginger2()

# Basil (rayhan): a bushy herb of glossy, cupped oval leaves in pairs, topped with spikes of
# small white-purple flowers.
def basil2():
    s = shadow(150)
    for x1, y1 in ((190, 200), (256, 150), (322, 200), (220, 260), (292, 260)):
        s += ln(f'M256 472 Q{(256+x1)/2:.0f} {(472+y1)/2+30:.0f} {x1} {y1}', '#5E8A4A', 8)
        for k in range(5):
            t = .35 + k * .14; px = 256 + (x1 - 256) * t; py = 472 + (y1 - 472) * t
            for side in (-1, 1):
                s += leaf(px + side * 26, py, 30, 18, side * 30, '#4E9E52' if k % 2 else '#62B464', '#3A7E40')
    for x1, y1 in ((190, 200), (256, 150), (322, 200)):
        s += ln(f'M{x1} {y1} L{x1} {y1-60}', '#6E8A4A', 5)
        for k in range(6):
            y = y1 - 8 - k * 10
            s += el(x1 - 7, y, 6, 4, '#F2EAF7') + el(x1 + 7, y, 6, 4, '#D9C2EA')
    return s
T['plant_basil'] = basil2()

# Wheat: a clump of golden stalks with long leaves and plump bearded ears.
def wheat2():
    s = shadow(160)
    for x1, a in ((166, -18), (204, -9), (240, -3), (276, 3), (312, 9), (348, 18), (226, -6), (290, 6)):
        top = 110 + abs(x1 - 256) * .45
        s += ln(f'M256 472 Q{(256+x1)/2:.0f} 330 {x1} {top+96:.0f}', '#C9A74A', 6)
        for k in range(7):
            y = top + 96 - k * 14
            s += el(x1 - 8, y, 7, 12, '#E3B44E', -26) + el(x1 + 8, y, 7, 12, '#EDC560', 26)
            s += ln(f'M{x1-12} {y-8} l{-14+a*.4:.0f} -30 M{x1+12} {y-8} l{14+a*.4:.0f} -30', '#E8CF8A', 1.6)
        s += ln(f'M{x1} {top:.0f} L{x1+a*.6:.0f} {top-38:.0f}', '#E8CF8A', 2)
    for x, a in ((210, -30), (300, 30), (240, -14), (276, 14)):
        s += leaf(x, 400, 70, 10, a - 60 if a < 0 else a + 60, '#A9B860', '#8A9A48')
    return s
T['plant_wheat'] = wheat2()

for name, body in T.items():
    open(f'svg/{name}.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">{body}</svg>')
names = list(T.keys())
sheet = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 2100 900" width="2100" height="900"><rect width="2100" height="900" fill="#CFE6C8"/>']
for i, n in enumerate(names):
    body = re.sub(r"^<svg[^>]*>|</svg>$", "", open(f'svg/{n}.svg').read())
    sheet.append(f'<svg x="{10+(i%7)*298}" y="{10+(i//7)*440}" width="290" height="290" viewBox="0 0 512 512">{body}</svg>')
open('all_sheet.svg', 'w').write(''.join(sheet) + '</svg>')
print(names)
