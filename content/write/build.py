"""Builds write_letters.json, the one file both apps' Write tabs read: the 28 letters, how each is written, what each
lesson step asks, and the little marks after them. Letters and sounds come from handoff-letters.json; the strokes from letter-strokes.json (drawn over Baloo
Bhaijaan 2, sheet in iosApp/write-letters); the picture-letters from shapes/.

    python3 build.py     ->  app/src/main/assets/write/write_letters.json, and the iOS copy
"""
import json, math, os, re
D = os.path.dirname(os.path.abspath(__file__))
IOS = '/Users/rimshad/Documents/iosApp/Alifba/Alifba/Features/Write/Data/write_letters.json'
ANDROID = os.path.join(D, '../../app/src/main/assets/write/write_letters.json')
src = json.load(open(D + '/handoff-letters.json')); ink = {l['letter']: l for l in json.load(open(D + '/letter-strokes.json'))['letters']}
# What each letter's picture is, and how much of the letter's numbers its square covers (shapes/export.py)
SHAPES = json.load(open(D + '/shapes/shapes.json'))
FREE = 3
GAMES = ['bubbles', 'frog', 'clouds', 'lantern', 'cars', 'koi', 'basket']
ALIKE = {'ا': 'لدب', 'ب': 'تثن', 'ت': 'بثن', 'ث': 'تبش', 'ج': 'حخع', 'ح': 'جخع', 'خ': 'جحغ', 'د': 'ذرو', 'ذ': 'دزر', 'ر': 'زدو', 'ز': 'رذن', 'س': 'شصب', 'ش': 'سثض', 'ص': 'ضسط', 'ض': 'صظش',
         'ط': 'ظصك', 'ظ': 'طضذ', 'ع': 'غحج', 'غ': 'عخف', 'ف': 'قوغ', 'ق': 'فون', 'ك': 'لدط', 'ل': 'كان', 'م': 'هوص', 'ن': 'بتق', 'ه': 'موص', 'و': 'رفق', 'ي': 'بسن'}
WHERE = {'ب': ('below', 'one dot below'), 'ت': ('above', 'two dots on top'), 'ث': ('above', 'three dots on top'), 'ج': ('inside', 'the dot inside'), 'خ': ('above', 'the dot on top'), 'ذ': ('above', 'the dot on top'),
         'ز': ('above', 'the dot on top'), 'ش': ('above', 'three dots on top'), 'ض': ('above', 'the dot on top'), 'ظ': ('above', 'the dot on top'), 'غ': ('above', 'the dot on top'), 'ف': ('above', 'one dot on top'),
         'ق': ('above', 'two dots on top'), 'ن': ('above', 'the dot on top'), 'ي': ('below', 'two dots below')}
def points(d):
    v = [float(x) for x in re.findall(r'-?[\d.]+', d)]; a = v[:2]; out = [a]
    for i in range(2, len(v), 6):
        b, c, e = v[i:i+2], v[i+2:i+4], v[i+4:i+6]
        for k in range(1, 13):
            t = k / 12; out.append([(1-t)**3*a[j] + 3*t*(1-t)**2*b[j] + 3*t*t*(1-t)*c[j] + t**3*e[j] for j in (0, 1)])
        a = e
    return out
def box(strokes, dots):
    xs = [(x - s['width']/2, x + s['width']/2, y - s['width']/2, y + s['width']/2) for s in strokes for x, y in points(s['d'])] + [(x-r, x+r, y-r, y+r) for x, y, r in dots]
    return [round(min(q[0] for q in xs)), round(min(q[2] for q in xs)), round(max(q[1] for q in xs)), round(max(q[3] for q in xs))]
def middle(dots): return [round((min(d[0] for d in dots) + max(d[0] for d in dots)) / 2, 1), round((min(d[1] for d in dots) + max(d[1] for d in dots)) / 2, 1)]
L = src['letters']; by = {l['letter']: l for l in L}; out = []
# Letters that share one picture, apart from what stands in for the dots. Kaaf is a dinosaur too, so it never stands beside jeem's.
def same(m): return 'jeem' if m == 'ك' else by[m]['shapeFamily'] if by[m]['shapeFamily'] not in (None, 'fa') else m
for i, l in enumerate(L):
    c = l['letter']; k = ink[c]; fam = [m['letter'] for m in L if l['shapeFamily'] and m['shapeFamily'] == l['shapeFamily']]
    body = box(k['strokes'], []); dots = k['dots']; o = {'order': l['order'], 'unit': l['unit'], 'letter': c, 'name': l['name'], 'sound': l['sound'], 'free': l['order'] <= FREE,
         **SHAPES[i], 'strokes': k['strokes'], 'dots': dots, 'box': box(k['strokes'], dots)}
    if fam:
        # Every place a family member keeps its dots, on this letter's body, and one wrong place when there is only one
        slots = {}
        for m in fam:
            if m in WHERE: slots.setdefault(WHERE[m][0], middle(ink[m if l['shapeFamily'] != 'fa' else c]['dots']))
        if len(slots) < 2: slots['below'] = [round((body[0] + body[2]) / 2, 1), body[3] + 52]
        has = sorted({len(ink[m]['dots']) for m in fam if m in WHERE}); dotted = [m for m in fam if m in WHERE]
        show = dots or ink[dotted[-1]]['dots']
        o['detective'] = {'slots': [{'id': a, 'x': p[0], 'y': p[1]} for a, p in slots.items()], 'answer': WHERE[c][0] if c in WHERE else None, 'pieces': has,
            # A letter without dots starts with its sibling's, for the child to take away
            'extraDots': [] if dots else show, 'from': None if dots else dotted[-1], 'family': [{'letter': m, 'label': WHERE[m][1].replace('the dot', 'dot') if m in WHERE else 'no dot'} for m in fam],
            'box': [min(body[0], *(d[0] - d[2] - 14 for d in show), *(p[0] - 62 for p in slots.values())), min(body[1], *(d[1] - d[2] - 14 for d in show), *(p[1] - 62 for p in slots.values())), max(body[2], *(d[0] + d[2] + 14 for d in show), *(p[0] + 62 for p in slots.values())), max(body[3], *(d[1] + d[2] + 14 for d in show), *(p[1] + 62 for p in slots.values()))]}
        plain = next((m for m in fam if m not in WHERE), None); w = WHERE.get(c, (None, ''))[1]; w = w.replace('the dot', 'a dot'); w = w[:1].upper() + w[1:]
        o['detective']['done'] = (f'{w} turns {plain} into {c}.' if plain and c in WHERE else f'{w} make{"s" if len(dots) == 1 else ""} {c}.' if c in WHERE else f'No dots: that’s {c}.')
        if plain and len(dots) > 1: o['detective']['done'] = o['detective']['done'].replace(' turns ', ' turn ')
    if c in WHERE: o['look'] = f'Look for {WHERE[c][1]}!'
    elif fam: o['look'] = 'Look for no dots!'
    o['lookalikes'] = list(ALIKE[c])
    # Other pictures to choose from: the same one with other dots, if there is one, and two that are quite different. Letters
    # already met come first (the nearest ones), then later ones.
    order = [m['letter'] for m in reversed(L[:i])] + [m['letter'] for m in L[i+1:]]; pick = [m for m in order if same(m) == same(c) and c != 'ك' and m != 'ك'][:1]
    for m in order[::2] + order[1::2]:
        if len(pick) < 3 and same(m) not in [same(c)] + [same(q) for q in pick]: pick.append(m)
    o['otherPictures'] = [by[m]['order'] for m in pick]
    # Two games a lesson, in order round the seven: 1 and 2, then 3 and 4... Neighbours never share one, and each comes back after three or four lessons. Koi and basket stay in this
    # order: both ask to "catch every", and only the basket can open with the letter's name instead. The pages: iosApp/write-letters/shapes/plays.py.
    o['plays'] = [GAMES[(i * 2) % 7], GAMES[(i * 2 + 1) % 7]]; out.append(o)
def review(u):
    ls = [o for o in out if o['unit'] == u]; n = len(ls); f = [o for o in ls if 'detective' in o]; q = lambda kind, o: {'kind': kind, 'letter': o['order']}
    return [q('trace', ls[0] if u > 1 else ls[1]), q('picture', ls[n // 2]), q('bubbles', ls[-1]), q('dots', f[-1] if f[-1] is not ls[-1] else f[0]), q('letter', ls[1]), q('trace', ls[-2])]
TITLES = {1: ('First letters', 'Alif to Khaa')}
units = [{'id': u['id'], 'label': f'UNIT {u["id"]}' + (': FIRST LETTERS' if u['id'] == 1 else ''), 'title': u['title'].split('· ')[-1], 'review': review(u['id'])} for u in src['units']]
# After the letters, unit 5: the little marks, one lesson a mark (never letter by letter again). The plan: iosApp/write-letters/shapes/fatha.py.
# A mark with no lesson yet shows on the path as "soon". order carries on from the letters, so a mark's spoken lines are 29-meet, 29-s03 (Taa with it).
FATHA, KASRA, DAMMA, SUKOON = '\u064e', '\u0650', '\u064f', '\u0652'
def above(c):
    """Where a mark over a letter sits: over its middle, but over the head of Raa, Zay and Waaw, whose tail runs far to the left"""
    if c == 'و': return 259
    b = by_out[c]; return float(b['strokes'][0]['d'][1:].split()[0]) - 8 if c in 'رز' else (b['box'][0] + b['box'][2]) / 2
def on(c, below=False):
    """The mark's line over (or under) a letter in the letter's own numbers, written from its upper right, and what letter and mark cover together"""
    a, t, r, b = by_out[c]['box']; x = (a + r) / 2 if below else above(c); y = b + 62 if below else t - 62; p, q = (x + 46, y - 16), (x - 46, y + 16); n = lambda u, v, k: f'{u[0] + (v[0] - u[0]) * k:.1f} {u[1] + (v[1] - u[1]) * k:.1f}'
    return {'letter': by_out[c]['order'], 'stroke': {'d': f'M{n(p, q, 0)} C{n(p, q, 1/3)} {n(p, q, 2/3)} {n(p, q, 1)}', 'width': 30}, 'box': [min(a, round(x - 74)), min(t, round(y - 44)), max(r, round(x + 74)), max(b, round(y + 44))]}
# Damma keeps the short foot Waaw had before its tail grew
TINY = 'M306 329 C292.3 329.3 278.7 332.5 265 330 C250.1 327.3 230.7 322.1 220 312 C209.8 302.4 201.5 285.2 201 272 C200.5 259.5 206.4 243.7 215 235 C223.8 226.1 241.1 219.9 254 220 C266.8 220.1 282.5 226.6 292 235 C301.4 243.3 306.8 257.4 311 270 C315.3 283 316.8 297.9 317 312 C317.2 326.2 316.1 341.3 312 355 C307.8 369 300.7 383.8 292 395 C283.8 405.6 273.1 415.2 262 421 C251.6 426.5 239.4 429.7 228 430 C216.7 430.3 205.3 425.3 194 423'
def curl(c, k=.42, width=29):
    """Damma on a letter: a little Waaw (TINY, made k as big), its foot just above the letter"""
    a, t, r, b = by_out[c]['box']; x, y = above(c), t - 22; n = re.findall(r'[MC]|-?[0-9.]+', TINY); d, i = [], 0
    for v in n:
        if v in 'MC': d.append(v); continue
        d.append(f'{x + (float(v) - 255) * k:.1f}' if i % 2 == 0 else f'{y + (float(v) - 458) * k:.1f}'); i += 1
    box = [min(a, x - 90 * k), y - 266 * k, max(r, x + 90 * k), b]
    return {'letter': by_out[c]['order'], 'stroke': {'d': ' '.join(d).replace('M ', 'M').replace('C ', 'C'), 'width': width}, 'box': [round(v) for v in box]}
def loop(c, r=30, width=26, gap=34):
    """Sukoon over a letter: a little circle, written from its top round to the left"""
    a, t, e, b = by_out[c]['box']; x, y, q = above(c), t - r - gap, r * .5523; n = lambda *v: ' '.join(f'{i:.1f}' for i in v)
    d = f'M{n(x, y - r)} C{n(x - q, y - r, x - r, y - q, x - r, y)} C{n(x - r, y + q, x - q, y + r, x, y + r)} C{n(x + q, y + r, x + r, y + q, x + r, y)} C{n(x + r, y - q, x + q, y - r, x, y - r)}'
    return {'letter': by_out[c]['order'], 'stroke': {'d': d, 'width': width}, 'box': [round(v) for v in (min(a, x - r - width), y - r - width / 2 - 6, max(e, x + r + width), b)]}
by_out = {o['letter']: o for o in out}; num = lambda s: [by_out[c]['order'] for c in s.split()]
A, I_, U, X, NO = (29, FATHA), (30, KASRA), (31, DAMMA), (32, SUKOON), (0, '')     # a mark's order and its sign; NO: a bare letter
said = lambda *cs: [{'letter': by_out[c]['order'], 'mark': m[0]} for c, m in cs]     # letters with their marks
drift = lambda *cs: [{'letter': by_out[c]['order'], 'mark': m[1]} for c, m in cs]    # what floats or swims past: bare letters too
fatha = {
    # The lesson's pages in order (WriteMarkPage in both apps)
    'pages': ['same', 'meet', 'every', 'tell', 'put', 'write', 'pop', 'hear', 'read'],
    'look': 'Look for the line on top!', 'meet': num('ب')[0], 'on': [on(c) for c in 'بتسكلمن'], 'put': num('ت س ك'), 'write': num('ل م ن'),
    # The opening (fatha_open.py): all four marks on the meet letter, how to say this one, then the letters it's heard on
    'tip': 'Open your mouth wide', 'every': num('ب ت س'),
    # Which one do you hear? The same letter with two marks, the right mark first. Fatha isn't always right, so orange can't be the answer every time.
    'tell': [said(('ب', A), ('ب', I_)), said(('ت', I_), ('ت', A)), said(('س', A), ('س', I_))],
    # Bubbles in this order, over and over: right, then a letter with no mark or with a line below
    'pop': drift(('ت', A), ('س', NO), ('ب', I_), ('م', A), ('ل', NO), ('د', A), ('ن', I_), ('ك', NO), ('س', A), ('ت', I_)),
    # Each round's right one first
    'hear': [said(*((c, A) for c in r)) for r in ('نسمد', 'تبكس', 'لكمب')],
    'word': {'sounds': said(('ك', A), ('ت', A), ('ب', A)), 'text': 'كَتَبَ', 'say': 'kataba', 'means': 'He wrote', 'picture': 'write_shape_01'}}
# Lesson 30 (iosApp/write-letters/shapes/kasra.py): the line they know slides from on top to below, the koi stream in place of the
# bubbles, and the last listening page asks for the letter and its mark together
kasra = {
    'pages': ['slide', 'meet', 'every', 'tell', 'put', 'write', 'koi', 'hear', 'read'],
    'look': 'Look for the line below!', 'meet': num('ب')[0], 'on': [on(c, True) for c in 'بشرفكند'], 'put': num('ش ر ف'), 'write': num('ك ن د'),
    'tip': 'Smile wide', 'every': num('ب ت س'),
    'tell': [said(('م', I_), ('م', A)), said(('ن', A), ('ن', I_)), said(('ل', I_), ('ل', A))],
    'pop': drift(('د', I_), ('س', A), ('ك', NO), ('ل', I_), ('ن', A), ('م', I_), ('ر', NO), ('ت', A), ('ف', I_), ('ب', A)),
    'hear': [said(('ر', I_), ('ر', A), ('ش', I_), ('ش', A)), said(('ك', A), ('ك', I_), ('م', A), ('م', I_)), said(('د', I_), ('د', A), ('ل', I_), ('ل', A))],
    'word': {'sounds': said(('ش', A), ('ر', I_), ('ب', A)), 'text': 'شَرِبَ', 'say': 'shariba', 'means': 'He drank', 'picture': 'write_word_30'}}
# Lesson 31 (iosApp/write-letters/shapes/damma.py): Damma is a tiny Waaw, so big Waaw shrinks onto Baa. From there a new group of letters.
# writeOn: on the writing page Damma is a bit bigger, as the curl is too small for a finger, and the whole letter still shows
damma = {
    'pages': ['shrink', 'meet', 'every', 'tell', 'put', 'write', 'pop', 'hear', 'read'],
    'look': 'Look for the tiny Waaw!', 'meet': num('ب')[0], 'on': [curl(c) for c in 'بذجحهزي'], 'put': num('ذ ج ح'), 'write': num('ه ز ي'),
    'writeOn': [curl(c, .6, 38) for c in 'هزي'],
    'tip': 'Make your lips round', 'every': num('ج ز ه'),
    'tell': [said(('ي', U), ('ي', A)), said(('خ', A), ('خ', U)), said(('ح', U), ('ح', I_))],
    'pop': drift(('ح', U), ('ز', A), ('و', NO), ('خ', U), ('ي', I_), ('ذ', U), ('ه', NO), ('ج', A), ('ز', U), ('ذ', I_)),
    'hear': [said(('ه', U), ('ه', A), ('ه', I_), ('ي', U)), said(('ز', I_), ('ز', U), ('ز', A), ('ذ', I_)), said(('ج', U), ('ج', A), ('ج', I_), ('خ', U))],
    'word': {'sounds': said(('ه', U), ('و', A)), 'text': 'هُوَ', 'say': 'huwa', 'means': 'He', 'picture': 'write_word_31'}}
# Lesson 32 (iosApp/write-letters/shapes/sukoon.py): Baa hops with Fatha, "ba, ba, ba", until the little circle makes it stand still. Never a
# stretched "baaa": the long aa is lesson 40. A last group of letters, the koi again, and four cards with every mark on one letter.
sukoon = {
    'pages': ['stop', 'meet', 'every', 'tell', 'put', 'write', 'koi', 'hear', 'read'],
    'look': 'Look for the circle!', 'meet': num('ب')[0], 'on': [loop(c) for c in 'بطضقظص'], 'put': num('ط ض ظ'), 'write': num('ق ظ ص'),
    'writeOn': [loop(c, 70, 44, 42) for c in 'قظص'],
    'tip': 'Say it and stop', 'every': num('ص ط ق'),
    'tell': [said(('ق', X), ('ق', A)), said(('ص', I_), ('ص', X)), said(('ط', X), ('ط', U))],
    'pop': drift(('ص', X), ('ط', A), ('ق', NO), ('ض', X), ('ص', U), ('ق', X), ('ط', I_), ('ض', NO), ('ظ', X), ('ض', A)),
    'hear': [said(('ص', X), ('ص', A), ('ص', I_), ('ص', U)), said(('ط', A), ('ط', X), ('ط', I_), ('ط', U)), said(('ق', X), ('ق', A), ('ق', I_), ('ق', U))],
    'word': {'sounds': said(('ق', U), ('ل', X)), 'text': 'قُلْ', 'say': 'qul', 'means': 'Say', 'picture': 'write_word_32'}}
marks = [{'order': 29 + i, 'unit': 5, 'name': n, 'mark': m, 'sound': s, 'colour': c, **({'lesson': k} if k else {})} for i, (n, m, s, c, k) in enumerate((
    ('Fatha', FATHA, 'a', 'F2862E', fatha), ('Kasra', KASRA, 'i', '8B5CF6', kasra), ('Damma', DAMMA, 'u', '0FA3B1', damma), ('Sukoon', SUKOON, '', 'E0569B', sukoon)))]
# Its review chest (iosApp/write-letters/shapes/chest.py): six questions with all four marks mixed. rounds: each round's right answer, a letter with a
# mark; a word's round is its first letter with the lesson's mark. on: for "Give it the right mark", that mark on that letter.
marks_review = [
    {'kind': 'mark_faces', 'rounds': said(('ب', U), ('ب', A), ('ب', X), ('ب', I_))},
    # Damma had bubbles in its own lesson, so here it is the koi
    {'kind': 'mark_koi', 'mark': 31, 'look': 'Look for tiny Waaw!', 'pop': drift(('ص', I_), ('ز', U), ('ج', U), ('ق', X), ('ك', A), ('ه', U), ('ش', I_), ('ذ', U), ('ط', X), ('م', A))},
    {'kind': 'mark_give', 'rounds': said(('م', A), ('ط', X), ('ص', I_), ('ق', U)), 'on': [on('م'), loop('ط'), on('ص', True), curl('ق')]},
    {'kind': 'mark_hear', 'rounds': said(('ب', I_), ('ب', X), ('ب', U))},
    {'kind': 'mark_write', 'rounds': said(('ل', A), ('د', I_), ('ه', U), ('ص', X))},
    {'kind': 'mark_words', 'rounds': [{'letter': m['lesson']['word']['sounds'][0]['letter'], 'mark': m['order']} for m in (marks[2], marks[0], marks[3], marks[1])]}]
units.append({'id': 5, 'label': 'UNIT 5', 'title': 'Little marks', 'review': marks_review})
# Unit 6: the letters joined up, in joins.py
import sys; sys.dont_write_bytecode = True; sys.path.insert(0, D); exec(compile(open(D + '/joins.py').read(), 'joins.py', 'exec'))
units.append({'id': 6, 'label': 'UNIT 6', 'title': 'Letters join up', 'review': joins_review})
# Unit 7: the long sounds, in sounds.py
exec(compile(open(D + '/sounds.py').read(), 'sounds.py', 'exec'))
units.append({'id': 7, 'label': 'UNIT 7', 'title': 'Long sounds', 'review': sounds_review})
# Unit 8: Shadda and the doubled marks, and its review chest, in doubles.py
exec(compile(open(D + '/doubles.py').read(), 'doubles.py', 'exec'))
units.append({'id': 8, 'label': 'UNIT 8', 'title': 'Doubles', 'review': doubles_review})
# Unit 9: tied Taa, Hamza, "the", little words and the first sentence, and its review chest, in firsts.py
exec(compile(open(D + '/firsts.py').read(), 'firsts.py', 'exec'))
units.append({'id': 9, 'label': 'UNIT 9', 'title': 'First words', 'review': firsts_review})
# The spoken lines in Storage: clips are fetched from {path}audio/{clip}.mp3 the first time and kept
voice = json.load(open(D + '/voice.json')); voice.pop('about')
data = {'about': 'Made by content/write/build.py. The same file in both apps.', 'voice': voice, 'units': units, 'letters': out, 'marks': marks, 'shapes': shapes, 'words': WORDS, 'joins': joins, 'sounds': sounds, 'doubles': doubles, 'firsts': firsts, 'signs': SIGNS}
for f in (IOS, ANDROID):
    os.makedirs(os.path.dirname(f), exist_ok=True); json.dump(data, open(f, 'w'), ensure_ascii=False, separators=(',', ':'))
for o in out: print(o['letter'], o['shape'], [out[n-1]['letter'] for n in o['otherPictures']], (o.get('detective') or {}).get('pieces'), [s['id'] for s in (o.get('detective') or {}).get('slots', [])], (o.get('detective') or {}).get('done'), o['box'])
print([[(q['kind'], out[q['letter']-1]['letter'] if 'letter' in q else len(q.get('rounds') or q.get('pop') or [v for v in [*q.values(), []] if isinstance(v, list)][0])) for q in u['review']] for u in units])
print([(m['order'], m['name'], 'lesson' in m) for m in marks])
