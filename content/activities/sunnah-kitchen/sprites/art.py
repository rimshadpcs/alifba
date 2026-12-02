# The Sunnah kitchen's placeholder drawings, 512x512 each: food, dishes, recipe cards, tools, doors.
# Flat and rounded like the Quran zoo and the Sunnah garden. No people, faces or hands.
import math, random, re, sys
rnd = random.Random(7)
def el(cx, cy, rx, ry, c, rot=0, o=1):
    t = f' transform="rotate({rot:.0f} {cx:.0f} {cy:.0f})"' if rot else ''
    return f'<ellipse cx="{cx:.0f}" cy="{cy:.0f}" rx="{rx:.0f}" ry="{ry:.0f}" fill="{c}"{t}' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def ci(cx, cy, r, c, o=1): return el(cx, cy, r, r, c, 0, o)
def ln(d, c, w, o=1): return f'<path d="{d}" stroke="{c}" stroke-width="{w:.0f}" fill="none" stroke-linecap="round" stroke-linejoin="round"' + (f' stroke-opacity="{o}"' if o < 1 else '') + '/>'
def pa(d, c, o=1): return f'<path d="{d}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def rr(x, y, w, h, r, c, o=1): return f'<rect x="{x:.0f}" y="{y:.0f}" width="{w:.0f}" height="{h:.0f}" rx="{r:.0f}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def shadow(w=170, y=470): return el(256, y, w, 16, '#000000', 0, .12)
def hi(cx, cy, rx, ry, rot=0, o=.45): return el(cx, cy, rx, ry, '#FFFFFF', rot, o)
A = {}

# ---- food: single things ------------------------------------------------------------
def date(x, y, s=1, rot=0, c='#8A3E1C'):
    return el(x, y, 34 * s, 56 * s, c, rot) + hi(x - 10 * s, y - 20 * s, 8 * s, 16 * s, rot) + ln(f'M{x} {y-50*s:.0f} l0 -10', '#5C2A12', 5 * s)
A['food_dates'] = shadow(140) + date(200, 330, 1.2, -20) + date(300, 330, 1.2, 18) + date(252, 270, 1.25, 0, '#9A4A22')
# One date, for a step that hands them over one at a time (the iftar plate takes three)
A['food_date'] = shadow(84, 432) + date(256, 300, 2.4, -14)
A['food_cucumber'] = shadow(170) + el(256, 300, 190, 62, '#3E8A3E', -12) + el(240, 284, 150, 26, '#62B058', -12) + ''.join(ci(x, y, 5, '#CFE6A8') for x, y in ((150, 320), (210, 300), (270, 286), (330, 272), (190, 330), (300, 300))) + el(436, 262, 16, 18, '#D9B04A', -12)
def gourd_body(x, y, s=1, c='#A9C978'):
    return (pa(f'M{x} {y-150*s} Q{x+18*s} {y-150*s} {x+18*s} {y-120*s} Q{x+18*s} {y-80*s} {x+46*s} {y-56*s} Q{x+90*s} {y-16*s} {x+84*s} {y+34*s} Q{x+76*s} {y+96*s} {x} {y+100*s} Q{x-76*s} {y+96*s} {x-84*s} {y+34*s} Q{x-90*s} {y-16*s} {x-46*s} {y-56*s} Q{x-18*s} {y-80*s} {x-18*s} {y-120*s} Q{x-18*s} {y-150*s} {x} {y-150*s} Z', c)
            + hi(x - 34 * s, y + 20 * s, 18 * s, 44 * s) + ln(f'M{x} {y-150*s} L{x+6*s} {y-176*s}', '#6E8A3E', 10 * s))
A['food_gourd'] = shadow(130) + gourd_body(256, 330, 1.25)
A['food_bread'] = shadow(180, 428) + el(256, 300, 190, 120, '#C98A3E') + el(256, 288, 176, 104, '#E3AE5E') + ''.join(el(x, y, 16, 9, '#C98A3E', a) for x, y, a in ((190, 260, -20), (256, 240, 10), (320, 270, 30), (220, 320, -10), (300, 330, 20))) + hi(200, 240, 50, 18, -15, .3)
A['food_meat'] = shadow(170) + pa('M120 300 Q110 200 220 190 Q320 170 370 240 Q410 320 330 360 Q230 400 160 370 Q124 350 120 300 Z', '#C4483E') + pa('M150 300 Q150 230 230 222 Q310 210 342 260 Q360 310 310 334 Q230 360 180 344 Q152 330 150 300 Z', '#E06A5A') + ln('M200 270 Q250 250 300 280', '#F7D0C4', 10) + rr(360, 250, 90, 30, 15, '#F3E8D6') + ci(452, 252, 22, '#F3E8D6') + ci(452, 282, 22, '#F3E8D6')
def sack(c, fill, label=None):
    s = shadow(150) + pa('M150 220 Q140 420 180 440 L332 440 Q372 420 362 220 Q330 190 256 196 Q182 190 150 220 Z', c) + pa('M168 214 Q256 170 344 214 Q300 236 256 232 Q212 236 168 214 Z', fill)
    s += ln('M178 206 Q256 230 334 206', '#9A7A4A', 10) + hi(200, 320, 22, 60, 0, .25)
    return s
A['food_barley'] = sack('#E8D6A8', '#F7F0DC') + ''.join(el(220 + 14 * k, 205 - (k % 2) * 6, 7, 12, '#D9B66A', 20) for k in range(6))
A['food_lentils'] = sack('#D9B07A', '#E8843A') + ''.join(ci(200 + rnd.uniform(0, 110), 200 + rnd.uniform(0, 26), 7, '#F29A4A') for _ in range(22))
A['food_onion'] = shadow(130) + pa('M256 140 Q300 210 344 260 Q380 330 330 380 Q256 430 182 380 Q132 330 168 260 Q212 210 256 140 Z', '#B3577A') + pa('M256 160 Q286 220 316 270 Q340 330 300 364 Q256 392 212 364 Q172 330 196 270 Q226 220 256 160 Z', '#CF7898') + ln('M256 170 Q240 280 256 390 M256 170 Q290 270 300 370 M256 170 Q222 270 212 370', '#A04468', 4) + ln('M248 140 l-6 -40 M256 140 l0 -44 M264 140 l8 -40', '#7FAE5A', 7) + ln('M226 392 l-8 18 M256 396 l0 20 M286 392 l8 18', '#D9C2A8', 4)
A['food_salt'] = shadow(110) + pa('M196 200 L316 200 L332 440 L180 440 Z', '#F2F4F7') + rr(186, 150, 140, 60, 24, '#9AA6B8') + ''.join(ci(220 + 24 * k, 172, 6, '#5E6A7E') for k in range(4)) + rr(206, 280, 100, 90, 16, '#5E8AD9') + f'<text x="256" y="345" font-family="Arial" font-weight="bold" font-size="56" fill="#FFFFFF" text-anchor="middle">S</text>' + hi(210, 300, 10, 70, 0, .5)
A['food_candy'] = shadow(170) + ''.join(
    el(x, y, 56, 38, c, a) + pa(f'M{x-52} {y} L{x-100} {y-30} L{x-96} {y+30} Z', c) + pa(f'M{x+52} {y} L{x+100} {y-30} L{x+96} {y+30} Z', c) + ln(f'M{x-30} {y-30} Q{x} {y} {x+30} {y+30}', '#FFFFFF', 8)
    for x, y, c, a in ((180, 340, '#E84A6A', 0), (330, 330, '#4AA8E8', 0), (256, 230, '#F2B93A', 0)))
def jug(body, liquid=None, neck=True, label=None):
    # A jug with its spout at the top left: it pours from there
    s = pa('M176 210 Q150 300 170 400 Q190 450 256 452 Q322 450 342 400 Q362 300 336 210 Z', body)
    s += pa('M188 150 L324 150 L336 214 L176 214 Z', body) + pa('M188 150 L150 128 L168 176 Z', body)
    s += ln('M336 220 Q410 230 404 310 Q398 370 340 372', body, 26)
    if liquid: s += el(256, 156, 66, 14, liquid)
    s += hi(206, 300, 18, 80, 0, .3)
    return s
A['food_water'] = jug('#C9764A', '#8EC5F0') + ln('M190 260 Q256 280 322 260', '#A85A34', 8)
A['food_milk'] = jug('#F3F1EC', '#FFFFFF') + ln('M190 260 Q256 280 322 260', '#9AB8E0', 10) + ci(256, 340, 30, '#9AB8E0')
A['food_broth'] = jug('#7A8A9A', '#D9A35A') + ln('M190 260 Q256 280 322 260', '#5E6E7E', 8)
def bottle(glass, liquid, cap, label):
    # A bottle tipped from its mouth at the top left
    s = pa('M196 260 Q190 210 226 190 L226 120 L286 120 L286 190 Q322 210 316 260 L320 430 Q256 456 192 430 Z', glass, .9)
    s += pa('M200 300 L312 300 L316 428 Q256 450 196 428 Z', liquid) + rr(220, 96, 72, 34, 10, cap) + rr(204, 320, 104, 70, 14, label) + hi(214, 260, 9, 90, 0, .45)
    return s
A['food_olive_oil'] = bottle('#E8F0D0', '#C9B43A', '#5E7A3A', '#FFFFFF') + ci(256, 356, 20, '#6E8A3E') + el(272, 340, 12, 6, '#7FAE5A', -30)
A['food_vinegar'] = bottle('#F4E4DE', '#B4553F', '#7A2E22', '#FFFFFF') + ''.join(ci(236 + 20 * k, 356, 7, '#B4553F') for k in range(3))
A['food_honey'] = pa('M170 220 Q160 430 200 444 L312 444 Q352 430 342 220 Z', '#F2A93A') + pa('M170 220 Q160 430 200 444 L312 444 Q352 430 342 220 Z', '#FFFFFF', .18) + rr(160, 170, 192, 60, 18, '#D9A35A') + ln('M162 206 L350 206', '#B8863A', 8) + pa('M160 220 Q184 260 210 230 Q236 270 262 230 Q290 266 314 232 Q336 256 352 222 Z', '#C9852A') + rr(206, 300, 100, 80, 20, '#FFF4D6') + ''.join(pa(f'M{x} {y-14} L{x+12} {y-7} L{x+12} {y+7} L{x} {y+14} L{x-12} {y+7} L{x-12} {y-7} Z', '#F2B93A') for x, y in ((240, 330), (272, 330), (256, 356))) + hi(186, 320, 10, 70, 0, .4)
# Pieces, after chopping
A['food_cucumber_slices'] = shadow(170) + ''.join(ci(x, y, 50, '#3E8A3E') + ci(x, y, 42, '#CFE6A8') + ''.join(ci(x + 18 * math.cos(a), y + 18 * math.sin(a), 4, '#9FC27A') for a in (0, 2.1, 4.2)) for x, y in ((170, 320), (256, 290), (342, 320), (214, 380), (300, 384)))
A['food_bread_pieces'] = shadow(170) + ''.join(pa(f'M{x-50} {y+10} Q{x-40} {y-46} {x+10} {y-40} Q{x+54} {y-30} {x+46} {y+16} Q{x+30} {y+44} {x-20} {y+40} Q{x-50} {y+34} {x-50} {y+10} Z', '#E3AE5E') + el(x - 6, y - 6, 26, 14, '#F2C67E', -10) for x, y in ((180, 300), (320, 290), (240, 380), (350, 380)))
A['food_gourd_pieces'] = shadow(170) + ''.join(pa(f'M{x-44} {y-30} L{x+40} {y-38} L{x+46} {y+30} L{x-40} {y+36} Z', '#A9C978') + pa(f'M{x-34} {y-22} L{x+30} {y-28} L{x+34} {y+20} L{x-30} {y+26} Z', '#E8F0C0') for x, y in ((180, 300), (300, 290), (230, 380), (350, 380), (130, 380)))
A['food_onion_chopped'] = shadow(170) + ''.join(pa(f'M{x-40} {y} Q{x} {y-50} {x+40} {y} Q{x} {y-24} {x-40} {y} Z', c) for x, y, c in ((170, 320, '#CF7898'), (250, 300, '#E8B8C8'), (330, 330, '#CF7898'), (210, 380, '#E8B8C8'), (300, 390, '#CF7898'), (370, 380, '#E8B8C8'), (140, 390, '#E8B8C8')))

# ---- tableware and tools ---------------------------------------------------------------
def plate_art(rx=200, y=330, c='#FFFFFF', rim='#DCE4EE'):
    return shadow(rx * .9, y + 70) + el(256, y, rx, rx * .42, rim) + el(256, y - 6, rx * .86, rx * .34, c) + el(256, y - 4, rx * .6, rx * .22, '#F2F5F9')
A['kitchen_plate'] = plate_art()
def bowl_art(c='#E8F0F8', rim='#5E8AD9', fill=None):
    s = shadow(160, 452) + pa('M80 250 Q90 420 256 440 Q422 420 432 250 Z', c) + el(256, 250, 176, 44, rim) + el(256, 252, 160, 36, fill or '#F7FAFD')
    s += ln('M110 320 Q256 360 402 320', rim, 10) + hi(140, 320, 16, 40, -20, .5)
    return s
A['kitchen_bowl'] = bowl_art()
A['kitchen_cup'] = shadow(110, 456) + pa('M170 190 L342 190 L322 430 Q256 450 190 430 Z', '#F7FAFD') + el(256, 190, 86, 22, '#5E8AD9') + el(256, 192, 76, 17, '#EEF3F8') + ln('M336 250 Q400 260 392 320 Q386 370 330 372', '#F7FAFD', 22) + ln('M190 300 L322 300', '#9AB8E0', 8) + hi(200, 300, 10, 70, 0, .5)
A['kitchen_small_dish'] = shadow(150, 400) + el(256, 340, 170, 56, '#C9764A') + el(256, 326, 150, 42, '#E3A06E') + el(256, 324, 120, 30, '#F2C4A0')
A['kitchen_pot'] = (shadow(180) + pa('M100 160 Q90 410 160 440 L352 440 Q422 410 412 160 Z', '#A85A34') + el(256, 160, 172, 40, '#8A4A2A') + el(256, 158, 150, 30, '#5E2E1A')
    + ln('M100 220 Q60 220 64 256', '#8A4A2A', 22) + ln('M412 220 Q452 220 448 256', '#8A4A2A', 22) + ln('M108 300 Q256 340 404 300', '#C9764A', 12) + hi(150, 300, 16, 70, 0, .2) + rr(140, 440, 40, 22, 8, '#5E2E1A') + rr(332, 440, 40, 22, 8, '#5E2E1A'))
A['kitchen_oven'] = (shadow(200) + pa('M70 460 L70 200 Q70 70 256 60 Q442 70 442 200 L442 460 Z', '#C9764A') + pa('M96 460 L96 210 Q96 96 256 88 Q416 96 416 210 L416 460 Z', '#D98A5E')
    + ''.join(rr(96 + (i % 2) * 40 + 80 * (j % 4), 120 + 46 * i, 70, 34, 6, '#C9764A', .5) for i in range(1) for j in range(4))
    + rr(112, 194, 288, 176, 30, '#3A2418') + rr(126, 206, 260, 152, 24, '#5E3A26') + rr(100, 384, 312, 26, 12, '#8A4A2A') + ci(256, 430, 14, '#5E2E1A'))
A['kitchen_basket'] = shadow(190) + pa('M80 250 Q100 430 256 440 Q412 430 432 250 Z', '#C99A5A') + ''.join(ln(f'M{90+i*28} 258 Q{100+i*26} 360 {150+i*20} 430', '#A8783E', 6) for i in range(12)) + ''.join(ln(f'M96 {280+i*36} Q256 {310+i*36} 416 {280+i*36}', '#E3BE7E', 8) for i in range(4)) + el(256, 250, 176, 30, '#A8783E') + ln('M120 250 Q256 60 392 250', '#A8783E', 18)
A['kitchen_honey_dipper'] = shadow(80, 470) + rr(244, 60, 24, 250, 12, '#C99A5A') + ''.join(el(256, 330 + 26 * k, 60 - 4 * abs(k - 2), 16, '#E3BE7E' if k % 2 else '#C99A5A') for k in range(5)) + el(256, 456, 20, 12, '#C99A5A') + ci(256, 64, 18, '#A8783E')
A['kitchen_spoon_marker'] = pa('M240 40 L272 40 L276 330 L236 330 Z', '#C99A5A') + el(256, 400, 70, 90, '#C99A5A') + el(256, 404, 52, 70, '#A8783E') + hi(236, 380, 12, 30, 0, .3) + ln('M256 60 L256 300', '#E3BE7E', 6)
A['kitchen_knife'] = rr(226, 30, 60, 160, 24, '#5E3A26') + ''.join(ci(256, 70 + 40 * k, 8, '#E3BE7E') for k in range(3)) + rr(216, 186, 80, 18, 6, '#9AA6B8') + pa('M226 204 L300 204 L300 440 Q300 480 260 490 L226 470 Z', '#DCE4EE') + pa('M226 204 L246 204 L246 470 L226 470 Z', '#F7FAFD') + ln('M286 220 L286 440', '#B8C2D0', 4)
A['kitchen_chopping_board'] = shadow(220) + rr(40, 190, 432, 240, 60, '#B98545') + rr(56, 206, 400, 208, 50, '#E2B47A') + ci(420, 310, 16, '#B98545')
def door(c, frame='#F2E2C4', deco=None):
    s = shadow(150, 486) + pa('M120 490 L120 180 Q120 50 256 44 Q392 50 392 180 L392 490 Z', frame) + pa('M146 490 L146 186 Q146 76 256 70 Q366 76 366 186 L366 490 Z', c)
    s += ln('M256 82 L256 490', '#000000', 4, .15) + rr(170, 230, 66, 110, 14, '#FFFFFF', .14) + rr(276, 230, 66, 110, 14, '#FFFFFF', .14) + rr(170, 370, 66, 100, 14, '#FFFFFF', .1) + rr(276, 370, 66, 100, 14, '#FFFFFF', .1)
    s += ci(330, 330, 13, '#F2C94A') + ci(330, 330, 6, '#C9952A') + rr(110, 486, 292, 16, 6, '#C9B08A')
    if deco: s += deco
    return s
A['kitchen_door_blue'] = door('#4A7FC9') + ''.join(ci(256 + 40 * math.cos(a), 150 + 40 * math.sin(a), 10, '#FFFFFF', .7) for a in [k * math.pi / 3 for k in range(6)]) + ci(256, 150, 12, '#F2C94A')
A['kitchen_door_green'] = door('#3F9A5E') + pa('M256 110 Q290 140 256 190 Q222 140 256 110 Z', '#BFE6C8')
A['kitchen_door_red'] = door('#C9503F') + ''.join(pa(f'M{x} 130 L{x+12} 150 L{x} 170 L{x-12} 150 Z', '#F7D8C4') for x in (216, 256, 296))
A['kitchen_door_room'] = door('#B98545', '#F7EBD8', pa('M256 120 C226 90 190 130 256 180 C322 130 286 90 256 120 Z', '#E86A7A') + rr(196, 196, 120, 26, 12, '#FFF4D6'))
A['kitchen_guest_table'] = (shadow(230, 478) + el(256, 330, 236, 96, '#C9764A') + el(256, 320, 228, 88, '#F2E2C4') + pa('M28 320 Q20 400 60 420 L452 420 Q492 400 484 320 Q256 440 28 320 Z', '#E3C894')
    + ''.join(pa(f'M{60+i*44} {400+((i%2)*6)} l20 30 l20 -30', '#C9764A') for i in range(10)) + rr(90, 420, 30, 50, 8, '#8A4A2A') + rr(392, 420, 30, 50, 8, '#8A4A2A')
    + ''.join(el(x, y, 44, 16, '#FFFFFF') + el(x, y - 2, 34, 11, '#EEF3F8') for x, y in ((130, 320), (382, 320), (256, 290), (256, 360)))
    + ''.join(rr(x - 12, y - 30, 24, 30, 6, '#9AB8E0') for x, y in ((170, 300), (342, 300))))
A['kitchen_trunk'] = (shadow(120) + pa('M226 470 Q216 330 236 190 L280 190 Q296 330 290 470 Z', '#9A7450') + ''.join(ln(f'M{228+i*1} {450-i*28} L{256} {438-i*28} L{286} {450-i*28}', '#7E5C3C', 5) for i in range(10))
    + ''.join(pa(f'M258 190 Q{258+150*math.cos(math.radians(a))} {190+150*math.sin(math.radians(a))-40} {258+220*math.cos(math.radians(a))} {190+220*math.sin(math.radians(a))+30} Q{258+110*math.cos(math.radians(a))} {190+110*math.sin(math.radians(a))+10} 258 190 Z', c) for a, c in ((200, '#3E8E4E'), (-20, '#3E8E4E'), (230, '#4FA45E'), (-50, '#4FA45E'), (265, '#62B870'), (-85, '#62B870')))
    + ''.join(el(x, y, 11, 15, '#9A3E1E') for x, y in ((236, 216), (252, 226), (268, 216), (284, 226), (244, 238), (276, 238))))

# ---- dishes: the finished food ------------------------------------------------------------
def on_plate(*parts, rx=200): return plate_art(rx) + ''.join(parts)
A['dish_iftar_dates'] = on_plate(date(200, 300, .8, -30), date(256, 290, .85, 0), date(312, 300, .8, 30)) + jug('#C9764A', '#8EC5F0').replace('<ellipse cx="256" cy="470"', '<ellipse cx="999" cy="999"')[0:0] + rr(360, 200, 70, 100, 14, '#F7FAFD') + el(395, 200, 35, 9, '#8EC5F0')
A['dish_fresh_dates'] = A['kitchen_basket'] + ''.join(date(x, y, .75, r) for x, y, r in ((190, 240, -30), (240, 220, 10), (290, 230, -10), (330, 246, 30), (216, 256, 20), (300, 256, -20), (256, 246, 0)))
A['dish_dates_cucumber'] = on_plate(*[ci(x, y, 32, '#3E8A3E') + ci(x, y, 26, '#CFE6A8') for x, y in ((170, 320), (226, 300), (300, 300))], date(350, 310, .7, 30), date(320, 340, .7, -10), date(240, 340, .7, 20))
# A wooden spoon resting in the bowl: its bowl sunk in the food, the handle over the rim
SPOON = el(300, 258, 34, 16, '#B98545', -20) + el(298, 255, 26, 11, '#D9A86A', -20) + ln('M322 248 L432 120', '#B98545', 20) + ln('M326 240 L428 124', '#E3BE7E', 6)
def bowl_of(fill, extra='', spoon=True): return bowl_art(fill=fill) + extra + (SPOON if spoon else '')
A['dish_talbina'] = bowl_of('#F2E6C8', ln('M180 250 Q256 236 330 252', '#E8A22E', 10) + ci(256, 246, 10, '#E8A22E'))
A['dish_tharid'] = bowl_of('#D9A35A', ''.join(pa(f'M{x-28} {y+6} Q{x-20} {y-22} {x+6} {y-18} Q{x+30} {y-12} {x+24} {y+10} Z', '#E3AE5E') for x, y in ((190, 250), (256, 240), (320, 252), (226, 262), (292, 262))))
A['dish_gourd_stew'] = bowl_of('#C9853E', ''.join(pa(f'M{x-20} {y-12} L{x+18} {y-14} L{x+20} {y+12} L{x-18} {y+14} Z', '#C9E0A0') for x, y in ((190, 250), (250, 240), (316, 252), (280, 262))) + ''.join(el(x, y, 16, 10, '#9A3E2E') for x, y in ((220, 258), (300, 240))))
A['dish_oil_vinegar'] = A['kitchen_small_dish'] + el(226, 324, 60, 20, '#C9B43A') + el(290, 326, 40, 14, '#B4553F') + pa('M300 250 Q360 220 420 250 Q420 300 360 310 Q300 300 300 250 Z', '#E3AE5E')
A['dish_milk'] = A['kitchen_cup'].replace('#EEF3F8', '#FFFFFF') + el(256, 194, 70, 14, '#FFFFFF')
A['dish_honey'] = plate_art() + el(256, 300, 150, 76, '#E3AE5E') + ln('M150 290 Q190 270 230 300 Q270 330 310 296 Q340 272 370 300', '#E8A22E', 16) + A['kitchen_honey_dipper'].replace('rr(244', 'rr(244')[:0]
A['dish_guest_meal'] = plate_art(220) + pa('M120 300 Q130 220 230 216 Q320 206 380 250 Q420 300 360 340 Q256 370 170 350 Q120 336 120 300 Z', '#B8642E') + pa('M150 296 Q160 240 236 236 Q310 230 350 262 Q370 296 330 320 Q256 342 190 330 Q152 320 150 296 Z', '#D9843E') + ln('M190 270 Q250 252 310 276', '#F2B46E', 10) + ''.join(leaf for leaf in [el(x, y, 20, 8, '#5EA654', a) for x, y, a in ((140, 330, -20), (380, 330, 20), (256, 344, 0))])
A['dish_lentil_soup'] = bowl_of('#E8843A', ''.join(ci(200 + rnd.uniform(0, 110), 240 + rnd.uniform(0, 20), 5, '#F7B26A') for _ in range(14)) + el(300, 246, 20, 10, '#7FAE5A', 20))
A['dish_broth'] = bowl_of('#D9A35A', ''.join(ci(x, y, 7, '#F2C67E') for x, y in ((200, 250), (260, 240), (310, 256))) + ln('M200 170 q10 -30 0 -60 M256 160 q10 -30 0 -60 M312 170 q10 -30 0 -60', '#FFFFFF', 8, .7))

# ---- recipe cards: the dish on a coloured mat with a pattern ---------------------------
CARDS = {'iftar_dates': ('dish_iftar_dates', '#F7D9B8'), 'maryam_dates': ('dish_fresh_dates', '#D8EAD0'), 'dates_cucumber': ('dish_dates_cucumber', '#DCEFD6'),
         'talbina': ('dish_talbina', '#F7EBCF'), 'tharid': ('dish_tharid', '#F5DFC2'), 'gourd_stew': ('dish_gourd_stew', '#E4EFCF'), 'oil_vinegar': ('dish_oil_vinegar', '#EEEACB'),
         'milk': ('dish_milk', '#DDE9F7'), 'honey': ('dish_honey', '#FBE7B5'), 'guest_meal': ('dish_guest_meal', '#F3D8CB'), 'lentil_soup': ('dish_lentil_soup', '#F8DDC6'), 'neighbour_broth': ('dish_broth', '#E3DDF2')}
def card(dish, bg):
    pattern = ''.join(pa(f'M{x} {y-14} L{x+14} {y} L{x} {y+14} L{x-14} {y} Z', '#FFFFFF', .35) for x in range(32, 512, 64) for y in range(32, 512, 64) if (x // 64 + y // 64) % 2 == 0)
    return rr(0, 0, 512, 512, 60, bg) + pattern + f'<g transform="translate(40 60) scale(0.84)">{A[dish]}</g>'

def save(name, body, size=512):
    open(f'svg/{name}.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {size} {size}" width="{size}" height="{size}">{body}</svg>')

if __name__ == '__main__':
    for n, b in A.items(): save(n, b)
    for n, (dish, bg) in CARDS.items(): save(f'recipe_{n}', card(dish, bg))
    names = sorted(list(A) + [f'recipe_{n}' for n in CARDS])
    cols = 10
    rows = (len(names) + cols - 1) // cols
    sheet = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {cols*210} {rows*230}" width="{cols*210}" height="{rows*230}"><rect width="100%" height="100%" fill="#F6E7CF"/>']
    for i, n in enumerate(names):
        body = re.sub(r'^<svg[^>]*>|</svg>$', '', open(f'svg/{n}.svg').read())
        x, y = (i % cols) * 210, (i // cols) * 230
        sheet.append(f'<svg x="{x+5}" y="{y+5}" width="200" height="200" viewBox="0 0 512 512">{body}</svg><text x="{x+105}" y="{y+222}" font-family="Arial" font-size="13" text-anchor="middle" fill="#1F2A44">{n}</text>')
    open('sheet.svg', 'w').write(''.join(sheet) + '</svg>')
    print(len(names), 'drawings;', cols * 210, rows * 230)
