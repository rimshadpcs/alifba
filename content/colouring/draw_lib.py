# Helpers for drawing colouring pages in docs/colouring-page-format.md. A page is a list of regions in drawing order
# (later ones on top). Each region is a shapely shape; the fills are written as they are, and the outlines are worked
# out from what each region actually shows, so a hidden edge never draws over something in front of it.
#
# Needs shapely (pip install shapely). Run a book's draw.py to write its SVGs, then
# scripts/content-seed/seed-colouring.mjs --list to check them.
import math
from shapely import affinity
from shapely.geometry import LineString, MultiLineString, MultiPolygon, Point, Polygon, box
from shapely.ops import linemerge, unary_union

W, H = 1600, 900
OUTLINE = '#2B2B33'
LINE_WIDTH = 5.5

# The palette's solid colours (docs/colouring-page-format.md)
BABY_BLUE, BLUSH_PINK, LAVENDER, BUTTER_YELLOW = '#BFDDF2', '#F6C6CF', '#D7C8EE', '#F8E3A0'
MINT, PEACH, SOFT_GREEN, WARM_CREAM = '#C9EBD8', '#F8D1B0', '#B8DDA0', '#FBF3E3'
SKY_BLUE, ROSE, PURPLE, SUNFLOWER, LEAF_GREEN = '#5BA8E0', '#E87A90', '#9B7FD1', '#F2C744', '#6FB45A'
ORANGE, BROWN, GREY, BLACK, WHITE = '#F29A55', '#A6714B', '#9A958C', '#2B2B33', '#FFFFFF'


# ---- shapes ----

def circle(cx, cy, r):
    return Point(cx, cy).buffer(r, resolution=16)

def ellipse(cx, cy, rx, ry, rot=0):
    e = affinity.scale(Point(0, 0).buffer(1, resolution=24), rx, ry)
    if rot:
        e = affinity.rotate(e, rot, origin=(0, 0))
    return affinity.translate(e, cx, cy)

def rect(x, y, w, h):
    return box(x, y, x + w, y + h)

def rounded(x, y, w, h, r):
    return box(x + r, y + r, x + w - r, y + h - r).buffer(r, resolution=8)

def poly(*pts):
    return Polygon(pts)

def smooth(g, r=6):
    """Rounds a shape's corners, inside and out"""
    return g.buffer(r, resolution=8).buffer(-2 * r, resolution=8).buffer(r, resolution=8)

def bezier(p0, p1, p2, p3, n=24):
    out = []
    for i in range(n + 1):
        t = i / n
        a = (1 - t) ** 3
        b = 3 * (1 - t) ** 2 * t
        c = 3 * (1 - t) * t ** 2
        d = t ** 3
        out.append((a * p0[0] + b * p1[0] + c * p2[0] + d * p3[0], a * p0[1] + b * p1[1] + c * p2[1] + d * p3[1]))
    return out

def arch(x, base, w, h):
    """A rounded arch: a rectangle with a half circle on top, standing on `base`"""
    r = w / 2
    return unary_union([box(x, base - h + r, x + w, base), Point(x + r, base - h + r).buffer(r, resolution=24)])

def pointed_arch(x, base, w, h):
    """A pointed arch, as on a masjid: two circle arcs meeting at a point"""
    r = w * 0.85
    spring = base - h + w * 0.62
    top = unary_union([box(x, spring, x + w, base)])
    left = Point(x + r, spring).buffer(r, resolution=32)
    right = Point(x + w - r, spring).buffer(r, resolution=32)
    cap = left.intersection(right).intersection(box(x, base - h - 1, x + w, spring))
    return unary_union([top, cap])

def dome(cx, base, w, h):
    """A dome: the top half of an ellipse, sitting on `base`"""
    return ellipse(cx, base, w / 2, h).intersection(box(cx - w / 2 - 1, base - h - 1, cx + w / 2 + 1, base))

def onion_dome(cx, base, w, h):
    """A dome that swells a little and comes to a soft point"""
    pts = bezier((cx - w / 2, base), (cx - w * 0.62, base - h * 0.55), (cx - w * 0.18, base - h * 0.8), (cx, base - h))
    pts += bezier((cx, base - h), (cx + w * 0.18, base - h * 0.8), (cx + w * 0.62, base - h * 0.55), (cx + w / 2, base))[1:]
    return Polygon(pts)

def cloud(cx, cy, w):
    """A fluffy cloud with a flat-ish bottom, `w` wide"""
    s = w / 300
    puffs = [circle(cx - 90 * s, cy + 10 * s, 55 * s), circle(cx - 25 * s, cy - 30 * s, 75 * s), circle(cx + 55 * s, cy - 10 * s, 62 * s),
             circle(cx + 105 * s, cy + 18 * s, 42 * s), rounded(cx - 140 * s, cy + 5 * s, 280 * s, 60 * s, 30 * s)]
    return smooth(unary_union(puffs), 4)

def tulip_head(cx, cy, s=1.0):
    """A tulip flower: a round cup with three soft points on top"""
    cup = ellipse(cx, cy, 36 * s, 38 * s)
    crown = poly((cx - 36 * s, cy), (cx - 36 * s, cy - 54 * s), (cx - 15 * s, cy - 30 * s), (cx, cy - 60 * s),
                 (cx + 15 * s, cy - 30 * s), (cx + 36 * s, cy - 54 * s), (cx + 36 * s, cy))
    return smooth(unary_union([cup, crown]), 5)

def tulip_leaves(cx, top, ground, s=1.0):
    """A tulip's stem and two leaves, as one shape"""
    stem = box(cx - 7 * s, top, cx + 7 * s, ground)
    left = ellipse(cx - 26 * s, ground - 40 * s, 16 * s, 46 * s, rot=-28)
    right = ellipse(cx + 26 * s, ground - 34 * s, 15 * s, 42 * s, rot=30)
    return smooth(unary_union([stem, left, right]), 3)

def wavy_band(top, amp, periods, bottom=H, phase=0):
    """A band from a gently wavy top edge down to `bottom`, across the whole page"""
    pts = [(x, top + amp * math.sin(2 * math.pi * periods * x / W + phase)) for x in range(0, W + 1, 10)]
    return Polygon([(0, bottom)] + pts + [(W, bottom)])


# ---- the page ----

class Page:
    def __init__(self):
        self.regions = []   # (id, shape, colour, locked, note)
        self.details = []   # (region id or None, line)

    def add(self, rid, shape, colour=None, locked=None, note=None):
        assert not any(r[0] == rid for r in self.regions), rid
        shape = shape.buffer(0)
        assert not shape.is_empty, rid
        self.regions.append((rid, shape, colour, locked, note))
        return shape

    def lock(self, rid, shape, colour, note):
        return self.add(rid, shape, locked=colour, note=note)

    def detail(self, points, inside=None):
        """An extra line (inside the visible part of region `inside`, if given), like a brick joint or a bead string"""
        self.details.append((inside, LineString(points)))

    def svg(self):
        fills, lines = [], []
        # What each region shows: itself less everything drawn after it
        above = [None] * len(self.regions)
        acc = Polygon()
        for i in range(len(self.regions) - 1, -1, -1):
            above[i] = acc
            acc = unary_union([acc, self.regions[i][1]])
        visible = {}
        for i, (rid, shape, colour, locked, note) in enumerate(self.regions):
            # Its own edge, less the parts hidden under what's drawn after it. A shared edge comes out with exactly
            # the same points from both sides, so the two copies merge into one line.
            hidden = above[i].buffer(-0.05, join_style=2) if not above[i].is_empty else above[i]
            lines.append(shape.boundary.difference(hidden) if not hidden.is_empty else shape.boundary)
            visible[rid] = shape.difference(above[i])
            attrs = f'id="{rid}" '
            # A shape with a hole in it fills by the even-odd rule, so the hole stays open
            if any(len(g.interiors) for g in (shape.geoms if isinstance(shape, MultiPolygon) else [shape])):
                attrs += 'fill-rule="evenodd" '
            if locked:
                attrs += f'data-locked="true" fill="{locked}" data-note="{note}"'
            else:
                attrs += f'data-colour="{colour}" fill="#FFFFFF"'
            fills.append(f'<path {attrs} d="{path_d(shape.simplify(0.35, preserve_topology=True))}"/>')
        # No outline along the page's own edges
        edge = box(0, 0, W, H).exterior.buffer(2.5)
        outline = unary_union(lines).difference(edge)
        for inside, line in self.details:
            clip = visible[inside].buffer(-5) if inside else box(4, 4, W - 4, H - 4)
            outline = unary_union([outline, line.intersection(clip)])
        merged = linemerge(outline) if outline.geom_type in ('MultiLineString', 'LineString') else outline
        merged = merged.simplify(0.35)
        out = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1600 900">', '<g id="fills">']
        out += fills
        out += ['</g>', f'<g id="lines" fill="none" stroke="{OUTLINE}" stroke-width="{LINE_WIDTH}" stroke-linecap="round" stroke-linejoin="round">',
                f'<path d="{line_d(merged)}"/>', '</g>', '</svg>']
        return '\n'.join(out) + '\n'


def _f(v):
    s = f'{v:.1f}'
    return s[:-2] if s.endswith('.0') else s

def _ring(coords):
    pts = list(coords)
    if len(pts) > 1 and pts[0] == pts[-1]:
        pts = pts[:-1]
    return 'M' + ' L'.join(f'{_f(x)} {_f(y)}' for x, y in pts) + ' Z'

def path_d(g):
    polys = list(g.geoms) if isinstance(g, MultiPolygon) else [g]
    parts = []
    for p in polys:
        parts.append(_ring(p.exterior.coords))
        for hole in p.interiors:
            parts.append(_ring(hole.coords))
    return ' '.join(parts)

def line_d(g):
    if g.is_empty:
        return ''
    if g.geom_type == 'LineString':
        items = [g]
    elif g.geom_type == 'MultiLineString':
        items = list(g.geoms)
    else:
        items = [x for x in getattr(g, 'geoms', []) if x.geom_type in ('LineString', 'MultiLineString')]
        flat = []
        for x in items:
            flat += list(x.geoms) if x.geom_type == 'MultiLineString' else [x]
        items = flat
    out = []
    for ln in items:
        pts = list(ln.coords)
        if len(pts) < 2:
            continue
        out.append('M' + ' L'.join(f'{_f(x)} {_f(y)}' for x, y in pts))
    return ' '.join(out)


# ---- what every page has ----

def sky_sun_clouds(page, sun=(1430, 130), clouds=((280, 150, 300), (760, 105, 260), (1150, 170, 280)), sky=BABY_BLUE):
    page.add('r-sky', box(0, 0, W, H), sky)
    sx, sy = sun
    page.add('r-sun', circle(sx, sy, 52), SUNFLOWER)
    for k in range(8):
        a = k * math.pi / 4
        page.detail([(sx + math.cos(a) * 70, sy + math.sin(a) * 70), (sx + math.cos(a) * 92, sy + math.sin(a) * 92)])
    for i, (cx, cy, w) in enumerate(clouds, 1):
        page.add(f'r-cloud-{i}', cloud(cx, cy, w), WARM_CREAM)

def tulip_row(page, colours, ground_top=812, count=9, left=95, right=1505, grass=SOFT_GREEN):
    """Grass along the bottom with a row of tulips standing in it"""
    page.add('r-grass', wavy_band(ground_top, 8, 3), grass)
    step = (right - left) / (count - 1)
    for i in range(count):
        cx = left + i * step
        s = 1.0 if i % 2 == 0 else 0.9
        head_y = 790 if i % 2 == 0 else 805
        page.add(f'r-tulip-{i + 1}-leaves', tulip_leaves(cx, head_y, 895, s), LEAF_GREEN)
        page.add(f'r-tulip-{i + 1}', tulip_head(cx, head_y, s), colours[i % len(colours)])
