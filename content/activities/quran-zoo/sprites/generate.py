import math, sys
out = sys.argv[1]
K = '#2B2F3A'
def el(cx, cy, rx, ry, c, rot=0, o=1):
    t = f' transform="rotate({rot} {cx} {cy})"' if rot else ''
    return f'<ellipse cx="{cx}" cy="{cy}" rx="{rx}" ry="{ry}" fill="{c}"{t}' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def ci(cx, cy, r, c, o=1): return el(cx, cy, r, r, c, 0, o)
def ln(d, c, w, cap='round'): return f'<path d="{d}" stroke="{c}" stroke-width="{w}" fill="none" stroke-linecap="{cap}" stroke-linejoin="round"/>'
def pa(d, c, o=1): return f'<path d="{d}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def eye(x, y, r=11): return ci(x, y, r, K) + ci(x + r * .35, y - r * .35, r * .32, '#FFFFFF')
def blush(x, y, r=14): return el(x, y, r, r * .6, '#F28FB1', 0, .55)
def shadow(cx=256, w=170): return el(cx, 452, w, 16, '#000000', 0, .1)
def leg(x, y0, y1, c, w=34, hoof=None):
    s = ln(f'M{x} {y0} L{x} {y1}', c, w)
    if hoof: s += ln(f'M{x} {y1-6} L{x} {y1}', hoof, w)
    return s

def quad(body, shade, bx=230, by=300, rx=150, ry=92, hx=372, hy=196, hr=74, legy=440, legw=34, hoof=None,
         neck=None, ears='', tail='', snout=None, extra_back='', extra_body='', extra_head='', eyex=None, eyey=None, cheek=True):
    s = shadow(bx + 20, rx + 40)
    s += tail
    for x in (bx - rx * .55, bx + rx * .5): s += leg(x + 26, by + 30, legy - 6, shade, legw, hoof)      # far legs
    s += extra_back
    s += el(bx, by, rx, ry, body)
    s += extra_body
    for x in (bx - rx * .68, bx + rx * .36): s += leg(x + 26, by + 40, legy, body, legw, hoof)          # near legs
    if neck: s += ln(neck, body, 70)
    s += ears
    s += ci(hx, hy, hr, body)
    if snout: s += snout
    ex = eyex if eyex is not None else hx + hr * .28
    ey = eyey if eyey is not None else hy - hr * .12
    s += eye(ex, ey)
    if cheek: s += blush(ex + 4, ey + 34)
    return s + extra_head

A = {}
# ---- desert
def camel(body='#D9B37A', shade='#BF9760', cloth=False):
    hump = el(215, 232, 78, 62, body) + el(215, 232, 78, 62, shade, 0, .0)
    saddle = (pa('M150 214 Q215 168 280 214 L280 246 Q215 226 150 246 Z', '#D9534F') + pa('M150 240 Q215 220 280 240 L280 252 Q215 232 150 252 Z', '#F6C445')) if cloth else ''
    snout = el(430, 168, 40, 30, '#EBD0A0') + ci(452, 162, 4, K) + ln('M428 184 Q442 192 456 182', K, 4)
    ears = el(352, 96, 14, 24, shade, -20)
    return quad(body, shade, by=306, ry=82, hx=384, hy=140, hr=52, legy=444, legw=28, hoof='#8F6A3C',
                neck='M330 280 Q352 230 372 170', ears=ears, snout=snout, extra_back=hump, extra_body=saddle,
                tail=ln('M86 290 Q62 320 70 356', shade, 12), eyex=392, eyey=128, cheek=False)
A['camel'] = camel()
A['she_camel'] = camel('#EBD3A6', '#D4B584', cloth=True)
def elephant():
    body, shade = '#A9B2BF', '#8D97A6'
    ear = el(318, 214, 70, 86, shade, -8) + el(322, 216, 50, 66, '#F2B8C6', -8, .7)
    trunk = ln('M428 236 Q470 268 452 330 Q444 362 470 372', body, 44) + ln('M452 300 L468 300', shade, 5) + ln('M446 326 L462 328', shade, 5)
    tusk = pa('M404 262 Q430 290 446 278 Q428 276 418 252 Z', '#FFFFFF')
    return quad(body, shade, bx=220, by=296, rx=158, ry=112, hx=380, hy=212, hr=80, legy=444, legw=50, hoof='#7D8795',
                ears=ear, snout=trunk + tusk, tail=ln('M70 268 Q46 300 58 340', shade, 10) + ci(58, 344, 9, shade), eyex=402, eyey=196)
A['elephant'] = elephant()
def horse():
    body, shade, mane = '#A9713F', '#8A5A30', '#5A3A1E'
    tail = ln('M88 282 Q40 300 52 400', mane, 30)
    mane_ = pa('M318 262 Q300 200 340 136 Q372 110 396 118 Q366 150 362 200 Q358 244 350 276 Z', mane) + pa('M372 122 Q398 96 420 120 Q396 126 388 150 Z', mane)
    snout = el(436, 218, 44, 36, '#C08A58') + ci(458, 214, 5, K) + ln('M432 238 Q448 246 462 234', K, 4)
    ears = pa('M356 120 L366 70 L392 112 Z', body) + pa('M364 112 L369 86 L382 108 Z', '#E8B9A0')
    return quad(body, shade, by=304, ry=84, hx=380, hy=178, hr=58, legy=444, legw=28, hoof=mane,
                neck='M330 286 Q350 240 366 200', ears=ears, snout=snout, tail=tail, extra_head=mane_ and '', extra_body='', eyex=392, eyey=166, cheek=False) + mane_
A['horse'] = horse()
def snake():
    g, l, d = '#6BBE6A', '#9BDB8E', '#4E9E4A'
    s = shadow(256, 170)
    s += ln('M150 400 Q110 330 190 310 Q300 284 330 340 Q352 392 270 404 Q180 414 150 400', g, 64)
    s += ln('M160 398 Q124 338 192 322 Q296 298 322 344', l, 16)
    s += ln('M330 340 Q360 300 350 240', g, 60)
    s += el(356, 196, 76, 62, g) + el(356, 214, 50, 30, l)
    for x, y in ((196, 316), (262, 304), (316, 326), (300, 398), (222, 408)): s += ci(x, y, 9, '#F6C445')
    s += eye(330, 180, 13) + eye(386, 180, 13) + blush(308, 212) + blush(408, 212)
    s += ln('M342 220 Q358 232 374 220', K, 5) + ln('M358 228 L358 250 M358 250 L350 260 M358 250 L366 260', '#E5484D', 5)
    return s
A['snake'] = snake()
# ---- farm
def cow():
    body, shade = '#FFFFFF', '#DDE2EA'
    patches = el(190, 272, 48, 38, '#7A4E2B', -15) + el(292, 330, 40, 30, '#7A4E2B', 10) + el(116, 320, 26, 20, '#7A4E2B')
    ears = el(308, 176, 30, 16, '#7A4E2B', -25) + el(440, 170, 30, 16, body, 25) + el(440, 170, 18, 8, '#F2B8C6', 25)
    horns = ln('M340 136 Q332 110 346 96', '#E9DDB8', 12) + ln('M408 136 Q418 110 404 96', '#E9DDB8', 12)
    snout = el(388, 244, 56, 38, '#F7B9C4') + ci(370, 240, 6, '#B56B7C') + ci(406, 240, 6, '#B56B7C')
    head_patch = el(346, 170, 30, 34, '#7A4E2B', -10)
    tail = ln('M82 268 Q52 300 62 350', shade, 10) + ci(62, 356, 12, '#7A4E2B')
    return quad(body, shade, by=300, hx=374, hy=196, hr=72, hoof='#7A4E2B', ears=ears + horns, snout=snout, tail=tail,
                extra_body=patches, extra_head=eye(350, 186) + blush(346, 222), eyex=402, eyey=186) + ''
A['cow'] = cow().replace('</svg>', '')
def wool(cx, cy, rx, ry, c, n=11, r=40):
    s = el(cx, cy, rx, ry, c)
    for i in range(n):
        a = 2 * math.pi * i / n
        s += ci(cx + rx * .86 * math.cos(a), cy + ry * .86 * math.sin(a), r, c)
    return s
def sheep(face='#4A3F3A', woolc='#FFFFFF', horn=False):
    s = shadow(246, 180)
    for x in (170, 300): s += leg(x + 26, 340, 434, '#3A302C', 24)
    s += wool(226, 292, 130, 84, woolc)
    s += wool(226, 292, 120, 74, woolc, 9, 30)
    for x in (140, 268): s += leg(x + 26, 350, 440, face, 24)
    s += el(318, 200, 22, 12, face, -30) + el(442, 206, 22, 12, face, 30)
    s += el(380, 216, 62, 66, face)
    s += wool(380, 160, 44, 20, woolc, 7, 22)
    if horn:
        s += ln('M330 176 Q286 170 296 214 Q304 244 332 232 Q346 222 336 208', '#B98A4E', 20)
        s += ln('M432 176 Q476 170 466 214 Q458 244 430 232 Q416 222 426 208', '#B98A4E', 20)
    s += ci(360, 210, 13, '#FFFFFF') + ci(362, 212, 7, K) + ci(402, 210, 13, '#FFFFFF') + ci(404, 212, 7, K)
    s += el(381, 248, 16, 11, '#F2B8C6') + ln('M370 262 Q381 270 392 262', '#FFFFFF' if face != '#F3EDE0' else K, 4)
    return s
A['sheep'] = sheep()
A['ram'] = sheep(face='#E6D6BA', woolc='#F6F0E2', horn=True).replace('stroke="#FFFFFF" stroke-width="4"', f'stroke="{K}" stroke-width="4"').replace('fill="#3A302C"', 'fill="#B79C74"')
def donkey():
    body, shade = '#B9C0CC', '#99A2B0'
    ears = el(346, 110, 20, 60, shade, -12) + el(348, 114, 10, 42, '#F2B8C6', -12) + el(404, 108, 20, 60, body, 12) + el(404, 114, 10, 42, '#F2B8C6', 12)
    mane = pa('M322 268 Q312 214 346 158 Q362 150 370 162 Q352 206 352 268 Z', '#6B7280')
    snout = el(430, 232, 46, 38, '#F1F3F7') + ci(450, 226, 5, K) + ln('M424 250 Q440 260 456 248', K, 4)
    tail = ln('M84 282 Q56 316 66 360', shade, 10) + ci(66, 366, 13, '#6B7280')
    return quad(body, shade, by=304, ry=84, hx=378, hy=192, hr=60, legy=444, legw=28, hoof='#6B7280',
                neck='M328 288 Q346 246 362 212', ears=ears, snout=snout, tail=tail, eyex=388, eyey=180, cheek=False) + mane
A['donkey'] = donkey()
# ---- hills
def dog():
    body, shade = '#E0AE72', '#C48E52'
    ears = el(322, 196, 26, 52, '#8F5F36', 18) + el(426, 190, 26, 52, '#8F5F36', -18)
    snout = el(404, 232, 44, 34, '#F7E3C4') + el(420, 216, 13, 10, K) + ln('M404 242 Q418 254 432 242', K, 4) + pa('M410 250 Q418 274 426 250 Z', '#F28FB1')
    tail = ln('M90 286 Q50 250 70 200', body, 22)
    belly = el(232, 336, 96, 40, '#F7E3C4')
    # Floppy ears hang behind the head, and it faces you, so it has two eyes
    ears = el(306, 214, 26, 52, '#8F5F36', 18) + el(438, 214, 26, 52, '#8F5F36', -18)
    return quad(body, shade, by=306, ry=78, rx=140, hx=372, hy=198, hr=70, legw=30, ears=ears, snout=snout, tail=tail,
                extra_body=belly, eyex=396, eyey=184, extra_head=eye(348, 184) + blush(344, 214))
A['dog'] = dog()
def wolf():
    body, shade = '#8E97A6', '#6F7887'
    ears = pa('M318 150 L330 78 L372 132 Z', body) + pa('M330 138 L336 100 L358 130 Z', '#F2B8C6') + pa('M392 132 L434 78 L446 150 Z', shade) + pa('M406 130 L428 100 L434 138 Z', '#F2B8C6')
    snout = pa('M372 214 Q430 204 470 232 Q440 262 372 258 Z', '#F1F3F7') + el(466, 230, 12, 10, K) + ln('M410 250 Q432 258 452 246', K, 4)
    tail = pa('M96 300 Q20 280 30 210 Q70 236 112 250 Z', shade) + pa('M34 220 Q30 210 30 210 Q50 232 66 238 Q44 240 34 220 Z', '#F1F3F7')
    chest = el(318, 330, 46, 52, '#F1F3F7')
    return quad(body, shade, by=304, ry=80, rx=142, hx=376, hy=196, hr=70, legw=28, ears=ears, snout=snout, tail=tail,
                extra_body=chest, eyex=386, eyey=186, cheek=False)
A['wolf'] = wolf()
# ---- birds
def bird(body, wing, beak, belly=None, tail=None, crest='', extra='', legc='#E8A04A', bx=236, by=292, hx=336, hy=196, hr=64, beak_d=None):
    s = shadow(246, 130)
    s += ln(f'M{bx-10} 372 L{bx-14} 436 M{bx-14} 436 L{bx-34} 444 M{bx-14} 436 L{bx+6} 444', legc, 9)
    s += ln(f'M{bx+40} 372 L{bx+40} 436 M{bx+40} 436 L{bx+20} 444 M{bx+40} 436 L{bx+60} 444', legc, 9)
    s += tail or pa(f'M{bx-90} {by-10} L{bx-190} {by-50} L{bx-176} {by+34} L{bx-80} {by+40} Z', wing)
    s += el(bx, by, 118, 92, body, -8)
    if belly: s += el(bx + 26, by + 26, 76, 56, belly, -8)
    s += crest
    s += ci(hx, hy, hr, body)
    s += beak_d or pa(f'M{hx+50} {hy-16} L{hx+124} {hy+8} L{hx+50} {hy+26} Z', beak)
    s += pa(f'M{bx-74} {by-34} Q{bx+10} {by-70} {bx+70} {by-6} Q{bx+20} {by+70} {bx-60} {by+40} Z', wing)
    s += eye(hx + 18, hy - 10, 12) + blush(hx + 14, hy + 26)
    return s + extra
def hoopoe():
    crest = ''
    for i, a in enumerate((-58, -34, -10, 14, 38)):
        cx = 326 + 54 * math.sin(math.radians(a)); cy = 150 - 54 * math.cos(math.radians(a))
        crest += el(cx, cy, 13, 44, '#F2A65A', a) + ci(326 + 92 * math.sin(math.radians(a)), 150 - 92 * math.cos(math.radians(a)), 10, K)
    stripes = ''.join(ln(f'M{176+i*26} {268+i*4} L{168+i*26} {322+i*2}', '#FFFFFF', 10) for i in range(4))
    tail = pa('M150 286 L52 262 L60 338 L158 330 Z', K) + ln('M92 272 L96 334', '#FFFFFF', 10)
    beak = ln('M384 200 Q440 204 474 226', '#5A3A1E', 9)
    return bird('#F2A65A', K, '#5A3A1E', belly='#F9C98C', tail=tail, crest=crest, extra=stripes, legc='#8F6A3C', beak_d=beak)
A['hoopoe'] = hoopoe()
A['crow'] = bird('#3F4553', '#2B2F3A', '#6B7280', belly='#565D6E', legc='#6B7280') + ln('M300 160 Q324 146 350 156', '#7A8296', 6)
def quail():
    speck = ''.join(ci(x, y, 6, '#F7E3C4') for x, y in ((250, 330), (282, 316), (226, 304), (300, 344), (262, 356)))
    plume = el(346, 120, 9, 26, '#5A3A1E', 24) + ci(358, 100, 10, '#5A3A1E')
    tail = pa('M150 280 L92 260 L102 320 L156 320 Z', '#8F6A3C')
    return bird('#B98A5E', '#8F6A3C', '#E8A04A', belly='#EBCFA6', tail=tail, crest=plume, extra=speck, bx=246, by=300, hy=206)
A['quail'] = quail()
def flyer(cx, cy, s, c='#5E86C9', d='#3F66AB'):
    f = lambda x, y: (cx + x * s, cy + y * s)
    p = lambda *pts: ' '.join(f'{x:.0f} {y:.0f}' for x, y in (f(*q) for q in pts))
    o = f'<path d="M{p((-10,0))} Q{p((-70,-90),(-150,-40))} Q{p((-80,-20),(-20,30))} Z" fill="{d}"/>'
    o += f'<path d="M{p((10,0))} Q{p((70,-90),(150,-40))} Q{p((80,-20),(20,30))} Z" fill="{d}"/>'
    o += el(cx, cy + 6 * s, 30 * s, 44 * s, c) + ci(cx, cy - 36 * s, 26 * s, c)
    o += f'<path d="M{p((-10,-34),(0,-12),(10,-34))} Z" fill="#E8A04A"/>'
    o += ci(cx - 10 * s, cy - 42 * s, 5 * s, K) + ci(cx + 10 * s, cy - 42 * s, 5 * s, K)
    o += f'<path d="M{p((-12,46),(0,84),(12,46))} Z" fill="{d}"/>'
    return o
A['ababil'] = flyer(150, 190, .85) + flyer(356, 150, .95) + flyer(256, 356, 1.0)
# ---- insects
def wings(x, y, s=1, c='#DCE8FA'):
    return el(x - 34 * s, y - 50 * s, 44 * s, 70 * s, c, -24, .9) + el(x + 26 * s, y - 56 * s, 44 * s, 72 * s, '#EEF4FD', 14, .9)
def bee():
    s = shadow(256, 130)
    s += wings(236, 236, 1.25)
    s += pa('M96 300 L60 296 L96 318 Z', K)
    s += el(232, 300, 132, 104, '#F7C948')
    s += pa('M176 206 Q150 300 176 394 L214 402 Q186 300 214 198 Z', K) + pa('M258 196 Q232 300 258 404 L296 398 Q270 300 296 204 Z', K)
    s += ci(360, 276, 78, '#F7C948')
    s += ln('M338 208 Q330 150 300 130', K, 8) + ci(298, 128, 10, K) + ln('M388 210 Q400 150 432 134', K, 8) + ci(434, 132, 10, K)
    s += eye(346, 268, 13) + eye(398, 268, 13) + blush(322, 300) + blush(420, 300) + ln('M356 304 Q372 318 388 304', K, 5)
    return s
A['bee'] = bee()
def ant():
    c, d = '#A8543A', '#7E3B27'
    s = shadow(256, 170)
    for x, a in ((216, -16), (256, 0), (296, 16)):
        s += ln(f'M{x} 318 L{x+a*1.4-20} 380 L{x+a*2-34} 440', d, 11) + ln(f'M{x} 318 L{x+a*1.4+26} 384 L{x+a*2+40} 440', d, 11)
    s += el(140, 300, 92, 72, c) + el(140, 286, 60, 30, '#C06A4C', 0, .6) + ci(256, 316, 46, c) + ci(366, 268, 76, c)
    s += ln('M346 204 Q330 140 290 122', d, 9) + ci(288, 120, 10, d) + ln('M396 204 Q416 142 456 130', d, 9) + ci(458, 128, 10, d)
    s += eye(350, 258, 13) + eye(402, 258, 13) + blush(326, 292) + blush(424, 292) + ln('M360 296 Q376 310 392 296', K, 5)
    return s
A['ant'] = ant()
def spider():
    c, d = '#7A62B8', '#5B4696'
    s = shadow(256, 190)
    for sx in (-1, 1):
        for i, (dy, reach) in enumerate(((-70, 150), (-24, 176), (24, 176), (70, 150))):
            x0 = 256 + sx * 80; y0 = 300 + dy * .5
            s += ln(f'M{x0} {y0} Q{256+sx*(reach-20)} {y0+dy-70} {256+sx*reach} {y0+dy+90}', d, 13)
    s += el(256, 316, 118, 104, c) + el(256, 350, 60, 40, '#9C86D6', 0, .7) + ci(256, 220, 74, c)
    s += eye(230, 212, 15) + eye(282, 212, 15) + blush(204, 244) + blush(308, 244) + ln('M240 250 Q256 264 272 250', K, 5)
    return s
A['spider'] = spider()
def fly():
    c, d = '#7C8AA0', '#5C687C'
    s = shadow(256, 130)
    s += wings(236, 250, 1.3)
    for x in (206, 250, 294): s += ln(f'M{x} 360 L{x-8} 430', d, 9)
    s += el(232, 312, 118, 86, c) + ln('M176 262 Q170 312 180 362', d, 8) + ln('M224 248 Q218 312 228 376', d, 8)
    s += ci(352, 284, 70, c)
    s += el(326, 268, 26, 32, '#C65A4A') + el(388, 268, 26, 32, '#C65A4A') + ci(332, 258, 7, '#FFFFFF') + ci(394, 258, 7, '#FFFFFF')
    s += ln('M342 318 Q358 330 374 318', K, 5)
    return s
A['fly'] = fly()
def gnat():
    c, d = '#9AA6B8', '#6F7B8E'
    s = shadow(256, 120)
    s += wings(232, 262, 1.0)
    for x, dx in ((196, -34), (236, -6), (276, 22)): s += ln(f'M{x} 318 L{x+dx*.4} 380 L{x+dx} 440', d, 7)
    s += el(214, 304, 104, 34, c, -6) + ci(324, 282, 50, c) + ln('M366 290 L446 322', d, 7)
    s += ln('M312 240 Q306 196 280 184', d, 6) + ln('M338 238 Q350 196 378 188', d, 6)
    s += eye(332, 274, 12) + blush(314, 302, 10)
    return s
A['gnat'] = gnat()
def locust():
    g, l, d = '#7CC46B', '#A9E093', '#4E9E4A'
    s = shadow(256, 180)
    s += ln('M196 330 L150 250 L110 430', d, 16)
    for x in (270, 320): s += ln(f'M{x} 340 L{x+8} 400 L{x-10} 440', d, 9)
    s += el(232, 314, 150, 50, g, -4) + pa('M90 300 Q220 250 340 290 Q220 306 90 322 Z', l)
    s += ln('M150 296 L150 330 M196 290 L196 334 M242 288 L242 338', d, 5)
    s += ln('M176 322 L130 244 L96 420', g, 18)
    s += el(378, 286, 64, 58, g)
    s += ln('M380 232 Q400 160 450 140', d, 7) + ln('M400 238 Q436 184 476 180', d, 7)
    s += eye(392, 276, 13) + blush(380, 308) + ln('M400 312 Q414 322 428 310', K, 5)
    return s
A['locust'] = locust()
def termite():
    c, h, d = '#F0DDB5', '#D9A05E', '#B98A4E'
    s = shadow(256, 170)
    for x, a in ((206, -14), (250, 0), (294, 14)):
        s += ln(f'M{x} 330 L{x+a-18} 390 L{x+a*2-28} 440', d, 9) + ln(f'M{x} 330 L{x+a+22} 392 L{x+a*2+34} 440', d, 9)
    s += el(136, 310, 96, 70, c) + ln('M100 256 Q92 310 100 364 M150 246 Q142 310 150 374', '#DCC492', 6) + ci(244, 322, 50, c) + ci(352, 280, 76, h)
    s += ln('M412 300 Q452 290 460 318', d, 10) + ln('M408 326 Q446 344 458 320', d, 10)
    s += ln('M332 214 Q322 160 290 146', d, 7) + ln('M376 212 Q392 160 426 150', d, 7)
    s += eye(338, 270, 13) + eye(388, 270, 13) + blush(316, 304) + ln('M350 310 Q364 320 378 310', K, 5)
    return s
A['termite'] = termite()
for name, body in A.items():
    open(f'{out}/zoo_{name}.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">{body}</svg>')
order = ['camel','she_camel','elephant','horse','snake','cow','ram','sheep','donkey','bee','ant','spider','fly','gnat','locust','hoopoe','crow','ababil','quail','dog','wolf','termite']
assert set(order) == set(A), set(order) ^ set(A)
sheet = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1560 1040" width="1560" height="1040"><rect width="1560" height="1040" fill="#CFE6C8"/>']
for i, n in enumerate(order):
    x = 10 + (i % 6) * 258; y = 10 + (i // 6) * 258
    sheet.append(f'<svg x="{x}" y="{y}" width="248" height="248" viewBox="0 0 512 512">{A[n]}</svg>')
open(f'{out}/../sheet.svg', 'w').write(''.join(sheet) + '</svg>')
print(len(A))
