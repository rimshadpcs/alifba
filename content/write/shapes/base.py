"""Picture-letters for the Write tab: each picture is drawn straight onto the app's own stroke, so it can turn into the letter.
Tools, the boat and the small things that stand in for dots. Run export.py.
"""
import json, math, os
HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, '../../../app/src/main/assets/write/write_letters.json')
L = {l['order']: l for l in json.load(open(DATA))['letters']}
INK = '#2B2F3A'
def e(x, y, rx, ry, c, r=0, o=1): return f'<ellipse cx="{x}" cy="{y}" rx="{rx}" ry="{ry}" fill="{c}" fill-opacity="{o}" transform="rotate({r} {x} {y})"/>'
def p(d, c, o=1, x=''): return f'<path d="{d}" fill="{c}" fill-opacity="{o}" {x}/>'
def l(d, c, w, o=1, cap='round'): return f'<path d="{d}" stroke="{c}" stroke-width="{w}" fill="none" stroke-linecap="{cap}" stroke-linejoin="round" stroke-opacity="{o}"/>'
def eye(x, y, r=9): return e(x, y, r, r, INK) + e(x + r * .35, y - r * .35, r * .34, r * .34, '#FFFFFF')

# ---------------------------------------------------------------- boat: the bowl of baa, taa and thaa
def water(y, depth):
    top = f'M40 {y} ' + ' '.join(f'q22 -16 44 0 t44 0' for _ in range(5))
    return p(top + f' V{y+depth-40} Q480 {y+depth} 440 {y+depth} H80 Q40 {y+depth} 40 {y+depth-40} Z', '#CDE9F7')
def boat(n, depth):
    d = L[n]['strokes'][0]['d']
    s = '<clipPath id="tipL"><path d="M80 150 H190 V249 L80 237.4 Z"/></clipPath><clipPath id="tipR"><path d="M330 140 H430 V220 L330 248.4 Z"/></clipPath>' + water(300, depth)
    s += l('M392 200 L404 112', '#8A5A32', 8) + p('M405 108 Q436 104 462 124 Q434 134 401 146 Z', '#F2B33D')     # flag
    s += p('M136 232 Q262 272 380 222 L389 288 Q372 330 262 336 Q150 330 137 275 Z', '#F5DDB8')           # inside of the boat
    s += l('M150 262 Q262 296 380 254', '#E2BD8A', 13)                                                       # the seat
    s += l(d, '#A9572A', 66) + l(d, '#D9793B', 56) + l(d, '#B9612E', 23) + l(d, '#D9793B', 17)               # hull and its planks
    for a, b in (('M379 213 L380 217', 'M382 226 L386 240'), ('M135 227 L134.5 230', 'M133 236 L131.5 250')):   # painted tips with a band
        side = 'R' if a.startswith('M379') else 'L'
        s += f'<g clip-path="url(#tip{side})">' + l(a, '#8A431F', 66) + l(a, '#C8452F', 56) + '</g>' + l(b, '#FFF1D6', 57, cap='butt')
    s += l('M150 352 q14 -10 28 0 t28 0 t28 0 t28 0 t28 0 t28 0 t28 0 t28 0', '#FFFFFF', 7, .95)                 # foam along the hull
    s += ''.join(l(f'M{x} {y} q14 -10 28 0 t28 0', '#FFFFFF', 6, .9) for x, y in ((66, 338), (404, 340)))
    return s
def fish(x, y, r):
    return (p(f'M{x-r*.6} {y} L{x-r*1.7} {y-r*.75} Q{x-r*1.35} {y} {x-r*1.7} {y+r*.75} Z', '#E0592F') + e(x, y, r * 1.08, r, '#F47B3E')
        + p(f'M{x-r*.35} {y-r*.95} Q{x-r*.05} {y} {x-r*.35} {y+r*.95} Q{x-r*.75} {y+r*.6} {x-r*.85} {y} Q{x-r*.75} {y-r*.6} {x-r*.35} {y-r*.95} Z', '#FFD9B0')
        + eye(x + r * .45, y - r * .2, r * .24) + l(f'M{x+r*.5} {y+r*.36} q{r*.2} {r*.16} {r*.4} 0', INK, 3.5))
def bird(x, y, r, c, dark, flip=1):
    return (f'<g transform="translate({x} {y}) scale({flip} 1)">' + p(f'M{-r*.8} {-r*.2} L{-r*1.2} {-r*.42} L{-r*1.16} {r*.2} L{-r*.8} {r*.3} Z', dark) + e(0, 0, r, r, c)
        + e(r * .1, r * .42, r * .6, r * .46, '#FFFFFF', 0, .75) + p(f'M{-r*.75} {-r*.05} Q{-r*.1} {-r*.3} {r*.12} {r*.22} Q{-r*.35} {r*.7} {-r*.75} {-r*.05} Z', dark)
        + p(f'M{r*.86} {-r*.28} L{r*1.4} {-r*.06} L{r*.88} {r*.16} Z', '#F5A21F') + eye(r * .45, -r * .25, r * .22) + '</g>')
def star(x, y, r):
    pt = [(x + (r if i % 2 == 0 else r * .56) * math.sin(i * math.pi / 5), y - (r if i % 2 == 0 else r * .56) * math.cos(i * math.pi / 5)) for i in range(10)]
    d = 'M' + ' L'.join(f'{a:.1f} {b:.1f}' for a, b in pt) + ' Z'
    return f'<path d="{d}" fill="#E79A12" stroke="#E79A12" stroke-width="15" stroke-linejoin="round"/><path d="{d}" fill="#FFC934" stroke="#FFC934" stroke-width="7" stroke-linejoin="round"/>' + e(x - r*.22, y - r*.2, r*.2, r*.13, '#FFE79A', -35)

# ---------------------------------------------------------------- whale: the open mouth of jeem, haa and khaa
def whale(n):
    d = L[n]['strokes'][0]['d']; cut = d.index('345 257') + len('345 257')
    back, jaw = d[:cut], 'M345 257' + d[cut:]
    s = p('M345 262 Q270 286 220 322 Q178 372 204 436 Q262 476 352 444 Q372 350 345 262 Z', '#FBD5D6')      # inside of the mouth
    s += p('M232 452 Q250 400 330 418 Q352 424 350 446 Q290 478 232 452 Z', '#F29AA0')                      # tongue
    s += p('M190 232 Q150 236 112 206 Q96 188 112 176 Q140 176 160 192 Q160 164 182 150 Q200 150 200 172 Q200 204 206 222 Z', '#2F6CB5')  # tail
    s += l(jaw, '#3D7FCB', 64) + l(jaw, '#9CCBF2', 52) + ''.join(l(jaw, a, w) for a, w in (('#6FA9DF', 31), ('#9CCBF2', 25), ('#6FA9DF', 4)))   # belly folds
    neck = jaw[:jaw.index('180 400') + len('180 400')]
    s += l(neck, '#3D7FCB', 64)
    s += l(back, '#3D7FCB', 64) + l('M212 206 Q250 198 296 214', '#6FA9DF', 9)
    s += eye(292, 246, 12) + e(268, 268, 12, 8, '#F7A6A6', 0, .55)
    s += p('M196 372 Q150 384 116 432 Q160 452 206 424 Q222 396 196 372 Z', '#2F6CB5')                                         # fin
    return s

PIC = {
    2: boat(2, 190) + fish(*L[2]['dots'][0]),
    3: boat(3, 110) + bird(*L[3]['dots'][0][:2], 27, '#4BA3E3', '#2C7CBD') + bird(*L[3]['dots'][1][:2], 27, '#F26D7E', '#CF4558', -1),
    4: boat(4, 110) + ''.join(star(*x) for x in L[4]['dots']),
    5: whale(5) + fish(*L[5]['dots'][0]),
    6: whale(6),
    7: whale(7) + bird(*L[7]['dots'][0][:2], 29, '#FFC93C', '#E39F14'),
}
NOTE = {2: 'Boat, one fish below', 3: 'Boat, two birds above', 4: 'Boat, three stars above', 5: 'Whale, fish in its mouth', 6: 'Whale, nothing in its mouth', 7: 'Whale, one bird above'}
def letter(n, o=1, c='#34385A'):
    return f'<g opacity="{o}">' + ''.join(l(s['d'], c, s['width']) for s in L[n]['strokes']) + ''.join(e(x, y, r, r, c) for x, y, r in L[n]['dots']) + '</g>'
def svg(body, box='20 50 480 480'): return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{box}">{body}</svg>'
