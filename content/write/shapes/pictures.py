"""All 28 picture-letters: PIC[order] is the drawing, on the letter's own numbers."""
import math, re
from base import *
from dinosaur import dino, egg, butterfly, spiral, sample, svg as _s
def S(n, i=0): return L[n]['strokes'][i]['d']
def D(n): return L[n]['dots']
def split(d, mark): k = d.index(mark) + len(mark); return d[:k], 'M' + mark + d[k:]
def f(v): return f'{v:.1f}'
class Curve:
    def __init__(c, d):
        c.p = sample(d); c.s = [0]
        for a, b in zip(c.p, c.p[1:]): c.s.append(c.s[-1] + math.dist(a, b))
        c.end = c.s[-1]
    def off(c, s, o=0):
        i = next((k for k in range(1, len(c.s)) if c.s[k] >= s), len(c.s) - 1); t = (s - c.s[i-1]) / max(c.s[i] - c.s[i-1], 1e-6)
        a, b = c.p[i-1], c.p[i]; j, k = c.p[max(i-4, 0)], c.p[min(i+3, len(c.p)-1)]; m = math.dist(j, k) or 1
        return a[0] + (b[0]-a[0])*t + (k[1]-j[1])/m*o, a[1] + (b[1]-a[1])*t - (k[0]-j[0])/m*o
    def line(c, s0, s1, o=0, k=30): return 'M' + ' L'.join('%.1f %.1f' % c.off(s0 + (s1-s0)*i/k, o) for i in range(k + 1))
    def band(c, s, a, b): (x, y), (z, w) = c.off(s, a), c.off(s, b); return f'M{f(x)} {f(y)} L{f(z)} {f(w)}'
def body(d, K, C, w=56): return l(d, K, w + 10) + l(d, C, w)
def big(x, y, r=12): return e(x, y, r * 1.45, r * 1.55, '#FFFFFF') + eye(x + 1, y + 1, r)
def smile(x, y, w, c=INK): return l(f'M{x-w} {y} Q{x} {y+w*.8} {x+w} {y}', c, 5)

# ---- alif: pencil
def pencil():
    return (p('M228 292 H292 L266 372 Q260 382 254 372 Z', '#F7DDB5') + p('M246.5 349 H273.5 L266 372 Q260 382 254 372 Z', INK)
        + p('M228 150 V122 Q228 86 260 86 Q292 86 292 122 V150 Z', '#F58CA6') + p('M228 146 H292 V168 H228 Z', '#B9C2D6') + l('M228 157 H292', '#8E99B3', 4, cap='butt')
        + p('M228 168 H292 V294 Q281 306 270.5 294 Q260 306 249.5 294 Q239 306 228 294 Z', '#FFC93C') + p('M228 168 H246 V297 Q236 303 228 294 Z', '#FFDD7A') + p('M274 168 H292 V294 Q283 303 274 297 Z', '#EFA81E')
        + l('M176 410 q18 -24 36 0 t36 0 t36 0 t36 0 t24 -8', '#5A7BF6', 8, .55))
# ---- daal, dhaal: sitting bear
def bear():
    C, K, F = '#A46E44', '#7C4F2D', '#E3BE94'
    s = p('M236 220 Q206 262 212 312 L300 306 Q318 280 296 240 Q270 206 236 220 Z', '#C99A6B') + p('M232 236 Q212 268 218 304 L262 304 Q272 262 258 236 Z', F)
    s += body(S(8), K, C) + e(184, 312, 27, 34, K) + e(184, 312, 22, 29, '#B98459') + e(182, 320, 10, 12, F) + ''.join(e(x, y, 4.5, 5.5, F) for x, y in ((170, 300), (182, 295), (194, 300)))
    s += ''.join(e(x, 156, 19, 19, K) + e(x, 156, 14.5, 14.5, C) + e(x, 158, 8, 8, F) for x in (208, 280)) + e(244, 194, 49, 45, K) + e(244, 194, 44, 40, C)
    s += e(236, 212, 24, 18, F) + e(236, 203, 9.5, 7, INK) + l('M236 208 V215 M236 215 Q229 222 222 217 M236 215 Q243 222 250 217', INK, 3.5) + eye(217, 186, 8) + eye(257, 186, 8)
    return s + l('M274 250 Q262 282 232 280', K, 30) + l('M274 250 Q262 282 232 280', '#B27B4F', 21)
def bee(x, y, r):
    return (e(x - 9, y - r * .95, r * .34, r * .52, '#D5ECFA', -22) + e(x + 9, y - r * .95, r * .34, r * .52, '#BFE0F5', 22) + e(x, y, r * 1.05, r * .84, '#FFC934')
        + ''.join(l(f'M{x+k} {y-r*h} Q{x+k+5} {y} {x+k} {y+r*h}', INK, 7, cap='butt') for k, h in ((2, .8), (16, .68))) + p(f'M{x+r*1.0} {y-5} L{x+r*1.32} {y} L{x+r*1.0} {y+5} Z', INK) + eye(x - 14, y - 4, 5.5) + smile(x - 14, y + 8, 4.5))
# ---- raa, zay: leaping dolphin
def dolphin():
    C, K, B = '#4FA8DE', '#2E7FB5', '#D8F0FC'; c = Curve(S(10)); turn = lambda s: f'<g transform="translate(21 0) rotate(-5 283 228)">{s}</g>'
    x, y = c.off(135, 24); s = p(f'M{f(x-2)} {f(y-42)} Q{f(x+40)} {f(y-14)} {f(x+50)} {f(y+34)} Q{f(x+16)} {f(y+16)} {f(x-20)} {f(y+26)} Z', K)
    s += p('M112 384 Q92 338 48 330 Q46 366 70 392 Q36 402 22 440 Q66 450 108 420 Z', K)          # tail
    s += turn(p('M252 236 Q252 214 262 204 Q262 184 270 172 Q278 164 286 173 Q292 186 293 203 Q310 212 316 236 L300 266 H262 Z', K)) + body(S(10), K, C)
    s += turn(p('M257 238 Q257 216 267 207 Q267 187 274 177 Q278 172 282 178 Q288 190 288 206 Q306 215 311 238 L298 266 H264 Z', C))
    s += l(c.line(26, c.end - 48, -16), B, 20) + turn(l('M277 182 Q270 204 262 222', K, 4.5) + eye(288, 232, 10) + e(292, 254, 8, 5.5, '#F9A9A0', 0, .85))
    a, b = c.off(92, -14); s += p(f'M{f(a+10)} {f(b-12)} Q{f(a-36)} {f(b+0)} {f(a-52)} {f(b+36)} Q{f(a-12)} {f(b+38)} {f(a+14)} {f(b+22)} Z', K)
    return s + ''.join(e(x, y, r, r * 1.2, '#A9DDF5') for x, y, r in ((262, 486, 8), (292, 474, 6), (128, 350, 7), (150, 326, 5)))
def ball(x, y, r):
    return e(x, y, r, r, '#FFFFFF') + p(f'M{x} {y-r} A{r} {r} 0 0 1 {x+r*.87} {y+r*.5} L{x} {y} Z', '#F0524F') + p(f'M{x+r*.87} {y+r*.5} A{r} {r} 0 0 1 {x-r*.87} {y+r*.5} L{x} {y} Z', '#FFC934') + p(f'M{x-r*.87} {y+r*.5} A{r} {r} 0 0 1 {x} {y-r} L{x} {y} Z', '#5A7BF6') + e(x, y, r * .24, r * .24, '#FFFFFF')
# ---- ain, ghain: winding road with a car, and a balloon over it
def tree(x, y, k=1): return l(f'M{x} {y} V{y+26*k}', '#8A5A36', 8*k) + e(x, y - 10*k, 21*k, 25*k, '#6DB653') + e(x - 6*k, y - 17*k, 8*k, 9*k, '#8FCC74')
def hill(): return p('M120 330 Q150 168 262 148 Q392 160 420 330 Q446 470 410 506 H118 Q84 470 120 330 Z', '#D5EFC3')
def rr(x, y, w, h, r, q): return f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{r}" fill="{q}"/>'
def wheel(x, y, r): return e(x, y, r, r, '#2B2F3A') + e(x, y, r * .42, r * .42, '#C9D0E2')
def balloon(x, y, r): return l(f'M{x-12} {y+r-6} L{x-7} {y+r+13} M{x+12} {y+r-6} L{x+7} {y+r+13}', '#8A5A36', 3) + rr(x - 10, y + r + 11, 20, 14, 4, '#B9804A') + e(x, y, r, r, '#F0524F') + p(f'M{x} {y-r} Q{x-r*.95} {y} {x-8} {y+r*.97} H{x+8} Q{x+r*.95} {y} {x} {y-r} Z', '#FFC934') + p(f'M{x} {y-r} Q{x-r*.4} {y} {x-4} {y+r*.99} H{x+4} Q{x+r*.4} {y} {x} {y-r} Z', '#F0524F') + e(x - r*.5, y - r*.45, r*.13, r*.22, '#FFFFFF', 30, .7)
def road():
    s = hill() + tree(150, 250, .9) + tree(388, 372, 1.05) + tree(392, 236, .8) + tree(126, 470, .8)
    s += body(S(18), '#5A647C', '#7D889F') 
    s += f'<path d="{S(18)}" fill="none" stroke="#FFFFFF" stroke-width="6" stroke-linecap="round" stroke-dasharray="17 19"/>'
    x, y = 268, 462     # the car, on the flat bit at the bottom
    s += p(f'M{x-46} {y+6} Q{x-48} {y-14} {x-30} {y-16} L{x-19} {y-36} Q{x-16} {y-41} {x-9} {y-41} H{x+13} Q{x+20} {y-41} {x+24} {y-35} L{x+33} {y-17} Q{x+52} {y-14} {x+51} {y+6} Z', '#C9352F') + p(f'M{x-42} {y+3} Q{x-44} {y-11} {x-28} {y-13} L{x-16} {y-33} Q{x-14} {y-37} {x-9} {y-37} H{x+12} Q{x+17} {y-37} {x+20} {y-32} L{x+30} {y-14} Q{x+47} {y-12} {x+47} {y+3} Z', '#F0524F')
    return s + p(f'M{x-17} {y-15} L{x-9} {y-31} H{x} V{y-15} Z M{x+5} {y-15} V{y-31} H{x+13} L{x+21} {y-15} Z', '#CFEBFA') + e(x + 44, y - 6, 4, 4, '#FFE28A') + wheel(x - 24, y + 7, 13) + wheel(x + 28, y + 7, 13)
# ---- faa: snail
def snail():
    C, K, B = '#F2B872', '#C8843A', '#8C52BE'; sh, bd = split(S(20), '391 252'); c = Curve(bd)
    s = ''.join(l(f'M{a} 214 Q{a} 180 {b} 158', K, 16) + l(f'M{a} 214 Q{a} 180 {b} 158', C, 9) + e(b, 152, 17, 17, K) + e(b, 152, 13, 13, '#FFFFFF') + eye(b + 1, 153, 8) for a, b in ((122, 106), (146, 160)))
    s += body(bd, K, C) + l(c.line(30, c.end - 60, 17), '#FBE0B4', 13) + smile(130, 236, 11) + e(112, 252, 7, 5, '#F58F7A', 0, .7) + e(152, 254, 7, 5, '#F58F7A', 0, .7)
    s += p(sh + ' Z', '#D9B5F2') + l(sh, '#7B3FB0', 66) + l(sh, '#A765D8', 56) + l(sh, '#C590EC', 10)
    return s + e(334, 202, 24, 24, '#D9B5F2') + spiral(334, 204, 22, 1.5, .4, '#8C52BE', 7)
def rain(x, y, r): return p(f'M{x} {y-r*1.25} Q{x+r*1.0} {y-r*.1} {x+r*.9} {y+r*.3} A{r*.9} {r*.9} 0 0 1 {x-r*.9} {y+r*.3} Q{x-r*1.0} {y-r*.1} {x} {y-r*1.25} Z', '#45AEE6') + e(x - r*.36, y + r*.3, r*.17, r*.3, '#FFFFFF', 15, .85)
# ---- kaaf: long-neck with a caterpillar on its back
def longneck():
    C, K, B = '#7E8DEB', '#5463C4', '#B3BCF7'; d = S(22); c = Curve(d)
    s = ''.join(l(f'M{x} 340 V392', K, 46) + l(f'M{x} 340 V392', C, 36) + l(f'M{x-9} 406 h18', '#E4E8FD', 7) for x in (206, 306))
    s += p('M150 262 Q250 238 366 262 Q360 336 258 336 Q150 332 150 262 Z', B) + body(d, K, C) + l(c.line(40, 190, 17), B, 14)
    s += e(380, 112, 46, 35, K) + e(380, 112, 41, 30, C) + big(372, 104, 9.5) + smile(398, 122, 11) + e(414, 104, 3.5, 4, K) + e(384, 126, 8, 5, '#F4A6C0', 0, .8)
    s += ''.join(e(x, y, r, r * .85, K, 0, .5) for x, y, r in ((362, 200, 8), (350, 236, 10), (300, 334, 11), (252, 344, 8), (200, 322, 10), (148, 276, 8)))
    k = Curve(S(22, 1)); s += l(S(22, 1), '#3F9A4E', 36) + l(S(22, 1), '#7ED07A', 27) + ''.join(l(k.band(q, 11, -11), '#3F9A4E', 4) for q in range(34, int(k.end) - 6, 19))
    return s + l('M280 130 Q274 112 262 108 M294 130 Q300 112 312 110', '#3F9A4E', 5) + e(288, 144, 22, 21, '#3F9A4E') + e(288, 144, 18, 17, '#7ED07A') + eye(281, 141, 5) + eye(296, 141, 5) + smile(289, 151, 5)
# ---- laam: flamingo
def flamingo():
    C, K, B = '#F77F9B', '#D2506F', '#FDC3CF'
    s = l('M236 424 V510 M236 510 H254', '#E8708A', 9) + l('M282 424 L306 462 L284 496', '#E8708A', 9)
    s += p('M171 300 Q250 268 342 310 Q346 404 255 409 Q168 404 171 300 Z', B) + p('M196 250 Q150 254 124 232 Q118 270 142 296 Q120 300 108 320 Q146 340 190 322 Z', K) + body(S(23), K, C)
    s += p('M196 320 Q262 282 318 322 Q300 384 232 384 Q250 366 250 352 Q224 366 206 356 Q224 346 226 334 Q208 334 196 320 Z', '#F2688A') + p('M368 96 Q412 94 418 138 Q414 156 400 154 Q392 132 366 136 Z', '#F9C9A0') + p('M405 110 Q420 124 418 140 Q414 156 400 154 Q396 142 388 137 Q400 128 405 110 Z', INK)
    return s + e(346, 116, 38, 36, K) + e(346, 116, 33, 31, C) + big(352, 110, 9.5) + e(336, 128, 9, 6, '#FFC2CB')
# ---- meem: giraffe
def giraffe():
    C, K, B, P_ = '#F7C957', '#C98E22', '#FDEBBB', '#BE7C30'; hd, nk = split(S(24), '212 299'); c = Curve(nk)
    s = l(c.line(12, c.end + 0, -33), '#A7642A', 13) + body(nk, K, C) + ''.join(e(x, y, a, b, P_, r) for x, y, a, b, r in ((192, 348, 11, 14, 10), (162, 372, 9, 12, 0), (184, 394, 11, 13, -10), (160, 418, 9, 11, 0), (186, 440, 10, 12, 8), (164, 464, 10, 10, 0)))
    s += ''.join(l(f'M{x} 226 L{x+k} 180', K, 13) + e(x + k, 174, 12, 12, '#A7642A') for x, k in ((262, -6), (296, 4))) + e(222, 232, 30, 14, K, 28) + e(224, 233, 22, 8, '#F4B6A6', 28)
    s += body(hd, K, C) + p(hd + ' Z', C) + e(328, 296, 37, 36, K) + e(328, 296, 32, 31, B) + e(346, 284, 4, 5.5, K) + e(326, 280, 4, 5.5, K) + l('M308 306 Q330 322 350 304', K, 5)
    s += big(276, 262, 11) + e(268, 294, 11, 7, '#F7A08A', 0, .75) + e(248, 270, 8, 9, P_)
    return s + ''.join(p(f'M{x} 506 Q{x+4} {y} {x+k} {y-12} Q{x+16} {y+8} {x+18} 506 Z', '#7CC45A') for x, y, k in ((118, 474, -4), (138, 462, 10), (184, 466, 6), (206, 476, 16)))
# ---- noon: nest
def nest():
    C, K = '#C08A50', '#86582C'; c = Curve(S(25)); x, y, r = D(25)[0]
    s = p('M171 300 Q258 274 347 296 Q352 420 260 426 Q168 416 171 300 Z', '#E6C894') + e(x, y + 52, 41, 40, '#FFD75E') + e(x, y + 62, 25, 26, '#FFEBA6') + e(x - 36, y + 50, 11, 22, '#F2B93B', 18) + e(x + 36, y + 50, 11, 22, '#F2B93B', -18) + body(S(25), K, C)
    for i in range(46):
        q = (i * 37) % int(c.end - 20) + 4; o = (i * 29) % 46 - 23; a = c.off(q, o); b = c.off(min(q + 30, c.end), max(-30, min(30, o + (i % 3 - 1) * 14))); s += l(f'M{f(a[0])} {f(a[1])} L{f(b[0])} {f(b[1])}', ('#86582C', '#E3B878', '#A06C38')[i % 3], 5)
    s += ''.join(l(t, K, 6) for t in ('M150 330 L118 316', 'M150 380 L122 396', 'M366 330 L396 312', 'M356 384 L386 396', 'M232 448 L212 470')) + p('M396 312 q6 -26 32 -24 q-4 24 -32 24 Z', '#74B94E')
    return s + l(f'M{x} {y-r} q-4 -14 -14 -16 M{x} {y-r} q4 -14 12 -17', '#E09A14', 5) + e(x, y, r, r, '#FFD75E') + p(f'M{x-9} {y+4} L{x} {y+20} L{x+9} {y+4} Q{x} {y-2} {x-9} {y+4} Z', '#F58A2C') + eye(x - 12, y - 5, 6) + eye(x + 12, y - 5, 6)
# ---- haa (soft): water drop
def drop():
    C, K, B = '#4FB3E8', '#2C88BF', '#C9ECFC'; d = S(26)
    s = p('M170 240 Q206 172 251 100 Q260 88 269 100 Q314 172 350 240 Z', K) + l(d, K, 66) + p('M176 240 Q212 174 255 105 Q260 97 265 105 Q308 174 344 240 Z', C) + p(d + ' Z', B) + l(d, C, 56)
    return s + l('M198 262 Q194 292 212 314', '#FFFFFF', 10, .75) + e(248, 254, 9, 14, '#FFFFFF', 20, .9) + e(150, 372, 12, 5, '#BFE6FA') + e(260, 390, 96, 11, '#BFE6FA', 0, .8)
# ---- waaw: tadpole
def tadpole():
    C, K, B = '#5DC08F', '#348A62', '#A9E3C6'; hd, tl = split(S(27), '317 312'); c = Curve(tl)
    way = [c.off(c.end * k / 40, 26 + 28 * math.sin(math.pi * k / 40)) for k in range(41)] + [c.off(c.end * k / 40) for k in range(40, -1, -1)]; fin = 'M' + ' L'.join('%.1f %.1f' % a for a in way) + ' Z'; x, y = c.off(c.end)
    s = p(fin, B, .75) + f'<g transform="translate({f(x)} {f(y)}) rotate(28)"><path d="M34 -14 Q-14 -50 -66 -38 Q-50 -16 -50 0 Q-50 18 -66 40 Q-14 50 34 14 Z" fill="#82D3A9" stroke="{K}" stroke-width="5" stroke-linejoin="round"/></g>' + body(tl, K, C) + l(c.line(10, c.end - 4), B, 8)
    s += body(hd + ' Z', K, C) + p(hd + ' Z', C) + e(258, 300, 42, 26, B) + big(234, 262, 12) + big(284, 262, 12) + smile(259, 294, 14) + e(222, 292, 9, 6, '#F7A08A', 0, .8) + e(297, 292, 9, 6, '#F7A08A', 0, .8)
    return s + ''.join(e(x, y, r, r, '#A9DDF5') + e(x, y, r - 3, r - 3, '#E4F6FD') for x, y, r in ((372, 244, 12), (394, 214, 8), (376, 190, 6)))
# ---- saad, daad: rocket with a fire trail
def rocket():
    C, K, R, RK = '#5E8BF0', '#3A5FC0', '#F0524F', '#BF3432'; ring, rest = split(S(14), '258 315'); c = Curve('M220 254' + S(14).split('220 254')[1])
    hull = 'M300 304 C306 292 310 279.4 318 268 C326.9 255.3 338.3 241.1 352 232 C366.4 222.5 386.3 213.4 403 213 C418.9 212.6 439 218.2 450 228 C460.7 237.5 469.3 256.4 469 270 C468.7 283 460.3 298.5 450 308 C438.4 318.7 417.4 324 400 328 C382.4 332.1 362.9 332.2 345 332 C327.9 331.8 310.3 330.2 295 327 C281.6 324.2 268.1 321.3 258 315 Z'
    fire = c.line(20, c.end)
    s = body(fire, '#E8772A', '#FFA63D') + l(c.line(40, c.end - 14), '#FFD75E', 26) + l(c.line(56, c.end - 60), '#FFF3C4', 8)
    s += ''.join(e(x, y, r, r, q) for x, y, r, q in ((40, 262, 13, '#FFC56B'), (72, 246, 9, '#FFD992'), (44, 232, 7, '#FFE3AE')))
    s += p('M318 344 Q300 392 250 402 Q246 360 272 322 Z', RK) + p('M312 342 Q294 382 256 394 Q254 360 278 326 Z', '#D8413F')
    s += f'<path d="M270 330 Q222 318 196 232 Q236 220 274 266 Q290 280 300 300 Z" fill="{R}" stroke="{RK}" stroke-width="5" stroke-linejoin="round"/>' + l('M214 244 Q226 282 250 304', '#FF8A80', 7)
    s += body(hull, K, C) + p(hull, C) + '<clipPath id="nose"><path d="M436 150 Q412 270 436 400 H540 V150 Z"/></clipPath>' + f'<g clip-path="url(#nose)">{body(hull, RK, R)}{p(hull, R)}</g>' + l('M434 193 Q413 270 431 347', '#FFFFFF', 9, cap='butt')
    s += l('M330 222 Q356 204 388 200', '#93B4FA', 9) + e(352, 278, 47, 46, '#FFFFFF') + e(352, 278, 38, 37, '#BFE6FA') + p('M322 262 Q332 246 350 243 L330 290 Z', '#E9F7FE')
    return s + l('M352 306 Q372 302 379 284', '#93CFF0', 6) + ''.join(e(f(352 + 42.5*math.cos(a)), f(278 + 41.5*math.sin(a)), 2.6, 2.6, '#9FB4DC') for a in [k*math.pi/4 for k in range(8)])
def planet(x, y, r):
    return l(f'M{x-r*1.45} {y+r*.42} Q{x} {y-r*.35} {x+r*1.45} {y-r*.42}', '#E39F14', 6) + e(x, y, r * .95, r * .95, '#9B6FE0') + p(f'M{x-r*.8} {y-r*.5} Q{x} {y-r*.1} {x+r*.8} {y-r*.52} Q{x+r*.5} {y-r*.95} {x} {y-r*.95} Q{x-r*.5} {y-r*.95} {x-r*.8} {y-r*.5} Z', '#B892EE') + l(f'M{x-r*1.45} {y+r*.42} Q{x+r*.1} {y+r*.75} {x+r*1.45} {y-r*.42}', '#FFC934', 7)
# ---- taa (heavy), dhaa: submarine
def submarine():
    C, K, O, OK = '#FFC93C', '#D69612', '#F0524F', '#BF3432'
    hull = S(16).split(' C177 328.2')[0]; s = water(176, 250) + ''.join(l(f'M{x} {y} q12 -9 24 0 t24 0', '#FFFFFF', 5, .9) for x, y in ((66, 214), (400, 208), (70, 384), (396, 378)))
    s += ''.join(e(x, y, r, r, '#FFFFFF', 0, .85) + e(x, y, r - 3, r - 3, '#DDF1FB') for x, y, r in ((84, 290, 9), (66, 262, 6), (92, 244, 7)))
    s += e(120, 298, 12, 27, OK) + e(120, 354, 12, 27, OK) + e(120, 298, 8, 22, O) + e(120, 354, 8, 22, O) + l('M154 326 H214', K, 66) + l('M154 326 H214', '#F2B42A', 56) + e(122, 326, 11, 13, OK)
    s += l(S(16, 1), K, 66) + l(S(16, 1), '#FFD968', 56) + l('M166 176 H220 M166 196 H220', O, 11, cap='butt')
    s += f'<path d="M193 84 H222 Q238 84 238 100 V132 Q238 148 222 148 H193 Z" fill="#FFD968" stroke="{K}" stroke-width="5" stroke-linejoin="round"/>' + l('M196 88 V144', '#FFD968', 12, cap='butt') + e(235, 116, 13, 25, K) + e(236, 116, 9, 20, '#BFE6FA') + e(234, 108, 3.5, 7, '#FFFFFF')
    s += body(hull + ' Z', K, C) + p(hull + ' Z', C) + l('M188 330 Q290 342 362 304', '#EBAA1E', 10) + l('M262 212 Q300 196 336 208', '#FFE48F', 9)
    s += e(282, 270, 49, 48, OK) + e(282, 270, 44, 43, O) + e(282, 270, 34, 33, '#BFE6FA') + p('M256 256 Q264 242 280 239 L262 280 Z', '#E9F7FE')
    s += l('M284 295 Q301 291 307 275', '#93CFF0', 6) + ''.join(e(f(282 + 39.5*math.cos(a)), f(270 + 38.5*math.sin(a)), 2.6, 2.6, '#FFC2BE') for a in [k*math.pi/4 for k in range(8)])
    return s + e(356, 262, 17, 17, OK) + e(356, 262, 11, 11, '#BFE6FA') + ''.join(e(x, 308, 3.6, 3.6, K) for x in (216, 238, 330, 350))
def sun(x, y, r): return ''.join(l(f'M{f(x + r*.95*math.cos(a))} {f(y + r*.95*math.sin(a))} L{f(x + r*1.25*math.cos(a))} {f(y + r*1.25*math.sin(a))}', '#F5A21F', 6) for a in [k * math.pi / 5 for k in range(10)]) + e(x, y, r * .86, r * .86, '#FFC934') + e(x - r*.28, y - r*.3, r*.24, r*.17, '#FFE79A', -35)
# ---- qaaf: ice cream with two cherries
def icecream():
    C, K, B = '#F7A1BF', '#D4648E', '#FFD0DF'; hd, tl = split(S(21), '366 325'); c = Curve(tl); G, GK = '#54B5E0', '#2C86B2'
    s = p('M236 448 H282 L276 480 H242 Z', GK) + e(259, 488, 56, 13, GK) + e(259, 485, 51, 9, G)
    s += e(214, 318, 62, 58, '#EBD08C') + e(214, 318, 57, 53, '#FFEFC0') + p('M160 320 Q256 350 366 330 Q350 420 257 424 Q160 410 160 320 Z', '#D6F0FB') + l('M180 292 Q188 276 204 270', '#FFFFFF', 9)
    s += body(hd + ' Z', K, C) + p(hd + ' Z', C) + l('M246 262 Q256 226 290 216', B, 11)
    s += ''.join(e(x, y, r, r * .8, '#E3DCC8') + e(x, y - 2, r - 4, r * .8 - 4, '#FFFFFF') for x, y, r in ((272, 196, 26), (344, 198, 26), (308, 188, 32)))
    s += ''.join(l(f'M{x} {y} l{a} {b}', q, 7) for x, y, a, b, q in ((258, 300, 9, 6, '#5A7BF6'), (286, 238, 10, -4, '#FFD84D'), (340, 244, 8, 7, '#6DC07A'), (286, 330, 11, 2, '#6DC07A'), (312, 336, 9, -5, '#5A7BF6')))
    s += ''.join(l(f'M{x} {y} l{a} {b}', q, 7) for x, y, a, b, q in ((302, 272, 9, 5, '#FFD84D'), (328, 284, 3, 10, '#5A7BF6'), (276, 276, 3, 10, '#6DC07A'), (350, 276, 9, -4, '#E5374F'), (294, 308, 10, -3, '#E5374F'), (262, 250, 8, -6, '#FFD84D'), (314, 250, 9, 5, '#E5374F')))
    s += body(tl, GK, G) + l(c.line(20, c.end - 8, -10), '#A5DCF4', 9) + ''.join(e(*c.off(q, 8), 5.5, 5.5, '#FFFFFF', 0, .85) for q in range(70, int(c.end) - 60, 46))
    (a, b, r), (x, y, _) = D(21)
    s += l(f'M{a} {b-20} Q{a-4} 104 312 84 M{x} {y-20} Q{x+6} 106 312 84', '#5C8B3A', 6) + p('M312 86 Q334 58 372 70 Q352 100 312 86 Z', '#74B94E')
    return s + ''.join(e(i, j, r + 2, r + 2, '#A81F38') + e(i, j, r - 2, r - 2, '#E5374F') + e(i - 9, j - 9, 6, 4.5, '#FFFFFF', -35, .85) for i, j in ((a, b), (x, y)))
# ---- seen, sheen: play castle with a slide
def castle(roof2=True):
    C, K, B, R, RK, T, TK = '#B7A0EC', '#7E62BE', '#D9CBF8', '#F2667C', '#C9435B', '#35BFA6', '#1F907B'
    d = S(12); k = d.index('235 254') + 7; wall, sl = d[:k], 'M235 254' + d[k:]; c = Curve(sl)
    s = p('M250 352 Q300 318 400 322 Q486 330 498 392 Q500 440 452 452 H250 Q214 450 222 410 Z', '#CFEBB8') + ''.join(l(f'M{x} {y} q-3 -12 -9 -16 M{x} {y} q2 -14 8 -18', '#8CC86A', 5) for x, y in ((306, 412), (372, 430), (446, 408)))
    s += ''.join(l(f'M{x} {y} V470', '#8B97B8', 9) for x, y in ((112, 430), (206, 430))) + l('M84 472 H236', '#C9D0E2', 9)
    s += p('M240 262 H347 V250 L444 230 L462 290 Q440 330 400 332 H270 Z', B) + body(wall, K, C)
    for x, y, a in ((441, 232, -8), (347, 262, 0), (240, 264, 6)):
        s += f'<g transform="rotate({a} {x} {y})">' + p(f'M{x-12} {y+28} V{y+12} Q{x} {y-2} {x+12} {y+12} V{y+28} Z', '#FFE39A') + l(f'M{x-12} {y+28} V{y+12} Q{x} {y-2} {x+12} {y+12} V{y+28} Z', K, 4) + '</g>'
    s += ''.join(l(f'M{x} {y} h{w}', K, 4.5, .45) for x, y, w in ((300, 326, 18), (284, 340, 16), (440, 300, 12), (444, 276, 12), (330, 340, 14)))
    s += body(sl, TK, T) + l(c.line(8, c.end - 6), '#7FE0CC', 30) + l(c.line(14, c.end - 12, 4), '#C4F3EA', 7)
    def top(x, y, w, h): return f'<path d="M{x-w} {y} Q{x-w*.35} {y-h*.5} {x} {y-h} Q{x+w*.35} {y-h*.5} {x+w} {y} Q{x} {y+10} {x-w} {y} Z" fill="{R}" stroke="{RK}" stroke-width="5" stroke-linejoin="round"/>' + l(f'M{x-w*.35} {y-8} Q{x-w*.12} {y-h*.4} {x-2} {y-h*.72}', '#FF9DAC', 6)
    def flag(x, y, q): return l(f'M{x} {y} V{y-30}', K, 5) + p(f'M{x+2} {y-32} Q{x+20} {y-34} {x+34} {y-24} Q{x+18} {y-20} {x+2} {y-12} Z', q)
    s += flag(438, 142, '#FFC934') + top(438, 206, 44, 66) + flag(234, 188, '#5A7BF6') + top(234, 250, 44, 64)
    b = f'M313 250 V224 H327 V234 H340 V224 H354 V234 H367 V224 H381 V250 Z'
    s += f'<path d="{b}" fill="{C}" stroke="{K}" stroke-width="5" stroke-linejoin="round"/>'
    return s + p('M380 354 V322 Q380 300 400 300 Q420 300 420 322 V353 Q400 358 380 354 Z', '#8A5A36') + l('M380 354 V322 Q380 300 400 300 Q420 300 420 322 V353', K, 5) + l('M400 304 V354', '#6E4527', 4) + e(408, 332, 3.4, 3.4, '#FFC934')
def balloons(dots):
    s = ''.join(l(f'M{x} {y+r} Q{x+(347-x)*.3} {y+r+22} 347 232', '#8B90AD', 3.5) for x, y, r in dots)
    return s + ''.join(p(f'M{x-6} {y+r+5} L{x} {y+r-4} L{x+6} {y+r+5} Z', k) + e(x, y, r * .98, r * 1.04, k) + e(x, y, r * .98 - 4, r * 1.04 - 4, q) + e(x - r*.34, y - r*.4, r*.2, r*.28, '#FFFFFF', 25, .8) for (x, y, r), q, k in zip(dots, ('#5A9BF6', '#F47B3E', '#FFC934'), ('#3C76CC', '#CC5A22', '#DB9A12')))
# ---- yaa: swan with two eggs
def swan():
    C, K, B = '#FFFFFF', '#8CA5CB', '#EAF2FC'
    s = p('M157 302 Q240 282 330 318 Q372 330 367 360 Q350 426 258 426 Q150 420 157 302 Z', B) + ''.join(f'<path d="{d}" fill="{C}" stroke="{K}" stroke-width="5" stroke-linejoin="round"/>' for d in ('M176 268 Q140 272 108 244 Q108 288 150 312 Z', 'M160 296 Q126 302 100 290 Q108 326 150 340 Z'))
    s += body(S(28), K, C) + p('M184 336 Q262 306 322 350 Q300 398 236 396 Q256 382 258 370 Q228 380 206 370 Q228 362 230 350 Q204 350 184 336 Z', '#D6E3F5')
    s += p('M384 196 Q428 206 442 230 Q414 244 380 236 Z', '#F58A2C') + p('M384 222 Q398 210 388 194 L372 198 L372 236 Z', INK) + e(358, 212, 36, 33, K) + e(358, 212, 31, 28, C)
    return s + eye(364, 206, 8.5) + e(346, 222, 8, 5, '#F9B4B4', 0, .9)
def plain_egg(x, y, r, c): return e(x, y, r * .92, r * 1.08, '#CDB98A') + e(x, y, r * .8, r * .96, '#FFF4D6') + ''.join(e(x + a, y + b, q, q, c) for a, b, q in ((-8, -8, 4.5), (8, 0, 5.5), (-5, 11, 4)))

birdy = lambda x, y, r, *a: bird(x, y, r, *a)
PIC = {1: pencil(), 2: PIC[2], 3: PIC[3], 4: PIC[4], 5: dino() + egg(*D(5)[0]), 6: dino(), 7: dino() + butterfly(*D(7)[0]),
    8: bear(), 9: bear() + bee(*D(9)[0]), 10: dolphin(), 11: dolphin() + ball(*D(11)[0]), 12: castle(), 13: castle() + balloons(D(13)),
    14: rocket(), 15: rocket() + planet(*D(15)[0]), 16: submarine(), 17: submarine() + sun(D(17)[0][0] + 5, D(17)[0][1], 28), 18: road(), 19: road() + balloon(*D(19)[0]),
    20: snail() + rain(332, 72, 26), 21: icecream(), 22: longneck(), 23: flamingo(), 24: giraffe(), 25: nest(), 26: drop(), 27: tadpole(), 28: swan() + plain_egg(*D(28)[0], '#F3A36B') + plain_egg(*D(28)[1], '#7CC6B8')}
def BOX(n): a, b, c, d = L[n]['box']; return f'{(a+c)/2-260:.1f} {(b+d)/2-260:.1f} 520 520'
