# Wonders of water: the six route scenes, 3840x1080 each. The waterline is at 45% (y 486) in every one, and the left
# and right edges match (colours change only up and down; the shapes repeat a whole number of times across), so a
# scene repeats seamlessly along its stretch of the route and the scenes join at the waterline.
import math
W, H = 3840, 1080
WL = int(H * 0.45)
def el(cx, cy, rx, ry, c, o=1): return f'<ellipse cx="{cx:.0f}" cy="{cy:.0f}" rx="{rx:.0f}" ry="{ry:.0f}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def pa(d, c, o=1): return f'<path d="{d}" fill="{c}"' + (f' fill-opacity="{o}"' if o < 1 else '') + '/>'
def ln(d, c, w, o=1): return f'<path d="{d}" stroke="{c}" stroke-width="{w}" fill="none" stroke-linecap="round"' + (f' stroke-opacity="{o}"' if o < 1 else '') + '/>'
def grad(id_, stops): return f'<linearGradient id="{id_}" x1="0" y1="0" x2="0" y2="1">' + ''.join(f'<stop offset="{o}" stop-color="{c}"/>' for o, c in stops) + '</linearGradient>'
def wave_path(y, amp, periods, depth, phase=0):
    pts = [f'{x} {y + amp * math.sin(2 * math.pi * periods * x / W + phase):.1f}' for x in range(0, W + 1, 20)]
    return f'M0 {depth} L' + ' L'.join(pts) + f' L{W} {depth} Z'
def ridge(base, amp, periods, colour, phase=0, o=1):
    pts = [f'{x} {base - amp * (0.6 + 0.4 * math.sin(2 * math.pi * periods * x / W + phase)) * (0.7 + 0.3 * math.sin(2 * math.pi * periods * 2.0 * x / W + phase * 2)):.1f}' for x in range(0, W + 1, 20)]
    return pa(f'M0 {WL} L' + ' L'.join(pts) + f' L{W} {WL} Z', colour, o)
def cloud(x, y, s, c='#FFFFFF', o=.9):
    return el(x - 80 * s, y + 10 * s, 70 * s, 45 * s, c, o) + el(x, y - 20 * s, 90 * s, 65 * s, c, o) + el(x + 85 * s, y + 8 * s, 70 * s, 45 * s, c, o) + el(x, y + 30 * s, 160 * s, 35 * s, c, o)
def seaweed(x, base, h, c):
    return ln(f'M{x} {base} Q{x-25} {base-h*0.33} {x} {base-h*0.66} Q{x+25} {base-h*0.85} {x} {base-h}', c, 14)
def coral(x, base, s, c):
    return ''.join(ln(f'M{x} {base} Q{x+dx*0.4} {base-60*s} {x+dx} {base-h*s}', c, 22 * s) for dx, h in ((-50, 120), (0, 160), (45, 110), (80, 80)))
def bubbles(xs, top, c='#FFFFFF'): return ''.join(f'<circle cx="{x}" cy="{top - (i % 3) * 60}" r="{8 + (i % 3) * 4}" fill="none" stroke="{c}" stroke-width="4" stroke-opacity=".5"/>' for i, x in enumerate(xs))

def scene(name, sky, water, far, near_bed, extra_top='', extra_bottom='', water_shine=.25):
    s = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}"><defs>{grad("sky", sky)}{grad("sea", water)}</defs>'
    s += f'<rect width="{W}" height="{WL}" fill="url(#sky)"/>' + extra_top + far
    s += pa(wave_path(WL, 6, 24, H), 'url(#sea)')
    # the waterline: a lighter band and little crests, repeating evenly
    s += ln(' '.join(f'M{x} {WL + 4} q20 -10 40 0' for x in range(0, W, 160)), '#FFFFFF', 5, water_shine * 2)
    s += pa(wave_path(WL + 18, 4, 24, WL + 40, 1.2), '#FFFFFF', water_shine * 0.4)
    s += extra_bottom + near_bed
    open(f'svg/scene_{name}.svg', 'w').write(s + '</svg>')

# The seabed: a gentle sand line repeating evenly
def bed(colour, top_y=H - 110, amp=26, periods=6): return pa(wave_path(top_y, amp, periods, H), colour)

# 1. shore: morning, green hills on the far shore, a soft beach, light teal water
scene('shore', [(0, '#BFE3F7'), (1, '#F1F7E8')], [(0, '#7FCBD9'), (1, '#3E9BB5')],
      ridge(WL, 150, 3, '#9CCB7E') + ridge(WL, 90, 5, '#7FB868', 1.1) + pa(wave_path(WL - 18, 6, 12, WL), '#E8D2A0'),
      bed('#E3CB94') + ''.join(seaweed(x, H - 90, 160 + (i % 3) * 40, '#4F9F6A') for i, x in enumerate(range(240, W, 480))),
      extra_top=''.join(cloud(x, 150 + (i % 2) * 60, 1.1 + (i % 3) * 0.2) for i, x in enumerate(range(300, W, 760))),
      extra_bottom=bubbles(range(400, W, 900), H - 300))
# 2. cliffs: rocky coast, warm grey cliffs along the far shore
def cliff(x, w, h, c, dark):
    # A rocky headland: a jagged top that steps down to the water, with strata lines across it
    top = [(x, WL), (x + w * 0.08, WL - h * 0.7), (x + w * 0.2, WL - h * 0.92), (x + w * 0.34, WL - h * 0.86), (x + w * 0.48, WL - h), (x + w * 0.62, WL - h * 0.9),
           (x + w * 0.76, WL - h * 0.74), (x + w * 0.88, WL - h * 0.5), (x + w, WL)]
    s = pa('M' + ' L'.join(f'{a:.0f} {b:.0f}' for a, b in top) + ' Z', c)
    s += pa(f'M{x+w*0.48} {WL-h} L{x+w*0.62} {WL-h*0.9} L{x+w*0.76} {WL-h*0.74} L{x+w*0.88} {WL-h*0.5} L{x+w} {WL} L{x+w*0.6} {WL} Z', dark, .5)
    s += ''.join(ln(f'M{x+w*0.12} {WL-h*k} Q{x+w*0.5} {WL-h*k-14} {x+w*0.86} {WL-h*k+6}', dark, 6, .6) for k in (0.25, 0.45, 0.65))
    s += pa(f'M{x+w*0.18} {WL-h*0.9} Q{x+w*0.34} {WL-h*0.98} {x+w*0.5} {WL-h*1.02} L{x+w*0.48} {WL-h*0.93} Q{x+w*0.34} {WL-h*0.9} {x+w*0.2} {WL-h*0.84} Z', '#7FAE5A')
    return s
cliffs = ''.join(cliff(x, 560 + (i % 3) * 120, 250 + (i % 2) * 90, ['#B3A38C', '#A8977E'][i % 2], '#8A7A64') for i, x in enumerate(range(60, W - 600, 640)))
scene('cliffs', [(0, '#C9E4F2'), (1, '#F6EEDD')], [(0, '#6FB8CC'), (1, '#2F7F9C')],
      ridge(WL, 110, 4, '#C8B89E') + cliffs + pa(wave_path(WL - 10, 5, 16, WL), '#D9C9A8'),
      bed('#C9B48A') + ''.join(el(x, H - 80, 90, 40, '#8E8478') for x in range(300, W, 720)) + ''.join(seaweed(x, H - 90, 140, '#3E8A5E') for x in range(600, W, 720)),
      extra_top=''.join(cloud(x, 130, 1.0) for x in range(500, W, 960)))
# 3. open sea: open horizon, a far blue mountain line, deeper blue water
scene('open-sea', [(0, '#A9D6F2'), (1, '#EAF5FB')], [(0, '#4FA3D1'), (1, '#1F5F8C')],
      ridge(WL, 60, 2, '#9FB6C9', 0.4, .8),
      bed('#B7A57E', H - 80, 18, 4) + bubbles(range(300, W, 640), H - 360),
      extra_top=''.join(cloud(x, 140 + (i % 2) * 70, 1.2) for i, x in enumerate(range(200, W, 640))))
# 4. reef: clear sky, bright reef below
reef = ''.join(coral(x, H - 90, 1.0 + (i % 3) * .25, ['#F29A8A', '#F2B94A', '#E86A7A', '#B57AD9', '#F29A4A'][i % 5]) for i, x in enumerate(range(160, W, 320)))
scene('reef', [(0, '#B6E0F7'), (1, '#F0F8FC')], [(0, '#56C2D6'), (1, '#1F7FA6')],
      ridge(WL, 40, 3, '#B8D8E8', 0.8, .7),
      bed('#F0DDB0', H - 120, 22, 8) + reef + ''.join(seaweed(x, H - 100, 200, '#3FA46A') for x in range(320, W, 640)),
      extra_top=''.join(cloud(x, 160, .9) for x in range(400, W, 1280)), extra_bottom=bubbles(range(240, W, 480), H - 420))
# 5. deep: a darkening sky with heavy clouds and waves on waves; the water deep navy, almost black (the lantern lights it)
scene('deep', [(0, '#5E6E8C'), (1, '#9AA8BE')], [(0, '#1E3456'), (0.4, '#101E36'), (1, '#05080F')],
      pa(wave_path(WL - 30, 22, 18, WL), '#3E5878') + pa(wave_path(WL - 12, 16, 30, WL, 0.7), '#4C6888'),
      bed('#0A1220', H - 70, 14, 4),
      extra_top=''.join(cloud(x, 110 + (i % 2) * 50, 1.6, '#6E7C94', .95) for i, x in enumerate(range(0, W + 1, 480))), water_shine=.08)
# 6. sunset: warm sky, the sun on the horizon, purple-blue water
scene('sunset', [(0, '#F7B98A'), (0.7, '#F9D9A8'), (1, '#FCE9C8')], [(0, '#6E78B8'), (1, '#2E3470')],
      el(W / 2, WL, 180, 180, '#FFD27A', .9) + ridge(WL, 50, 3, '#C98A8A', 0.3, .6),
      bed('#8A6E8E', H - 80, 18, 4) + ''.join(seaweed(x, H - 70, 130, '#4A5E8A') for x in range(500, W, 960)),
      extra_top=''.join(cloud(x, 170, 1.1, '#FBD2B8', .9) for x in range(600, W, 1280)), water_shine=.35)
print('scenes ok')
