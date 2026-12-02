# Draws the pour step as the apps lay it out (phone landscape, 844 x 390), mid-pour, from the real pictures.
import math, re, sys
W, H = 844, 390
def inner(n): return re.sub(r'^<svg[^>]*>|</svg>$', '', open(f'svg/{n}.svg').read())
MOUTH = {'food_olive_oil': (.5, .2), 'food_vinegar': (.5, .2), 'food_honey': (.5, .33)}
INTO = {'cup': ('glass', .38, .83, .35, .65, .38, .62), 'bowl': ('rim', .5, .49, .31, .07), 'pot': ('rim', .5, .31, .29, .06), 'dish': ('rim', .5, .63, .23, .06), 'bread': ('spread', .5, .55, .3, .17)}
SPR = {'cup': 'kitchen_cup', 'bowl': 'kitchen_bowl', 'pot': 'kitchen_pot', 'dish': 'kitchen_small_dish', 'bread': 'food_bread'}
def landing(into, fill):
    if into[0] == 'glass': return .5, into[2] - (into[2] - into[1] - .04) * fill
    return into[1], into[2]
def scene(to, frm, fill, ox, oy, params):
    tilt, tw, tk = params
    top, bottom = 56, H - 21 - 80
    tall = bottom - top; cx = W / 2
    grow = {'dish': 1.5, 'bread': 1.2}.get(to, 1)
    target = min(tall * tk, W * .3) * grow; tx = cx - W * .06; ttop = bottom - target + target * {'dish': .25, 'bread': .0}.get(to, 0)
    jug = min(tall * tk, W * .3) * tw
    mx, my = MOUTH.get(frm, (.29, .25))
    rad = math.radians(tilt); rx, ry = (mx - .5) * jug, (my - .5) * jug
    tpx, tpy = rx * math.cos(rad) - ry * math.sin(rad), rx * math.sin(rad) + ry * math.cos(rad)
    into = INTO[to]
    rim = into[1] if into[0] == 'glass' else into[2] - into[4]
    lift = {'food_olive_oil': .32, 'food_vinegar': .32, 'food_honey': .3}.get(frm, 0) * jug
    pour = (tx - tpx, ttop + target * (rim - .1) - tpy - lift)
    lx, ly = landing(into, fill)
    s = f'<g transform="translate({ox} {oy})"><rect width="{W}" height="{H}" fill="#F6E7CF"/><rect y="{H*.62}" width="{W}" height="{H*.38}" fill="#C98F5A"/>'
    s += f'<svg x="{tx-target/2}" y="{ttop}" width="{target}" height="{target}" viewBox="0 0 512 512">{inner(SPR[to])}</svg>'
    top_pt = (pour[0] + tpx, pour[1] + tpy); bx = tx + target * (lx - .5); by = ttop + target * ly
    s += f'<path d="M{top_pt[0]} {top_pt[1]} Q{bx} {(top_pt[1]+by)/2} {bx} {by}" stroke="#4A90E2" stroke-width="7" fill="none" stroke-linecap="round"/>'
    s += f'<g transform="translate({pour[0]} {pour[1]}) rotate({tilt}) translate({-jug/2} {-jug/2})"><svg width="{jug}" height="{jug}" viewBox="0 0 512 512">{inner(frm)}</svg></g>'
    s += f'<circle cx="{top_pt[0]}" cy="{top_pt[1]}" r="4" fill="red"/><text x="10" y="20" font-size="16">{frm} -> {to}</text></g>'
    return s
params = (float(sys.argv[1]), float(sys.argv[2]), float(sys.argv[3])) if len(sys.argv) > 3 else (-75, .8, .7)
cases = [('cup', 'food_water'), ('bowl', 'food_broth'), ('pot', 'food_water'), ('dish', 'food_olive_oil'), ('dish', 'food_vinegar'), ('bread', 'food_honey')]
out = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W*2} {H*3}" width="{W*2}" height="{H*3}">']
for i, (to, frm) in enumerate(cases): out.append(scene(to, frm, .5, (i % 2) * W, (i // 2) * H, params))
open('pourmock.svg', 'w').write(''.join(out) + '</svg>')
