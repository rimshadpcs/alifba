"""The pictures the Hajj and Umrah journeys draw over their scenes, in the flat look of the scenes (hajj_scenes.py).

    python3 hajj_sprites.py      writes svg/*.svg here and the PNGs into both apps (needs node and /usr/bin/python3
                                 with Pillow)

They are bundled in the apps, not uploaded: Android res/drawable-nodpi/hajj_{name}.png and iOS
Assets.xcassets/HajjArt/hajj_{name}.imageset. The apps draw a bundled picture in place of the old drawn placeholder
(SpriteImages on Android, KitchenArt on iOS); a name with no picture keeps its drawing.

Every picture fills its box the way the old drawing did, because the apps fit it into the same box, keeping its shape:
- square things (explore finds, tray pieces, drag targets, tents and stars) are 384 x 384, standing on about 0.95
  when they stand on the ground (the explore step adds its own shadow under them)
- the pillar is 0.34 as wide as it is tall (ThrowLayout.PILLAR_ASPECT)
- the sa'i hill is 0.55 as tall as it is wide (HILL_ASPECT); the walking line meets it at 0.6 down
- the figures and the clothes worn on them are twice as tall as wide, the clothes drawn where they sit on the body,
  so they lie exactly over the figure: feet, waist, body, shoulders, head, in that order

Flat fills, no outlines, no text, shaded on the left. The figures are children (a boy and a girl) and, with the dua family, have
simple faces (two eyes, a smile, rosy cheeks); no hands.
"""
import json
import math
import os
import random
import subprocess
import tempfile

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RENDER = os.path.join(HERE, '../../../games/render_svg.mjs')
SVG_DIR = os.path.join(HERE, 'svg')
ANDROID = '/Users/rimshad/AndroidStudioProjects/Alifba/app/src/main/res/drawable-nodpi'
IOS = '/Users/rimshad/Documents/iosApp/Alifba/Alifba/Assets.xcassets/HajjArt'

# palette (style guide s.2 and the scenes)
SAND, SAND_L, SAND_D, SAND_DD = '#F6E7C1', '#FBF2DC', '#E6D2A2', '#D9B77E'
STONE, STONE_L, STONE_LL, STONE_D, STONE_DD = '#9A958C', '#B5B0A7', '#CDC8BF', '#7E796F', '#6A655C'
COOL, COOL_L, COOL_D = '#A7ADB5', '#C3C8CF', '#8D939B'
WHITE, WHITE_D, WHITE_DD, MARBLE = '#FFFFFF', '#E9EDF1', '#D5DCE3', '#F1F3F5'
WOOD, WOOD_D, WOOD_L, WOOD_LL = '#B07A4A', '#8F5F36', '#C99563', '#DDB284'
NAVY, NAVY_L, NAVY_LL = '#2B3A67', '#4A5A8C', '#6A79A8'
BLUE, BLUE_L, BLUE_D, BLUE_LL = '#4A7FE0', '#7FA6EE', '#3A66B8', '#C4D6F7'
GREEN, GREEN_L, GREEN_LL, GREEN_D = '#4CC45A', '#8FD694', '#CFF3D2', '#38A148'
GOLD, GOLD_D, GOLD_L = '#E8B33A', '#C9962A', '#F4D27A'
SUN, GLOW, CREAM = '#F6C445', '#FFF3C4', '#FFF6DD'
CORAL, CORAL_D, CORAL_L = '#E98A7E', '#D9534F', '#F4B3AA'
SKIN, SKIN_D = '#E3C99A', '#D2B482'
HAIR = '#4A3628'
KAABA = '#1F1F24'


def P(d, fill, extra=''):
    return f'<path d="{d}" fill="{fill}"{extra}/>'


def R(x, y, w, h, r, fill, extra=''):
    return f'<rect x="{x:g}" y="{y:g}" width="{w:g}" height="{h:g}" rx="{r:g}" fill="{fill}"{extra}/>'


def E(cx, cy, rx, ry, fill, extra=''):
    return f'<ellipse cx="{cx:g}" cy="{cy:g}" rx="{rx:g}" ry="{ry:g}" fill="{fill}"{extra}/>'


def C(cx, cy, r, fill, extra=''):
    return E(cx, cy, r, r, fill, extra)


def op(a):
    return f' opacity="{a}"'


def smooth_closed(pts):
    """A smooth closed path through the midpoints of pts"""
    n = len(pts)
    mid = [((pts[i][0] + pts[(i + 1) % n][0]) / 2, (pts[i][1] + pts[(i + 1) % n][1]) / 2) for i in range(n)]
    d = f'M{mid[-1][0]:.1f} {mid[-1][1]:.1f} '
    for i in range(n):
        d += f'Q{pts[i][0]:.1f} {pts[i][1]:.1f} {mid[i][0]:.1f} {mid[i][1]:.1f} '
    return d + 'Z'


_clip = [0]


def clipped(path_d, fill, inside):
    """path_d filled with fill, with the shapes in inside drawn only where the path is"""
    _clip[0] += 1
    cid = f'c{_clip[0]}'
    return (f'<defs><clipPath id="{cid}"><path d="{path_d}"/></clipPath></defs>' + P(path_d, fill)
            + f'<g clip-path="url(#{cid})">' + ''.join(inside) + '</g>')


def boulder_path(cx, base, w, h, seed, n=9):
    """A lumpy rounded rock standing flat on base"""
    rnd = random.Random(seed)
    pts = [(cx + w / 2, base), (cx - w / 2, base)]
    for i in range(n + 1):
        a = math.pi * (1 - i / n)
        k = 0.88 + 0.16 * rnd.random()
        x = cx + math.cos(a) * w / 2 * (0.96 + 0.06 * rnd.random())
        y = base - (math.sin(a) ** 0.55) * h * k
        pts.append((x, y))
    # pts: right base, left base, then the top from left to right; reorder to a loop
    loop = [pts[1]] + pts[2:] + [pts[0]]
    return smooth_closed(loop)


def boulder(cx, base, w, h, seed, col=STONE, dark=STONE_D, light=STONE_L):
    d = boulder_path(cx, base, w, h, seed)
    return clipped(d, col, [
        E(cx - w * 0.42, base, w * 0.36, h * 1.15, dark),
        E(cx + w * 0.1, base - h * 0.78, w * 0.24, h * 0.2, light),
    ])


def star_path(cx, cy, r_out, r_in, turn=-90):
    pts = []
    for i in range(10):
        a = math.radians(turn + i * 36)
        r = r_out if i % 2 == 0 else r_in
        pts.append(f'{cx + r * math.cos(a):.1f} {cy + r * math.sin(a):.1f}')
    return 'M' + ' L'.join(pts) + ' Z'


def arch(x0, x1, top, bottom):
    """An arched opening from x0 to x1, its round top at top, down to bottom"""
    r = (x1 - x0) / 2
    return f'M{x0:g} {bottom:g} L{x0:g} {top + r:g} Q{x0:g} {top:g} {x0 + r:g} {top:g} Q{x1:g} {top:g} {x1:g} {top + r:g} L{x1:g} {bottom:g} Z'


def dome(x0, x1, base, top):
    cx = (x0 + x1) / 2
    return f'M{x0:g} {base:g} Q{x0:g} {top:g} {cx:g} {top:g} Q{x1:g} {top:g} {x1:g} {base:g} Z'


# ------------------------------------------------------------------------------------------------- the pictures
# Each returns (viewBox width, viewBox height, svg body). Square ones are 100 x 100.

def miqat_marker():
    return 100, 100, ''.join([
        E(30, 95, 10, 3.5, STONE), E(70, 95, 10, 3.5, STONE), E(50, 96.5, 6, 2.2, STONE_L),
        R(31, 40, 7, 55, 2.5, WOOD_D), R(63, 40, 7, 55, 2.5, WOOD_D), R(33.5, 40, 2, 55, 1, WOOD), R(65.5, 40, 2, 55, 1, WOOD),
        R(12, 13, 76, 39, 8, BLUE_D), R(12, 9, 76, 39, 8, BLUE), R(16, 13, 68, 31, 5.5, WHITE), R(18.5, 15.5, 63, 26, 4, BLUE),
        # a small masjid sign: a dome, a minaret and a door, no words
        P(dome(39, 59, 35, 22), WHITE), R(49.2, 17.5, 1.6, 5, 0.8, WHITE), R(36, 34, 28, 5.5, 1.2, WHITE),
        P(arch(47.4, 52.6, 34.6, 39.5), BLUE), R(65, 22, 4, 17.5, 1, WHITE), P('M64.5 22.5 L67 18 L69.5 22.5 Z', WHITE),
    ])


def wash_area():
    taps = ''
    for x in (27, 50, 73):
        taps += (R(x - 1.1, 41, 2.2, 26, 1.1, BLUE_L, op(0.9)) + E(x, 68.5, 5, 1.4, BLUE_LL)
                 + R(x - 3, 31, 6, 5, 2, COOL_L) + R(x - 1.2, 35, 2.4, 6.5, 1.2, COOL) + R(x - 4.5, 29, 9, 2.6, 1.3, COOL_D))
    return 100, 100, ''.join([
        R(10, 84, 80, 10, 2, WHITE_DD), R(14, 92, 72, 3, 1.5, COOL_D, op(0.35)),
        R(8, 24, 84, 48, 4, WHITE), R(8, 24, 11, 48, 4, WHITE_D), R(8, 40, 84, 1.2, 0, WHITE_D), R(8, 55, 84, 1.2, 0, WHITE_D),
        R(30, 24, 1.2, 46, 0, WHITE_D), R(61, 24, 1.2, 46, 0, WHITE_D),
        R(5, 20, 90, 7, 3.5, WHITE_DD), taps,
        R(4, 66, 92, 19, 5, BLUE), R(8, 66.5, 84, 6, 3, BLUE_L), R(4, 77, 92, 8, 4, BLUE_D), R(4, 66, 9, 19, 5, BLUE_D, op(0.6)),
    ])


def masjid_small():
    return 100, 100, ''.join([
        R(79, 24, 9.5, 70, 2, WHITE), R(79, 24, 3.2, 70, 1.6, WHITE_D), R(77, 40, 13.5, 3.6, 1.8, WHITE_DD),
        R(77, 64, 13.5, 3.6, 1.8, WHITE_DD), P('M78 24.5 L83.75 9 L89.5 24.5 Z', GREEN), P('M78 24.5 L83.75 9 L83.75 24.5 Z', GREEN_D),
        C(83.75, 8, 1.8, GOLD),
        P(dome(24, 64, 50, 26), GREEN), P('M24 50 Q24 26 44 26 Q33 31 33 50 Z', GREEN_D), E(53, 35, 3, 5.5, GREEN_L, op(0.8)),
        R(43.2, 19, 1.6, 8, 0.8, GOLD), C(44, 18.5, 2, GOLD),
        R(22, 47, 44, 5, 2, WHITE_DD), R(14, 51, 60, 43, 3, WHITE), R(14, 51, 8, 43, 3, WHITE_D), R(12, 50, 64, 4.5, 2, WHITE_DD),
        P(arch(38, 50, 69, 94), NAVY), P(arch(20.5, 29.5, 62, 75), BLUE_L), P(arch(58.5, 67.5, 62, 75), BLUE_L),
        R(33, 92, 22, 3, 1.2, WHITE_DD),
    ])


def water_jug():
    return 100, 100, ''.join([
        '<path d="M66 40 Q88 40 83 61 Q80 71 68 71" fill="none" stroke="#3A66B8" stroke-width="7" stroke-linecap="round"/>',
        P('M16 12 Q28 18 39 22 L40 29 Q27 25 13 15 Z', BLUE_D),
        P('M31 36 Q18 52 24 76 Q29 91 50 91 Q71 91 76 76 Q82 52 69 36 Z', BLUE),
        P('M31 36 Q18 52 24 76 Q29 91 44 91 Q33 80 33 62 Q33 46 39 36 Z', BLUE_D),
        R(37, 18, 26, 20, 4, BLUE), R(37, 18, 7, 20, 3, BLUE_D), R(33, 13, 34, 7.5, 3.75, BLUE_D),
        E(60, 53, 4.5, 10, BLUE_L, op(0.85)), E(62, 67, 2, 3, WHITE, op(0.6)),
    ])


def nail_clippers():
    return 100, 100, ''.join([
        P('M8 61 Q8 55 16 55 L84 51 Q93 51 93 57 Q93 63 84 63 L16 67 Q8 67 8 61 Z', '#C3C9D1'),
        P('M8 61 Q8 55 16 55 L40 53.6 L40 65.8 L16 67 Q8 67 8 61 Z', COOL),
        R(30, 58, 42, 2, 1, WHITE, op(0.7)),
        P('M19 51 L88 30 Q95 29 95 35 Q95 38 91 39.5 L23 59 Z', '#9AA1AC'),
        P('M26 51.5 L86 33.5 L87 35.8 L27 53.6 Z', WHITE_DD),
        R(84, 50, 10, 14, 4, '#7E8690'), C(21, 57, 5, NAVY), C(21, 57, 2.2, NAVY_L),
    ])


def izar():
    # the lower cloth: a long white wrap, folded, its rolled top edge showing where it tucks at the waist
    return 100, 100, ''.join([
        E(50, 88, 40, 4, KAABA, op(0.08)),
        R(8, 50, 84, 34, 9, WHITE_DD), R(8, 38, 84, 38, 9, WHITE_D), R(8, 26, 84, 42, 9, WHITE), R(8, 26, 12, 42, 9, '#F2F4F7'),
        R(8, 52, 84, 2, 1, WHITE_D), R(8, 22, 84, 12, 6, WHITE_D), R(8, 22, 84, 7, 3.5, WHITE),
        R(20, 24.5, 18, 2, 1, WHITE_DD), R(56, 24.5, 22, 2, 1, WHITE_DD),
    ])


def rida():
    # the upper cloth: folded square, one corner turned back
    return 100, 100, ''.join([
        E(50, 86, 36, 4, KAABA, op(0.08)),
        R(12, 26, 76, 56, 10, WHITE_DD), R(12, 20, 76, 56, 10, WHITE), R(12, 20, 11, 56, 10, '#F2F4F7'),
        R(12, 46, 76, 2, 1, WHITE_D), P('M60 20 L78 20 Q88 20 88 30 L88 46 Z', WHITE_DD), P('M60 20 L88 46 L72 44 Z', WHITE_D),
    ])


def sole(cx, flip=1):
    return (f'M{cx} 8 Q{cx + 14} 8 {cx + 14} 30 L{cx + 13} 72 Q{cx + 12} 93 {cx} 93 '
            f'Q{cx - 12} 93 {cx - 13} 72 L{cx - 14} 30 Q{cx - 14} 8 {cx} 8 Z')


def ihram_sandals():
    out = []
    for cx in (29, 71):
        out += [P(sole(cx), WOOD_D), P(sole(cx).replace(' 8 ', ' 11 ', 1), WOOD),
                E(cx, 52, 9, 34, WOOD_L, op(0.55)),
                R(cx - 14, 34, 28, 9, 4.5, WOOD_D), R(cx - 14, 34, 28, 3, 1.5, '#7A4E2B'),
                R(cx - 1.6, 16, 3.2, 20, 1.6, WOOD_D), C(cx, 16, 2.8, WOOD_D)]
    return 100, 100, ''.join(out)


DRESS = '#5A86D8'
DRESS_D = '#4369B9'
DRESS_L = '#8FB0EC'


def long_dress():
    body = 'M38 9 L62 9 Q66 17 71 22 L91 54 L81 61 L72 47 L85 93 L15 93 L28 47 L19 61 L9 54 L29 22 Q34 17 38 9 Z'
    return 100, 100, ''.join([
        clipped(body, DRESS, [P('M0 0 L40 0 L36 47 L30 100 L0 100 Z', DRESS_D), R(0, 84, 100, 10, 0, DRESS_D)]),
        P('M42 9 Q50 19 58 9 Z', DRESS_L), R(38, 40, 24, 3, 1.5, DRESS_L, op(0.7)),
    ])


def headscarf():
    return 100, 100, ''.join([
        P('M7 24 Q50 17 93 24 L55 87 Q50 94 45 87 Z', NAVY),
        P('M7 24 Q50 17 50 30 L45 87 Z', '#24315A'),
        P('M7 24 Q50 17 93 24 Q79 37 50 41 Q21 37 7 24 Z', NAVY_L),
        R(30, 28, 40, 1.8, 0.9, NAVY_LL, op(0.6)),
    ])


def simple_shoes():
    out = []
    for cx in (29, 71):
        shoe = f'M{cx} 8 Q{cx + 15} 8 {cx + 15} 34 L{cx + 15} 70 Q{cx + 15} 93 {cx} 93 Q{cx - 15} 93 {cx - 15} 70 L{cx - 15} 34 Q{cx - 15} 8 {cx} 8 Z'
        out += [clipped(shoe, NAVY, [E(cx - 15, 50, 7, 60, '#24315A')]), E(cx, 63, 9.5, 21, NAVY_L), E(cx, 66, 7.5, 17, NAVY_LL),
                E(cx - 4, 20, 3, 6, '#3E4E82')]
    return 100, 100, ''.join(out)


def black_stone():
    frame = 'M50 5 Q87 7 89 50 Q87 93 50 95 Q13 93 11 50 Q13 7 50 5 Z'
    return 100, 100, ''.join([
        clipped(frame, WHITE_DD, [E(10, 50, 22, 50, COOL_L), E(62, 22, 14, 6, WHITE, op(0.8))]),
        E(50, 51, 31, 35, COOL), E(50, 51, 26, 30, '#2A2A30'),
        E(43, 44, 8, 7, '#3B3B45'), E(58, 49, 7, 9, '#34343D'), E(45, 60, 9, 7, '#3B3B45'), E(58, 64, 6, 5, '#454552'),
        E(40, 41, 3, 1.8, '#5A5A68'), E(56, 45, 2, 1.4, '#5A5A68'),
        C(50, 13, 2, COOL), C(50, 89, 2, COOL), C(17, 51, 2, COOL), C(83, 51, 2, COOL),
    ])


def maqam_ibrahim():
    return 100, 100, ''.join([
        R(19, 87, 62, 7, 3, WHITE_DD), R(24, 77, 52, 13, 3, MARBLE), R(24, 77, 8, 13, 3, WHITE_D),
        R(29, 45, 42, 34, 2, GOLD), R(29, 45, 6, 34, 2, GOLD_D),
        R(35, 50, 30, 25, 3, '#FFF6D8'), R(39, 62, 22, 12, 3, STONE_L), E(45, 67, 2.6, 4, STONE_D), E(55, 67, 2.6, 4, STONE_D),
        R(49.3, 50, 1.4, 25, 0.7, GOLD_D), R(35, 57.5, 30, 1.2, 0, GOLD_D, op(0.7)),
        R(40, 52, 4, 9, 2, WHITE, op(0.7)),
        P(dome(28, 72, 47, 20), GOLD), P('M28 47 Q28 20 50 20 Q38 26 37 47 Z', GOLD_D), E(57, 30, 3, 6, GOLD_L, op(0.8)),
        R(26, 44, 48, 4, 2, GOLD_D), R(49, 9, 2, 12, 1, GOLD), C(50, 8.5, 2.8, GOLD_L),
    ])


def hijr_ismail():
    return 100, 100, ''.join([
        E(50, 82, 34, 7, MARBLE),
        P('M7 82 Q7 25 50 23 Q93 25 93 82 L80 82 Q80 39 50 37 Q20 39 20 82 Z', WHITE),
        P('M7 82 Q7 25 50 23 Q24 28 20 82 Z', WHITE_D),
        P('M20 82 Q20 39 50 37 Q80 39 80 82 L76 82 Q76 43 50 41 Q24 43 24 82 Z', WHITE_DD),
        R(5, 78, 17, 9, 2.5, WHITE_DD), R(78, 78, 17, 9, 2.5, WHITE_DD),
        P('M10 40 Q30 26 50 25.5 Q70 26 90 40 L89 42 Q70 29 50 28.5 Q30 29 11 42 Z', MARBLE, op(0.8)),
    ])


def ledge(y=86):
    return R(4, y, 92, 10, 3.5, MARBLE) + R(4, y, 92, 3, 1.5, WHITE) + R(4, y + 6, 92, 4, 2, WHITE_DD)


def hill_safa():
    return 100, 100, ''.join([
        boulder(22, 88, 36, 34, 11), boulder(78, 88, 34, 28, 12), boulder(50, 88, 68, 70, 13), ledge(),
    ])


def hill_marwah():
    return 100, 100, ''.join([
        boulder(76, 88, 42, 42, 21), boulder(44, 88, 64, 58, 22), boulder(18, 88, 28, 22, 23), ledge(),
    ])


def green_lights():
    return 100, 100, ''.join([
        R(12, 92, 76, 4, 2, WHITE_DD),
        R(15, 22, 8, 72, 2, WHITE), R(15, 22, 3, 72, 1.5, WHITE_D), R(77, 22, 8, 72, 2, WHITE), R(77, 22, 3, 72, 1.5, WHITE_D),
        E(50, 30, 46, 13, GREEN_LL, op(0.9)), E(50, 30, 38, 7, GREEN_L, op(0.8)),
        R(8, 12, 84, 12, 3, WHITE), R(8, 12, 84, 4, 2, WHITE_D), R(14, 24, 72, 6, 3, GREEN), R(18, 25.2, 64, 2, 1, GREEN_LL),
        C(19, 46, 6.5, GREEN_LL), C(19, 46, 4, GREEN), C(81, 46, 6.5, GREEN_LL), C(81, 46, 4, GREEN),
    ])


def sai_hill():
    # the hill at each end of the sa'i walk: 100 wide, 55 tall, the walk meets it 0.6 down
    return 100, 55, ''.join([
        boulder(16, 55, 34, 26, 31), boulder(84, 55, 32, 24, 32), boulder(50, 55, 80, 52, 33),
        R(26, 50, 48, 5, 2, MARBLE, op(0.9)),
    ])


def zamzam_well():
    joints = ''
    for row, y in enumerate((60, 72, 84)):
        for i in range(5):
            x = 18 + i * 16 + (8 if row % 2 else 0)
            if x < 86:
                joints += R(x, y, 1.6, 11, 0.8, STONE_D, op(0.7))
    return 100, 100, ''.join([
        R(13, 14, 7, 50, 2.5, WOOD_D), R(80, 14, 7, 50, 2.5, WOOD_D), R(15, 14, 2.2, 50, 1, WOOD), R(82, 14, 2.2, 50, 1, WOOD),
        R(9, 9, 82, 8, 4, WOOD), R(9, 13, 82, 4, 2, WOOD_D),
        C(50, 18, 5.5, WOOD_D), C(50, 18, 2.2, WOOD_LL), R(49.4, 18, 1.2, 21, 0.6, '#D9C08A'),
        R(10, 57, 80, 37, 7, STONE), R(10, 57, 15, 37, 7, STONE_D), R(10, 70.5, 80, 1.5, 0, STONE_D), R(10, 82.5, 80, 1.5, 0, STONE_D),
        joints,
        E(50, 57, 43, 10, STONE_L), E(50, 55.5, 36, 6, STONE_LL, op(0.6)), E(50, 57.5, 34, 6.5, '#4E4A45'),
        P('M43 38.5 L57 38.5 L55 50 L45 50 Z', WOOD), P('M43 38.5 L47 38.5 L47 50 L45 50 Z', WOOD_D), R(42, 37, 16, 3, 1.5, WOOD_D),
    ])


def tent_shape(cx, base, s, door=NAVY, glow=False, shut=False):
    """A white Mina tent: walls, a peaked roof with a scalloped edge, a pole tip and a door; base is its foot"""
    def X(x):
        return cx + (x - 50) * s

    def Y(y):
        return base + (y - 92) * s

    scallop = f'M{X(10):.1f} {Y(54):.1f} '
    for i in range(8):
        x0 = 10 + i * 10
        scallop += f'Q{X(x0 + 5):.1f} {Y(61):.1f} {X(x0 + 10):.1f} {Y(54):.1f} '
    scallop += 'Z'
    out = [
        R(X(49), Y(4), 2 * s, 12 * s, 1 * s, WOOD_D), C(X(50), Y(4), 2.2 * s, WOOD),
        R(X(15), Y(52), 70 * s, 40 * s, 2 * s, WHITE), R(X(15), Y(52), 12 * s, 40 * s, 2 * s, WHITE_D),
        P(f'M{X(6):.1f} {Y(55):.1f} L{X(50):.1f} {Y(14):.1f} L{X(94):.1f} {Y(55):.1f} Z', WHITE),
        P(f'M{X(6):.1f} {Y(55):.1f} L{X(50):.1f} {Y(14):.1f} L{X(36):.1f} {Y(55):.1f} Z', WHITE_D),
        P(scallop, WHITE_DD),
    ]
    if not shut:
        out.append(P(arch(X(41), X(59), Y(66), Y(92)), door))
    if glow:
        out += [P(arch(X(44), X(56), Y(71), Y(92)), GLOW), E(X(50), Y(84), 3 * s, 4 * s, WHITE, op(0.9))]
    if not shut:
        out += [P(f'M{X(41):.1f} {Y(92):.1f} L{X(41):.1f} {Y(75):.1f} L{X(46):.1f} {Y(92):.1f} Z', WHITE_D),
                P(f'M{X(59):.1f} {Y(92):.1f} L{X(59):.1f} {Y(75):.1f} L{X(54):.1f} {Y(92):.1f} Z', WHITE_D)]
    out.append(R(X(11), Y(90), 78 * s, 4 * s, 2 * s, WHITE_DD))
    return ''.join(out)


def tent():
    return 100, 100, tent_shape(50, 93, 1)


def tent_lit():
    return 100, 100, E(50, 95, 18, 3.5, SUN, op(0.45)) + tent_shape(50, 93, 1, door=SUN, glow=True)


def tent_folded():
    return 100, 100, ''.join([
        E(50, 89, 40, 4, KAABA, op(0.08)),
        R(4, 64, 92, 6, 3, WOOD), R(4, 64, 92, 2, 1, WOOD_L),
        R(14, 60, 70, 28, 14, WHITE), R(14, 74, 70, 14, 10, WHITE_D), R(14, 60, 70, 6, 3, '#F7F9FB'),
        E(82, 74, 7, 14, WHITE_DD), E(82, 74, 3.5, 7, WHITE_D), E(82, 74, 1.4, 3, WHITE_DD),
        R(31, 58.5, 5, 31, 2.5, WOOD_D), R(60, 58.5, 5, 31, 2.5, WOOD_D),
    ])


def tents():
    return 100, 100, tent_shape(25, 72, 0.5, shut=True) + tent_shape(75, 72, 0.5, shut=True) + tent_shape(50, 95, 0.66)


def prayer_mats():
    out = []
    for x, col, light, dark in ((6, '#3E9C8F', '#6FC2B5', '#2F7E73'), (38, BLUE, BLUE_L, BLUE_D), (70, '#C0604F', '#E39484', '#9E4A3C')):
        out += [R(x, 20, 24, 68, 3, col), R(x + 2.5, 23, 19, 62, 2, dark), R(x + 4, 25, 16, 58, 1.5, col),
                P(arch(x + 6.5, x + 17.5, 30, 52), light), R(x + 6.5, 58, 11, 2, 1, light), R(x + 6.5, 64, 11, 2, 1, light)]
        for i in range(6):
            out.append(R(x + 1.5 + i * 4, 87, 1.6, 5, 0.8, dark))
    return 100, 100, ''.join(out)


def rest_place():
    return 100, 100, ''.join([
        E(50, 85, 44, 4, KAABA, op(0.08)),
        R(5, 70, 90, 12, 5, WOOD), R(5, 56, 90, 22, 6, WOOD_LL), R(5, 62, 90, 2, 0, WOOD_L), R(5, 70, 90, 2, 0, WOOD_L),
        R(11, 46, 24, 17, 8, WHITE), R(11, 46, 7, 17, 6, WHITE_D),
        P('M40 52 L90 52 Q95 52 95 57 L95 76 Q95 78 93 78 L40 78 Z', BLUE), R(40, 50, 12, 28, 5, BLUE_L), R(40, 50, 4, 28, 2, BLUE_LL, op(0.6)),
    ])


def jabal_rahmah():
    steps = ''.join(R(44 + (i % 2) * 6, 82 - i * 7.5, 7, 2.6, 1.2, SAND_L, op(0.9)) for i in range(6))
    return 100, 100, ''.join([
        boulder(20, 96, 38, 30, 41), boulder(82, 96, 34, 26, 42), boulder(50, 96, 80, 58, 43), steps,
        R(45.5, 8, 9, 32, 2, WHITE), R(45.5, 8, 3.2, 32, 1.5, WHITE_D), P('M45.5 8.5 L50 2 L54.5 8.5 Z', WHITE),
        R(41, 38, 18, 5.5, 2.5, WHITE_DD),
    ])


def masjid_namirah():
    wall = '#FBF6EA'
    wall_d = '#EFE6D2'
    out = []
    for x in (8, 84):
        out += [R(x, 14, 8, 80, 2, wall), R(x, 14, 2.8, 80, 1.4, wall_d), R(x - 1.5, 34, 11, 3.2, 1.6, wall_d),
                R(x - 1.5, 56, 11, 3.2, 1.6, wall_d), P(f'M{x - 0.5} 14.5 L{x + 4} 4 L{x + 8.5} 14.5 Z', SAND_DD), C(x + 4, 3.5, 1.4, GOLD)]
    for x0, x1, top in ((21, 39, 38), (61, 79, 38), (36, 64, 30)):
        cx = (x0 + x1) / 2
        out += [P(dome(x0, x1, 53, top), SAND_DD), P(f'M{x0} 53 Q{x0} {top} {cx} {top} Q{x0 + (x1 - x0) * 0.25} {top + 5} {x0 + (x1 - x0) * 0.3} 53 Z', '#C7A266'),
                R(cx - 0.6, top - 5, 1.2, 5, 0.6, GOLD)]
    out += [R(16, 52, 68, 42, 2, wall), R(16, 52, 9, 42, 2, wall_d), R(14, 50, 72, 4.5, 2, wall_d)]
    for x in (22, 34, 46, 58, 70):
        out.append(P(arch(x, x + 8, 64, 94 if x == 46 else 82), NAVY if x == 46 else '#D8C9A6'))
    return 100, 100, ''.join(out)


def sermon_scroll():
    lines = ''.join(R(24, 32 + i * 9, 52 if i < 4 else 34, 3, 1.5, WOOD_L) for i in range(5))
    return 100, 100, ''.join([
        R(15, 18, 70, 66, 3, CREAM), R(15, 18, 9, 66, 3, '#F3E6C2'), lines,
        R(8, 12, 84, 11, 5.5, SAND_DD), R(8, 12, 84, 4, 2, '#E8CC98'), R(5, 14, 6, 7, 3, WOOD_D), R(89, 14, 6, 7, 3, WOOD_D),
        R(8, 80, 84, 11, 5.5, SAND_DD), R(8, 80, 84, 4, 2, '#E8CC98'), R(5, 82, 6, 7, 3, WOOD_D), R(89, 82, 6, 7, 3, WOOD_D),
    ])


def bubble(*icon):
    return 100, 100, ''.join([C(50, 50, 48, WHITE, op(0.45)), C(50, 50, 43, WHITE), P('M18 34 Q24 18 40 12 Q26 22 22 36 Z', WHITE_D),
                              *icon, P(star_path(80, 20, 6, 2.4), SUN)])


def dua_family():
    def person(cx, top, s, col, scarf=False):
        out = [R(cx - 9 * s, top + 15 * s, 18 * s, 26 * s, 8 * s, col)]
        if scarf:
            out += [C(cx, top + 8 * s, 9.5 * s, col), E(cx, top + 9 * s, 5.5 * s, 6 * s, SKIN), face(cx, top + 8.6 * s, 0.62 * s)]
        else:
            out += [C(cx, top + 8 * s, 7.5 * s, SKIN), P(f'M{cx - 7.5 * s} {top + 7 * s} Q{cx - 7.5 * s} {top} {cx} {top} Q{cx + 7.5 * s} {top} {cx + 7.5 * s} {top + 7 * s} Z', HAIR),
                    face(cx, top + 8.6 * s, 0.62 * s)]
        return ''.join(out)
    return bubble(person(30, 32, 1, BLUE), person(70, 31, 1, NAVY, scarf=True), person(50, 45, 0.72, GOLD))


def dua_heart():
    heart = 'M50 79 C20 59 17 37 33 30 C42 26 48 31 50 37 C52 31 58 26 67 30 C83 37 80 59 50 79 Z'
    return bubble(clipped(heart, CORAL, [P('M0 0 L50 0 L50 100 L0 100 Z', CORAL_D, op(0.35))]), E(37, 39, 4, 5.5, WHITE, op(0.7)))


def dua_door():
    return bubble(
        P(arch(28, 72, 20, 80), GOLD), P(arch(33, 67, 25, 80), GREEN_LL),
        P(star_path(50, 44, 5, 2), WHITE), E(50, 70, 14, 6, GREEN_L, op(0.7)),
        P('M33 37 L45 43 L45 84 L33 80 Z', GOLD_D), C(42, 62, 1.6, GOLD_L), R(24, 78, 52, 5, 2.5, GOLD_D),
    )


def dua_book():
    return bubble(
        P('M13 30 L50 38 L87 30 L87 75 L50 82 L13 75 Z', BLUE), P('M13 30 L50 38 L50 82 L13 75 Z', BLUE_D),
        P('M18 29 L50 35.5 L50 76 L18 70 Z', CREAM), P('M82 29 L50 35.5 L50 76 L82 70 Z', '#FFFBEE'),
        *[R(23, 43 + i * 7, 21, 2.2, 1.1, WHITE_DD) for i in range(3)], *[R(56, 43 + i * 7, 21, 2.2, 1.1, WHITE_DD) for i in range(3)],
        R(49.2, 35, 1.6, 41, 0.8, WOOD_LL),
    )


def star():
    d = star_path(50, 53, 44, 19)
    return 100, 100, ''.join([
        f'<path d="{d}" fill="{SUN}" stroke="{SUN}" stroke-width="7" stroke-linejoin="round"/>',
        f'<g clip-path="url(#half)"><path d="{d}" fill="{GOLD}" stroke="{GOLD}" stroke-width="7" stroke-linejoin="round"/></g>',
        '<defs><clipPath id="half"><rect x="50" y="0" width="50" height="100"/></clipPath></defs>',
        E(41, 42, 4, 6, WHITE, op(0.7)),
    ])


def star_dim():
    d = star_path(50, 53, 26, 11)
    return 100, 100, f'<path d="{d}" fill="#8C9AC4" stroke="#8C9AC4" stroke-width="5" stroke-linejoin="round"/>'


def pebble():
    d = smooth_closed([(12, 52), (20, 22), (50, 12), (82, 18), (92, 48), (84, 80), (52, 90), (18, 82)])
    return 100, 100, clipped(d, '#8B7B6B', [E(10, 72, 34, 40, '#776858'), E(46, 32, 20, 11, '#A99A8A'), E(70, 30, 6, 4, '#BDB0A2')])


def rock():
    d = 'M6 86 L10 52 L26 26 L48 12 L70 18 L88 38 L95 66 L90 88 Z'
    return 100, 100, clipped(d, '#8D8780', [
        P('M6 86 L10 52 L26 26 L36 50 L28 88 Z', '#6F6A63'), P('M48 12 L70 18 L62 44 L40 40 Z', '#A9A39A'),
        P('M70 18 L88 38 L74 54 L62 44 Z', '#9B958C'), P('M36 50 L62 44 L74 54 L66 88 L28 88 Z', '#7D7770'),
    ])


def pouch():
    body = 'M30 38 Q8 52 12 74 Q16 94 50 94 Q84 94 88 74 Q92 52 70 38 Z'
    return 100, 100, ''.join([
        clipped(body, WOOD_L, [E(14, 74, 22, 34, WOOD), R(0, 84, 100, 20, 0, WOOD, op(0.5))]),
        P('M30 38 Q34 22 26 10 L40 14 L50 8 L60 14 L74 10 Q66 22 70 38 Z', WOOD_L), P('M30 38 Q34 22 26 10 L40 14 L38 38 Z', WOOD),
        R(28, 32, 44, 8, 4, WOOD_D), R(28, 32, 44, 3, 1.5, '#7A4E2B'),
        E(58, 46, 7, 4, WOOD_D), E(58, 46, 3, 1.6, WOOD_L), R(60, 46, 3, 16, 1.5, WOOD_D), R(55, 46, 3, 13, 1.5, WOOD_D),
        R(40, 50, 2, 26, 1, WOOD, op(0.6)), R(62, 66, 2, 18, 1, WOOD, op(0.6)),
    ])


def pillar():
    # 34 wide, 100 tall: a stone pillar standing in its low basin
    return 34, 100, ''.join([
        R(7, 5, 20, 80, 4, COOL), R(7, 5, 7, 80, 3.5, COOL_D),
        *[R(7, y, 20, 1.3, 0, '#969CA4') for y in (24, 44, 64)], R(21, 8, 2.4, 72, 1.2, COOL_L, op(0.8)),
        R(4.5, 2, 25, 7, 3.5, COOL_L), R(4.5, 2, 8, 7, 3.5, COOL),
        R(0.5, 80, 33, 6, 3, COOL_L), R(2, 84, 30, 15, 3, COOL_D), R(2, 84, 8, 15, 3, '#7B818A'),
    ])


def meat_portion():
    d = 'M12 54 Q10 30 34 24 Q56 18 70 34 Q78 44 74 60 Q70 80 44 82 Q16 82 12 54 Z'
    return 100, 100, ''.join([
        R(66, 44, 22, 11, 5, CREAM), C(88, 43, 7, CREAM), C(88, 57, 7, CREAM), C(86, 45, 2.4, WHITE),
        clipped(d, CORAL_D, [E(10, 70, 26, 34, '#B8423E'), E(42, 44, 18, 12, CORAL), E(36, 64, 9, 3, CORAL_L, op(0.8)), E(54, 34, 6, 2.4, CORAL_L, op(0.8))]),
    ])


def basket(*emblem):
    body = 'M8 34 L92 34 L80 92 L20 92 Z'
    weave = ''.join(R(0, y, 100, 4, 0, WOOD_D, op(0.55)) for y in (46, 58, 70, 82))
    weave += ''.join(R(x, 36, 3, 56, 0, WOOD_LL, op(0.35)) for x in (24, 38, 52, 66))
    return 100, 100, ''.join([
        '<path d="M22 34 Q22 4 50 4 Q78 4 78 34" fill="none" stroke="#8F5F36" stroke-width="5.5"/>',
        clipped(body, WOOD, [weave, P('M0 0 L26 0 L26 100 L0 100 Z', WOOD_D, op(0.5))]),
        R(4, 28, 92, 11, 5.5, WOOD_D), R(4, 28, 92, 4, 2, WOOD),
        C(50, 63, 17, CREAM), *emblem,
    ])


def basket_house():
    return basket(P('M37 63 L50 51 L63 63 Z', BLUE), R(40, 62, 20, 13, 1.5, BLUE_L), R(47, 66, 6, 9, 1.5, BLUE_D))


def basket_heart():
    return basket(P('M50 75 C36 67 34 56 41 53 C45 51.5 49 54 50 57 C51 54 55 51.5 59 53 C66 56 64 67 50 75 Z', CORAL))


def basket_hands():
    # two cupped palms together, no fingers: the giving sign
    return basket(E(43.5, 66, 6.5, 11, SKIN, ' transform="rotate(-38 43.5 66)"'), E(56.5, 66, 6.5, 11, SKIN_D, ' transform="rotate(38 56.5 66)"'),
                  C(50, 55, 3.6, GOLD))


def scissors():
    ring = lambda cx, cy: (f'<path fill-rule="evenodd" fill="{BLUE}" d="M{cx - 12} {cy} a12 13 0 1 0 24 0 a12 13 0 1 0 -24 0 Z '
                           f'M{cx - 6.5} {cy} a6.5 7.5 0 1 0 13 0 a6.5 7.5 0 1 0 -13 0 Z"/>')
    return 100, 100, ''.join([
        P('M45 54 L21 6 Q27 3 31 7 L57 48 Z', WHITE_DD), P('M45 54 L21 6 Q24 4.5 26 5.5 L49 50 Z', COOL),
        P('M55 54 L79 6 Q73 3 69 7 L43 48 Z', '#C3C9D1'), P('M55 54 L79 6 Q76 4.5 74 5.5 L51 50 Z', COOL_D),
        ring(32, 72), ring(68, 72), R(38, 54, 6, 10, 3, BLUE_D), R(56, 54, 6, 10, 3, BLUE_D),
        C(50, 48, 5, NAVY), C(50, 48, 2, NAVY_L),
    ])


# ---- figures: 50 wide, 100 tall

EYE, MOUTH, CHEEK = '#3A2A20', '#9A5546', '#EC9F8C'


def face(cx, cy, s=1.0, beard=False):
    """A simple friendly face centred on (cx, cy): two eyes, a smile, rosy cheeks (and a beard, unused: the figures are children).
    Drawn the same on the figure and on the headscarf worn over it, so the face doesn't change when the scarf goes on."""
    out = [E(cx - 3.6 * s, cy + 2.6 * s, 1.8 * s, 1.1 * s, CHEEK, op(0.7)), E(cx + 3.6 * s, cy + 2.6 * s, 1.8 * s, 1.1 * s, CHEEK, op(0.7)),
           E(cx - 3.2 * s, cy, 1.05 * s, 1.35 * s, EYE), E(cx + 3.2 * s, cy, 1.05 * s, 1.35 * s, EYE),
           C(cx - 2.85 * s, cy - 0.45 * s, 0.38 * s, WHITE), C(cx + 3.55 * s, cy - 0.45 * s, 0.38 * s, WHITE),
           P(f'M{cx - 2.6 * s:.2f} {cy + 3.4 * s:.2f} Q{cx:.2f} {cy + 6.4 * s:.2f} {cx + 2.6 * s:.2f} {cy + 3.4 * s:.2f} '
             f'Q{cx:.2f} {cy + 4.9 * s:.2f} {cx - 2.6 * s:.2f} {cy + 3.4 * s:.2f} Z', MOUTH)]
    if beard:
        out.append(P(f'M{cx - 10 * s:.2f} {cy - 0.5 * s:.2f} Q{cx - 9.5 * s:.2f} {cy + 10.4 * s:.2f} {cx:.2f} {cy + 10.4 * s:.2f} '
                     f'Q{cx + 9.5 * s:.2f} {cy + 10.4 * s:.2f} {cx + 10 * s:.2f} {cy - 0.5 * s:.2f} '
                     f'Q{cx + 8 * s:.2f} {cy + 7.6 * s:.2f} {cx:.2f} {cy + 7.6 * s:.2f} Q{cx - 8 * s:.2f} {cy + 7.6 * s:.2f} {cx - 10 * s:.2f} {cy - 0.5 * s:.2f} Z', HAIR))
    return ''.join(out)


# A child's shape: a big round head (centre 25, 17, radius 14), a short round body and short legs, filling the same
# 1:2 box. The clothes below are drawn to this shape.
HEAD_Y, HEAD_R, FACE_Y, FACE_S = 17, 14, 18.6, 1.35


def man_body():
    return ''.join([
        R(16.5, 60, 7, 35, 3.5, SKIN), R(26.5, 60, 7, 35, 3.5, SKIN), E(19.5, 96, 5, 2.8, SKIN_D), E(30.5, 96, 5, 2.8, SKIN_D),
        R(5, 32, 7.5, 24, 3.75, SKIN), R(37.5, 32, 7.5, 24, 3.75, SKIN), C(8.75, 56, 3.8, SKIN), C(41.25, 56, 3.8, SKIN),
        R(14, 51, 22, 15, 4, '#B9A27C'), R(14, 51, 6, 15, 3, '#A68E68'),
        R(4.5, 31, 8.5, 12, 4, WHITE_D), R(37, 31, 8.5, 12, 4, WHITE), R(12, 29, 26, 26, 8, WHITE), R(12, 29, 7, 26, 6, WHITE_D), R(12, 42, 26, 1.2, 0, WHITE_DD, op(0.6)),
        C(25, HEAD_Y, HEAD_R, SKIN), C(11.5, 19, 2.4, SKIN_D), C(38.5, 19, 2.4, SKIN_D),
        P('M11 16 Q11 3 25 3 Q39 3 39 16 Q34 9.5 25 10 Q16 9.5 11 16 Z', HAIR), P('M22 4 Q26 1 29 4.5 Q25 3.6 22 4 Z', HAIR),
        face(25, FACE_Y, FACE_S),
    ])


def woman_body():
    return ''.join([
        R(17.5, 76, 6.5, 19, 3.2, SKIN), R(26, 76, 6.5, 19, 3.2, SKIN), E(20.5, 96, 4.6, 2.6, SKIN_D), E(29.5, 96, 4.6, 2.6, SKIN_D),
        C(8.5, 57, 3.6, SKIN), C(41.5, 57, 3.6, SKIN),
        P('M14 52 L36 52 L40 79 L10 79 Z', '#B79AD9'), P('M14 52 L20 52 L17 79 L10 79 Z', '#A487C8'),
        R(4.5, 31, 8, 25, 4, '#8BB7E8'), R(37.5, 31, 8, 25, 4, '#8BB7E8'), R(12, 29, 26, 25, 8, '#9CC4EE'), R(12, 29, 7, 25, 6, '#8BB7E8'),
        P('M10.5 17 Q9 37 15 38 L35 38 Q41 37 39.5 17 Z', HAIR),
        C(25, HEAD_Y, HEAD_R, SKIN),
        P('M11 17 Q11 3 25 3 Q39 3 39 17 Q34 9 25 9.5 Q16 9 11 17 Z', HAIR),
        face(25, FACE_Y, FACE_S),
    ])


def wear_man_feet():
    out = []
    for cx in (19.5, 30.5):
        out += [E(cx, 97.2, 6, 2.2, WOOD_D), R(cx - 5, 93.4, 10, 2.6, 1.3, WOOD), R(cx - 1, 92, 2, 3, 1, WOOD_D)]
    return ''.join(out)


def wear_man_waist():
    d = 'M11 52 L39 52 L41 88 Q25 91 9 88 Z'
    return clipped(d, WHITE, [P('M0 40 L18 40 L16 100 L0 100 Z', WHITE_D), R(0, 52, 50, 4.5, 0, WHITE_D),
                              P('M29 57 L33 87 L31 87 L27 57 Z', WHITE_DD)])


def wear_man_shoulders():
    d = 'M12 30.5 Q25 31.5 38 30.5 Q47 31.5 46 39 L46 49 Q38 53 34 48 L33 57 Q25 59 17 57 L16 48 Q12 53 4 49 L4 39 Q3 31.5 12 30.5 Z'
    return clipped(d, WHITE, [P('M0 20 L16 20 L17 60 L0 60 Z', WHITE_D), P('M15 31 L38 56 L35 58 L13 34 Z', WHITE_DD)])


def wear_woman_body():
    d = 'M13 30.5 L37 30.5 Q46 31.5 46 39 L46 55 L39 55 L38 46 L43 93 L7 93 L12 46 L11 55 L4 55 L4 39 Q4 31.5 13 30.5 Z'
    return clipped(d, DRESS, [P('M0 20 L17 20 L16 100 L0 100 Z', DRESS_D), R(0, 86, 50, 8, 0, DRESS_D),
                              R(0, 53, 50, 4, 0, DRESS_D, op(0.6))])


def wear_woman_head():
    d = 'M25 1 Q41.5 1 42 18 Q42.5 31 46.5 38 Q25 46 3.5 38 Q7.5 31 8 18 Q8.5 1 25 1 Z'
    return (clipped(d, NAVY, [P('M0 0 L17 0 L15 46 L0 46 Z', '#24315A')]) + E(25, 19.2, 10.6, 12.4, SKIN)
            + face(25, FACE_Y, FACE_S))


def wear_woman_feet():
    return ''.join(E(cx, 96.4, 5.6, 3, NAVY) + E(cx + 1, 95.6, 2.6, 1.4, NAVY_L) for cx in (20.5, 29.5))


SQUARE = 384
PICTURES = {
    # name: (drawing, pixel width)
    'miqat_marker': (miqat_marker, SQUARE), 'wash_area': (wash_area, SQUARE), 'masjid_small': (masjid_small, SQUARE),
    'water_jug': (water_jug, SQUARE), 'nail_clippers': (nail_clippers, SQUARE),
    'izar': (izar, SQUARE), 'rida': (rida, SQUARE), 'ihram_sandals': (ihram_sandals, SQUARE),
    'long_dress': (long_dress, SQUARE), 'headscarf': (headscarf, SQUARE), 'simple_shoes': (simple_shoes, SQUARE),
    'black_stone': (black_stone, SQUARE), 'maqam_ibrahim': (maqam_ibrahim, SQUARE), 'hijr_ismail': (hijr_ismail, SQUARE),
    'hill_safa': (hill_safa, SQUARE), 'hill_marwah': (hill_marwah, SQUARE), 'green_lights': (green_lights, SQUARE),
    'sai_hill': (sai_hill, 512), 'zamzam_well': (zamzam_well, 450),
    'tent': (tent, SQUARE), 'tent_lit': (tent_lit, SQUARE), 'tent_folded': (tent_folded, SQUARE),
    'tents': (tents, SQUARE), 'prayer_mats': (prayer_mats, SQUARE), 'rest_place': (rest_place, SQUARE),
    'jabal_rahmah': (jabal_rahmah, SQUARE), 'masjid_namirah': (masjid_namirah, SQUARE), 'sermon_scroll': (sermon_scroll, SQUARE),
    'dua_family': (dua_family, SQUARE), 'dua_heart': (dua_heart, SQUARE), 'dua_door': (dua_door, SQUARE), 'dua_book': (dua_book, SQUARE),
    'star': (star, 256), 'star_dim': (star_dim, 256), 'pebble': (pebble, 256), 'rock': (rock, 256), 'pouch': (pouch, SQUARE),
    'pillar': (pillar, 218), 'meat_portion': (meat_portion, SQUARE),
    'basket_house': (basket_house, SQUARE), 'basket_heart': (basket_heart, SQUARE), 'basket_hands': (basket_hands, SQUARE),
    'scissors': (scissors, SQUARE),
    'figure_man': (lambda: (50, 100, man_body()), 320), 'figure_woman': (lambda: (50, 100, woman_body()), 320),
    'wear_man_feet': (lambda: (50, 100, wear_man_feet()), 320), 'wear_man_waist': (lambda: (50, 100, wear_man_waist()), 320),
    'wear_man_shoulders': (lambda: (50, 100, wear_man_shoulders()), 320),
    'wear_woman_body': (lambda: (50, 100, wear_woman_body()), 320), 'wear_woman_head': (lambda: (50, 100, wear_woman_head()), 320),
    'wear_woman_feet': (lambda: (50, 100, wear_woman_feet()), 320),
}


def main():
    os.makedirs(SVG_DIR, exist_ok=True)
    os.makedirs(IOS, exist_ok=True)
    with open(os.path.join(IOS, 'Contents.json'), 'w') as f:
        json.dump({'info': {'author': 'xcode', 'version': 1}}, f, indent=2)
    tmp = tempfile.mkdtemp()
    by_width = {}
    for name, (draw, px) in PICTURES.items():
        _clip[0] = 0
        vw, vh, body = draw()
        svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {vw} {vh}" width="{vw * 10}" height="{vh * 10}">{body}</svg>'
        path = os.path.join(SVG_DIR, f'{name}.svg')
        with open(path, 'w') as f:
            f.write(svg)
        by_width.setdefault(px, []).append(name)
    for px, names in by_width.items():
        args = []
        for n in names:
            args += [os.path.join(SVG_DIR, f'{n}.svg'), os.path.join(tmp, f'{n}.png')]
        subprocess.run(['node', RENDER, str(px), *args], check=True)
    for name in PICTURES:
        img = Image.open(os.path.join(tmp, f'{name}.png')).convert('RGBA')
        file = f'hajj_{name}'
        img.save(os.path.join(ANDROID, file + '.png'), optimize=True)
        imageset = os.path.join(IOS, file + '.imageset')
        os.makedirs(imageset, exist_ok=True)
        img.save(os.path.join(imageset, file + '.png'), optimize=True)
        with open(os.path.join(imageset, 'Contents.json'), 'w') as f:
            json.dump({'images': [{'filename': file + '.png', 'idiom': 'universal'}], 'info': {'author': 'xcode', 'version': 1}}, f, indent=2)
    print('wrote', len(PICTURES), 'pictures to both apps')
    return tmp


if __name__ == '__main__':
    main()
