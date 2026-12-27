"""Gives Raa, Zay and Waaw in the Write tab's font the long tail of letter-strokes.json, so the typed letter is the one a child traces.
Alone and at the end of a word: those are the font's only two shapes for them.

    /usr/bin/python3 raa.py     (needs fonttools)     ->  the font in both apps, from baloo_bhaijaan_bold-original.ttf
"""
import json, math, os, re
from fontTools.ttLib import TTFont
from fontTools.pens.ttGlyphPen import TTGlyphPen
D = os.path.dirname(os.path.abspath(__file__)); S = .4; BASE = 360          # the strokes are the font at 400 a 1000, standing on 360
OUT = [os.path.join(D, '../../../app/src/main/res/font/baloo_bhaijaan_bold.ttf'), '/Users/rimshad/Documents/iosApp/Alifba/Alifba/baloo_bhaijaan_bold.ttf']
HANG = 28          # clear space left of the tail: Raa never joins the next letter, so it must not touch it
W = 56 / S / 2
def pen(letter, last=99):
    """The middle of the pen's path (only its last curves), in the font's numbers, HANG clear of the left"""
    d = next(l for l in json.load(open(D + '/../letter-strokes.json'))['letters'] if l['letter'] == letter)['strokes'][0]['d']
    v = [float(x) for x in re.findall(r'-?[\d.]+', d)]; at = max(0, len(v) - 2 - 6 * last); v = v[at:]; line = [(v[0], v[1])]
    for i in range(2, len(v), 6):
        a, b, c, e = line[-1], v[i:i+2], v[i+2:i+4], v[i+4:i+6]
        line += [tuple((1-t)**3*a[j] + 3*t*(1-t)**2*b[j] + 3*t*t*(1-t)*c[j] + t**3*e[j] for j in (0, 1)) for t in (n / 12 for n in range(1, 13))]
    line = [(x / S, (BASE - y) / S) for x, y in line]; left = min(x for x, _ in line) - W; return [(x - left + HANG, y) for x, y in line]
line = pen('ر')
def outline(ps):
    """Round the pen's path, clockwise"""
    n = len(ps); way = [math.atan2(ps[min(i+1, n-1)][1] - ps[max(i-1, 0)][1], ps[min(i+1, n-1)][0] - ps[max(i-1, 0)][0]) for i in range(n)]
    side = lambda i, s: (ps[i][0] + W * math.cos(way[i] + s), ps[i][1] + W * math.sin(way[i] + s)); q = math.pi / 2
    end = lambda i, a: [side(i, a - math.pi * t / 6) for t in range(1, 6)]
    return [side(i, q) for i in range(n)] + end(n - 1, q) + [side(i, -q) for i in reversed(range(n))] + end(0, -q)
def curve(q, pts): q.qCurveTo(*[(round(x), round(y)) for x, y in pts], None); q.closePath()
f = TTFont(D + '/baloo_bhaijaan_bold-original.ttf'); g = f['glyf']; m = f['hmtx']
edge = lambda ps: max(x for x, _ in ps); anchors = {}
for name, dotted, top in (('uni0631', 'uni0632', None), ('glyph00047', 'glyph00049', 338)):
    ps = line if top is None else [p for p in line if p[1] + W <= top + 12]; old = g[name]; xy = list(old.coordinates); trunk = xy[:29] if top else xy
    ring = outline(ps); dx = round(edge(ring) - edge(trunk)); head = round(ps[0][0] - (244 if top else 250)); q = TTGlyphPen(None); curve(q, ring)
    if top:        # the piece that reaches the letter before
        for part in (xy[29:39], xy[39:46]): q.moveTo((part[0][0] + dx, part[0][1])); [q.lineTo((x + dx, y)) for x, y in part[1:]]; q.closePath()
    g[name] = q.glyph(); g[name].recalcBounds(g); g[name].flags[0] |= 0x40
    m[name] = (m[name][0] + dx, g[name].xMin); z = g[dotted]; z.components[1].x += head; z.recalcBounds(g); m[dotted] = (m[dotted][0] + dx, z.xMin)
    low = min(ps, key=lambda p: p[1])[0]; anchors[name] = anchors[dotted] = (head, round(low))
# Waaw keeps its round head, and its short tail makes way for the long one (its last two curves)
tail = pen('و', 2)
for name, foot in (('uni0648', 0), ('glyph00126', 3)):
    old = g[name]; xy = list(old.coordinates); on = list(old.flags); ends = [-1] + list(old.endPtsOfContours); ring = outline(tail); dx = round(edge(ring) - 458); q = TTGlyphPen(None); curve(q, ring)
    for i in range(len(ends) - 1):
        if i != foot:
            part = range(ends[i] + 1, ends[i+1] + 1); first = next(j for j in part if on[j] & 1); part = [*range(first, part[-1] + 1), *range(part[0], first)]
            q.moveTo((xy[first][0] + dx, xy[first][1])); wait = []
            for j in part[1:]:
                wait.append((xy[j][0] + dx, xy[j][1]))
                if on[j] & 1: q.qCurveTo(*wait) if len(wait) > 1 else q.lineTo(wait[0]); wait = []
            if wait: q.qCurveTo(*wait, (xy[first][0] + dx, xy[first][1]))
            q.closePath()
    g[name] = q.glyph(); g[name].recalcBounds(g); g[name].flags[0] |= 0x40; m[name] = (m[name][0] + dx, g[name].xMin); anchors[name] = (dx, round(min(tail, key=lambda p: p[1])[0]))
    hamza = {'uni0648': 'uni0624', 'glyph00126': 'glyph00128'}[name]; z = g[hamza]; z.components[1].x += dx; z.recalcBounds(g); m[hamza] = (m[hamza][0] + dx, z.xMin); anchors[hamza] = anchors[name]
for s in f['GPOS'].table.LookupList.Lookup[3].SubTable:
    s = getattr(s, 'ExtSubTable', s)
    for b, r in zip(s.BaseCoverage.glyphs, s.BaseArray.BaseRecord):
        if b in anchors: r.BaseAnchor[0].XCoordinate += anchors[b][0]; r.BaseAnchor[1].XCoordinate = anchors[b][1]; r.BaseAnchor[1].YCoordinate -= 24
for s in f['GPOS'].table.LookupList.Lookup[0].SubTable:         # the old, short tail let the next letter slide in close
    s = getattr(s, 'ExtSubTable', s)
    if s.Format == 1:
        for b, r in zip(s.Coverage.glyphs, s.PairSet):
            if b in anchors:
                for p in r.PairValueRecord:
                    if p.Value1: p.Value1.XPlacement = max(p.Value1.XPlacement, 0); p.Value1.XAdvance = max(p.Value1.XAdvance, 0)
    else:
        c = {s.ClassDef1.classDefs.get(b, 0) for b in anchors}; print('kerned together:', [b for b, n in s.ClassDef1.classDefs.items() if n in c])
        for n in c:
            for r in s.Class1Record[n].Class2Record:
                if r.Value1: r.Value1.XPlacement = max(r.Value1.XPlacement, 0); r.Value1.XAdvance = max(r.Value1.XAdvance, 0)
for o in OUT: f.save(o)
print({n: (m[n], g[n].xMax) for n in anchors}, anchors)
