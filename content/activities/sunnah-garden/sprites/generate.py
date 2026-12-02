# The Sunnah garden's drawings: plants, seeds, sprouts, props and harvest icons, 512x512 each.
# Same flat, rounded style as the Quran zoo. No people, faces or hands.
import math, random, sys
out = sys.argv[1]
rnd = random.Random(4)
def el(cx, cy, rx, ry, c, rot=0, o=1):
    t = f' transform="rotate({rot:.0f} {cx:.0f} {cy:.0f})"' if rot else ''
    return f'<ellipse cx="{cx:.0f}" cy="{cy:.0f}" rx="{rx:.0f}" ry="{ry:.0f}" fill="{c}"{t}' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def ci(cx, cy, r, c, o=1): return el(cx, cy, r, r, c, 0, o)
def ln(d, c, w): return f'<path d="{d}" stroke="{c}" stroke-width="{w:.0f}" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
def pa(d, c, o=1): return f'<path d="{d}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def rr(x, y, w, h, r, c): return f'<rect x="{x:.0f}" y="{y:.0f}" width="{w:.0f}" height="{h:.0f}" rx="{r:.0f}" fill="{c}"/>'
def shadow(w=170, y=476): return el(256, y, w, 16, '#000000', 0, .1)
def leaf(cx, cy, l, w, a, c, vein='#3F934A'):
    s = el(cx, cy, l, w, c, a)
    dx, dy = math.cos(math.radians(a)) * l * .8, math.sin(math.radians(a)) * l * .8
    return s + ln(f'M{cx-dx:.0f} {cy-dy:.0f} L{cx+dx:.0f} {cy+dy:.0f}', vein, 4)
def crown(cx, cy, r, d='#4E9A52', m='#62B060', l='#7FC678'):
    return ci(cx - r * .55, cy + r * .18, r * .62, d) + ci(cx + r * .55, cy + r * .18, r * .62, d) + ci(cx, cy - r * .1, r * .8, m) + ci(cx - r * .3, cy - r * .42, r * .38, l)
def trunk(x0, y0, x1, y1, w=34, c='#8F6440'): return ln(f'M{x0} {y0} Q{(x0+x1)/2+8} {(y0+y1)/2} {x1} {y1}', c, w)
def fruits(pts, r, c, hi='#FFFFFF'):
    return ''.join(ci(x, y, r, c) + ci(x - r * .35, y - r * .35, r * .3, hi, .6) for x, y in pts)

A = {}
# ---- grown plants (bottom at y 470: they stand on their plot)
def palm(dates=True):
    s = shadow(130) + ln('M256 470 Q236 330 262 160', '#A27852', 40) + ''.join(ln(f'M{240-i*2} {430-i*58} L{276-i*2} {422-i*58}', '#8A6440', 7) for i in range(5))
    top = (262, 160)
    for a, c in ((200, '#3F9A52'), (340, '#3F9A52'), (160, '#55B866'), (20, '#55B866'), (235, '#55B866'), (305, '#3F9A52'), (270, '#6BCB79'), (180, '#3F9A52'), (0, '#3F9A52')):
        ex, ey = top[0] + 200 * math.cos(math.radians(a)), top[1] + 200 * math.sin(math.radians(a)) + 50
        mx, my = top[0] + 110 * math.cos(math.radians(a - 16)), top[1] + 110 * math.sin(math.radians(a - 16)) - 40
        s += pa(f'M{top[0]} {top[1]} Q{mx:.0f} {my:.0f} {ex:.0f} {ey:.0f} Q{(mx+top[0])/2:.0f} {(my+top[1])/2+30:.0f} {top[0]} {top[1]} Z', c)
    if dates:
        for k in range(14):
            x = 222 + (k % 5) * 18 + (k // 5) * 6; y = 196 + (k // 5) * 22
            s += el(x, y, 9, 13, '#9A4A22') + el(x - 3, y - 4, 3, 4, '#D07A48')
    return s
A['plant_date_palm'] = palm()
A['plant_olive'] = shadow(160) + trunk(256, 470, 250, 300, 36, '#8E7A5E') + ln('M252 330 Q210 300 190 270', '#8E7A5E', 18) + ln('M254 320 Q300 296 318 262', '#8E7A5E', 18) + crown(256, 200, 150, '#7E9A6A', '#93AE7C', '#ADC596') + ''.join(leaf(x, y, 18, 6, a, '#B9CFA3', '#7E9A6A') for x, y, a in ((150, 200, -30), (200, 120, 20), (320, 130, -20), (360, 220, 30), (250, 260, 0))) + fruits(((170, 230), (230, 180), (300, 210), (340, 250), (270, 130), (210, 260)), 11, '#556B2F')
def fig():
    s = shadow(160) + trunk(256, 470, 254, 290, 34, '#A08870') + crown(256, 210, 140, '#4E8F48', '#5EA654', '#76BC68')
    for x, y, a in ((150, 220, -20), (360, 220, 20), (210, 140, -10), (310, 150, 15), (256, 250, 0)):
        s += pa(f'M{x} {y} q-34 -10 -40 -40 q20 4 30 -10 q-6 -26 16 -40 q12 20 4 40 q22 -6 34 10 q-12 26 -44 40 Z', '#3F7F3A', .9)
    return s + ''.join(el(x, y, 16, 20, '#7A4A8C') + el(x - 4, y - 8, 4, 5, '#B98AC9') + ln(f'M{x} {y-20} L{x} {y-28}', '#4E8F48', 5) for x, y in ((180, 250), (240, 190), (300, 240), (340, 190), (220, 270)))
A['plant_fig'] = fig()
def pomegranate():
    s = shadow(150) + trunk(256, 470, 250, 300, 30, '#8E6A4A') + ln('M252 330 Q220 300 200 280', '#8E6A4A', 14) + crown(256, 210, 140, '#3F8F4A', '#52A65A', '#6CBE6C')
    for x, y in ((180, 250), (250, 190), (320, 240), (290, 300), (200, 300)):
        s += ci(x, y, 24, '#D9363E') + ci(x - 7, y - 8, 7, '#F08A8E') + pa(f'M{x-8} {y-22} L{x-10} {y-34} L{x} {y-26} L{x+10} {y-34} L{x+8} {y-22} Z', '#A8262D')
    return s
A['plant_pomegranate'] = pomegranate()
A['plant_lote'] = shadow(170) + trunk(256, 470, 256, 290, 40, '#7E5E40') + ln('M256 320 Q210 280 180 266', '#7E5E40', 18) + ln('M256 310 Q306 270 334 260', '#7E5E40', 18) + crown(256, 196, 160, '#3F8A4E', '#4E9E5C', '#6CB874') + fruits(((170, 220), (220, 160), (290, 170), (340, 230), (250, 250), (200, 270), (310, 270), (256, 110)), 12, '#E8A93A')
def grapes():
    s = shadow(180) + ln('M120 470 L120 170', '#A07850', 16) + ln('M392 470 L392 170', '#A07850', 16) + ln('M100 176 L412 176', '#A07850', 16) + ln('M100 236 L412 236', '#A07850', 10)
    s += ln('M150 470 Q130 360 170 300 Q210 230 160 180 Q230 140 300 190 Q370 240 340 180', '#7A5A36', 12)
    for x, y, a in ((150, 160, -20), (220, 150, 10), (300, 160, -10), (370, 160, 20), (190, 220, 30), (330, 220, -30), (260, 210, 0)):
        s += leaf(x, y, 40, 30, a, '#5EA654', '#3F7F3A')
    for bx, by in ((200, 250), (300, 250), (250, 300)):
        for r in range(4):
            for k in range(4 - r):
                s += ci(bx - (3 - r) * 11 + k * 22, by + r * 20, 12, '#7A4A9E') + ci(bx - (3 - r) * 11 + k * 22 - 4, by + r * 20 - 4, 3, '#C2A2DC')
    return s
A['plant_grapes'] = grapes()
def gourd():
    s = shadow(200) + ln('M80 450 Q200 390 300 430 Q400 470 440 400', '#4E8F48', 12) + ln('M200 420 Q230 330 300 300', '#4E8F48', 10)
    for x, y, r in ((120, 380, 70), (230, 330, 80), (350, 360, 70), (300, 260, 56)):
        s += ci(x, y, r, '#4E9A52') + ci(x - r * .3, y - r * .3, r * .5, '#62B060') + ln(f'M{x} {y} L{x-r*.6:.0f} {y-r*.4:.0f} M{x} {y} L{x+r*.5:.0f} {y-r*.5:.0f}', '#3F7F3A', 4)
    s += pa('M180 460 Q150 400 190 380 Q210 340 240 360 Q270 380 260 420 Q256 470 200 470 Z', '#D9C26A') + el(214, 400, 14, 30, '#EBD98A') + pa('M330 470 Q300 430 330 410 Q360 400 380 430 Q392 470 350 474 Z', '#E39A3A') + ln('M226 360 L232 340', '#7A5A36', 6)
    s += ''.join(ci(x, y, 10, '#F7C948') for x, y in ((280, 300), (150, 340)))
    return s
A['plant_gourd'] = gourd()
def cucumber():
    s = shadow(180) + ln('M256 470 L256 140', '#A07850', 10) + ln('M256 470 Q180 380 210 280 Q240 200 200 150', '#4E8F48', 9) + ln('M256 460 Q330 370 300 270 Q280 200 320 150', '#4E8F48', 9)
    for x, y, a in ((200, 180, -30), (320, 170, 30), (210, 270, -20), (300, 270, 20), (230, 360, -30), (290, 370, 30)):
        s += leaf(x, y, 40, 32, a, '#5EA654', '#3F7F3A')
    for x, y, a in ((180, 320, 10), (330, 330, -10), (250, 410, 0)):
        s += el(x, y, 18, 50, '#3F8A3E', a) + el(x - 4, y - 10, 6, 30, '#7CC46B', a) + ''.join(ci(x + dx, y + dy, 2.5, '#2F6A2E') for dx, dy in ((-6, -20), (6, 0), (-4, 20)))
    return s + ''.join(ci(x, y, 12, '#F7C948') + ci(x, y, 4, '#F2A65A') for x, y in ((230, 230), (290, 220)))
A['plant_cucumber'] = cucumber()
def nigella():
    s = shadow(150)
    for x0, x1, h in ((210, 180, 250), (256, 256, 300), (300, 330, 260), (230, 220, 200), (280, 300, 210)):
        s += ln(f'M256 470 Q{(256+x1)/2} {470-h*.5} {x1} {470-h}', '#5E9A58', 7)
        for k in range(4): s += ln(f'M{x1+(k-1.5)*6:.0f} {470-h*.6+k*20:.0f} l{(-1)**k*22} -18', '#7FB86A', 3)
        y = 470 - h
        s += ''.join(el(x1 + 18 * math.cos(math.radians(a)), y + 18 * math.sin(math.radians(a)), 14, 9, '#A9C7EC', a) for a in range(0, 360, 72)) + ci(x1, y, 9, '#5E7FB5')
    return s + el(330, 330, 14, 18, '#6E9A5A')
A['plant_black_seed'] = nigella()
def mustard():
    s = shadow(150) + ln('M256 470 L256 180', '#5E9A58', 10)
    for y, d in ((420, -1), (390, 1), (350, -1), (310, 1)): s += leaf(256 + d * 50, y, 50, 24, d * 25, '#6AAE5A')
    for x, y in ((256, 170), (200, 210), (312, 214), (230, 240), (290, 250), (180, 260), (330, 270)):
        s += ln(f'M256 {y+60} L{x} {y}', '#5E9A58', 5) + ''.join(ci(x + 12 * math.cos(math.radians(a)), y + 12 * math.sin(math.radians(a)), 8, '#F7D24A') for a in (0, 90, 180, 270)) + ci(x, y, 5, '#E8A93A')
    return s
A['plant_mustard'] = mustard()
def ginger():
    s = shadow(160) + pa('M150 470 Q140 430 180 420 Q200 390 240 410 Q270 390 300 410 Q340 400 360 430 Q380 470 340 474 Z', '#D9B07A') + ''.join(el(x, y, 14, 10, '#C99A60') for x, y in ((200, 440), (280, 430), (330, 450)))
    for x, h, a in ((210, 300, -10), (250, 340, 0), (290, 310, 10)):
        s += ln(f'M{x} 420 L{x+a} {420-h}', '#5E9A58', 8)
        for k in range(5): s += leaf(x + a * k / 5 + (-1) ** k * 30, 400 - k * 56, 34, 10, (-1) ** k * 30, '#6AAE5A')
    return s
A['plant_ginger'] = ginger()
def basil():
    s = shadow(150)
    for x, y, r in ((180, 380, 70), (330, 380, 70), (256, 300, 90), (200, 250, 60), (310, 250, 60), (256, 190, 60)):
        s += ''.join(leaf(x + r * .6 * math.cos(math.radians(a)), y + r * .5 * math.sin(math.radians(a)), r * .45, r * .26, a, '#4EA65A' if k % 2 else '#66BE6A', '#3F8A48') for k, a in enumerate(range(0, 360, 60)))
    return s + ln('M256 470 L256 400', '#5E9A58', 10) + ''.join(ci(x, y, 7, '#FFFFFF') for x, y in ((256, 130), (200, 190), (312, 190)))
A['plant_basil'] = basil()
def arak():
    s = shadow(170)
    for x1, y1 in ((150, 230), (200, 160), (256, 140), (312, 160), (362, 230), (230, 260), (290, 250)):
        s += ln(f'M256 470 Q{(256+x1)/2:.0f} {(470+y1)/2+30:.0f} {x1} {y1}', '#9A7A56', 14 if y1 < 200 else 10)
    for x, y in ((150, 230), (200, 160), (256, 140), (312, 160), (362, 230), (230, 260), (290, 250), (180, 300), (330, 300)):
        s += ''.join(leaf(x + 26 * math.cos(math.radians(a)), y + 20 * math.sin(math.radians(a)), 22, 9, a, '#8CB86A', '#5E8A48') for a in (0, 70, 140, 210, 280))
    return s + fruits(((160, 260), (300, 180), (350, 260), (230, 200)), 7, '#C9566A')
A['plant_arak'] = arak()
def wheat():
    s = shadow(160)
    for x1, a in ((170, -16), (210, -8), (256, 0), (300, 8), (340, 16), (230, -4), (280, 4)):
        top = 120 + abs(x1 - 256) * .4
        s += ln(f'M256 470 Q{(256+x1)/2:.0f} 330 {x1} {top+90:.0f}', '#C9A74A', 8)
        for k in range(6):
            y = top + 90 - k * 16
            s += el(x1 - 9, y, 8, 13, '#E8C25A', -24) + el(x1 + 9, y, 8, 13, '#E8C25A', 24)
        s += ln(f'M{x1} {top:.0f} L{x1+a*.6:.0f} {top-34:.0f}', '#D9B24E', 3)
    return s
A['plant_wheat'] = wheat()

# ---- sprouts (small, from the plot's middle)
A['sprout_palm'] = shadow(80, 480) + ln('M256 470 L256 340', '#8FB85E', 12) + ''.join(pa(f'M256 340 Q{256+80*math.cos(math.radians(a)):.0f} {340+80*math.sin(math.radians(a))-30:.0f} {256+120*math.cos(math.radians(a)):.0f} {340+120*math.sin(math.radians(a))+10:.0f} Q{256+60*math.cos(math.radians(a)):.0f} {340+60*math.sin(math.radians(a)):.0f} 256 340 Z', '#5EAE5A') for a in (200, 250, 290, 340))
A['sprout_tree'] = shadow(80, 480) + ln('M256 470 Q248 400 256 330', '#8F6A44', 12) + leaf(210, 330, 50, 26, -30, '#5EAE5A') + leaf(300, 320, 50, 26, 30, '#6CBE66') + leaf(256, 290, 40, 22, -80, '#7FC678')
A['sprout_vine'] = shadow(80, 480) + ln('M256 470 Q240 400 270 360 Q300 320 260 290 Q232 270 254 250', '#5E9A58', 10) + leaf(210, 380, 46, 34, -20, '#5EAE5A') + leaf(306, 340, 44, 32, 20, '#6CBE66') + ln('M262 300 q30 -10 26 -30 q-4 -14 -16 -8', '#7FB86A', 5)
A['sprout_herb'] = shadow(80, 480) + ln('M256 470 L256 370', '#6AAE5A', 10) + leaf(206, 360, 50, 22, -24, '#6CBE66') + leaf(306, 360, 50, 22, 24, '#5EAE5A')
A['sprout_grass'] = shadow(80, 480) + ''.join(pa(f'M{x-12} 470 Q{x+l*.4} 400 {x+l} {470-h} Q{x+l*.6+6} {470-h*.5} {x+12} 470 Z', '#7CC46B') for x, h, l in ((210, 150, -16), (240, 190, -6), (270, 200, 6), (300, 160, 16)))

# ---- seeds (shown on the packet and dragged into the soil)
def seeds(pts, rx, ry, c, hi, rot=0):
    return ''.join(el(x, y, rx, ry, c, rot + (i * 23 % 40) - 20) + el(x - rx * .25, y - ry * .3, rx * .3, ry * .25, hi, rot, .7) for i, (x, y) in enumerate(pts))
three = ((206, 280), (300, 270), (256, 320))
five = ((180, 250), (256, 230), (330, 256), (214, 320), (300, 326))
many = [(256 + 90 * math.cos(a) * r, 280 + 70 * math.sin(a) * r) for a, r in ((i * 2.4, (i % 4 + 1) / 4) for i in range(14))]
A['seed_date'] = seeds(three, 26, 54, '#8A5A34', '#B9865A', 70)
A['seed_olive'] = seeds(three, 34, 48, '#6B6A3A', '#A3A06A', 30)
A['seed_fig'] = seeds(many, 9, 12, '#D9B47A', '#FFF0CC')
A['seed_pomegranate'] = seeds(five, 22, 30, '#D9363E', '#F7A8AC', 20)
A['seed_lote'] = seeds(three, 34, 34, '#A87A4A', '#D9B07A')
A['seed_grape'] = seeds(five, 18, 28, '#9A7A4A', '#D9B07A', 15)
A['seed_gourd'] = seeds(five, 22, 40, '#EADBB0', '#FFFFFF', 30)
A['seed_cucumber'] = seeds(five, 16, 34, '#F0E6C8', '#FFFFFF', 40)
A['seed_black'] = seeds(many, 10, 14, '#2B2F3A', '#6B7280', 30)
A['seed_mustard'] = seeds(many, 11, 11, '#D9A83A', '#F7D27A')
A['seed_ginger'] = pa('M150 300 Q140 250 190 240 Q210 200 250 220 Q290 196 320 230 Q370 230 360 290 Q350 330 300 320 Q260 344 220 320 Q170 336 150 300 Z', '#D9B07A') + ''.join(el(x, y, 12, 8, '#C99A60') for x, y in ((200, 270), (270, 250), (320, 290)))
A['seed_basil'] = seeds(many, 9, 13, '#2E2A2A', '#5A5250', 20)
A['seed_arak'] = seeds(five, 24, 24, '#8A6A4A', '#C9A57C')
A['seed_wheat'] = seeds(five, 18, 34, '#E3B85A', '#F7DB94', 25)

# ---- props
A['garden_plot'] = el(256, 330, 220, 110, '#7A5236') + el(256, 312, 200, 86, '#9A6A44') + ''.join(ln(f'M{120+i*68} {300+(i%2)*8} q34 -16 68 0', '#7A5236', 8) for i in range(4)) + ''.join(ci(x, y, 6, '#6E4A30') for x, y in ((150, 340), (360, 330), (256, 360)))
A['garden_packet'] = el(256, 476, 130, 14, '#000000', 0, .1) + pa('M140 120 L372 120 L392 470 L120 470 Z', '#F2E2B8') + pa('M140 120 L372 120 L380 190 L132 190 Z', '#E3C88A') + ''.join(ln(f'M{150+i*30} 122 l10 -16', '#E3C88A', 10) for i in range(8)) + rr(170, 240, 172, 172, 86, '#FFFFFF') + ln('M150 440 L362 440', '#E3C88A', 10)
A['garden_can'] = el(256, 476, 160, 14, '#000000', 0, .1) + ln('M330 260 L440 170', '#4A9BD6', 26) + el(450, 160, 34, 22, '#3A86C4', -40) + ''.join(ci(450 + 14 * math.cos(math.radians(a)), 160 + 10 * math.sin(math.radians(a)), 3, '#BFE0F5') for a in range(0, 360, 60)) + rr(110, 220, 240, 240, 60, '#5AAEE6') + rr(110, 220, 240, 70, 40, '#7DC2EE') + ln('M150 230 Q230 100 310 230', '#3A86C4', 22) + rr(110, 330, 240, 24, 6, '#3A86C4')
A['garden_sun'] = ''.join(pa(f'M{256+110*math.cos(math.radians(a-10)):.0f} {256+110*math.sin(math.radians(a-10)):.0f} L{256+200*math.cos(math.radians(a)):.0f} {256+200*math.sin(math.radians(a)):.0f} L{256+110*math.cos(math.radians(a+10)):.0f} {256+110*math.sin(math.radians(a+10)):.0f} Z', '#F7B733') for a in range(0, 360, 30)) + ci(256, 256, 120, '#F7C948') + ci(256, 256, 100, '#FAD96A') + ci(216, 216, 30, '#FFF0B0')
A['garden_basket'] = el(256, 470, 170, 14, '#000000', 0, .1) + ln('M130 250 Q256 60 382 250', '#9A6A3A', 22) + pa('M90 240 L422 240 L380 450 L132 450 Z', '#C28A55') + ''.join(ln(f'M{96+i*6} {270+i*34} L{416-i*6} {270+i*34}', '#9A6A3A', 8) for i in range(6)) + ''.join(ln(f'M{140+i*58} 244 L{150+i*48} 448', '#9A6A3A', 6) for i in range(5)) + rr(80, 226, 352, 30, 14, '#A87440')

# ---- harvest icons
A['harvest_dates'] = ''.join(el(x, y, 34, 54, '#9A4A22', r) + el(x - 10, y - 18, 10, 16, '#D07A48', r) for x, y, r in ((200, 280, -20), (300, 270, 20), (256, 330, 0)))
A['harvest_olives'] = ''.join(el(x, y, 40, 52, c, r) + el(x - 12, y - 18, 10, 14, '#C7D59A', r) for x, y, r, c in ((200, 290, -20, '#6B7A2F'), (310, 280, 20, '#3E4A22'), (256, 340, 0, '#556B2F'))) + leaf(256, 210, 70, 22, -10, '#93AE7C', '#6E8A58')
A['harvest_figs'] = ''.join(pa(f'M{x} {y-70} Q{x+60} {y} {x+40} {y+40} Q{x} {y+70} {x-40} {y+40} Q{x-60} {y} {x} {y-70} Z', '#7A4A8C') + el(x - 14, y - 10, 10, 18, '#B98AC9') for x, y in ((210, 300), (310, 290))) + ln('M210 230 L216 206 M310 220 L304 196', '#4E8F48', 8)
A['harvest_pomegranates'] = ci(256, 290, 120, '#D9363E') + ci(220, 250, 30, '#F08A8E') + pa('M226 176 L220 140 L246 166 L256 132 L266 166 L292 140 L286 176 Z', '#A8262D')
A['harvest_grapes'] = ''.join(ci(256 - (3 - r) * 26 + k * 52, 190 + r * 46, 28, '#7A4A9E') + ci(256 - (3 - r) * 26 + k * 52 - 8, 182 + r * 46, 8, '#C2A2DC') for r in range(4) for k in range(4 - r)) + leaf(220, 140, 60, 40, -20, '#5EA654') + ln('M256 160 L262 112', '#7A5A36', 10)
A['harvest_gourd'] = pa('M200 460 Q140 380 200 330 Q190 230 256 220 Q322 230 312 330 Q372 380 312 460 Z', '#D9C26A') + el(230, 330, 20, 70, '#EBD98A') + ln('M256 222 L262 180', '#7A5A36', 14)
A['harvest_cucumbers'] = ''.join(el(x, y, 46, 130, '#3F8A3E', r) + el(x - 12, y - 20, 14, 80, '#7CC46B', r) + ''.join(ci(x + dx, y + dy, 5, '#2F6A2E') for dx, dy in ((-10, -50), (12, 0), (-8, 50))) for x, y, r in ((210, 280, -14), (300, 280, 14)))
A['harvest_ginger'] = A['seed_ginger']
A['harvest_wheat'] = ''.join(ln(f'M256 470 L{x} 160', '#C9A74A', 8) + ''.join(el(x - 9 + (256 - x) * k / 22, 160 + k * 22 + 20, 9, 15, '#E8C25A', -24) + el(x + 9 + (256 - x) * k / 22, 160 + k * 22 + 20, 9, 15, '#E8C25A', 24) for k in range(5)) for x in (196, 256, 316)) + ln('M220 400 L292 400', '#B07A4A', 14)
for name, body in A.items():
    open(f'{out}/{name}.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">{body}</svg>')
names = sorted(A, key=lambda n: (n.split('_')[0] != 'plant', n.split('_')[0] != 'sprout', n.split('_')[0] != 'seed', n))
cols = 8
sheet = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {cols*200+10} {((len(names)+cols-1)//cols)*200+10}" width="{cols*200+10}" height="{((len(names)+cols-1)//cols)*200+10}"><rect width="100%" height="100%" fill="#CFE6C8"/>']
for i, n in enumerate(names):
    sheet.append(f'<svg x="{10+(i%cols)*200}" y="{10+(i//cols)*200}" width="190" height="190" viewBox="0 0 512 512">{A[n]}</svg>')
open(f'{out}/../sheet.svg', 'w').write(''.join(sheet) + '</svg>')
print(len(A), ((len(names)+cols-1)//cols))
