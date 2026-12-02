"""Draws the journeys' sprites as pictures, for the Play games' cards.

The journeys draw their sprites in code (Android JourneySprites.kt, iOS its twin) from simple shapes on a 0..1 box:
rect(x, y, w, h, colour, corner), oval(x, y, w, h, colour) and poly(colour, x to y, ...). This reads a sprite's shapes
straight from JourneySprites.kt and draws the same shapes with Pillow, so a card shows exactly the journey's sprite.
Only sprites made of those three shapes can be drawn (others raise an error). Used by the games' placeholders.py.

    from journey_sprites import draw_sprite
    draw_sprite(draw, 'Kaaba', (x0, y0, x1, y1), ss)   # the enum name in JourneySprite, a box in final pixels
"""
import os
import re

SOURCE = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                      '../../app/src/main/java/com/alifba/alifba/presenation/activities/journey/JourneySprites.kt')
_src = open(SOURCE, encoding='utf8').read()
# Named colours declared at the top of the file: private val spriteWood = Color(0xFFB07A4A)
_named = {m.group(1): int(m.group(2), 16) for m in re.finditer(r'val (\w+) = Color\(0x([0-9A-Fa-f]{8})\)', _src)}


def _colour(expr):
    expr = expr.strip()
    m = re.fullmatch(r'Color\(0x([0-9A-Fa-f]{8})\)(\.copy\(alpha = ([0-9.]+)f\))?', expr)
    if m:
        v = int(m.group(1), 16)
        a = (v >> 24) & 0xFF
        if m.group(3):
            a = round(float(m.group(3)) * 255)
        return ((v >> 16) & 0xFF, (v >> 8) & 0xFF, v & 0xFF, a)
    if expr == 'Color.White':
        return (255, 255, 255, 255)
    if expr == 'Color.Black':
        return (0, 0, 0, 255)
    if expr in _named:
        v = _named[expr]
        return ((v >> 16) & 0xFF, (v >> 8) & 0xFF, v & 0xFF, (v >> 24) & 0xFF)
    raise ValueError(f'unknown colour {expr}')


def _block(name):
    m = re.search(r'\n        JourneySprite\.' + name + r' -> \{\n(.*?)\n        \}\n', _src, re.S)
    if not m:
        raise KeyError(f'no JourneySprite.{name} drawing in JourneySprites.kt')
    return m.group(1)


def _f(s):
    return float(s.strip().rstrip('f'))


def _split_args(s):
    out, depth, cur = [], 0, ''
    for ch in s:
        if ch == '(':
            depth += 1
        elif ch == ')':
            depth -= 1
        if ch == ',' and depth == 0:
            out.append(cur)
            cur = ''
        else:
            cur += ch
    out.append(cur)
    return [a.strip() for a in out if a.strip()]


def draw_sprite(d, name, box, ss=1):
    """Draws JourneySprite.<name> to fill box (x0, y0, x1, y1, in final pixels) on ImageDraw d (scaled by ss)."""
    x0, y0, x1, y1 = box
    w, h = x1 - x0, y1 - y0
    at = lambda x, y: ((x0 + w * x) * ss, (y0 + h * y) * ss)
    for line in _block(name).splitlines():
        line = line.strip()
        if not line or line.startswith('//'):
            continue
        m = re.fullmatch(r'(rect|oval|poly)\((.*)\)', line)
        if not m:
            raise ValueError(f'JourneySprite.{name}: can\'t draw "{line}"')
        kind, args = m.group(1), _split_args(m.group(2))
        if kind == 'poly':
            fill = _colour(args[0])
            pts = [tuple(_f(v) for v in a.split(' to ')) for a in args[1:]]
            d.polygon([at(x, y) for x, y in pts], fill=fill)
        else:
            x, y, rw, rh = (_f(a) for a in args[:4])
            fill = _colour(args[4])
            a, b = at(x, y), at(x + rw, y + rh)
            if kind == 'oval':
                d.ellipse([a, b], fill=fill)
            else:
                corner = _f(args[5]) if len(args) > 5 else 0.0
                r = min(w, h) * corner * ss
                d.rounded_rectangle([a, b], radius=r, fill=fill)
