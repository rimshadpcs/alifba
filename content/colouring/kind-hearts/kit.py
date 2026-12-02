# The children for "Kind hearts": simple, cute and modestly dressed, made to docs/colouring-page-format.md (Faces).
# A girl wears a long dress and a hijab; a boy wears a thobe (or a shirt and trousers) and a kufi or his own hair.
# Skin is its own region, named r-skin-..., in one of the palette's skin colours. The face is drawn in the lines: two
# dot eyes (or closed, happy curves), a small smile and round rosy cheeks. Nothing here is a grown-up.
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from draw_lib import *  # noqa: E402,F401,F403
from shapely import affinity  # noqa: E402

SKIN = ['#F9DCC4', '#F1C29B', '#D9A06F', '#B5784A', '#8A5634', '#5E3A24']
CORAL, RED, BUBBLEGUM, BERRY, TURQUOISE, TEAL = '#F28C7A', '#E05555', '#F29CC0', '#C2508F', '#7FD3D0', '#3FAFA6'
NAVY, INDIGO, FOREST, LIME, MUSTARD, SAND, CHOCOLATE, LIGHT_GREY = '#3A5BA0', '#6C63C9', '#3E8E4F', '#B5CC52', '#E0A82E', '#E3C9A0', '#6E4A33', '#D3D0CA'
CREAM = WARM_CREAM


def arc(cx, cy, r, a0, a1, n=12):
    """Points along a circle from angle a0 to a1 (degrees, 90 is straight down)"""
    return [(cx + r * math.cos(math.radians(a0 + (a1 - a0) * k / n)), cy + r * math.sin(math.radians(a0 + (a1 - a0) * k / n))) for k in range(n + 1)]


def face(page, skin_id, cx, cy, s, happy=False, look=0, simple=False, lashes=True):
    """The face, drawn in the lines on the skin, as a picture book draws a child's: short soft eyebrows, small upright
    oval eyes (or, with `happy`, gently closed, as when making dua), a tiny nose, a gentle smile and soft rosy cheeks.
    The lines are thick, so the face keeps few, clear marks. `simple` keeps the old dot eyes. `look` moves the
    features a little sideways, for a child turned towards something. (`lashes` is no longer drawn.)"""
    cx += look * s
    if simple:
        for side in (-1, 1):
            ex, ey = cx + side * 19 * s, cy - 2 * s
            if happy:
                page.detail(arc(ex, ey + 3 * s, 7 * s, 200, 340, 8), inside=skin_id)
            else:
                page.detail(list(Point(ex, ey).buffer(2.2 * s, resolution=6).exterior.coords), inside=skin_id)
            page.detail(list(ellipse(cx + side * 33 * s, cy + 20 * s, 9 * s, 5 * s).exterior.coords), inside=skin_id)
        page.detail(arc(cx, cy + 12 * s, 11 * s, 25, 155, 10), inside=skin_id)
        return
    for side in (-1, 1):
        ex, ey = cx + side * 21 * s, cy - 1 * s
        # The eyebrow: a short soft arch, well above the eye
        page.detail(arc(ex, ey - 4 * s, 13 * s, 238, 302, 6), inside=skin_id)
        if happy:
            # Closed (making dua): a gentle downward curve
            page.detail(arc(ex, ey - 4 * s, 9 * s, 30, 150, 8), inside=skin_id)
        else:
            # The eye: a small upright oval, filled in by the line's own width
            page.details.append((skin_id, ellipse(ex, ey, 2.8 * s, 4.6 * s).exterior))
        # A rosy cheek: a small soft oval
        page.detail(list(ellipse(cx + side * 34 * s, cy + 16 * s, 7 * s, 4 * s).exterior.coords), inside=skin_id)
    # A tiny nose, and a gentle smile
    page.detail(arc(cx, cy + 7 * s, 4 * s, 20, 160, 6), inside=skin_id)
    page.detail(arc(cx, cy + 12 * s, 13 * s, 35, 145, 12), inside=skin_id)


def sleeve(x0, y0, x1, y1, w):
    """An arm in its sleeve, from the shoulder to the wrist"""
    return LineString([(x0, y0), (x1, y1)]).buffer(w, cap_style=1)


def arms_to(cx, shoulder, s, hands, reach=64):
    """Both sleeves, from the shoulders to the hands, bending at the elbow when a hand comes in front of the body"""
    w = 22 * s
    parts = []
    for side, (hx, hy) in zip((-1, 1), hands):
        sx, sy = cx + side * reach * s, shoulder + 32 * s
        if abs(hx - cx) < 84 * s:
            ex, ey = cx + side * 102 * s, max(sy + 40 * s, (sy + hy) / 2 + 30 * s)
            parts += [sleeve(sx, sy, ex, ey, w), sleeve(ex, ey, hx - side * 4 * s, hy + 4 * s, w)]
        else:
            parts.append(sleeve(sx, sy, hx - side * 10 * s, hy + (12 * s if hy < sy else -12 * s), w))
    return unary_union(parts)


def hand_shape(x, y, s, cupped=False, side=1):
    """A round little hand; cupped, an open palm turned up, tilted a little outwards (for dua)"""
    return ellipse(x, y, max(31 * s, 30), max(20 * s, 21), rot=side * 18) if cupped else circle(x, y, max(21 * s, 22))


def _hands_clear(hands, s, cupped=False):
    """Room round the hands, so a sleeve's edge stops short of them"""
    return unary_union([hand_shape(x, y, s, cupped, side).buffer(12 * s) for side, (x, y) in zip((-1, 1), hands)])


def hand_spots(pose, cx, hy, shoulder, s, wide=104):
    if not isinstance(pose, str):
        return pose
    return {
        'sides': [(cx - wide * s, shoulder + 170 * s), (cx + wide * s, shoulder + 170 * s)],
        'front': [(cx - 44 * s, shoulder + 150 * s), (cx + 44 * s, shoulder + 150 * s)],
        'wave': [(cx - wide * s, shoulder + 170 * s), (cx + 150 * s, hy - 20 * s)],
        'wave-left': [(cx - 150 * s, hy - 20 * s), (cx + wide * s, shoulder + 170 * s)],
        'out': [(cx - 132 * s, shoulder + 170 * s), (cx + 132 * s, shoulder + 170 * s)],
        'dua': [(cx - 34 * s, shoulder + 96 * s), (cx + 34 * s, shoulder + 96 * s)],
        'lap': [(cx - 50 * s, shoulder + 168 * s), (cx + 50 * s, shoulder + 168 * s)],
    }[pose]


def body_shape(cx, shoulder, ground, s, sit, half=(62, 118)):
    """The clothes below the shoulders: standing, an A-line to just above the ground; on a bench, the lap at the seat
    and the hem down to the feet; on the floor, cross-legged, a wide lap"""
    top, hem = half
    if sit == 'floor':
        return smooth(unary_union([Polygon([(cx - top * s, shoulder), (cx + top * s, shoulder), (cx + 104 * s, ground - 40 * s), (cx - 104 * s, ground - 40 * s)]),
                                   ellipse(cx, ground - 40 * s, 160 * s, 44 * s)]), 4)
    if sit == 'bench':
        seat = ground - 150 * s
        return smooth(Polygon([(cx - top * s, shoulder), (cx + top * s, shoulder), (cx + 100 * s, seat), (cx + 82 * s, ground - 26 * s),
                               (cx - 82 * s, ground - 26 * s), (cx - 100 * s, seat)]), 6)
    return Polygon(bezier((cx - top * s, shoulder), (cx - (top + 18) * s, shoulder + 120 * s), (cx - (hem - 6) * s, ground - 90 * s), (cx - hem * s, ground - 26 * s))
                   + [(cx + hem * s, ground - 26 * s)]
                   + bezier((cx + hem * s, ground - 26 * s), (cx + (hem - 6) * s, ground - 90 * s), (cx + (top + 18) * s, shoulder + 120 * s), (cx + top * s, shoulder))[1:])


def shoes(page, name, cx, ground, s, colour, apart=34):
    for k, side in enumerate((-1, 1), 1):
        page.add(f'{name}-shoe-{k}', ellipse(cx + side * apart * s, ground - 8 * s, max(32 * s, 30), max(24 * s, 26)), colour)


def _height(sit):
    return {'floor': 300, 'bench': 390}.get(sit, 430)


def girl(page, name, cx, ground, s, skin, hijab, dress, shoes_c=None, arms='sides', hold=None, happy=False, look=0, sit=None, cupped=False):
    """A girl: shoes (unless sitting on the floor), a long dress with its sleeves, her hands, then her hijab framing her
    face. `arms` is a pose ('sides', 'front', 'wave', 'wave-left', 'out', 'dua', 'lap') or two hand spots. `sit` is
    None, 'bench' or 'floor'. `hold` draws whatever she holds, between her sleeves and her hands. Returns her hands."""
    top = ground - _height(sit) * s
    hy = top + 70 * s
    shoulder = hy + 62 * s
    if sit != 'floor':
        shoes(page, name, cx, ground, s, shoes_c)
    body = body_shape(cx, shoulder, ground, s, sit)
    hands = hand_spots(arms, cx, hy, shoulder, s)
    arm_shape = arms_to(cx, shoulder, s, hands, reach=66)
    page.add(f'{name}-dress', smooth(unary_union([body, arm_shape]), 3), dress)
    # Her sleeves' edges where they lie over her dress, so her arms read
    page.details.append((f'{name}-dress', arm_shape.boundary.intersection(body.buffer(-3)).difference(_hands_clear(hands, s, cupped))))
    if hold:
        hold(hands)
    base = name[2:]
    for k, (side, (x, y)) in enumerate(zip((-1, 1), hands), 1):
        page.add(f'r-skin-{base}-hand-{k}', hand_shape(x, y, s, cupped, side), skin)
        if cupped:
            # The fingers, drawn across the palm
            page.detail([(x + side * 4 * s, y - 14 * s), (x + side * 18 * s, y - 6 * s)], inside=f'r-skin-{base}-hand-{k}')
    # The hijab: round over her head and just over her shoulders, with her face showing through it
    veil = smooth(unary_union([circle(cx, hy - 2 * s, 76 * s),
                               Polygon(bezier((cx - 74 * s, hy + 10 * s), (cx - 84 * s, hy + 50 * s), (cx - 84 * s, shoulder + 10 * s), (cx - 72 * s, shoulder + 40 * s))
                                       + [(cx + 72 * s, shoulder + 40 * s)]
                                       + bezier((cx + 72 * s, shoulder + 40 * s), (cx + 84 * s, shoulder + 10 * s), (cx + 84 * s, hy + 50 * s), (cx + 74 * s, hy + 10 * s))[1:])]), 4)
    page.add(f'{name}-hijab', veil, hijab)
    skin_id = f'r-skin-{base}-face'
    page.add(skin_id, ellipse(cx, hy + 6 * s, 51 * s, 58 * s), skin)
    face(page, skin_id, cx, hy + 6 * s, s, happy=happy, look=look)
    return hands


def boy(page, name, cx, ground, s, skin, thobe=None, shoes_c=None, cap=None, hair=CHOCOLATE, arms='sides', hold=None, happy=False, look=0,
        shirt=None, trousers=None, sit=None):
    """A boy: shoes, a thobe to above his ankles (or a shirt and trousers), his sleeves and hands, then his head with a
    kufi (`cap`, a colour) or his hair. `arms`, `sit` and `hold` as for a girl. Returns his hands."""
    top = ground - _height(sit) * s
    hy = top + 72 * s
    shoulder = hy + 58 * s
    if sit != 'floor':
        shoes(page, name, cx, ground, s, shoes_c, apart=30)
    hands = hand_spots(arms, cx, hy, shoulder, s, wide=100)
    arm_shape = arms_to(cx, shoulder, s, hands, reach=62)
    if shirt and trousers and sit is None:
        legs = unary_union([rect(cx - 64 * s, shoulder + 150 * s, 60 * s, ground - 20 * s - shoulder - 150 * s),
                            rect(cx + 4 * s, shoulder + 150 * s, 60 * s, ground - 20 * s - shoulder - 150 * s)])
        page.add(f'{name}-trousers', smooth(legs, 3), trousers)
        torso = rounded(cx - 72 * s, shoulder - 4 * s, 144 * s, 186 * s, 24 * s)
        page.add(f'{name}-shirt', smooth(unary_union([torso, arm_shape]), 3), shirt)
        page.details.append((f'{name}-shirt', arm_shape.boundary.intersection(torso.buffer(-3)).difference(_hands_clear(hands, s))))
    else:
        robe = body_shape(cx, shoulder, ground, s, sit, half=(66, 90))
        page.add(f'{name}-thobe', smooth(unary_union([robe, arm_shape]), 3), thobe)
        page.details.append((f'{name}-thobe', arm_shape.boundary.intersection(robe.buffer(-3)).difference(_hands_clear(hands, s))))
        # The thobe's collar opening, drawn in
        page.detail([(cx, shoulder + 4 * s), (cx, shoulder + 64 * s)], inside=f'{name}-thobe')
    if hold:
        hold(hands)
    base = name[2:]
    for k, (x, y) in enumerate(hands, 1):
        page.add(f'r-skin-{base}-hand-{k}', hand_shape(x, y, s), skin)
    # His head: ears, the head itself, then his kufi or his hair
    skin_id = f'r-skin-{base}-face'
    head = unary_union([circle(cx, hy, 60 * s), circle(cx - 60 * s, hy + 8 * s, 15 * s), circle(cx + 60 * s, hy + 8 * s, 15 * s)])
    page.add(skin_id, smooth(head, 2), skin)
    if cap:
        kufi = circle(cx, hy - 6 * s, 61 * s).intersection(box(cx - 80 * s, hy - 90 * s, cx + 80 * s, hy - 26 * s))
        page.add(f'{name}-kufi', smooth(kufi, 3), cap)
        page.detail([(cx - 56 * s, hy - 40 * s), (cx + 56 * s, hy - 40 * s)], inside=f'{name}-kufi')
    else:
        fringe = unary_union([circle(cx, hy - 8 * s, 62 * s).intersection(box(cx - 80 * s, hy - 90 * s, cx + 80 * s, hy - 26 * s))]
                             + [circle(cx + dx * s, hy - 26 * s, 15 * s) for dx in (-38, -12, 14, 40)])
        page.add(f'{name}-hair', smooth(fringe, 2), hair)
    # A little lower under a fringe of hair, so it doesn't cover his eyebrows
    face(page, skin_id, cx, hy + (10 if cap else 18) * s, s, happy=happy, look=look, lashes=False)
    return hands


# ---- the garden and the sky, in the Holy places style ----

def cloud_row(page, clouds, colour=CREAM, name='r-cloud'):
    for i, (x, y, w) in enumerate(clouds, 1):
        page.add(f'{name}-{i}', cloud(x, y, w), colour)


def star5(cx, cy, r, turn=0):
    pts = []
    for k in range(10):
        rr = r if k % 2 == 0 else r * 0.48
        a = math.radians(-90 + turn + 36 * k)
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    return smooth(Polygon(pts), 2)


def crescent(cx, cy, r, bite=0.45, tilt=-30):
    a = math.radians(tilt)
    return circle(cx, cy, r).difference(circle(cx + r * bite * math.cos(a), cy + r * bite * math.sin(a), r * 0.86))


def tulips(page, spots, colours, s=0.8, name='r-tulip'):
    """Tulips with their stems and leaves, along the bottom"""
    for i, (x, y) in enumerate(spots, 1):
        page.add(f'{name}-{i}-leaves', tulip_leaves(x, y + 20 * s, y + 118 * s, s), LEAF_GREEN)
        page.add(f'{name}-{i}', tulip_head(x, y, s), colours[(i - 1) % len(colours)])


def bird(page, name, cx, cy, s, colour, wing, facing=1, pecking=False):
    """A little round bird: body, head and tail as one shape with its beak, a wing on top, an eye drawn in"""
    f = facing
    hx, hy = cx + f * 34 * s, cy - (2 if pecking else 26) * s
    beak_y = hy + (14 if pecking else 2) * s
    body = unary_union([ellipse(cx, cy, 44 * s, 32 * s), circle(hx, hy, 22 * s),
                        poly((cx - f * 36 * s, cy - 6 * s), (cx - f * 74 * s, cy - 26 * s), (cx - f * 66 * s, cy + 4 * s)),
                        poly((hx + f * 18 * s, beak_y - 8 * s), (hx + f * 38 * s, beak_y), (hx + f * 18 * s, beak_y + 8 * s))])
    page.add(name, smooth(body, 2), colour)
    page.detail([(hx + f * 19 * s, beak_y - 8 * s), (hx + f * 19 * s, beak_y + 8 * s)], inside=name)
    page.add(f'{name}-wing', ellipse(cx - f * 6 * s, cy + 2 * s, 30 * s, 20 * s, rot=-f * 15), wing)
    page.detail(list(Point(hx + f * 6 * s, hy - 5 * s).buffer(2.2 * s, resolution=6).exterior.coords), inside=name)
    for dx in (-10, 8):
        page.detail([(cx + dx * s, cy + 30 * s), (cx + dx * s, cy + 44 * s)])
