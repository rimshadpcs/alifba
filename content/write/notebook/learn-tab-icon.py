"""The app's own treehouse with its roof turned into an open book. Draws over the original 1400 px picture in its own line and colours.
python3 learn-tab-icon.py <out.svg>   (needs pillow; then render it at 1400 px)"""
import math, sys
from base64 import b64encode
from PIL import Image
from io import BytesIO
SRC = __import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)), 'learn-treehouse-original.png')
INK, RED, DEEP, GOLD, PAGE, EDGE = '#0E0A08', '#DB3932', '#B3261F', '#F9C646', '#FBF0D3', '#D8C393'
LW = 15
def add(p, v, k=1): return (p[0] + v[0] * k, p[1] + v[1] * k)
def poly(ps, fill, w=LW): return '<path d="M' + ' L'.join(f'{x:.1f} {y:.1f}' for x, y in ps) + f' Z" fill="{fill}" stroke="{INK}" stroke-width="{w}" stroke-linejoin="round"/>'
def line(ps, c, w): return '<path d="M' + ' L'.join(f'{x:.1f} {y:.1f}' for x, y in ps) + f'" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"/>'
def mix(a, b, t): return (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t)
def unit(a, b): d = ((b[0]-a[0])**2 + (b[1]-a[1])**2) ** .5; return ((b[0]-a[0]) / d, (b[1]-a[1]) / d)
G, GL, GR = (557, 350), (365, 592), (775, 610)                   # the gable: its top, and where the old roof ended left and right
uL, uR = unit(G, GL), unit(G, GR); nL, nR = (-uL[1], uL[0]), (uR[1], -uR[0])
nL = nL if nL[1] < 0 else (-nL[0], -nL[1]); nR = nR if nR[1] < 0 else (-nR[0], -nR[1])
def meet(t):                                                        # where the two slopes meet, t outside the gable
    a, b = add(G, nL, t), add(G, nR, t); d = uL[0]*uR[1] - uL[1]*uR[0]; k = ((b[0]-a[0])*uR[1] - (b[1]-a[1])*uR[0]) / d; return add(a, uL, k)
PG, CV, RIDGE, FOOT = 62, 26, (432, 8), (392, -14)
# Gold symbols for the cover, on a flat 200 box round 0,0; the cover's own slant is put on afterwards
def st(x, y, r, k=.45): return 'M' + ' L'.join(f'{x + (r if i % 2 == 0 else r*k)*math.sin(i*math.pi/5):.1f} {y - (r if i % 2 == 0 else r*k)*math.cos(i*math.pi/5):.1f}' for i in range(10)) + ' Z'
def gold(d, w=13): return f'<path d="{d}" fill="{GOLD}" stroke="{INK}" stroke-width="{w}" stroke-linejoin="round" paint-order="stroke"/>'
SYMBOL = {
    'moon': gold('M22 -96 A98 98 0 1 0 84 56 A80 80 0 1 1 22 -96 Z') + gold(st(62, -22, 40)),
    'masjid': gold('M-104 84 V14 H-66 Q-70 -38 0 -74 Q70 -38 66 14 H104 V84 H26 V50 Q26 24 0 14 Q-26 24 -26 50 V84 Z') + gold('M-6 -112 H6 V-74 H-6 Z', 9) + gold('M4 -134 A19 19 0 1 0 17 -104 A16 16 0 1 1 4 -134 Z', 8),
    'lantern': gold('M-34 -62 Q0 -104 34 -62 Z') + gold('M-46 -62 H46 V-42 H-46 Z') + gold('M-40 -42 H40 L58 54 H-58 Z') + gold('M-56 54 H56 V80 H-56 Z') + '<path d="M0 -92 V-112" stroke="%s" stroke-width="13" stroke-linecap="round"/>' % INK + f'<path d="{st(0, 8, 31)}" fill="{RED}"/>',
}
def picture(symbol=None):
    im = Image.open(SRC).convert('RGBA'); green = im.getpixel((1000, 290))
    im.paste(green, (822, 236, 968, 340))                          # the chimney comes off; only leaves are behind it
    leaf = im.crop((876, 462, 952, 562)); px = leaf.load()
    for x in range(leaf.width):
        for y in range(leaf.height):
            r, g, b, a = px[x, y]
            if (r > 95 and r > g * 1.7) or (y > 72 and x > 36): px[x, y] = (r, g, b, 0)
    uri = lambda i: (lambda f: (i.save(f, 'PNG'), 'data:image/png;base64,' + b64encode(f.getvalue()).decode())[1])(BytesIO())
    a0, a1, a2 = meet(0), meet(PG), meet(PG + CV)
    l0, r0 = add(GL, uL, 26), add(GR, uR, 14)                       # the pages hang a little past the walls, the cover a little past the pages
    l1, r1 = add(l0, nL, PG), add(r0, nR, PG); lc, rc = add(l1, uL, 17), add(r1, uR, 17); lo, ro = add(lc, nL, CV), add(rc, nR, CV)
    back, foot = add(a2, RIDGE), add(ro, FOOT)
    s = poly([r0, add(r0, FOOT), add(r1, FOOT), r1], PAGE) + line([mix(r0, r1, .5), add(mix(r0, r1, .5), FOOT)], EDGE, 6)          # the pages' long edge
    s += poly([(1000, 600), (1042, 598), (1042, 716), (1021, 694), (1000, 718)], GOLD, 12)                                         # ribbon
    s += poly([a2, back, foot, ro], RED)
    q = [a2, back, foot, ro]; c = (sum(p[0] for p in q) / 4, sum(p[1] for p in q) / 4); fr = [mix(p, c, .2) for p in q]
    s += '<path d="M' + ' L'.join(f'{x:.1f} {y:.1f}' for x, y in fr) + f' Z" fill="none" stroke="{GOLD}" stroke-width="15" stroke-linejoin="round"/>'
    s += line([mix(a2, back, .03), mix(a2, back, .97)], DEEP, 1)
    for o0, o1, oo1, oc, oo in ((r0, r1, 0, rc, ro), (l0, l1, 0, lc, lo)):
        s += poly([a0, o0, o1, a1], PAGE) + ''.join(line([mix(mix(a0, a1, t), mix(o0, o1, t), .05), mix(mix(a0, a1, t), mix(o0, o1, t), .96)], EDGE, 6) for t in (.28, .52, .76))
        s += poly([a1, oc, oo, a2], DEEP if oc is rc else RED)
    mark = f'<image x="870" y="428" width="76" height="100" href="{uri(leaf)}"/>'
    if symbol:
        along = (RIDGE[0] + FOOT[0], RIDGE[1] + FOOT[1]); n = (along[0]**2 + along[1]**2) ** .5; down = unit(a2, ro)
        mark = f'<g transform="matrix({along[0]/n:.4f} {along[1]/n:.4f} {down[0]:.4f} {down[1]:.4f} {c[0]:.1f} {c[1]:.1f}) translate({dict(moon="-16 0", masjid="0 22", lantern="0 16")[symbol]}) scale(1.22)">{SYMBOL[symbol]}</g>'
    return f'<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="0 0 1400 1400"><image width="1400" height="1400" href="{uri(im)}"/>{s}{mark}</svg>'
if __name__ == '__main__': open(sys.argv[1], 'w').write(picture(sys.argv[2] if len(sys.argv) > 2 else None))
