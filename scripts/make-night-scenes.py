import math, random
W, H = 1920, 1080
NAVY='#2B3A67'; NAVY2='#3B4C80'; NAVY3='#22305A'; STONE='#E6E6EE'; STONE2='#C9CBDA'; WHITE='#FFFFFF'
GOLD='#F6C445'; WARM='#FFD978'; FLOOR='#B9BBD0'; FLOOR2='#A6A9C2'; SAND='#B79F74'; SAND2='#9C8762'; SAND3='#877451'
def star(cx, cy, r, fill=WHITE):
    k = r * 0.32
    pts = [(cx, cy - r), (cx + k, cy - k), (cx + r, cy), (cx + k, cy + k), (cx, cy + r), (cx - k, cy + k), (cx - r, cy), (cx - k, cy - k)]
    return '<polygon points="%s" fill="%s"/>' % (' '.join('%.1f,%.1f' % p for p in pts), fill)
def sky(seed, top=0, bottom=520, n=34, moon=True):
    rnd = random.Random(seed)
    out = ['<rect id="sky" width="%d" height="%d" fill="%s"/>' % (W, H, NAVY), '<g id="stars">']
    for _ in range(n):
        x, y = rnd.uniform(40, W - 40), rnd.uniform(top + 30, bottom)
        if moon and abs(x - 1650) < 150 and abs(y - 190) < 150: continue
        out.append(star(x, y, rnd.choice([7, 9, 12, 15]), rnd.choice([WHITE, WHITE, WARM])))
    out.append('</g>')
    if moon:
        out.append('<g id="moon"><circle cx="1650" cy="190" r="120" fill="%s" fill-opacity="0.12"/><circle cx="1650" cy="190" r="78" fill="%s"/><circle cx="1684" cy="162" r="70" fill="%s"/></g>' % (GOLD, GOLD, NAVY))
    return out
def arch(x, base, w, h, fill):
    r = w / 2
    return '<path d="M%.0f %.0f V%.0f a%.0f %.0f 0 0 1 %.0f 0 V%.0f Z" fill="%s"/>' % (x, base, base - h + r, r, r, w, base, fill)
def colonnade(top, base, x0=0, x1=W, step=150, arch_w=92, lit=True, tier=True, skip=()):
    out = ['<g id="colonnade">', '<rect x="%d" y="%d" width="%d" height="%d" fill="%s"/>' % (x0, top, x1 - x0, base - top, STONE),
           '<rect x="%d" y="%d" width="%d" height="22" rx="6" fill="%s"/>' % (x0 - 6, top - 16, x1 - x0 + 12, WHITE)]
    n = int((x1 - x0) // step)
    pad = (x1 - x0 - n * step) / 2 + (step - arch_w) / 2
    mid = top + (base - top) * 0.42
    for i in range(n):
        x = x0 + pad + i * step
        if i in skip: continue
        if tier:
            out.append(arch(x + arch_w * 0.18, mid - 14, arch_w * 0.64, (mid - top) * 0.62, WARM if lit else NAVY))
        out.append(arch(x, base, arch_w, (base - mid) * 0.9, GOLD if lit else NAVY))
        if lit: out.append(arch(x + arch_w * 0.2, base, arch_w * 0.6, (base - mid) * 0.62, WARM))
    if tier: out.append('<rect x="%d" y="%.0f" width="%d" height="12" fill="%s"/>' % (x0, mid - 8, x1 - x0, STONE2))
    out.append('</g>')
    return out
def minaret(x, base, h):
    return ['<g id="minaret"><rect x="%d" y="%d" width="44" height="%d" fill="%s"/><rect x="%d" y="%d" width="64" height="16" rx="5" fill="%s"/>' % (x - 22, base - h, h, STONE, x - 32, base - h * 0.62, WHITE),
            '<rect x="%d" y="%d" width="64" height="16" rx="5" fill="%s"/>' % (x - 32, base - h + 60, WHITE),
            '<rect x="%d" y="%d" width="20" height="38" rx="10" fill="%s"/>' % (x - 10, base - h + 14, GOLD),
            '<path d="M%d %d L%d %d L%d %d Z" fill="%s"/>' % (x - 24, base - h, x, base - h - 70, x + 24, base - h, STONE2),
            '<circle cx="%d" cy="%d" r="9" fill="%s"/></g>' % (x, base - h - 76, GOLD)]
def floor(top, glows=()):
    out = ['<g id="floor"><rect x="0" y="%d" width="%d" height="%d" fill="%s"/>' % (top, W, H - top, FLOOR),
           '<rect x="0" y="%d" width="%d" height="14" fill="%s"/>' % (top, W, FLOOR2)]
    for y in (top + 120, top + 260):
        out.append('<rect x="0" y="%d" width="%d" height="5" fill="%s" fill-opacity="0.55"/>' % (y, W, FLOOR2))
    for gx in glows:
        out.append('<ellipse cx="%d" cy="%d" rx="110" ry="26" fill="%s" fill-opacity="0.28"/>' % (gx, top + 46, GOLD))
    out.append('</g>')
    return out
def svg(parts): return '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 %d %d" width="%d" height="%d">\n  %s\n</svg>\n' % (W, W, W, W, '\n  '.join(parts))
def hills(): return ['<path id="hill-back" d="M0 600 C260 500 560 500 820 580 C1040 510 1500 480 1920 560 V700 H0 Z" fill="%s"/>' % NAVY2]
scenes = {}

# 1 Ihram: the miqat, out in the desert. The sign, washing place and masjid are revealed by the lanterns, so their places stay open.
p = sky(11) + hills()
p += ['<g id="dunes"><path d="M0 660 C300 590 700 600 1000 650 C1300 610 1650 600 1920 640 V1080 H0 Z" fill="%s"/>' % SAND2,
      '<path d="M0 760 C400 700 900 720 1300 760 C1550 740 1760 735 1920 750 V1080 H0 Z" fill="%s"/>' % SAND,
      '<path d="M0 930 C500 890 1200 900 1920 940 V1080 H0 Z" fill="%s" fill-opacity="0.5"/></g>' % SAND3]
for x, s in ((70, 1.0), (1850, 0.85)):   # a palm at each edge
    base = 700
    p.append('<g id="palm"><rect x="%.0f" y="%.0f" width="%.0f" height="%.0f" rx="6" fill="#4A3F33"/>' % (x - 8 * s, base - 190 * s, 16 * s, 190 * s))
    for a in (-150, -115, -65, -30, -90):
        ex, ey = x + math.cos(math.radians(a)) * 110 * s, base - 190 * s + math.sin(math.radians(a)) * 80 * s
        p.append('<path d="M%.0f %.0f Q%.0f %.0f %.0f %.0f" stroke="#2F4A3A" stroke-width="%.0f" stroke-linecap="round" fill="none"/>' % (x, base - 190 * s, (x + ex) / 2, min(base - 190 * s, ey) - 40 * s, ex, ey + 40 * s, 16 * s))
    p.append('</g>')
p += ['<g id="lights">' + ''.join('<circle cx="%d" cy="%d" r="6" fill="%s"/>' % (x, y, WARM) for x, y in ((520, 612), (560, 606), (1180, 596), (1230, 600), (1290, 594))) + '</g>']
scenes['ihram'] = p

# 2 Tawaf: the Kaaba in the courtyard, lit colonnade behind
p = sky(22) + minaret(560, 660, 400) + minaret(1360, 660, 400) + colonnade(430, 660) + floor(660, glows=(330, 780, 1140, 1590))
k = 330
x0, y0 = 960 - k / 2, 486 - k / 2 + 30
p += ['<g id="kaaba"><ellipse cx="960" cy="%.0f" rx="250" ry="34" fill="#22305A" fill-opacity="0.35"/>' % (y0 + k + 8),
      '<rect x="%.0f" y="%.0f" width="%d" height="%d" rx="10" fill="#1F1F24"/>' % (x0, y0, k, k),
      '<rect x="%.0f" y="%.0f" width="%.0f" height="%d" rx="10" fill="#2E2E36"/>' % (x0 + k * 0.76, y0, k * 0.24, k),
      '<rect x="%.0f" y="%.0f" width="%d" height="%.0f" fill="#E8B33A"/>' % (x0, y0 + k * 0.2, k, k * 0.12),
      '<rect x="%.0f" y="%.0f" width="%.0f" height="%.0f" rx="6" fill="#E8B33A"/></g>' % (x0 + k * 0.4, y0 + k * 0.56, k * 0.22, k * 0.44)]
scenes['tawaf'] = p

# 3 Zamzam: an open court; the well and the cup are drawn by the app, so the middle stays clear
scenes['zamzam'] = sky(33) + minaret(300, 640, 380) + colonnade(450, 640, x0=0, x1=W, step=170, arch_w=104) + floor(640, glows=(260, 600, 1320, 1660))

# 4 Sa'i: the long walkway, lamps overhead; the hills and green lights are drawn by the app
p = ['<rect id="hall" width="%d" height="%d" fill="%s"/>' % (W, H, NAVY3)]
p += ['<g id="lamps">' + ''.join('<line x1="%d" y1="0" x2="%d" y2="120" stroke="%s" stroke-width="5"/><circle cx="%d" cy="150" r="60" fill="%s" fill-opacity="0.16"/><circle cx="%d" cy="150" r="30" fill="%s"/>' % (x, x, STONE2, x, GOLD, x, WARM) for x in range(160, W, 320)) + '</g>']
p += colonnade(330, 650, step=160, arch_w=112, tier=False) + floor(650, glows=(240, 720, 1200, 1680))
p += ['<rect x="0" y="232" width="%d" height="84" fill="%s"/><rect x="0" y="316" width="%d" height="14" fill="%s"/>' % (W, NAVY2, W, WHITE)]
scenes['sai'] = p

# 5 Trim the hair: by the edge of the court, colonnade on one side, open sky on the other
scenes['trim-umrah'] = sky(55) + hills() + minaret(1300, 650, 400) + colonnade(440, 650, x0=1040, x1=W + 40, step=160, arch_w=100) + colonnade(500, 650, x0=-40, x1=520, step=160, arch_w=100, tier=False) + floor(650, glows=(180, 1240, 1560))

for name, parts in scenes.items(): open(name + '.svg', 'w').write(svg(parts))
