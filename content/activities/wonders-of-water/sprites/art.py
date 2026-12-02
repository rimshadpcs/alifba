# Wonders of water: placeholder drawings, 512x512 each. Flat and rounded like the Sunnah kitchen and garden.
# No people except the fisherman, who is faceless (no eyes, nose or mouth). No prophets are ever drawn.
import math, random
rnd = random.Random(11)
def el(cx, cy, rx, ry, c, rot=0, o=1):
    t = f' transform="rotate({rot:.0f} {cx:.0f} {cy:.0f})"' if rot else ''
    return f'<ellipse cx="{cx:.0f}" cy="{cy:.0f}" rx="{rx:.0f}" ry="{ry:.0f}" fill="{c}"{t}' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def ci(cx, cy, r, c, o=1): return el(cx, cy, r, r, c, 0, o)
def ln(d, c, w, o=1): return f'<path d="{d}" stroke="{c}" stroke-width="{w:.0f}" fill="none" stroke-linecap="round" stroke-linejoin="round"' + (f' stroke-opacity="{o}"' if o < 1 else '') + '/>'
def pa(d, c, o=1): return f'<path d="{d}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def rr(x, y, w, h, r, c, o=1): return f'<rect x="{x:.0f}" y="{y:.0f}" width="{w:.0f}" height="{h:.0f}" rx="{r:.0f}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def hi(cx, cy, rx, ry, rot=0, o=.45): return el(cx, cy, rx, ry, '#FFFFFF', rot, o)
def shadow(w=170, y=470): return el(256, y, w, 16, '#000000', 0, .12)
def g(body, tx=0, ty=0, s=1, rot=0, cx=256, cy=256):
    return f'<g transform="translate({tx} {ty}) rotate({rot} {cx} {cy}) translate({cx} {cy}) scale({s}) translate({-cx} {-cy})">{body}</g>'
A = {}

# ---- the boat and the fisherman (faceless) ----
# He sits inside the boat: the far rim and the inside show above the near edge, his body goes down behind the hull,
# and his knee comes up in front of him, so he never looks cut off at the waist.
inside = pa('M74 300 Q256 262 438 300 Z', '#7A4524') + ln('M74 300 Q256 262 438 300', '#C98A52', 7) + rr(206, 278, 150, 14, 6, '#8E5530')
fisher = (rr(246, 176, 70, 150, 32, '#6E8AB4') + ln('M262 196 L262 300', '#5C77A0', 6, .5)
          + ln('M296 304 L346 278', '#4A5F80', 30) + ln('M346 278 L360 312', '#4A5F80', 26) + ci(346, 278, 16, '#4A5F80')
          + ci(282, 142, 34, '#E8C3A0') + pa('M244 134 Q282 94 320 134 Z', '#C9A26A') + rr(240, 130, 84, 12, 6, '#B8904F')
          + ln('M296 214 Q330 238 340 256', '#6E8AB4', 22) + ci(342, 258, 11, '#E8C3A0'))
rod = ln('M344 260 L470 120', '#7A5030', 7) + ln('M470 120 Q486 220 478 330', '#3A4A5A', 2)
A['boat_fisherman'] = (inside + fisher + rod
    + pa('M70 300 L442 300 Q420 380 360 392 L150 392 Q92 380 70 300 Z', '#A8683A') + pa('M70 300 L442 300 L436 318 L76 318 Z', '#C98A52')
    + ''.join(ln(f'M{90+k*4} {334+k*18} Q256 {344+k*18} {420-k*6} {334+k*18}', '#8E5530', 4) for k in range(3))
    + ln('M120 296 L60 360', '#7A5030', 9) + el(54, 368, 18, 8, '#7A5030', -40))

# ---- small ambient fish, and the fresh-fish school ----
def fish(x, y, s, body, fin, flip=False):
    d = -1 if flip else 1
    return (pa(f'M{x-60*s*d} {y} L{x-96*s*d} {y-30*s} L{x-92*s*d} {y+30*s} Z', fin) + el(x, y, 66 * s, 40 * s, body)
            + pa(f'M{x-10*s*d} {y-34*s} Q{x+10*s*d} {y-62*s} {x+30*s*d} {y-36*s} Z', fin) + ci(x + 38 * s * d, y - 8 * s, 7 * s, '#1F2A44') + ci(x + 40 * s * d, y - 10 * s, 2.5 * s, '#FFFFFF')
            + hi(x - 8 * s * d, y - 16 * s, 26 * s, 9 * s))
FISH = [('#F2994A', '#E07B2E'), ('#5EC4D9', '#3A9FB8'), ('#F2C94C', '#D9A82E'), ('#E86A7A', '#C9505F')]
for i, (b, f) in enumerate(FISH): A[f'water_fish_{i+1}'] = fish(256, 256, 2.2, b, f)
A['water_fresh_fish'] = fish(180, 200, 1.1, *FISH[0]) + fish(330, 170, .95, *FISH[1]) + fish(300, 310, 1.2, *FISH[2]) + fish(160, 340, .85, *FISH[3]) + fish(400, 280, .7, *FISH[1])
A['water_musa_fish'] = fish(256, 256, 2.0, '#9FB7C9', '#7A93A8') + ''.join(ci(130 + k * 22, 200 - k * 14, 6 + k * 2, '#FFFFFF', .6) for k in range(4))

# ---- the whale ----
A['water_whale'] = (pa('M60 250 Q70 140 220 140 Q400 140 440 250 Q450 330 330 350 L160 350 Q70 340 60 250 Z', '#5E7C9C')
    + pa('M70 270 Q120 340 250 346 Q380 346 436 280 Q420 330 330 350 L160 350 Q80 340 70 270 Z', '#C9DCEB')
    + pa('M430 230 L500 180 L490 250 L500 320 L430 270 Z', '#5E7C9C') + ci(150, 230, 12, '#1F2A44') + ci(146, 226, 4, '#FFFFFF')
    + ''.join(ln(f'M{150+k*40} 300 L{160+k*40} 340', '#9FBACC', 4) for k in range(5)) + ln('M230 140 Q220 100 240 80 M230 140 Q250 96 270 90', '#BFE3F5', 8) + hi(200, 180, 60, 16, -10, .3))

# ---- shells and pearls ----
def shell(open_, s=1, x=256, y=300):
    base = el(x, y + 40 * s, 150 * s, 50 * s, '#E9D6C4') + el(x, y + 30 * s, 140 * s, 40 * s, '#F6E8DA')
    if open_:
        top = pa(f'M{x-150*s} {y+20*s} Q{x-150*s} {y-180*s} {x} {y-190*s} Q{x+150*s} {y-180*s} {x+150*s} {y+20*s} Z', '#E9D6C4')
        top += ''.join(ln(f'M{x} {y+10*s} L{x+130*s*math.cos(a)} {y+10*s-170*s*math.sin(a)}', '#D2B9A2', 5 * s) for a in [math.radians(v) for v in range(20, 170, 25)])
        return top + base + ci(x, y + 18 * s, 34 * s, '#F4F7FB') + hi(x - 10 * s, y + 8 * s, 12 * s, 9 * s, 0, .9)
    top = pa(f'M{x-150*s} {y+30*s} Q{x-140*s} {y-90*s} {x} {y-100*s} Q{x+140*s} {y-90*s} {x+150*s} {y+30*s} Z', '#E9D6C4')
    top += ''.join(ln(f'M{x} {y+20*s} L{x+130*s*math.cos(a)} {y+20*s-100*s*math.sin(a)}', '#D2B9A2', 5 * s) for a in [math.radians(v) for v in range(20, 170, 25)])
    return base + top
A['water_shell_closed'] = shadow(150, 380) + shell(False)
A['water_shell_open'] = shadow(150, 380) + shell(True)
A['water_pearl'] = ci(256, 256, 120, '#F4F7FB') + ci(256, 256, 120, '#DCE6F2', .4) + hi(220, 210, 40, 28, 0, .9)
A['water_pearls'] = shadow(200, 420) + g(shell(False), -110, 40, .55) + g(shell(True), 60, 20, .65) + g(shell(False), 150, 90, .45) + ''.join(el(120 + k * 70, 440, 30, 50, c, 0, .9) for k, c in enumerate(['#F29A8A', '#E86A7A', '#F2B9A0', '#E8843A', '#F29A8A']))

# ---- ships, the ark on Judi ----
def ship(x, y, s, sail='#F4EEDF'):
    return (pa(f'M{x-150*s} {y} L{x+150*s} {y} Q{x+130*s} {y+70*s} {x+100*s} {y+80*s} L{x-110*s} {y+80*s} Q{x-140*s} {y+60*s} {x-150*s} {y} Z', '#9A6236')
            + rr(x - 150 * s, y - 6 * s, 300 * s, 16 * s, 6 * s, '#B8783E') + rr(x - 6 * s, y - 260 * s, 12 * s, 260 * s, 4, '#7A5030')
            + f'<path d="M{x+10*s} {y-250*s} Q{x+150*s} {y-170*s} {x+130*s} {y-50*s} L{x+10*s} {y-40*s} Z" fill="{sail}" stroke="#B9AC92" stroke-width="{5*s:.0f}" stroke-linejoin="round"/>'
            + f'<path d="M{x-10*s} {y-230*s} Q{x-150*s} {y-150*s} {x-120*s} {y-50*s} L{x-10*s} {y-40*s} Z" fill="{sail}" stroke="#B9AC92" stroke-width="{5*s:.0f}" stroke-linejoin="round"/>'
            + ln(f'M{x+20*s} {y-200*s} Q{x+90*s} {y-150*s} {x+100*s} {y-80*s}', '#E2D7C0', 8 * s) + ln(f'M{x-20*s} {y-190*s} Q{x-90*s} {y-140*s} {x-95*s} {y-80*s}', '#E2D7C0', 8 * s)
            + pa(f'M{x} {y-262*s} L{x+40*s} {y-250*s} L{x} {y-238*s} Z', '#E86A7A'))
A['water_ship'] = ship(256, 380, 1.15)
A['water_ships'] = ship(170, 380, .8) + ship(350, 400, .95)
ark = rr(176, 210, 160, 50, 10, '#9A6236') + pa('M140 260 L372 260 Q350 320 320 326 L190 326 Q160 320 140 260 Z', '#8A5530') + pa('M196 210 L256 170 L316 210 Z', '#7A4A28') + rr(236, 222, 40, 30, 4, '#5E3A20')
A['water_ark'] = (pa('M0 470 Q120 300 256 330 Q380 290 512 470 Z', '#8FA36A') + pa('M60 470 Q170 250 256 250 Q350 250 450 470 Z', '#A7896A') + pa('M150 330 Q220 250 256 250 Q300 250 360 330 Q300 300 256 304 Q210 300 150 330 Z', '#7FAE5A')
    + g(ark, 0, -10, .9))
A['water_sea_split'] = (pa('M40 470 L40 200 Q60 150 110 160 Q150 120 200 160 L210 470 Z', '#4A8FC9') + pa('M472 470 L472 200 Q452 150 402 160 Q362 120 312 160 L302 470 Z', '#4A8FC9')
    + pa('M60 470 L60 220 Q90 190 120 200 L190 470 Z', '#6FB3E0') + pa('M452 470 L452 220 Q422 190 392 200 L322 470 Z', '#6FB3E0')
    + ''.join(ci(x, y, 10, '#FFFFFF', .8) for x, y in ((80, 170), (120, 150), (170, 160), (340, 160), (390, 150), (430, 170)))
    + pa('M200 470 L312 470 L280 300 L232 300 Z', '#E8D2A0'))

# ---- the coast: rain cloud, rock, palm, ground, flowers and small animals ----
def cloud(x, y, s, c='#E8EEF5'):
    return ci(x - 70 * s, y + 10 * s, 50 * s, c) + ci(x, y - 20 * s, 70 * s, c) + ci(x + 70 * s, y + 10 * s, 50 * s, c) + rr(x - 120 * s, y + 10 * s, 240 * s, 50 * s, 25 * s, c)
A['water_rain'] = cloud(256, 200, 1.3, '#AFC0D4') + cloud(240, 190, 1.15, '#C5D3E2')
A['water_cloud'] = cloud(256, 240, 1.3)
A['water_drop'] = pa('M256 120 Q330 260 330 310 Q330 390 256 390 Q182 390 182 310 Q182 260 256 120 Z', '#6FB3E0') + hi(225, 300, 18, 40, 0, .5)
A['water_rock'] = shadow(200, 470) + pa('M60 470 Q50 300 150 220 Q230 160 330 190 Q440 230 460 470 Z', '#9A8E80') + pa('M100 470 Q100 330 170 270 Q240 220 320 240 Q400 270 420 470 Z', '#B2A595') + ''.join(ln(f'M{150+k*60} {300+k*20} l30 40', '#8A7E70', 6) for k in range(4))
A['water_staff'] = ln('M300 60 Q320 70 306 100 L210 460', '#8A5A34', 22) + ln('M300 60 Q270 40 260 70', '#8A5A34', 22) + ln('M290 130 L240 330', '#B07A4A', 6)
A['water_palm'] = (ln('M250 470 Q240 320 270 180', '#9A7450', 26) + ''.join(ln(f'M270 180 q{110*math.cos(math.radians(a)):.0f} {110*math.sin(math.radians(a))-20:.0f} {190*math.cos(math.radians(a)):.0f} {190*math.sin(math.radians(a))+60:.0f}', '#4FA45E', 22) for a in (190, 225, 265, 305, 345))
    + ''.join(ci(258 + dx, 196 + dy, 14, '#C9772A') for dx, dy in ((-14, 0), (10, 6), (-2, 22), (20, 26), (-20, 24))))
A['water_ground'] = el(256, 440, 230, 50, '#C9A26A') + el(256, 430, 200, 36, '#D9B47A') + ''.join(ci(140 + k * 60, 420 + (k % 2) * 14, 10, '#B08850') for k in range(5))
def flower(x, y, s, c):
    return ln(f'M{x} {y} L{x} {y+70*s}', '#4FA45E', 8 * s) + ''.join(ci(x + 22 * s * math.cos(a), y + 22 * s * math.sin(a), 16 * s, c) for a in [k * math.pi / 2.5 for k in range(5)]) + ci(x, y, 12 * s, '#F2C94C')
A['water_flowers'] = ''.join(flower(x, y, s, c) for x, y, s, c in ((120, 330, 1, '#E86A7A'), (220, 290, 1.2, '#F29A4A'), (330, 320, 1, '#B57AD9'), (420, 300, 1.1, '#5E8AD9'))) + el(256, 420, 230, 30, '#7FAE5A')
A['water_tree'] = ln('M256 470 L256 300', '#8A5A34', 30) + ci(256, 220, 110, '#5EA654') + ci(190, 260, 70, '#4F9648') + ci(320, 260, 70, '#6FB860') + hi(220, 180, 40, 20, -20, .25)
A['water_rabbit'] = (el(256, 360, 110, 80, '#E8DCCD') + ci(330, 290, 60, '#E8DCCD') + el(320, 200, 18, 60, '#E8DCCD', -12) + el(354, 206, 18, 60, '#E8DCCD', 14) + el(320, 210, 8, 40, '#F2B9B9', -12)
    + ci(350, 284, 8, '#1F2A44') + ci(388, 300, 6, '#E86A7A') + ci(150, 350, 26, '#FFFFFF'))
A['water_bird'] = el(256, 260, 110, 70, '#5E8AD9') + ci(350, 220, 50, '#5E8AD9') + pa('M394 220 L440 232 L394 244 Z', '#F2B94A') + ci(360, 210, 8, '#1F2A44') + pa('M200 240 Q250 150 310 240 Z', '#4A70B8') + pa('M150 260 L80 230 L100 290 Z', '#4A70B8')
A['water_shore'] = el(256, 420, 240, 60, '#D9C08A') + ''.join(ln(f'M{140+k*80} 400 l-10 -40 M{140+k*80} 400 l10 -36', '#7FAE5A', 6) for k in range(4))

# ---- two seas, the lantern, the deep creature, the pen and page ----
# Two seas: the seas themselves are painted into the route (the sea turns sweet, then salty, with a line of light where
# they meet), so the picture to tap is only what sits on that line: a sweet-water fish and a salty-water fish, nose to
# nose, that can't cross it.
SWEET_FISH, SALTY_FISH = ('#8FD9B6', '#5DB892'), ('#4F8FD0', '#2F6CAB')
barrier = (rr(236, 40, 40, 432, 20, '#FFFFFF', .25) + ln('M256 40 Q266 150 252 256 Q244 360 256 472', '#FFFFFF', 9, .85)
           + ''.join(ci(256 + (6 if k % 2 else -6), 90 + k * 70, 7 + k % 3 * 2, '#FFFFFF', .7) for k in range(6)))
# In the scene the line itself is drawn by the app, so the picture is only the two fish, either side of the middle
A['water_two_seas'] = fish(140, 220, 1.5, *SWEET_FISH) + fish(372, 300, 1.5, *SALTY_FISH, flip=True)
# The sticker shows the whole idea: the sweet sea, the salty sea and the line between them
A['two_seas_card'] = (rr(20, 40, 472, 432, 70, '#BDEBD9') + pa('M256 40 L422 40 Q492 40 492 110 L492 402 Q492 472 422 472 L256 472 Z', '#7FB2E3')
    + barrier + fish(148, 230, 1.25, *SWEET_FISH) + fish(364, 300, 1.25, *SALTY_FISH, flip=True))
A['water_lantern'] = (ln('M256 0 L256 110', '#8A7E70', 6) + ci(256, 118, 16, '#5E6672') + pa('M196 150 L316 150 L296 128 L216 128 Z', '#5E6672')
    + pa('M200 150 Q180 280 210 380 L302 380 Q332 280 312 150 Z', '#FFE7A0') + ci(256, 270, 50, '#FFFFFF', .7)
    + ''.join(ln(f'M{x} 152 Q{x+(x-256)*0.15} 270 {x} 378', '#5E6672', 7) for x in (204, 256, 308)) + pa('M190 380 L322 380 L304 420 L208 420 Z', '#5E6672'))
A['water_deep_dark'] = (el(256, 280, 130, 100, '#3E4E7A') + pa('M380 280 L470 220 L460 340 Z', '#3E4E7A') + pa('M130 300 Q180 360 250 360 Q190 330 130 300 Z', '#F2F4F7')
    + ln('M200 190 Q170 110 120 120', '#5E6E9A', 6) + ci(118, 120, 20, '#FFE27A') + ci(118, 120, 34, '#FFE27A', .3) + ci(190, 260, 18, '#FFFFFF') + ci(186, 258, 9, '#1F2A44'))
A['water_jelly'] = pa('M156 260 Q156 140 256 140 Q356 140 356 260 Q306 240 256 260 Q206 240 156 260 Z', '#C9A6E8', .85) + ''.join(ln(f'M{176+k*36} 256 Q{166+k*36} 330 {186+k*36} 400', '#C9A6E8', 7, .8) for k in range(5)) + hi(220, 180, 40, 18, -10, .4)
A['water_pen'] = (pa('M150 420 L360 90 Q380 70 400 90 Q420 110 400 130 L190 450 Z', '#3E4E7A') + pa('M150 420 L190 450 L130 470 Z', '#C9A23A') + ln('M360 120 L180 420', '#5E6E9A', 6) + hi(370, 100, 10, 30, 30, .5))
A['water_page'] = rr(96, 80, 320, 380, 20, '#FBF6E9') + ''.join(ln(f'M136 {140+k*40} L{376-(k%3)*30} {140+k*40}', '#D6C8A6', 8) for k in range(8)) + ci(256, 270, 150, '#FFE7A0', .25)
A['water_sea_ink'] = A['water_pen'] + g(A['water_page'], 0, 0, .5, 0, 120, 380)

# ---- what each wonder looks like in the scene, before it is found ----
A['water_water_life'] = A['water_shore'] + ''.join(ci(130 + k * 70, 380, 8, '#6FB3E0', .9) for k in range(5))
A['water_twelve_springs'] = A['water_rock']
A['water_maryam_stream'] = g(A['water_palm'], 0, -30, .85) + A['water_ground']
A['water_ayyub_spring'] = A['water_ground'] + ''.join(el(150 + k * 70, 400, 30, 18, '#9A8E80') for k in range(4))

# ---- the stickers: each wonder on a coloured round mat with a soft pattern ----
STICKERS = {
    'water_life': ('water_flowers', '#DFF1D6'), 'rain': ('water_rain', '#DCE9F7'), 'twelve_springs': ('water_rock', '#F2E6D6'),
    'maryam_stream': ('water_maryam_stream', '#E6F2D8'), 'ayyub_spring': ('water_ayyub_spring', '#E9F1E6'), 'ships': ('water_ships', '#D8EAF7'),
    'ark_judi': ('water_ark', '#E8EFD9'), 'sea_split': ('water_sea_split', '#D5E8F5'), 'fish': ('water_fresh_fish', '#D6EEF2'),
    'pearls': ('water_pearls', '#F5E6EC'), 'two_seas': ('two_seas_card', '#DDEEF7'), 'musa_fish': ('water_musa_fish', '#E1EEF5'),
    'whale_water': ('water_whale', '#D9E6F2'), 'deep': ('water_deep_dark', '#C9D2E8'), 'sea_ink': ('water_sea_ink', '#F2ECDA'),
}
def sticker(art, bg):
    pattern = ''.join(pa(f'M{x} {y-12} Q{x+12} {y} {x} {y+12} Q{x-12} {y} {x} {y-12} Z', '#FFFFFF', .4) for x in range(40, 512, 72) for y in range(40, 512, 72) if (x // 72 + y // 72) % 2 == 0)
    return rr(0, 0, 512, 512, 90, bg) + pattern + f'<g transform="translate(46 46) scale(0.82)">{A[art]}</g>'
for name, (art, bg) in STICKERS.items(): A[f'sticker_{name}'] = sticker(art, bg)

if __name__ == '__main__':
    import re
    for n, b in A.items(): open(f'svg/{n}.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">{b}</svg>')
    names = sorted(A); cols = 10; rows = (len(names) + cols - 1) // cols
    sheet = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {cols*170} {rows*190}" width="{cols*170}" height="{rows*190}"><rect width="100%" height="100%" fill="#EAF3F8"/>']
    for i, n in enumerate(names):
        x, y = (i % cols) * 170, (i // cols) * 190
        sheet.append(f'<svg x="{x+5}" y="{y+5}" width="160" height="160" viewBox="0 0 512 512">{A[n]}</svg><text x="{x+85}" y="{y+182}" font-family="Arial" font-size="11" text-anchor="middle" fill="#1F2A44">{n}</text>')
    open('sheet.svg', 'w').write(''.join(sheet) + '</svg>')
    print(len(names), cols * 170, rows * 190)
