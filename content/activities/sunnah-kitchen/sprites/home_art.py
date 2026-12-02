# The kitchen home's own things, 512x512: the cupboard (shut and open), the fruit and bread baskets,
# the shelf's badge decorations (lantern, plant; the bunting is drawn by the apps) and the cat, asleep and awake. No people.
import sys, re
src = open('art.py').read()
exec(src.split("# ---- recipe cards")[0])
B = {}
def cupboard(open_):
    s = shadow(200) + rr(96, 90, 320, 370, 26, '#9A6A3E') + rr(110, 104, 292, 342, 18, '#6E4A2A')
    # Inside: two shelves with the milk jug and the honey jar
    inside = rr(118, 270, 276, 14, 4, '#9A6A3E') + rr(118, 420, 276, 14, 4, '#9A6A3E')
    inside += f'<g transform="translate(140 108) scale(0.32)">{A["food_milk"]}</g><g transform="translate(260 116) scale(0.3)">{A["food_honey"]}</g>'
    inside += f'<g transform="translate(140 262) scale(0.32)">{A["food_olive_oil"]}</g><g transform="translate(250 266) scale(0.3)">{A["food_vinegar"]}</g>'
    s += inside
    if open_:
        # The two doors swung out to the sides, seen edge on
        s += pa('M110 104 L40 84 L40 470 L110 446 Z', '#C98F5A') + ci(60, 280, 10, '#E8B33A')
        s += pa('M402 104 L472 84 L472 470 L402 446 Z', '#C98F5A') + ci(452, 280, 10, '#E8B33A')
    else:
        for x in (110, 256):
            s += rr(x, 104, 146, 342, 14, '#C98F5A') + rr(x + 18, 126, 110, 130, 12, '#B97E4A') + rr(x + 18, 280, 110, 140, 12, '#B97E4A')
        s += ci(240, 280, 11, '#E8B33A') + ci(272, 280, 11, '#E8B33A')
    return s + rr(84, 76, 344, 26, 10, '#8A5A34')
B['kitchen_cupboard'] = cupboard(False)
B['kitchen_cupboard_open'] = cupboard(True)
def date_(x, y, s=1, rot=0, c='#8A3E1C'):
    return el(x, y, 34 * s, 56 * s, c, rot) + hi(x - 10 * s, y - 20 * s, 8 * s, 16 * s, rot)
B['kitchen_fruit_basket'] = (A['kitchen_basket'].split('<path d="M120 250 Q256 60')[0]
    + ''.join(date_(x, y, .7, r) for x, y, r in ((170, 236, -30), (214, 216, 10), (300, 222, -10), (340, 240, 30)))
    + el(256, 200, 120, 38, '#3E8A3E', -8) + el(246, 192, 96, 16, '#62B058', -8)
    + el(330, 236, 70, 26, '#3E8A3E', 20)
    + A['kitchen_basket'].split('<path d="M120 250 Q256 60')[0][-0:][:0])
B['kitchen_bread_basket'] = (shadow(200) + pa('M70 270 Q90 440 256 446 Q422 440 442 270 Z', '#B98545')
    + ''.join(ln(f'M80 {300+i*34} Q256 {330+i*34} 432 {300+i*34}', '#D9AA6A', 9) for i in range(4))
    + el(256, 270, 186, 30, '#9A6A3E')
    + el(190, 236, 110, 60, '#C98A3E', -14) + el(190, 228, 100, 50, '#E3AE5E', -14)
    + el(322, 230, 100, 56, '#C98A3E', 12) + el(322, 222, 90, 46, '#E3AE5E', 12)
    + ''.join(el(x, y, 14, 7, '#C98A3E', a) for x, y, a in ((170, 220, -30), (210, 210, -20), (300, 210, 20), (340, 220, 30)))
    + pa('M150 270 Q256 300 362 270 L352 300 Q256 326 160 300 Z', '#F2E6D0'))
B['kitchen_lantern'] = (ln('M256 0 L256 90', '#8A5A34', 8) + ci(256, 96, 14, '#B8863A')
    + pa('M196 130 L316 130 L296 110 L216 110 Z', '#B8863A')
    + pa('M196 130 Q170 260 216 380 L296 380 Q342 260 316 130 Z', '#F2B93A')
    + pa('M214 150 Q196 260 230 360 L282 360 Q316 260 298 150 Z', '#FFE7A0')
    + ci(256, 260, 34, '#FFFFFF', .55) + ci(256, 260, 70, '#FFE7A0', .25)
    + ''.join(ln(f'M{x} 134 Q{x+(x-256)*0.15} 260 {x} 378', '#B8863A', 6) for x in (230, 256, 282))
    + pa('M206 380 L306 380 L286 410 L226 410 Z', '#B8863A') + ln('M256 410 L256 450', '#B8863A', 8) + ci(256, 456, 10, '#E86A7A'))
B['kitchen_plant'] = (shadow(110) + pa('M176 330 L336 330 L316 460 L196 460 Z', '#C9764A') + rr(166, 316, 180, 30, 10, '#B4603A')
    + ''.join(el(256 + dx, 230 + dy, 30, 70, '#4FA45E' if k % 2 else '#62B058', a) for k, (dx, dy, a) in enumerate(((-70, 40, -50), (-40, 0, -25), (0, -30, 0), (40, 0, 25), (70, 40, 50), (-20, 50, -10), (24, 52, 12))))
    + ''.join(ci(256 + dx, 200 + dy, 12, '#F2C94A') for dx, dy in ((-60, 10), (50, -20), (10, 40))))
# The cat: ginger, curled asleep with closed eyes, or sitting up awake
ginger, light, dark = '#E8A05A', '#F7D2A6', '#B86A2E'
def ears(cx, cy, s=1):
    return (pa(f'M{cx-46*s} {cy-30*s} L{cx-56*s} {cy-92*s} L{cx-10*s} {cy-52*s} Z', ginger) + pa(f'M{cx+46*s} {cy-30*s} L{cx+56*s} {cy-92*s} L{cx+10*s} {cy-52*s} Z', ginger)
            + pa(f'M{cx-42*s} {cy-42*s} L{cx-48*s} {cy-78*s} L{cx-20*s} {cy-54*s} Z', '#F2A6A6') + pa(f'M{cx+42*s} {cy-42*s} L{cx+48*s} {cy-78*s} L{cx+20*s} {cy-54*s} Z', '#F2A6A6'))
B['kitchen_cat_sleep'] = (shadow(200, 452) + el(270, 360, 190, 96, ginger) + ln('M150 330 Q170 300 200 330 M330 300 Q350 290 370 310', dark, 10)
    + ln('M450 380 Q500 450 380 450 Q300 452 240 440', ginger, 46) + ln('M470 420 Q470 446 420 450', dark, 14)
    + ears(170, 380) + ci(170, 380, 74, ginger) + el(170, 410, 44, 26, light)
    + ln('M130 378 Q146 392 160 378 M182 378 Q196 392 212 378', '#4A3020', 7) + pa('M162 404 L178 404 L170 414 Z', '#E86A7A')
    + ln('M100 400 L60 392 M100 412 L62 418 M240 400 L280 392 M240 412 L278 418', '#4A3020', 3)
    + f'<text x="290" y="200" font-family="Arial" font-weight="bold" font-size="60" fill="#7FA6C9">z</text><text x="340" y="150" font-family="Arial" font-weight="bold" font-size="80" fill="#7FA6C9">Z</text>')
B['kitchen_cat_awake'] = (shadow(150, 462) + ln('M330 430 Q440 420 420 300 Q410 250 440 230', ginger, 34)
    + pa('M170 450 Q150 300 256 250 Q362 300 342 450 Z', ginger) + el(256, 380, 50, 70, light)
    + ln('M200 300 Q220 290 230 310 M282 310 Q292 290 312 300', dark, 9)
    + el(210, 452, 34, 16, light) + el(302, 452, 34, 16, light)
    + ears(256, 190, 1.05) + ci(256, 190, 86, ginger) + el(256, 224, 50, 30, light)
    + el(222, 182, 16, 20, '#3E5A2E') + el(290, 182, 16, 20, '#3E5A2E') + ci(226, 176, 6, '#FFFFFF') + ci(294, 176, 6, '#FFFFFF')
    + pa('M248 214 L264 214 L256 224 Z', '#E86A7A') + ln('M256 224 Q244 238 234 230 M256 224 Q268 238 278 230', '#4A3020', 4)
    + ln('M196 214 L150 206 M196 226 L152 232 M316 214 L362 206 M316 226 L360 232', '#4A3020', 3))
for n, b in B.items():
    open(f'svg/{n}.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">{b}</svg>')
names = list(B)
sheet = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1890 230" width="1890" height="230"><rect width="100%" height="100%" fill="#F6E7CF"/>']
for i, n in enumerate(names):
    sheet.append(f'<svg x="{i*210+5}" y="5" width="200" height="200" viewBox="0 0 512 512">{B[n]}</svg><text x="{i*210+105}" y="222" font-family="Arial" font-size="13" text-anchor="middle" fill="#1F2A44">{n}</text>')
open('home_sheet.svg', 'w').write(''.join(sheet) + '</svg>')
print(names)
