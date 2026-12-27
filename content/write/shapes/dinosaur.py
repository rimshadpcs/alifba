"""The baby dinosaur of jeem, haa and khaa."""
import math, re
from base import *
def sample(d, n=14):
    v = [float(x) for x in re.findall(r'-?\d+\.?\d*', d)]; a = (v[0], v[1]); out = [a]
    for i in range(2, len(v), 6):
        b, c, z = (v[i], v[i+1]), (v[i+2], v[i+3]), (v[i+4], v[i+5])
        for k in range(1, n + 1):
            t = k / n; u = 1 - t
            out.append(tuple(u**3*a[j] + 3*u*u*t*b[j] + 3*u*t*t*c[j] + t**3*z[j] for j in (0, 1)))
        a = z
    return out
D = L[6]['strokes'][0]['d']; PTS = sample(D)
TIP = min(range(len(PTS)), key=lambda i: math.dist(PTS[i], (345, 257)))
BODY = PTS[TIP:]; LEN = [0]
for a, b in zip(BODY, BODY[1:]): LEN.append(LEN[-1] + math.dist(a, b))
def at(s):
    """Point and left-hand normal (towards the inside of the curve) at distance s down the body"""
    i = next((k for k in range(1, len(LEN)) if LEN[k] >= s), len(LEN) - 1); f = (s - LEN[i-1]) / max(LEN[i] - LEN[i-1], 1e-6)
    a, b = BODY[i-1], BODY[i]; j, k = BODY[max(i-4, 0)], BODY[min(i+3, len(BODY)-1)]; m = math.dist(j, k)
    return (a[0] + (b[0]-a[0])*f, a[1] + (b[1]-a[1])*f), ((k[1]-j[1]) / m, -(k[0]-j[0]) / m)
def off(s, o): (x, y), (nx, ny) = at(s); return x + nx * o, y + ny * o
def side(s0, s1, o, k=26): return 'M' + ' L'.join('%.1f %.1f' % off(s0 + (s1-s0)*i/k, o) for i in range(k + 1))
END = LEN[-1]
def spiral(x, y, r, turns, a0, c, w): return l('M' + ' L'.join(f'{x + r*(1-i/40)*math.cos(a0 + turns*2*math.pi*i/40):.1f} {y + r*(1-i/40)*math.sin(a0 + turns*2*math.pi*i/40):.1f}' for i in range(39)), c, w)

def dino():
    C, K, B, F, FK = '#63BF73', '#3C9350', '#E3F3B5', '#F59A4A', '#D97724'
    s = ''
    for q in range(6):                                                                                       # plates down its back
        (x, y), (nx, ny) = at(118 + q * 44); a = math.degrees(math.atan2(-ny, -nx)) + 90; x, y = x - nx * 28, y - ny * 28; h = [26, 34, 38, 36, 30, 24][q]
        s += f'<path transform="translate({x:.1f} {y:.1f}) rotate({a:.1f})" d="M-19 8 Q-14 {-h*.7} 0 {-h} Q14 {-h*.7} 19 8 Z" fill="{F}" stroke="{FK}" stroke-width="4" stroke-linejoin="round"/>'
    s += l(D, K, 66) + e(284, 246, 50, 44, K) + l(D, C, 56) + e(284, 246, 45, 39, C)
    cr = 'M180 226 C188.3 222 196.1 216.5 205 214 C212 212 219 211 226 211'
    s += l(cr, FK, 58) + l(cr, F, 52) + l('M212 190 Q222 211 212 236', '#FFC58A', 8) + l('M188 198 Q198 218 188 242', '#FFC58A', 8)   # swept-back crest
    s += l(side(100, END - 4, 15), B, 23)
    for i in range(9):
        q = 112 + i * (END - 140) / 8; (a, b), (c, d) = off(q, 23), off(q, 6); s += l(f'M{a:.1f} {b:.1f} L{c:.1f} {d:.1f}', '#B5D27E', 4.5)
    for q, r in ((56, 9), (150, 10), (196, 7), (262, 10)): x, y = off(q + 20, -13); s += e(round(x), round(y), r, r * .8, K, 0, .45)
    x, y = off(152, 10); s += l(f'M{x:.0f} {y:.0f} q22 6 26 24', K, 24) + l(f'M{x:.0f} {y:.0f} q22 6 26 24', '#7ACB88', 15)               # little arm
    s += e(356, 246, 4, 5, K) + l('M318 270 Q344 280 362 264', K, 5.5) + e(286, 268, 12, 8, '#F7A08A', 0, .75) + e(282, 236, 18, 19, '#FFFFFF') + eye(286, 238, 12)
    return s
def egg(x, y, r): return e(x, y, r * .95, r * 1.1, '#D9C79B') + e(x, y - 1, r * .86, r, '#FFF6DC') + e(x - 9, y - 8, 6, 5, '#7CC6B8') + e(x + 10, y + 2, 7, 6, '#F3A36B') + e(x - 5, y + 14, 5, 4, '#F3A36B')
def butterfly(x, y, r): return ''.join(e(x + k*r*.55, y - r*.28, r*.56, r*.5, '#8E7CF0', k*-25) + e(x + k*r*.45, y + r*.42, r*.42, r*.38, '#B5A8FA', k*25) + e(x + k*r*.6, y - r*.3, r*.2, r*.18, '#FFE08A') + l(f'M{x} {y-r*.5} q{k*4} -14 {k*12} -18', INK, 3.5) for k in (-1, 1)) + e(x, y, r*.17, r*.72, INK)
def bubble(x, y, r): return e(x, y, r, r, '#69BCEB') + e(x, y, r * .86, r * .86, '#BFE6FA') + e(x - r*.35, y - r*.38, r*.24, r*.17, '#FFFFFF', -35) + e(x + r*.38, y + r*.4, r*.12, r*.12, '#FFFFFF')
def dot(n): return L[n]['dots'][0]
