# The kitchen's two scenes, 1920x1080: the home (a cosy kitchen) and the counter the recipes are made on.
import math
exec(open('art.py').read().split("A = {}")[0])
W, H = 1920, 1080
def tiles(y0, y1, c1='#F4E9D6', c2='#E9D7BA', star='#7FA6C9'):
    s = rr(0, y0, W, y1 - y0, 0, c1)
    for y in range(y0, y1, 80):
        for x in range(0, W, 80):
            if ((x + y) // 80) % 2: s += rr(x + 2, y + 2, 76, 76, 6, c2)
            s += pa(f'M{x+40} {y+26} L{x+54} {y+40} L{x+40} {y+54} L{x+26} {y+40} Z', star, .35)
    return s
def counter(y):
    s = rr(0, y, W, 26, 0, '#8A5A34') + rr(0, y + 26, W, H - y, 0, '#C98F5A')
    for k in range(9): s += ln(f'M0 {y+70+k*44} Q960 {y+60+k*44} 1920 {y+78+k*44}', '#B97E4A', 4, .5)
    return s
def window(cx, top, w, h):
    s = pa(f'M{cx-w/2} {top+h} L{cx-w/2} {top+w/2} A{w/2} {w/2} 0 0 1 {cx+w/2} {top+w/2} L{cx+w/2} {top+h} Z', '#F2E2C4')
    iw = w - 40
    s += pa(f'M{cx-iw/2} {top+h-10} L{cx-iw/2} {top+w/2} A{iw/2} {iw/2} 0 0 1 {cx+iw/2} {top+w/2} L{cx+iw/2} {top+h-10} Z', '#BFE0F2')
    # What is seen through the glass stays inside it: the sand and the palm are clipped to the window
    glass = f'M{cx-iw/2} {top+h-10} L{cx-iw/2} {top+w/2} A{iw/2} {iw/2} 0 0 1 {cx+iw/2} {top+w/2} L{cx+iw/2} {top+h-10} Z'
    view = el(cx, top + h - 30, iw / 2, 60, '#E8D2A0')
    # Only sky and sand through the glass: no tree, nothing that could seem to come into the kitchen
    s += f'<clipPath id="glass{int(cx)}"><path d="{glass}"/></clipPath><g clip-path="url(#glass{int(cx)})">{view}</g>'
    s += ln(f'M{cx} {top+20} L{cx} {top+h-10} M{cx-iw/2} {top+h*0.55} L{cx+iw/2} {top+h*0.55}', '#F2E2C4', 12)
    s += rr(cx - w / 2 - 20, top + h - 6, w + 40, 26, 8, '#C9B08A')
    return s
def jar(x, y, c, lid='#8A5A34', w=60, h=80):
    return rr(x - w / 2, y - h, w, h, 14, c) + rr(x - w / 2 - 4, y - h - 14, w + 8, 20, 6, lid) + rr(x - w / 2 + 10, y - h + 20, w - 20, 26, 6, '#FFFFFF', .7)
def shelf(x, y, w, items):
    s = rr(x, y, w, 18, 4, '#9A6A3E') + pa(f'M{x+20} {y+18} L{x+40} {y+60} L{x+50} {y+18} Z', '#9A6A3E') + pa(f'M{x+w-50} {y+18} L{x+w-40} {y+60} L{x+w-20} {y+18} Z', '#9A6A3E')
    for k, (c, lid) in enumerate(items): s += jar(x + 50 + k * (w - 100) / max(len(items) - 1, 1), y, c, lid)
    return s
def hanging_pot(x, y, r, c='#C9764A'):
    return ln(f'M{x} 0 L{x} {y-r}', '#8A5A34', 4) + pa(f'M{x-r} {y} Q{x-r} {y+r*1.1} {x} {y+r*1.1} Q{x+r} {y+r*1.1} {x+r} {y} Z', c) + el(x, y, r, r * .25, '#8A4A2A') + ln(f'M{x+r} {y+10} l{r*.9:.0f} -10', '#8A4A2A', 12)
home = tiles(0, 760) + window(960, 90, 420, 520) + shelf(180, 330, 480, [('#E8843A', '#8A5A34'), ('#F2B93A', '#8A5A34'), ('#C9B43A', '#5E7A3A'), ('#E8D6A8', '#8A5A34')]) + shelf(1260, 330, 480, [('#8A3E1C', '#5E2E1A'), ('#B4553F', '#7A2E22'), ('#F2E6C8', '#8A5A34'), ('#9AB8E0', '#5E6E7E')])
home += hanging_pot(320, 140, 50) + hanging_pot(440, 170, 40, '#D98A5E') + hanging_pot(1480, 150, 46) + hanging_pot(1600, 175, 38, '#D98A5E')
home += ''.join(el(x, 600, 16, 6, '#7FAE5A', a) for x, a in ((210, -20), (240, 20), (1700, -20), (1730, 20)))
home += rr(160, 560, 120, 140, 20, '#C9764A') + rr(1640, 560, 120, 140, 20, '#5E8AD9') + counter(760)
open('svg/scene_kitchen.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">{home}</svg>')
board = tiles(0, 620, '#F7EEDD', '#EEDFC4', '#E3A06E') + rr(60, 80, 300, 30, 6, '#9A6A3E') + jar(140, 80, '#E8843A') + jar(230, 80, '#C9B43A', '#5E7A3A') + jar(310, 80, '#F2E6C8')
board += rr(1560, 80, 300, 30, 6, '#9A6A3E') + jar(1620, 80, '#8A3E1C') + jar(1710, 80, '#9AB8E0') + jar(1800, 80, '#F2B93A')
board += ln('M700 0 L700 60 M1220 0 L1220 60', '#8A5A34', 4) + hanging_pot(700, 100, 40) + hanging_pot(1220, 100, 40, '#D98A5E') + counter(620)
open('svg/scene_counter.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">{board}</svg>')
print('ok')
