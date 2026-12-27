"""Unit 8, "Doubles": lessons 43 to 46 (the plan: iosApp/write-letters/shapes/doubles.py). build.py runs this after sounds.py, with its names.
Shadda is a letter said twice: [times] 2, against [times] 1, both said after a small "a" so the ear can tell ("aba", "abba"). Tanween is a mark written twice: [bell], it ends
in "n". [said]: the clip, as these aren't a letter with one mark. Marks are pen strokes round their own middle, SIGNS, put where a page needs them."""
SHADDA, TAN = 'ّ', {FATHA: 'ً', KASRA: 'ٍ', DAMMA: 'ٌ'}; UNTAN = {v: k for k, v in TAN.items()}
VOWEL = {FATHA: ('43', 's'), KASRA: ('44', 'i'), DAMMA: ('44', 'u')}; RING = {FATHA: ('45', 's'), KASRA: ('46', 'i'), DAMMA: ('46', 'u')}
def dsnd(text):
    """'بَّ' said twice; '1بَ' said once after "a"; 'بًا' with the bell; anything else is a sound of unit 5 or 7"""
    once = text[0] == '1'; text = text.lstrip('1'); c, m = text[0], text[1:]; n = o_(c)
    if once: return {'letter': n, 'mark': MARK[m], 'times': 1, 'said': f'43-o{n:02d}'}
    if SHADDA in m: v = m.replace(SHADDA, ''); a, b = VOWEL[v]; return {'letter': n, 'mark': MARK[v], 'times': 2, 'said': f'{a}-{b}{n:02d}'}
    if m[:1] in UNTAN: v = UNTAN[m[0]]; assert m[1:] == ('ا' if v == FATHA else ''), text; a, b = RING[v]; return {'letter': n, 'mark': MARK[v], 'bell': True, 'said': f'{a}-{b}{n:02d}'}
    return snd(text)
dsnds = lambda s: [dsnd(x) for x in s.split()]
# Inside a word a doubled letter comes after its own vowel, so there it has a clip of its own
INSIDE = {'مَّا': '43-maa', 'فَّا': '43-faa', 'بُّ': '44-bbu', 'لِّ': '44-lli'}
def dword(clip, parts, say, means, picture):
    parts = parts.split(); out_ = []
    for p in parts:
        if SHADDA in p: v = next(x for x in p if x in MARK); s = {'letter': o_(p[0]), 'mark': MARK[v], 'times': 2, 'said': INSIDE.get(p, clip), **({'long': o_('ا')} if p[-1] == 'ا' else {})}
        elif p[1:2] == SUKOON: s = {'letter': o_(p[0]), 'mark': 32}
        else: s = dsnd(p)
        out_.append(s)
    return {'clip': clip, 'text': ''.join(parts), 'parts': parts, 'say': say, 'means': means, 'picture': picture, 'sounds': out_}
WORDS |= {
 'sullam': dword('43-ladder', 'سُ لَّ م', 'sullam', 'Ladder', 'write_join_ladder'), 'rummaan': dword('43-build', 'رُ مَّا ن', 'rummaan', 'Pomegranate', 'write_join_pomegranate'), 'tuffaah': dword('43-word', 'تُ فَّا ح', 'tuffaah', 'Apple', 'write_join_apple'),
 'muallim': dword('44-word', 'مُ عَ لِّ م', 'mu‘allim', 'Teacher', 'write_join_teacher'), 'yuhibbu': dword('44-build', 'يُ حِ بُّ', 'yuhibbu', 'He loves', 'write_join_loves'), 'yashummu': dword('44-smells', 'يَ شُ مُّ', 'yashummu', 'He smells', 'write_join_smells'),
 'shukran': dword('45-word', 'شُ كْ رًا', 'shukran', 'Thank you', 'write_join_thanks'), 'marhaban': dword('45-build', 'مَ رْ حَ بًا', 'marhaban', 'Hello', 'write_join_hello'), 'afwan': dword('45-welcome', 'عَ فْ وًا', '‘afwan', 'You’re welcome', 'write_join_welcome'),
 'baytun': dword('46-word', 'بَ يْ تٌ', 'baytun', 'A house', 'write_join_house'), 'baytin': dword('46-baytin', 'بَ يْ تٍ', 'baytin', 'A house', 'write_join_house'), 'baytan': dword('46-baytan', 'بَ يْ تًا', 'baytan', 'A house', 'write_join_house'),
 'qamarun': dword('46-moon', 'قَ مَ رٌ', 'qamarun', 'A moon', 'write_join_moon'), 'shamsun': dword('46-sun', 'شَ مْ سٌ', 'shamsun', 'A sun', 'write_join_sun'), 'qalbun': dword('46-heart', 'قَ لْ بٌ', 'qalbun', 'A heart', 'write_join_heart')}
# ---- marks as pen strokes round (0, 0): Shadda from its right, a tiny Waaw, one line, a little circle
PATHS = {'shadda': 'M46 -24 C50 8 24 20 14 2 C10 -6 8 -12 8 -20 C8 4 -12 22 -26 8 C-36 -2 -40 -14 -44 -32', 'damma': 'M14 -4 C10 -22 -14 -18 -12 -2 C-10 12 12 10 14 -4 C18 16 4 28 -18 30',
         'line': 'M42 -14 C14 -5 -14 5 -42 14', 'circle': 'M0 -20 C-11 -20 -20 -11 -20 0 C-20 11 -11 20 0 20 C11 20 20 11 20 0 C20 -11 11 -20 0 -20'}
def put_(name, x, y, width, k=1):
    v = re.split(r'(-?[\d.]+)', PATHS[name]); n = [float(a) for a in v[1::2]]; v[1::2] = [f'{round(a * k + (x, y)[i % 2], 1):g}' for i, a in enumerate(n)]; return {'d': ''.join(v), 'width': width}
SIGNS = {'shadda': [put_('shadda', 0, 0, 13)], 'fatha': [put_('line', 0, 0, 20)], 'kasra': [put_('line', 0, 0, 20)], 'damma': [put_('damma', 0, -6, 15, 1.5)],
         'fathas': [put_('line', 0, -20, 18, .9), put_('line', 0, 20, 18, .9)], 'kasras': [put_('line', 0, -20, 18, .9), put_('line', 0, 20, 18, .9)], 'dammas': [put_('damma', 26, -4, 13, 1.1), put_('damma', -20, -4, 13, 1.1)]}
def on_line(strokes): return [(float(a), float(b)) for s in strokes for a, b in re.findall(r'(-?[\d.]+) (-?[\d.]+)(?= C|$)', s['d'])]
def round_(letters, strokes, edge=0, slot=None):
    """The box round a letter and what goes on it"""
    b = box(strokes + [s for l in letters for s in l['strokes']], [d for l in letters for d in l['dots']])
    if slot: b = [min(b[0], slot[0]), min(b[1], slot[1]), max(b[2], slot[0] + slot[2]), max(b[3], slot[1] + slot[3])]
    return [round(b[0] - edge), round(b[1] - edge), round(b[2] + edge), round(b[3] + edge)]
MIDDLE = {'ب': 262, 'ل': 300, 'ن': 249, 'س': 330, 'م': 255}
def shadda_on(c): s = put_('shadda', MIDDLE[c], by_out[c]['box'][1] - 100, 24, 1.9); return {'id': next(IDS), 'letter': o_(c), 'form': 'i', 'strokes': [s], 'dots': [], 'box': round_([by_out[c]], [s]), 'how': 'Down, up, down, up'}
def kasra_on(c):
    x, y = MIDDLE[c], by_out[c]['box'][1] - 66; s, l, slot = put_('shadda', x, y - 92, 22, 1.5), put_('line', x, y, 28, 1.2), [x - 78, y - 38, 156, 76]
    return {'letter': o_(c), 'mark': 30, 'sign': 'kasra', 'there': [{**s, 'colour': '3E6BF5'}], 'second': l, 'slot': slot, 'box': round_([by_out[c]], [s, l], slot=slot), 'sound': dsnd(c + SHADDA + KASRA)}
def twice_on(m):
    name, col, a, b, slot = {29: ('line', 'F2862E', (262, 98), (262, 24), (176, -20, 172, 78)), 30: ('line', '8B5CF6', (262, 506), (262, 580), (176, 546, 172, 78)), 31: ('damma', '0FA3B1', (306, 100), (214, 100), (168, 56, 96, 104))}[m]
    w, k = (28, 1.25) if name == 'line' else (18, 1.7); s, l = put_(name, *a, w, k), put_(name, *b, w, k); sign = {29: FATHA, 30: KASRA, 31: DAMMA}[m]
    return {'letter': o_('ب'), 'mark': m, 'sign': {29: 'fatha', 30: 'kasra', 31: 'damma'}[m], 'there': [{**s, 'colour': col}], 'second': l, 'slot': list(slot), 'box': round_([by_out['ب']], [s, l], slot=slot), 'sound': dsnd('ب' + TAN[sign] + ('ا' if m == 29 else '')), 'say': {29: 'ban', 30: 'bin', 31: 'bun'}[m]}
# ---- whole words, then their marks: the ones that come by themselves (faint), then the ones to write
PENS |= {'تs': (JOINED['بs'][0], two(270, 118), HOW['بs']), 'فm': (JOINED['قm'][0], [(256, 108)], HOW['قm']), 'مs': (*JOINED['مs'], HOW['مs']), 'عm': (*JOINED['عm'], HOW['عm']), 'مe': (*JOINED['مe'], HOW['مe']), 'رe': (*JOINED['رe'], HOW['رe']),
         'لm': ([[(335, 330), (284, 324), (262, 296), (260, 240), (260, 60)], [(260, 60), (260, 250), (254, 300), (230, 326), (180, 331)]], [], 'Up to the top, then back down and on'),
         'شs': (JOINED['سs'][0], two(292, 128) + [(292, 76)], HOW['سs']), 'كm': ([[(345, 330), (290, 330), (262, 322), (238, 292), (190, 226), None, (300, 108)], [(262, 322), (220, 331), (130, 331)]], [], 'Up and lean back, then slide on'),
         'تe': (JOINED['بe'][0], two(sum(min(p[0] for p in l if p) + max(p[0] for p in l if p) for l in JOINED['بe'][0][:1]) / 2 - 10, 170), HOW['بe'])}
ALONE |= {'ح': (-430, 'It starts again: across, then a big bowl'), 'ا': (-330, 'It starts again: straight down')}
def last(line, pen, faint, strokes, sign, small, big):
    b = box([s for p in pen for s in p['strokes']] + faint + strokes, [d for p in pen for d in p['dots']])
    for p in pen: p['box'] = b
    return {'line': line, 'sign': sign, 'small': small, 'big': big, 'faint': faint, 'pen': {'id': next(IDS), 'letter': pen[-1]['letter'], 'form': 'i', 'strokes': strokes, 'dots': [], 'box': b, 'how': big}}
mean = lambda v: sum(v) / len(v); xs = lambda p: [a for a, _ in on_line(p['strokes'])]
def end43():
    pen = spell('تs', 'فm', 'اe', 'حi'); x = pen[1]['dots'][0][0]; t = mean([d[0] for d in pen[0]['dots']])
    return pen, last('43-last', pen, [put_('damma', t + 4, 34, 17, 1.15), put_('line', x, -84, 22)], [put_('shadda', x, 12, 22, 1.35)], 'shadda', 'Last, the Shadda', 'On top of Faa: down, up, down, up')
def end44():
    pen = spell('مs', 'عm', 'لm', 'مe'); x = min(a for a, b in on_line(pen[2]['strokes'][:1]))
    return pen, last('43-last', pen, [put_('damma', mean(xs(pen[0])) + 14, 140, 17, 1.15), put_('line', mean(xs(pen[1])) + 6, 130, 22), put_('line', x, 6, 22)], [put_('shadda', x, -70, 22, 1.35)], 'shadda', 'Last, the Shadda', 'On top of Laam: down, up, down, up')
def end45():
    pen = spell('شs', 'كm', 'رe', 'اi'); x = max(xs(pen[2])) - 80; s = pen[0]['dots'][2][0]; c = max(xs(pen[1])) - 70
    return pen, last('45-last', pen, [put_('damma', s + 4, -6, 17, 1.15), put_('circle', c, 28, 15)], [put_('line', x, 112, 26, 1.15), put_('line', x, 176, 26, 1.15)], 'fathas', 'Last, two Fathas', 'One line, then its twin')
def end46():
    pen = spell('بs', 'يm', 'تe'); x = mean([d[0] for d in pen[2]['dots']])
    return pen, last('46-last', pen, [put_('line', on_line(pen[0]['strokes'])[0][0] + 6, 130, 22), put_('circle', mean(xs(pen[1])[:len(on_line(pen[1]['strokes'][:1]))]), 150, 15)], [put_('damma', x + 42, 66, 18, 1.5), put_('damma', x - 32, 66, 18, 1.5)], 'dammas', 'Last, two Dammas', 'One tiny Waaw, then its twin')
def both(order, name, badge, button, pages, **more):
    pen, end = {43: end43, 44: end44, 45: end45, 46: end46}[order](); return {'order': order, 'unit': 8, 'name': name, 'badge': dsnd(badge), 'button': button, 'pages': pages, **more, 'pen': pen, 'last': end}
once_twice = lambda s: [dsnds(f'1{c}{FATHA} {c}{FATHA}{SHADDA}') for c in s.split()]
doubles = [
 both(43, 'Shadda', 'بَّ', {'say': 'shadda', 'clip': '43-name'}, ['twins', 'made', 'pairs', 'hear', 'shadda', 'play', 'tap', 'build', 'read', 'write'], sign='shadda',
  made={'title': 'Shadda hides a twin!', 'sounds': dsnds('1بَ بَّ'), 'says': ['aba', 'abba'], 'small': 'It looks like one Baa', 'big': 'But you say it twice, and strong'}, pairs={'title': 'Once and twice', 'sounds': once_twice('م د س'), 'says': [['ama', 'amma'], ['ada', 'adda'], ['asa', 'assa']]},
  hear={'title': 'Once or twice?', 'rounds': [dsnds(r) for r in ('نَّ 1نَ', '1سَ سَّ', '1دَ دَّ', 'بَّ 1بَ')]}, shadda=[shadda_on(c) for c in 'بلن'],
  play='basket', look='Look for the tiny w!', pop=dsnds('بَّ مَ نَّ لَ دَّ بُ مَّ سِ سَّ نَ'), found='You caught every Shadda.',
  tap={'title': 'Tap the Shadda', 'line': '43-tap', 'list': [tap('sullam', 'سُ لَّ م', 1), tap('rummaan', 'رُ مَّ ا ن', 1), tap('tuffaah', 'تُ فَّ ا ح', 1)]}, build='rummaan', read='tuffaah', write='tuffaah',
  end={'title': 'You found Shadda!', 'note': 'You can read 3 more words', 'words': ['sullam', 'rummaan', 'tuffaah']}),
 both(44, 'Shadda’s friends', 'بِّ', {'say': 'shadda', 'clip': '43-name'}, ['rows', 'put', 'three', 'play', 'tap', 'build', 'read', 'write'], sign='shadda',
  rows={'title': 'Shadda’s friends', 'sounds': dsnds('بَّ بِّ بُّ'), 'says': ['abba', 'abbi', 'abbu'], 'small': 'The twin stays, the end changes', 'big': 'a, i or u'}, put=[kasra_on(c) for c in 'بسم'], three=dsnds('مُّ بِّ نَّ دُّ'),
  play='bubbles', look='Look for the tiny w!', pop=dsnds('سِ نِّ بُ مُّ دُ لِّ مَ بَّ لُ سُّ'), found='You popped every Shadda.',
  tap={'title': 'Tap the Shadda', 'line': '43-tap', 'list': [tap('muallim', 'مُ عَ لِّ م', 2), tap('yuhibbu', 'يُ حِ بُّ', 2), tap('yashummu', 'يَ شُ مُّ', 2)]}, build='yuhibbu', read='muallim', write='muallim',
  end={'title': 'You met Shadda’s friends!', 'note': 'You can read 3 more words', 'words': ['muallim', 'yuhibbu', 'yashummu']}),
 both(45, 'Two Fathas', 'بًا', {'say': 'an', 'clip': '45-name'}, ['add', 'made', 'pairs', 'hear', 'play', 'tap', 'build', 'read', 'write'], sign='fathas', add={'title': 'One more Fatha!', 'rounds': [twice_on(29)], 'small': 'Double the Fatha', 'big': 'Listen: an “n” rings at the end'},
  made={'title': 'Two Fathas say “an”', 'sounds': dsnds('بَ بًا'), 'says': ['ba', 'ban'], 'small': 'Alif comes along', 'big': 'But here it stays quiet'}, pairs={'title': 'Hear the bell?', 'sounds': [dsnds(r) for r in ('مَ مًا', 'لَ لًا', 'دَ دًا')]},
  hear={'title': 'Does the bell ring?', 'rounds': [dsnds(r) for r in ('نًا نَا', 'مَا مًا', 'تَا تًا', 'سًا سَا')]}, play='bells', look='Look for two lines on top!', pop=dsnds('نًا مَ لًا سَا مًا نَ دًا لَ بًا تَا'), found='You rang every bell.',
  tap={'title': 'Kind words: tap “an”', 'line': '45-tap', 'list': [tap('shukran', 'شُ كْ رًا', 2), tap('marhaban', 'مَ رْ حَ بًا', 3), tap('afwan', 'عَ فْ وًا', 2)]}, build='marhaban', read='shukran', write='shukran',
  end={'title': 'You can ring the bell!', 'note': 'You can say 3 kind words', 'words': ['shukran', 'marhaban', 'afwan']}),
 both(46, 'Kasras, Dammas', 'بٌ', {'say': 'n', 'clip': '32-s25'}, ['add', 'rows', 'three', 'play', 'endings', 'match', 'read', 'write'], sign='dammas', add={'title': 'Now double these!', 'rounds': [twice_on(30), twice_on(31)], 'small': 'Two of the same mark', 'big': 'Can you hear the “n”?'},
  rows={'title': 'an, in, un', 'sounds': dsnds('بًا بٍ بٌ'), 'says': ['ban', 'bin', 'bun'], 'small': 'Two of any mark', 'big': 'The bell rings “n” every time'}, three=dsnds('مٍ لٌ سًا دٍ'),
  play='koi', look='Two marks, not one!', pop=dsnds('سُ لٌ نِ دٍ رَ مٌ لُ سٍ بَ بًا'), found='You caught every double.', endings=['baytun', 'baytin', 'baytan'], match=['qamarun', 'qalbun', 'shamsun'], read='baytun', write='baytun',
  end={'title': 'You rang every bell!', 'note': 'Old words, new endings', 'words': ['qamarun', 'shamsun', 'baytun']})]
# ---- the review chest (the plan: iosApp/write-letters/shapes/doubles_chest.py)
PENS['بe'] = (*JOINED['بe'], HOW['بe'])
WORDS['hubbun'] = {'clip': 'double-love', 'text': 'حُبٌّ', 'parts': ['حُ', 'بٌّ'], 'say': 'hubbun', 'means': 'Love', 'picture': 'write_join_love', 'sounds': [snd('حُ'), {'letter': o_('ب'), 'mark': MARK[DAMMA], 'times': 2, 'bell': True, 'said': 'double-love'}]}
def end_review():
    """Shadda, then two Dammas over it, all on the Baa"""
    pen = spell('حs', 'بe'); mid = lambda p: (min(xs(p)) + max(xs(p))) / 2; x = mid(pen[1]) - 6; faint = [put_('damma', mid(pen[0]) + 10, 116, 17, 1.15)]
    twin, two_ = [put_('shadda', x, 150, 22, 1.35)], [put_('damma', x + 42, 44, 18, 1.4), put_('damma', x - 30, 44, 18, 1.4)]
    first = last('double-shadda', pen, faint, twin, 'shadda', 'Now, the Shadda', 'On top of Baa: down, up, down, up'); then = last('46-last', pen, faint + twin, two_, 'dammas', 'Last, two Dammas', 'Right on top of the Shadda'); then['faint'] = faint
    for p in pen + [first['pen'], then['pen']]: p['box'] = pen[0]['box']
    return pen, [first, then]
def one_of(sounds, right): return {'sounds': dsnds(sounds), 'right': right}
def gap(word, letters, at, tiles, right): t = one_of(tiles, right); assert ''.join(WORDS[word]['parts']) == letters.replace(' ', ''), word; return {'word': word, 'letters': letters.split(), 'at': at, **t}
love, ends_ = end_review()
doubles_review = [
 {'kind': 'double_hear', 'cards': [one_of(f'1{c}{FATHA} {c}{FATHA}{SHADDA} {c}{TAN[FATHA]}ا', r) for c, r in zip('بمسن', (1, 2, 0, 1))]},
 {'kind': 'double_fits', 'gaps': [gap('sullam', 'سُ لَّ م', 1, 'لَ لَّ لًا', 1), gap('muallim', 'مُ عَ لِّ م', 2, 'لِّ لِ لٍ', 0), gap('shukran', 'شُ كْ رًا', 2, 'رَ رَّ رًا', 2), gap('marhaban', 'مَ رْ حَ بًا', 3, 'بًا بَّ بَ', 0)]},
 {'kind': 'double_catch', 'look': 'Look for the tiny w!', 'rounds': dsnds('دُّ مًا لِّ سَ بَّ نٌ نِّ لٍ سُّ بُ')},
 {'kind': 'double_twins', 'twins': [dsnds('مِّ نًا دَّ'), dsnds('بَّ بًا بٌ')]},
 {'kind': 'double_say', 'says': [{'scene': 'say_apple', 'line': 'double-apple', 'text': 'She gives you an apple', 'word': 'shukran'}, {'scene': 'say_door', 'line': 'double-door', 'text': 'A friend is at the door', 'word': 'marhaban', 'means': 'double-hello'},
   {'scene': 'say_thanks', 'line': 'double-thanks', 'text': 'Your friend says thank you', 'word': 'afwan', 'means': 'double-welcome'}], 'words': ['marhaban', 'shukran', 'afwan']},
 {'kind': 'join_whole', 'word': 'hubbun', 'pen': love, 'ends': ends_},
 {'kind': 'double_out', 'read': [r.split() for r in ('sullam rummaan tuffaah muallim', 'yuhibbu yashummu shukran', 'marhaban afwan baytun', 'qamarun shamsun qalbun hubbun')]}]
for q in doubles_review:
    for w in q.get('words', []) + [x for r in q.get('read', []) for x in r]: assert w in WORDS, w
for l in doubles:
    for w in l['end']['words'] + [t['word'] for t in l.get('tap', {}).get('list', [])]: assert w in WORDS, w
# Every clip these lessons play and don't share with others: SAY=1 lists those not made yet
if os.environ.get('SAY'):
    seen = set()
    def walk(o):
        if isinstance(o, dict):
            if 'mark' in o and 'letter' in o and 'd' not in o and 'slot' not in o: seen.add(o.get('said') or f"{ {29: 40, 30: 41, 31: 42}[o['mark']] if 'long' in o else o['mark'] }-s{o['letter']:02d}")
            for v in o.values(): walk(v)
        elif isinstance(o, list): [walk(v) for v in o]
    walk([{k: v for k, v in l.items() if k != 'pop'} for l in doubles]); walk([s for l in doubles for s in l['pop'] if s.get('times') == 2 or s.get('bell')])
    walk([[c['sounds'] for c in doubles_review[0]['cards']], doubles_review[3]['twins'], [x for x in doubles_review[2]['rounds'] if x.get('times') == 2]])
    seen |= {'double-' + x for x in ('hello', 'welcome', 'twins', 'say', 'apple', 'door', 'thanks', 'shadda', 'love', 'egg', 'chicks', 'chest')}
    names = {w for l in doubles for w in l['end']['words'] + l.get('endings', []) + l.get('match', []) + [l['read'], l['write']]}; walk([WORDS[w] for l in doubles for w in {l.get('build'), l['read']} - {None}]); seen |= {WORDS[w]['clip'] for w in names}
    print('doubles, not made yet:', sorted(seen - set(json.load(open(D + '/voice.json'))['clips'])))
