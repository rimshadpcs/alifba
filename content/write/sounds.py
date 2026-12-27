"""Unit 7, "Long sounds": lessons 40 to 42, one a long letter (the plan: iosApp/write-letters/shapes/long.py). build.py runs this after joins.py, with its names.
A sound is a letter with its mark, and [long]: the letter after it that stretches it (بَا is Baa with Fatha, then Alif). Its clip is {the long letter's lesson}-s{letter}."""
import itertools
from joined import path as pen_path
LONG = {FATHA: ('ا', 40), KASRA: ('ي', 41), DAMMA: ('و', 42)}; MARK = {FATHA: 29, KASRA: 30, DAMMA: 31}
def snd(text):
    """'بَا' -> its letter, its mark and the long letter; 'بَ' -> no long letter; 'ب' -> it stops (Sukoon's sound)"""
    c, m = text[0], text[1:2]; s = {'letter': o_(c), 'mark': MARK[m] if m else 32}
    if len(text) > 2: assert text[2:] == LONG[m][0], text; s['long'] = o_(text[2])
    return s
def lword(clip, parts, say, means, picture):
    """A word in its sounds: كِ تَا ب"""
    parts = parts.split(); return {'clip': clip, 'text': ''.join(parts), 'parts': parts, 'say': say, 'means': means, 'picture': picture, 'sounds': [snd(p) for p in parts]}
WORDS |= {
 'baab': lword('40-word', 'بَا ب', 'baab', 'Door', 'write_join_door'), 'kitaab': lword('40-build', 'كِ تَا ب', 'kitaab', 'Book', 'write_join_book'), 'hisaan': lword('40-tap', 'حِ صَا ن', 'hisaan', 'Horse', 'write_join_horse'),
 'feel': lword('41-word', 'فِي ل', 'feel', 'Elephant', 'write_join_elephant'), 'teen': lword('41-build', 'تِي ن', 'teen', 'Figs', 'write_join_figs'), 'eed': lword('41-tap', 'عِي د', '‘eed', 'Eid', 'write_join_eid'),
 'hoot': lword('42-word', 'حُو ت', 'hoot', 'Whale', 'write_join_whale'), 'noor': lword('42-build', 'نُو ر', 'noor', 'Light', 'write_join_light'), 'toot': lword('42-tap', 'تُو ت', 'toot', 'Berries', 'write_join_berries')}
# The whole words' letters that the joining lessons don't have: another letter's shape with this one's dots, or a last letter standing alone
two = lambda x, y: [(x - 32, y), (x + 32, y)]
PENS = {'حs': (JOINED['جs'][0], [], HOW['جs']), 'فs': (JOINED['قs'][0], [(264, 60)], HOW['قs']), 'يm': (JOINED['بm'][0], two(257, 415), HOW['بm']),
        'لe': ([[(303, 330), (265, 322), (242, 292), (240, 240), (240, 60)], [(240, 60), (240, 300), (232, 372), (196, 408), (140, 412), (92, 384), (84, 330)]], [], 'Up to the top, then down and round'),
        'بs': (*JOINED['بs'], HOW['بs']), 'عs': (*JOINED['عs'], HOW['عs']), 'دe': (*JOINED['دe'], HOW['دe']), 'اe': (*JOINED['اe'], HOW['اe']), 'وe': (*JOINED['وe'], HOW['وe'])}
ALONE = {'ب': (-478, 'It starts again: down, round and up'), 'ت': (-452, 'It starts again: down, round and up')}      # how far left of the letter before it
def shift(d, dx): v = re.split(r'(-?[\d.]+)', d); v[1::4] = [f'{float(x) + dx:g}' for x in v[1::4]]; return ''.join(v)
IDS = itertools.count(1200)      # the apps remember a shape by its number, so no two words may share one
def spell(*keys):
    pen, x = [], None
    for i, k in enumerate(keys):
        if k[1] == 'i':
            dx, how = ALONE[k[0]]; dx += x; l = by_out[k[0]]; st = [{**s, 'd': shift(s['d'], dx)} for s in l['strokes']]; dots = [[round(a + dx, 1), b, r] for a, b, r in l['dots']]
        else:
            lines, ds, how = PENS[k]; dx = 0 if x is None else x - lines[0][0][0]; lines = [[p and (p[0] + dx, p[1]) for p in line] for line in lines]; x = min(line[-1][0] for line in lines)
            st = [{'d': pen_path(p), 'width': PEN} for p in lines]; dots = [[a + dx, b, 29.0] for a, b in ds]
        pen.append({'id': next(IDS), 'letter': o_(k[0]), 'form': k[1], 'strokes': st, 'dots': dots, 'how': how})
    b = box([s for p in pen for s in p['strokes']], [d for p in pen for d in p['dots']]); return [{**p, 'box': b} for p in pen]
snds = lambda s: [snd(x) for x in s.split()]
def tap(name, letters, at): letters = letters.split(); assert ''.join(letters) == WORDS[name]['text']; return {'word': name, 'letters': letters, 'at': at}
LATIN = {'س': 's', 'م': 'm', 'د': 'd', 'ن': 'n', 'ه': 'h'}
def pick(rounds, tiles): return [{'sound': snd(r), 'say': LATIN[r[0]] + {FATHA: 'aa', KASRA: 'ee', DAMMA: 'oo'}[r[1]], 'from': [o_(c) for c in tiles]} for r in rounds.split()]
sounds = [
 {'order': 40, 'unit': 7, 'name': 'Long aa', 'say': 'aa', 'mark': 29, 'long': o_('ا'), 'letter': o_('ب'), 'short': 'ba', 'stretched': 'baa', 'pages': ['pull', 'made', 'pairs', 'hear', 'play', 'tap', 'build', 'read', 'write'],
  'pairs': num('ت م س'), 'hear': snds('نَا لَ دَ سَا'), 'which': [], 'play': 'clouds', 'look': 'Look for the tall Alif!', 'pop': snds('نَ مَا بَا بِ سَا مَ تَا بُ نَا سِ'),
  'tap': [tap('baab', 'بَ ا ب', 1), tap('kitaab', 'كِ تَ ا ب', 2), tap('hisaan', 'حِ صَ ا ن', 2)], 'build': 'kitaab', 'read': 'baab', 'write': 'baab', 'pen': spell('بs', 'اe', 'بi')},
 {'order': 41, 'unit': 7, 'name': 'Long ee', 'say': 'ee', 'mark': 30, 'long': o_('ي'), 'letter': o_('ب'), 'short': 'bi', 'stretched': 'bee', 'pages': ['pull', 'made', 'pairs', 'hear', 'which', 'tap', 'play', 'build', 'read', 'write'],
  'pairs': num('م د ن'), 'hear': snds('كِ لِي رِي فِ'), 'which': pick('سِي مَا دِي نَا', 'اي'), 'play': 'frog', 'look': 'Look for Yaa after!', 'pop': snds('سَا بِ مِي نِي تَا دِي نِ مَا بِي لِ'),
  'tap': [tap('feel', 'فِ ي ل', 1), tap('teen', 'تِ ي ن', 1), tap('eed', 'عِ ي د', 1)], 'build': 'teen', 'read': 'feel', 'write': 'feel', 'pen': spell('فs', 'يm', 'لe')},
 {'order': 42, 'unit': 7, 'name': 'Long oo', 'say': 'oo', 'mark': 31, 'long': o_('و'), 'letter': o_('ب'), 'short': 'bu', 'stretched': 'boo', 'pages': ['pull', 'made', 'pairs', 'hear', 'which', 'tap', 'play', 'build', 'read', 'write'],
  'pairs': num('ز ط ه'), 'hear': snds('حُو صُ خُو يُ'), 'which': pick('نُو مِي سَا هُو', 'ايو'), 'play': 'cars', 'look': 'Look for Waaw after!', 'pop': snds('نُو نِي بُ هُو سَا زُو مِي هُ بُو تَا'),
  'tap': [tap('hoot', 'حُ و ت', 1), tap('toot', 'تُ و ت', 1), tap('noor', 'نُ و ر', 1)], 'build': 'noor', 'read': 'hoot', 'write': 'hoot', 'pen': spell('حs', 'وe', 'تi')}]
# Its review chest (iosApp/write-letters/shapes/long_chest.py). fits: a word with its long letter missing, one of [from]. In sound_catch and sound_feed the long ones are
# those with a long letter; the three to catch are one Alif, one Yaa and one Waaw. sound_out isn't a question: the caterpillar that grew at the top comes out as a butterfly.
sounds_review = [
    {'kind': 'sound_hear', 'rounds': snds('بِي نُو بَا نِي')},
    {'kind': 'sound_fits', 'fits': [tap('feel', 'فِ ي ل', 1), tap('kitaab', 'كِ تَ ا ب', 2), tap('noor', 'نُ و ر', 1), tap('toot', 'تُ و ت', 1)], 'from': [o_(c) for c in 'ايو']},
    {'kind': 'sound_catch', 'look': 'Alif, Yaa or Waaw!', 'rounds': snds('مَا سَ نِي هُ بُو مِ نَ')},
    {'kind': 'sound_feed', 'rounds': snds('سَ هُ خُو مَا مِ فِي')},
    {'kind': 'sound_match', 'read': [['feel', 'baab', 'noor'], ['teen', 'kitaab', 'hoot']]},
    {'kind': 'join_whole', 'word': 'eed', 'pen': spell('عs', 'يm', 'دe')},
    {'kind': 'sound_out'}]
# Every sound said must have been made: the short ones are the marks' own clips
if os.environ.get('SAY'):
    need = {f"{ {29: 40, 30: 41, 31: 42}[s['mark']] if 'long' in s else s['mark'] }-s{s['letter']:02d}" for l in sounds for s in l['hear'] + l['pop'] + [w['sound'] for w in l['which']] + [x for w in (l['build'], l['read']) for x in WORDS[w]['sounds']] + [{'letter': n, 'mark': l['mark'], **x} for n in l['pairs'] + [l['letter']] for x in ({}, {'long': 1})] + [r for q in sounds_review for r in q.get('rounds', [])] + [{**r, 'mark': m, 'long': 1} for r in sounds_review[0]['rounds'] for m in (29, 30, 31)]}
    print('not made yet:', sorted(need - set(json.load(open(D + '/voice.json'))['clips'])))
