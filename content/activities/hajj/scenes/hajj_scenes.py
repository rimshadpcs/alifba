"""The Hajj journey's 14 scene backdrops, in the flat look (docs/activities-style-guide.md s.2), 1920 x 1080.

    python3 hajj_scenes.py            writes {stop}.svg and {stop}.webp here (needs node and /usr/bin/python3 with Pillow)
    python3 hajj_scenes.py umrah      writes the Umrah journey's night set to ../../umrah/scenes/night2/

They go to Storage at activities/hajj/v1/scenes/{stop}.webp (upload-activity-art.mjs hajj).

A scene is the place's backdrop only. The app draws a lot over it (see the per-stop notes below), so a scene leaves
out everything the app draws or reveals: the miqat sign, washing area and masjid (ihram), the Zamzam well and cup,
Safa, Marwah and the green lights (sa'i), the tents the child pitches and the explore finds (Mina), Jabal ar-Rahmah,
Masjid Namirah and the sermon scroll (Arafat), the stars, pebbles and pouch (Muzdalifah), the pillars (Jamarat, days in
Mina), the baskets and figures. The tawaf stops do show the Kaaba: the app's walking view covers the whole scene, so
the scene is only seen in the explain, say and stamp steps, with nothing drawn on it.

Rules kept by every scene:
- The top edge is the stop's sky colour and the bottom edge is sand (#F6E7C1), as the app paints above and below the
  image on tablets. The top corners (back, close) are plain sky.
- The ground reads as ground from the horizon (about 0.50) down; the app stands found things on 0.66.
- Calm on the left (x < 0.15) between 0.29 and 0.66, where the app's tray of pieces sits, and calm below 0.66, under
  the dialog.
- No people, no gold except the Kaaba's band, no text.
"""
import math
import os
import random
import subprocess
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
RENDER = os.path.join(HERE, '../../../games/render_svg.mjs')
W, H = 1920, 1080
HZ = 540  # the horizon, 0.50

# palette (style guide s.2) and its steps
SAND, SAND_L, SAND_D = '#F6E7C1', '#FBF2DC', '#E6D2A2'
STONE, STONE_L, STONE_D = '#9A958C', '#B5B0A7', '#7E796F'
GRASS, GRASS_L, GRASS_D = '#A8D88A', '#C4E6AC', '#86BE68'
WOOD = '#B07A4A'
WHITE, WHITE_D, WHITE_DD = '#FFFFFF', '#E9EDF1', '#D5DCE3'
SUN = '#F6C445'
KAABA, GOLD = '#1F1F24', '#E8B33A'

# Times of day: the sky the app paints (top edge), a lighter step toward the horizon, and a tint that every colour
# in the scene is nudged toward, so a dawn or sunset scene is warm all over
TIMES = {
    'day': dict(sky='#D6ECF8', sky_l='#EAF5FC', tint='#D6ECF8', k=0.0),
    'dawn': dict(sky='#FBE0CC', sky_l='#FDEEE3', tint='#F7B48C', k=0.12),
    'sunset': dict(sky='#F6C49A', sky_l='#F9D8B8', tint='#EE8E55', k=0.15),
    'night': dict(sky='#2B3A67', sky_l='#33457A', tint='#7C84BC', k=0.34),
}


def mix(a, b, t):
    a = [int(a[i:i + 2], 16) for i in (1, 3, 5)]
    b = [int(b[i:i + 2], 16) for i in (1, 3, 5)]
    return '#' + ''.join(f'{round(x + (y - x) * t):02X}' for x, y in zip(a, b))


class Scene:
    def __init__(self, time):
        self.t = TIMES[time]
        self.time = time
        self.parts = []

    def c(self, colour):
        """A colour in this scene's light"""
        return mix(colour, self.t['tint'], self.t['k'])

    def add(self, *svg):
        self.parts.extend(svg)

    def svg(self):
        return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">' + ''.join(self.parts) + '</svg>'


def P(d, fill, extra=''):
    return f'<path d="{d}" fill="{fill}"{extra}/>'


def R(x, y, w, h, r, fill, extra=''):
    return f'<rect x="{x:.0f}" y="{y:.0f}" width="{w:.0f}" height="{h:.0f}" rx="{r:.0f}" fill="{fill}"{extra}/>'


def E(cx, cy, rx, ry, fill, extra=''):
    return f'<ellipse cx="{cx:.0f}" cy="{cy:.0f}" rx="{rx:.0f}" ry="{ry:.0f}" fill="{fill}"{extra}/>'


def smooth(points, close_to=None):
    d = f'M{points[0][0]:.0f} {points[0][1]:.0f} '
    for i in range(1, len(points) - 1):
        (x1, y1), (x2, y2) = points[i], points[i + 1]
        d += f'Q{x1:.0f} {y1:.0f} {(x1 + x2) / 2:.0f} {(y1 + y2) / 2:.0f} '
    d += f'L{points[-1][0]:.0f} {points[-1][1]:.0f} '
    if close_to is not None:
        d += f'L{points[-1][0]:.0f} {close_to} L{points[0][0]:.0f} {close_to} Z'
    return d


def wobbly(y0, amp, step, seed):
    rnd = random.Random(seed)
    return [(x, y0 + rnd.uniform(-amp, amp)) for x in range(-40, W + 40 + step, step)]


# ---------- sky ----------

def sky(s, sun_at=None, clouds=((560, 160, 1.0), (1240, 110, 0.8))):
    t = s.t
    s.add(R(0, 0, W, H, 0, t['sky']))
    s.add(E(960, HZ, 1400, 240, t['sky_l']))  # one lighter step toward the horizon
    if s.time == 'night':
        rnd = random.Random(21)
        for i in range(60):
            x, y = rnd.uniform(60, W - 60), rnd.uniform(40, 400)
            if (x < 220 or x > W - 260) and y < 220:
                continue  # the corners stay plain
            if i % 3:
                s.add(E(x, y, 2.6, 2.6, mix(t['sky'], WHITE, 0.6)))
            else:
                s.add(sparkle(x, y, rnd.uniform(7, 11), WHITE if i % 2 else mix(SUN, WHITE, 0.3)))
        mx, my = sun_at or (1640, 150)
        s.add(E(mx, my, 92, 92, mix(t['sky'], WHITE, 0.08)))
        s.add(E(mx, my, 58, 58, SUN) + E(mx + 24, my - 16, 50, 50, t['sky']))
        return
    if sun_at:
        x, y = sun_at
        s.add(E(x, y, 96, 96, mix(t['sky_l'], SUN, 0.25)) + E(x, y, 62, 62, SUN))
    for cx, cy, sc in clouds:
        s.add(cloud(cx, cy, sc, s.c(WHITE), mix(t['sky_l'], WHITE, 0.4)))


def sparkle(x, y, r, fill):
    """A small four-pointed twinkle"""
    k = r * 0.28
    return P(f'M{x:.1f} {y - r:.1f} Q{x + k:.1f} {y - k:.1f} {x + r:.1f} {y:.1f} Q{x + k:.1f} {y + k:.1f} {x:.1f} {y + r:.1f} '
             f'Q{x - k:.1f} {y + k:.1f} {x - r:.1f} {y:.1f} Q{x - k:.1f} {y - k:.1f} {x:.1f} {y - r:.1f} Z', fill)


def cloud(cx, cy, s, fill, fill_d):
    return (E(cx, cy + 10 * s, 90 * s, 26 * s, fill_d) + E(cx - 40 * s, cy, 46 * s, 32 * s, fill)
            + E(cx + 30 * s, cy - 6 * s, 56 * s, 42 * s, fill) + E(cx + 80 * s, cy + 6 * s, 38 * s, 26 * s, fill))


# ---------- land ----------

def ridge(s, points, colour, down_to=HZ + 30):
    s.add(P(smooth(points, down_to), s.c(colour)))


def far_ridges(s, seed=1, high=400, low=470):
    """Two pale ridges along the horizon, the furthest faded into the sky"""
    rnd = random.Random(seed)
    pts = [(x, rnd.uniform(high, high + 50)) for x in range(-40, W + 200, 190)]
    s.add(P(smooth(pts, HZ + 30), mix(s.c(STONE_L), s.t['sky'], 0.7)))
    pts = [(x, rnd.uniform(low - 30, low + 10)) for x in range(-40, W + 260, 240)]
    s.add(P(smooth(pts, HZ + 30), mix(s.c(STONE_L), s.t['sky'], 0.42)))


def rocky_mountain(s, x0, x1, peak_x, peak_y, base=HZ + 10, seed=3):
    """A near rocky mountain (Makkah and Mina are ringed by them): a lumpy outline, dark left side, lit right rim"""
    rnd = random.Random(seed)
    left = [(x0, base)]
    n = 7
    for i in range(1, n):
        f = i / n
        bump = 26 * math.sin(f * math.pi * 2.2 + seed)
        left.append((x0 + (peak_x - x0) * f, base - (base - peak_y) * (f ** 1.25) - bump + rnd.uniform(-10, 10)))
    right = []
    for i in range(1, n):
        f = 1 - i / n
        bump = 30 * math.sin(f * math.pi * 1.8 + seed * 2)
        right.append((peak_x + (x1 - peak_x) * (i / n), base - (base - peak_y) * (f ** 1.25) - bump + rnd.uniform(-10, 10)))
    pts = left + [(peak_x, peak_y)] + right + [(x1, base)]
    d = smooth(pts) + 'Z'
    clip = f'm{seed}'
    s.add(f'<clipPath id="{clip}"><path d="{d}"/></clipPath>')
    s.add(P(d, s.c(STONE)))
    s.add(P(f'M{x0 - 20} {base + 20} L{x0 - 20} {peak_y - 20} L{peak_x} {peak_y - 20} '
            f'Q{peak_x - (peak_x - x0) * 0.15:.0f} {(peak_y + base) / 2:.0f} {peak_x - (peak_x - x0) * 0.05:.0f} {base + 20} Z',
            s.c(STONE_D), f' clip-path="url(#{clip})"'))
    s.add(P(f'M{peak_x} {peak_y} Q{peak_x + (x1 - peak_x) * 0.55:.0f} {peak_y + (base - peak_y) * 0.25:.0f} '
            f'{x1 - (x1 - peak_x) * 0.1:.0f} {base - (base - peak_y) * 0.2:.0f} L{x1 + 40} {peak_y} Z',
            s.c(STONE_L), f' clip-path="url(#{clip})"'))
    for _ in range(int((x1 - x0) / 40)):
        bx, by = rnd.uniform(x0 + 30, x1 - 30), rnd.uniform(peak_y + 40, base - 10)
        r = rnd.uniform(8, 18)
        s.add(E(bx, by, r, r * 0.6, s.c(STONE_D if bx < peak_x else STONE_L), f' clip-path="url(#{clip})"'))


def marble(s, dark_t=0.35):
    """The Haram's floor: base, darker and lighter steps. Pale lavender at night (cream mixed with blue reads grey)"""
    if s.time == 'night':
        return '#BCBEDA', '#A7AACB', '#C9CBE3'
    return s.c(SAND_L), s.c(mix(SAND_L, SAND_D, dark_t)), mix(s.c(SAND_L), SAND, 0.5)


def plain(s, ground=SAND, seed=2):
    """Sand from the horizon down; the bottom band is the app's sand exactly. Warm dune brown at night."""
    if s.time == 'night':
        g = '#B09C7C'
        s.add(R(-10, HZ, W + 20, H - HZ + 10, 0, g))
        s.add(P(smooth(wobbly(HZ + 30, 6, 160, seed), H + 10), '#9C896B'))
        s.add(P(smooth(wobbly(HZ + 110, 8, 200, seed + 1), H + 10), g))
        s.add(P(smooth(wobbly(820, 6, 240, seed + 2), H + 10), '#BCA988'))
        return
    g = s.c(ground)
    s.add(R(-10, HZ, W + 20, H - HZ + 10, 0, g))
    s.add(P(smooth(wobbly(HZ + 30, 6, 160, seed), H + 10), mix(g, s.c(SAND_D), 0.4)))
    s.add(P(smooth(wobbly(HZ + 110, 8, 200, seed + 1), H + 10), g))
    s.add(P(smooth(wobbly(820, 6, 240, seed + 2), H + 10), mix(g, s.c(SAND_L), 0.6)))
    if s.time != 'night':
        s.add(P(smooth(wobbly(985, 4, 260, seed + 3), H + 10), SAND))
        s.add(R(-10, 1030, W + 20, 60, 0, SAND))


def floor(s):
    """The white marble of the Haram, warm enough to meet the sand below the image on a tablet"""
    base, dark, light = marble(s)
    s.add(R(-10, HZ + 60, W + 20, H, 0, base))
    s.add(R(-10, HZ + 60, W + 20, 26, 0, dark))
    s.add(P(smooth(wobbly(880, 4, 240, 7), H + 10), light))
    if s.time != 'night':
        s.add(R(-10, 1000, W + 20, 90, 0, SAND))


def neem(s, x, base, sc):
    s.add(E(x - 20 * sc, base + 4, 60 * sc, 10 * sc, s.c(SAND_D)))
    s.add(R(x - 7 * sc, base - 46 * sc, 14 * sc, 46 * sc, 5 * sc, s.c(WOOD)))
    s.add(E(x - 26 * sc, base - 62 * sc, 34 * sc, 28 * sc, s.c(GRASS_D)) + E(x + 24 * sc, base - 64 * sc, 34 * sc, 28 * sc, s.c(GRASS))
          + E(x, base - 86 * sc, 40 * sc, 32 * sc, s.c(GRASS)) + E(x + 14 * sc, base - 98 * sc, 22 * sc, 16 * sc, s.c(GRASS_L)))


def palm(s, x, base, sc):
    s.add(P(f'M{x - 6 * sc:.0f} {base:.0f} Q{x - 2 * sc:.0f} {base - 80 * sc:.0f} {x + 6 * sc:.0f} {base - 150 * sc:.0f} '
            f'L{x + 16 * sc:.0f} {base - 150 * sc:.0f} Q{x + 8 * sc:.0f} {base - 80 * sc:.0f} {x + 8 * sc:.0f} {base:.0f} Z', s.c(WOOD)))
    cx, cy = x + 11 * sc, base - 152 * sc
    for dx, dy, rot in ((-46, 6, -24), (46, 6, 24), (-34, -14, -50), (34, -14, 50), (0, -22, 0)):
        s.add(E(cx + dx * sc, cy + dy * sc, 42 * sc, 12 * sc, s.c(GRASS_D if dx < 0 else GRASS),
                f' transform="rotate({rot} {cx + dx * sc:.0f} {cy + dy * sc:.0f})"'))


def tent(s, x, base, sc):
    """A small far white pilgrim tent"""
    f, d = s.c(WHITE), s.c(WHITE_DD)
    s.add(R(x - 26 * sc, base - 22 * sc, 52 * sc, 22 * sc, 4 * sc, f)
          + P(f'M{x - 32 * sc:.0f} {base - 18 * sc:.0f} Q{x - 14 * sc:.0f} {base - 40 * sc:.0f} {x:.0f} {base - 48 * sc:.0f} '
              f'Q{x + 14 * sc:.0f} {base - 40 * sc:.0f} {x + 32 * sc:.0f} {base - 18 * sc:.0f} Z', f)
          + P(f'M{x - 32 * sc:.0f} {base - 18 * sc:.0f} Q{x - 14 * sc:.0f} {base - 40 * sc:.0f} {x:.0f} {base - 48 * sc:.0f} '
              f'L{x - 6 * sc:.0f} {base - 18 * sc:.0f} Z', d) + R(x - 26 * sc, base - 22 * sc, 14 * sc, 22 * sc, 3 * sc, d))


def tent_camp(s, x0, x1, base, sc, rows=2):
    step = 64 * sc
    for r in range(rows):
        x = x0 + (step / 2 if r % 2 else 0)
        while x < x1:
            tent(s, x, base - r * 22 * sc, sc * (1 - r * 0.12))
            x += step


# ---------- the Haram ----------

def minaret(s, x, base, top, lit=False):
    w = 30
    f, d = s.c(WHITE), s.c(WHITE_DD)
    s.add(R(x - w / 2, top + 60, w, base - top - 60, 6, f) + R(x - w / 2, top + 60, 10, base - top - 60, 4, d))
    for y in (top + 120, top + 220):
        if y < base - 40:
            s.add(R(x - w / 2 - 8, y, w + 16, 14, 7, d))
    s.add(R(x - w / 2 + 3, top + 24, w - 6, 40, 6, f))
    s.add(P(f'M{x - 16} {top + 28} Q{x} {top - 26} {x + 16} {top + 28} Z', s.c(STONE_L)))
    s.add(R(x - 2, top - 26, 4, 18, 2, s.c(STONE_L)))
    if lit:
        s.add(E(x, top + 44, 6, 9, mix(SUN, WHITE, 0.5)))


def arcade(s, x0, x1, y_top, y_base, lit=False, bay=96, soft=False):
    """The Haram's two-storey white arcade: a parapet, small upper arches, tall lower arches"""
    f, d, dd = s.c(WHITE), s.c(WHITE_D), s.c(WHITE_DD)
    hole = mix(SUN, WHITE, 0.45) if lit else s.c(WHITE_DD if soft else mix(WHITE_DD, '#B9C7D3', 0.5))
    hole_up = mix(SUN, WHITE, 0.6) if lit else dd
    hgt = y_base - y_top
    s.add(R(x0, y_top, x1 - x0, hgt, 0, f))
    s.add(R(x0, y_top, x1 - x0, hgt * 0.08, 0, d))
    s.add(R(x0, y_top + hgt * 0.4, x1 - x0, hgt * 0.05, 0, d))
    x = x0 + bay * 0.2
    while x + bay * 0.6 <= x1:
        uw, lw = bay * 0.42, bay * 0.62
        s.add(R(x + (bay * 0.6 - uw) / 2, y_top + hgt * 0.15, uw, hgt * 0.2, uw / 2, hole_up))
        s.add(R(x, y_top + hgt * 0.5, lw, hgt * 0.5 + 2, lw / 2, hole))
        x += bay
    s.add(R(x0, y_base - 6, x1 - x0, 12, 0, d))


def kaaba(s, cx, cy, side):
    left, top = cx - side / 2, cy - side / 2
    s.add(E(cx - side * 0.12, top + side + 6, side * 0.75, side * 0.09, s.c(mix(SAND_D, STONE, 0.3))))
    s.add(R(left, top, side, side, side * 0.05, KAABA))
    s.add(R(left + side * 0.76, top, side * 0.24, side, side * 0.05, '#2E2E36'))
    s.add(R(left, top + side * 0.2, side, side * 0.12, 0, GOLD))
    s.add(R(left + side * 0.36, top + side * 0.46, side * 0.24, side * 0.4, side * 0.03, GOLD))
    s.add(R(left + side * 0.36, top + side * 0.46, side * 0.24, side * 0.05, 0, mix(GOLD, KAABA, 0.25)))


def haram_courtyard(s, lit=False):
    """Looking across the mataf at the Kaaba: arcades and minarets behind, marble all round"""
    far_ridges(s, seed=91, high=300, low=330)
    for mx, top in ((330, 120), (560, 170), (1360, 170), (1590, 120)):
        minaret(s, mx, HZ + 30, top, lit)
    arcade(s, -10, W + 10, 352, HZ + 70, lit)
    floor(s)
    # soft rings of the mataf round the Kaaba, as lighter and darker steps of the marble
    base, dark, light = marble(s)
    s.add(E(960, 600, 760, 70, mix(base, WHITE, 0.45) if s.time == 'night' else s.c(mix(SAND_L, WHITE, 0.6))))
    s.add(E(960, 600, 520, 46, base))
    kaaba(s, 960, 486, 216)


# ---------- the 14 scenes ----------
# Each note: what the app draws over the scene, and so what the scene keeps clear.

def ihram(time='day'):
    """The miqat by day. App: lanterns then the miqat sign (0.2,0.40), washing area (0.5, on 0.66), small masjid
    (0.8,0.38); two figures at x 0.35/0.65; the tray on the left. Open land, palms far off."""
    s = Scene(time)
    sky(s, (1590, 210))
    far_ridges(s, seed=11)
    rocky_mountain(s, 420, 1180, 760, 360, base=HZ + 12, seed=12)
    plain(s)
    for x, sc in ((1500, 0.55), (1560, 0.7), (1650, 0.6), (1740, 0.75), (1830, 0.62), (1900, 0.7)):
        palm(s, x, HZ + 26, sc)
    for x, sc in ((250, 0.5), (300, 0.62), (360, 0.5)):
        palm(s, x, HZ + 22, sc)
    return s


def tawaf(time='day'):
    """The Kaaba in Masjid al-Haram by day. Seen in explain and say only (the walk is drawn top-down over it)."""
    s = Scene(time)
    sky(s, (1475, 190), clouds=((760, 150, 0.9), (1180, 96, 0.7)))
    haram_courtyard(s, lit=time == 'night')
    return s


def zamzam(time='day'):
    """A shaded corner of the Haram. App: the well (x 0.25-0.42), the cup (x 0.5) and the spout, all on the ground
    near 0.62; so the arcade behind them is plain and low in contrast."""
    s = Scene(time)
    night = time == 'night'
    sky(s, (1630, 190), clouds=((1150, 120, 0.8),))
    minaret(s, 1500, HZ + 10, 110, night)
    minaret(s, 1760, HZ + 10, 150, night)
    far_ridges(s, seed=95, high=250, low=280)
    arcade(s, -10, W + 10, 300, HZ + 80, bay=130, soft=True, lit=night)
    floor(s)
    return s


def sai(time='day'):
    """The walkway between Safa and Marwah. App: both hills (x 0.04-0.20 and 0.80-0.96, y 0.45-0.61), the green lights
    (0.41-0.59) and the track (about 0.54), so the line from 0.40 to 0.62 stays plain. An arcade wall behind, ending
    above 0.40."""
    s = Scene(time)
    sky(s, (1640, 110) if time == 'night' else None, clouds=((520, 120, 0.8), (1300, 90, 0.7)))
    arcade(s, -10, W + 10, 190, 430, bay=120, lit=time == 'night')
    base, dark, light = marble(s, 0.4)
    s.add(R(-10, 430, W + 20, H, 0, base))
    s.add(R(-10, 430, W + 20, 18, 0, dark))
    s.add(P(smooth(wobbly(880, 4, 240, 7), H + 10), light))
    if time != 'night':
        s.add(R(-10, 1000, W + 20, 90, 0, SAND))
    return s


def trim_umrah(time='day'):
    """A calm square outside the Haram. App: two figures at x 0.35/0.65; the scissors tray on the left."""
    s = Scene(time)
    night = time == 'night'
    sky(s, (1600, 200))
    far_ridges(s, seed=17, high=420)
    for mx, top in ((700, 250), (1220, 250)):
        minaret(s, mx, HZ + 6, top, night)
    arcade(s, 520, 1400, 420, HZ + 12, bay=70, lit=night)
    floor(s)
    return s


def mina():
    """Mina at dawn: a valley between rocky mountains. App: five tents to pitch at (0.2,0.5) (0.35,0.42) (0.5,0.52)
    (0.65,0.42) (0.8,0.5); explore finds at (0.5, on 0.66), (0.25,0.40), (0.75, on 0.66). So no tents in the valley
    floor; only a far camp high on the right slope."""
    s = Scene('dawn')
    sky(s, (470, 270), clouds=((980, 120, 0.8), (1450, 160, 0.7)))
    far_ridges(s, seed=23)
    rocky_mountain(s, -160, 480, 110, 330, seed=31)
    rocky_mountain(s, 1380, 2080, 1760, 230, seed=32)
    tent_camp(s, 1640, 1920, 420, 0.55, rows=3)
    plain(s)
    return s


def arafat():
    """The plain of Arafat. App: Jabal ar-Rahmah (0.5,0.35, floating), Masjid Namirah (0.2, on 0.66), the sermon
    scroll (0.78, on 0.66); the duas' sky target at x 0.5, about 0.25-0.45; the tray on the left. So no hill and no
    masjid here: mountains, neem trees and far tent camps."""
    s = Scene('day')
    sky(s, (1600, 230), clouds=((560, 170, 1.0), (1260, 120, 0.8)))
    far_ridges(s, seed=41)
    plain(s)
    tent_camp(s, 1300, 1460, 536, 0.8, rows=1)
    tent_camp(s, 1660, 1920, 540, 0.85, rows=1)
    tent_camp(s, 560, 720, 544, 0.9, rows=1)
    for x, y, sc in ((520, 600, 0.9), (690, 650, 1.05), (1250, 610, 0.95), (1420, 655, 1.15), (1640, 600, 0.85),
                     (1830, 660, 1.3), (1080, 640, 0.75)):
        neem(s, x, y, sc)
    return s


def muzdalifah():
    """Muzdalifah at night (the app makes this stop night by its id). App: six stars to light at (0.14,0.34)
    (0.29,0.26) (0.44,0.38) (0.58,0.27) (0.72,0.40) (0.9,0.44); pebbles and rocks over x 0.10-0.66; the pouch at
    (0.8,0.5). So only faint far stars, and the stony ground stays plain."""
    s = Scene('night')
    t = s.t
    s.add(R(0, 0, W, H, 0, t['sky']))
    s.add(E(960, HZ, 1400, 240, t['sky_l']))
    spots = [(0.14, 0.34), (0.29, 0.26), (0.44, 0.38), (0.58, 0.27), (0.72, 0.40), (0.9, 0.44)]
    rnd = random.Random(5)
    for _ in range(90):
        x, y = rnd.uniform(60, W - 60), rnd.uniform(40, 470)
        if (x < 220 or x > W - 260) and y < 220:
            continue
        if any(abs(x - sx * W) < 120 and abs(y - sy * H) < 120 for sx, sy in spots):
            continue
        s.add(E(x, y, 2.4, 2.4, mix(t['sky'], WHITE, 0.45)))
    s.add(E(1560, 170, 88, 88, mix(t['sky'], WHITE, 0.07)))
    s.add(E(1560, 170, 54, 54, SUN) + E(1584, 154, 46, 46, t['sky']))
    rnd = random.Random(6)
    pts = [(x, rnd.uniform(440, 480)) for x in range(-40, W + 260, 240)]
    s.add(P(smooth(pts, HZ + 30), mix(t['sky'], STONE_D, 0.25)))
    ground = '#4C5480'
    s.add(R(-10, HZ, W + 20, H, 0, ground))
    # the far lamps of the pilgrims' camps along the horizon
    rnd = random.Random(13)
    for _ in range(46):
        x = rnd.uniform(240, W - 120)
        s.add(E(x, HZ + rnd.uniform(-4, 10), 3.2, 3.2, mix(SUN, WHITE, 0.4)))
    s.add(P(smooth(wobbly(HZ + 26, 6, 160, 8), H + 10), mix(ground, '#1E2A4D', 0.2)))
    s.add(P(smooth(wobbly(HZ + 90, 8, 200, 9), H + 10), ground))
    s.add(P(smooth(wobbly(960, 6, 260, 11), H + 10), mix(ground, SAND, 0.2)))
    return s


def jamarat_aqabah():
    """The big Jamarah at dawn, in Mina. App: the big pillar at (0.5,0.40) (y 0.25-0.58) with the pebble pile below;
    so the middle column stays open. Mountains each side, a far camp."""
    s = Scene('dawn')
    sky(s, (560, 260), clouds=((1100, 130, 0.8), (1500, 120, 0.7)))
    far_ridges(s, seed=51)
    rocky_mountain(s, -200, 520, 120, 320, seed=52)
    rocky_mountain(s, 1340, 2060, 1720, 260, seed=53)
    tent_camp(s, 1600, 1920, 446, 0.5, rows=3)
    plain(s)
    return s


def sacrifice():
    """An Eid morning in Mina. App: three baskets at (0.25/0.5/0.75, 0.5); the meat tray on the left."""
    s = Scene('day')
    sky(s, (1600, 200), clouds=((600, 140, 0.9), (1230, 100, 0.75)))
    far_ridges(s, seed=61)
    rocky_mountain(s, 1460, 2080, 1800, 290, seed=62)
    tent_camp(s, 1660, 1920, 470, 0.5, rows=3)
    tent_camp(s, 380, 860, 548, 0.7, rows=1)
    plain(s)
    for x, y, sc in ((1700, 650, 1.0), (1860, 620, 0.85)):
        neem(s, x, y, sc)
    return s


def shave_trim():
    """A calm place in Mina. App: two figures at x 0.35/0.65; the scissors tray on the left."""
    s = Scene('day')
    sky(s, (1580, 220), clouds=((700, 150, 0.85),))
    far_ridges(s, seed=71)
    rocky_mountain(s, -200, 420, 90, 320, seed=72)
    rocky_mountain(s, 1500, 2100, 1820, 300, seed=73)
    tent_camp(s, 1080, 1480, 544, 0.62, rows=1)
    plain(s)
    for x, y, sc in ((1700, 640, 1.05), (1840, 610, 0.85)):
        neem(s, x, y, sc)
    return s


def tawaf_ifadah():
    """The Kaaba at sunset. Seen in its first step only (the walk is top-down, and the sa'i reuses sai.webp)."""
    s = Scene('sunset')
    sky(s, (1475, 280), clouds=((760, 150, 0.9), (1150, 110, 0.7)))
    haram_courtyard(s)
    return s


def days_mina():
    """The days in Mina. App: the small, middle and big pillars at (0.2,0.45) (0.5,0.42) (0.8,0.40) with the pebble pile
    moving under each; so those three columns stay open."""
    s = Scene('day')
    sky(s, (1610, 190), clouds=((680, 130, 0.85), (1250, 90, 0.7)))
    far_ridges(s, seed=81)
    rocky_mountain(s, 1520, 2080, 1840, 300, seed=82)
    tent_camp(s, 1700, 1920, 480, 0.5, rows=3)
    tent_camp(s, 1000, 1360, 548, 0.6, rows=1)
    tent_camp(s, 280, 600, 548, 0.6, rows=1)
    rocky_mountain(s, 560, 1240, 900, 400, base=HZ + 12, seed=83)
    plain(s)
    return s


def tawaf_wada():
    """The farewell: the Kaaba as the sun goes down, the arcades' lamps lit. Seen in explain, say and stamp."""
    s = Scene('sunset')
    sky(s, (1475, 340), clouds=((760, 140, 0.9), (1160, 100, 0.7)))
    haram_courtyard(s, lit=True)
    return s


SCENES = {
    'ihram': ihram, 'tawaf': tawaf, 'zamzam': zamzam, 'sai': sai, 'trim-umrah': trim_umrah, 'mina': mina,
    'arafat': arafat, 'muzdalifah': muzdalifah, 'jamarat-aqabah': jamarat_aqabah, 'sacrifice': sacrifice,
    'shave-trim': shave_trim, 'tawaf-ifadah': tawaf_ifadah, 'days-mina': days_mina, 'tawaf-wada': tawaf_wada,
}

# The Umrah journey (sceneVariant "night", sceneFolder "night2"): its five stops at night, lamps lit
UMRAH_NIGHT = {'ihram': ihram, 'tawaf': tawaf, 'zamzam': zamzam, 'sai': sai, 'trim-umrah': trim_umrah}
UMRAH_DIR = os.path.join(HERE, '../../umrah/scenes/night2')


def write(scenes, out, **kw):
    os.makedirs(out, exist_ok=True)
    tmp = tempfile.mkdtemp()
    args = []
    for name, fn in scenes.items():
        path = os.path.join(out, f'{name}.svg')
        open(path, 'w').write(fn(**kw).svg())
        args += [path, os.path.join(tmp, f'{name}.png')]
    subprocess.run(['node', RENDER, str(W), *args], check=True)
    subprocess.run(['/usr/bin/python3', '-c', f'''
from PIL import Image
for n in {list(scenes)!r}:
    Image.open({tmp!r} + "/" + n + ".png").convert("RGB").save({out!r} + "/" + n + ".webp", "WEBP", quality=88)
'''], check=True)
    print('wrote', len(scenes), 'scenes to', os.path.normpath(out))


if __name__ == '__main__':
    import sys
    if '--old-art' not in sys.argv: sys.exit('These are the scenes from before 2026-12-25. The live ones are drawn by redraw/hajj.py (see its README); --old-art writes the old ones over them.')
    if 'umrah' in sys.argv[1:]:
        write(UMRAH_NIGHT, UMRAH_DIR, time='night')
    else:
        write(SCENES, HERE)
