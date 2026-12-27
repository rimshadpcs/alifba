"""Unit 9, "First words": lessons 47 to 50 (the plan: iosApp/write-letters/shapes/words.py). build.py runs this after doubles.py, with its names.
A lesson is a list of pages, each with its [kind] and only what that kind needs, so both apps draw a page from its data and share pages between lessons.
Text is in pieces, [letters, colour]: '' ink, b blue, g grey (quiet), y gold, o orange, w white. Tied Taa, Hamza and Alif Laam are not among the 28 letters, so a sound
that has them carries what it looks like ([shown]) and what is said ([said])."""
def pc(text):
    """'سَمَكَ|b:ة' -> its pieces: an uncoloured one, then a blue one"""
    return [[p[2:], p[0]] if p[1:2] == ':' else [p, ''] for p in text.split('|')]
bare = lambda text: ''.join(p for p, _ in pc(text))
def shown(text, letter, said, mark=29, **more): return {'letter': o_(letter), 'mark': mark, 'shown': pc(text), 'said': said, **more}
def fword(clip, text, say, means, picture, sounds=None, parts=None):
    return {'clip': clip, 'text': bare(text), 'parts': parts or [bare(text)], 'say': say, 'means': means, 'picture': 'write_join_' + picture, 'sounds': sounds or []}
KAH, QUIET = shown('كَ|b:ة', 'ك', '47-kah'), shown('ا|g:ل', 'ا', '48-a')
WORDS |= {
 'samakah': fword('47-word', 'سَمَكَة', 'samakah', 'A fish', 'onefish', [snd('سَ'), snd('مَ'), KAH], ['سَ', 'مَ', 'كَة']),
 'maa': fword('47-water', 'مَاء', 'maa’', 'Water', 'water'), 'far': fword('47-mouse', 'فَأْر', 'fa’r', 'A mouse', 'mouse'), 'bir': fword('47-well', 'بِئْر', 'bi’r', 'A well', 'well'),
 'alqamar': fword('48-moon', 'الْقَمَر', 'al-qamar', 'The moon', 'moon'), 'annahl': fword('48-bees', 'النَّحْل', 'an-nahl', 'The bees', 'bees'), 'attuffaah': fword('48-apple', 'التُّفَّاح', 'at-tuffaah', 'The apples', 'apples'),
 'ashshams': fword('48-sun', 'الشَّمْس', 'ash-shams', 'The sun', 'sun', [QUIET, {'letter': o_('ش'), 'mark': 29, 'times': 2, 'said': '48-ssha'}, snd('م'), snd('س')], ['ال', 'شَّ', 'مْ', 'س']),
 'assamakah': fword('48-build', 'السَّمَكَة', 'as-samakah', 'The fish', 'onefish', [QUIET, {'letter': o_('س'), 'mark': 29, 'times': 2, 'said': '48-ssa'}, snd('مَ'), KAH], ['ال', 'سَّ', 'مَ', 'كَة']),
 'fee': fword('49-fee', 'فِي', 'fee', 'In', 'in'), 'ala': fword('49-ala', 'عَلَى', '‘alaa', 'On', 'on'), 'tahta': fword('49-tahta', 'تَحْتَ', 'tahta', 'Under', 'below'), 'wa': fword('49-wa', 'وَ', 'wa', 'And', 'and'),
 'feebayt': fword('49-word', 'فِي بَيْت', 'fee bayt', 'In a house', 'cathouse', [shown('b:فِي', 'ف', '49-fee', 30, long=o_('ي')), shown('بَيْت', 'ب', '33-word')], ['فِي', ' بَيْت']),
 'jameel': fword('50-jameel', 'جَمِيل', 'jameel', 'Beautiful', 'moon'), 'moonsentence': fword('50-read', 'الْقَمَرُ جَمِيل', 'al-qamaru jameel', 'The moon is beautiful', 'moon')}
# ---- writing: a word's letters in place. Alif stands on its own first, and tied Taa ends a word like Haa, with two dots
for k_ in JOINED: PENS.setdefault(k_, (*JOINED[k_], HOW[k_]))
PENS |= {'ةe': (JOINED['هe'][0], [], 'Up, then round the loop'), 'لs': ([[(300, 60), (300, 290), (290, 322), (262, 331), (190, 331)]], [], 'Straight down, then slide left'), 
         'يe': ([[(307, 331), (250, 326), (200, 317), None, (222, 330), (250, 350), (257, 378), (238, 408), (196, 427), (145, 433), (95, 427), (60, 404), (45, 368), (43, 335), (52, 302)]], [(178, 513), (113, 513)], 'Slide in, turn back, then a big bowl')}
by_out['ة'] = by_out['ه']      # its first shape is Haa's

FIRST_ALIF = 140      # an Alif before a word, right of Laam
def write_(text, *keys):
    alif = keys[0] == 'اi'; pen = spell(*keys[alif:])
    if keys[-1] == 'ةe': pen[-1] |= {'name': 'tied Taa', 'said': '47-tied', 'shown': 'ة'}
    if alif:
        l = by_out['ا']; first = {'id': next(IDS), 'letter': 1, 'form': 'i', 'strokes': [{**s, 'd': shift(s['d'], FIRST_ALIF)} for s in l['strokes']], 'dots': [], 'how': 'Straight down, on its own'}; pen = [first] + pen
        b = box([s for p in pen for s in p['strokes']], [d for p in pen for d in p['dots']])
        for p in pen: p['box'] = b
    return {'word': text, 'pen': pen}
def fish_pen():
    w_ = write_('samakah', 'سs', 'مm', 'كm', 'ةe'); pen = w_['pen']; line = [put_('line', mean(xs(pen[i])) + d, y, 22) for i, d, y in ((0, 10, 130), (1, 6, 130), (2, 30, 0))]
    x = min(xs(pen[3])) + 62; dots = [[round(x + 33, 1), 92, 29.0], [round(x - 33, 1), 92, 29.0]]
    end = last('47-dots', pen, line, [], 'dots', 'Last, the two dots', 'Now it is a tied Taa'); end['pen']['dots'] = dots; b = box([s for p in pen for s in p['strokes']] + line, dots); end['pen']['box'] = b
    for p in pen: p['box'] = b
    return {**w_, 'last': [end]}
SIGNS['dots'] = [{'d': f'M{x} 0 C{x} 0 {x+1} 0 {x+1} 0', 'width': 30} for x in (19, -20)]
_haa = by_out['ه']; TIED = {'id': next(IDS), 'letter': o_('ه'), 'form': 'i', 'name': 'tied Taa', 'said': '47-name', 'shown': 'ة', 'strokes': [_haa['strokes'][0]], 'dots': [[292, 92, 28.0], [228, 92, 28.0]], 'how': 'All the way round, then two dots'}
TIED['box'] = box(TIED['strokes'], TIED['dots'])
# ---- pages
it = lambda text=None, picture=None, clip=None, **k: {**({'text': pc(text)} if text else {}), **({'picture': 'write_join_' + picture} if picture else {}), **({'clip': clip} if clip else {}), **k}
def page(kind, title='', line=None, small=None, big=None, **k): return {'kind': kind, 'title': title, **({'line': line} if line else {}), **({'small': small} if small else {}), **({'big': big} if big else {}), **k}
btn = lambda say, clip: {'say': say, 'clip': clip}
def ask(clip, right, cards, **k): return {**({'clip': clip} if clip else {}), 'right': right, 'cards': cards, **k}
def tapped(name, letters, at): letters = letters.split(); assert ''.join(letters) == WORDS[name]['text'], name; return {'word': name, 'letters': letters, 'at': at}
LL, NO_L = it(picture='moon', note='L is here'), it(picture='sun', note='L hides')
sun = lambda a, b, clip: it(f'ا|g:ل|o:{a}|{b}', clip=clip, sky='day'); moon = lambda a, clip: it(f'w:ا|y:لْ|w:{a}', clip=clip, sky='night')
cat = lambda place: {'in': it('فِي', clip='49-fee'), 'on': it('عَلَى', clip='49-ala'), 'under': it('تَحْتَ', clip='49-tahta')}[place]
CATS = [cat(p) for p in ('on', 'under', 'in')]
nature = lambda *a: [it(None, p, c, say=s, note=n) for p, c, s, n in a]
SAYS = {'moon': {'words': [it('الْقَمَرُ', clip='50-moon', say='the moon'), it('جَمِيل', clip='50-jameel', say='beautiful')], 'clip': '50-read', 'say': 'al-qamaru jameel', 'means': 'The moon is beautiful', 'meansClip': '50-moon-is', 'picture': 'write_join_moon'},
        'house': {'words': [it('الْبَيْتُ', clip='50-house', say='the house'), it('جَمِيل', clip='50-jameel', say='beautiful')], 'clip': '50-housefull', 'say': 'al-baytu jameel', 'means': 'The house is beautiful', 'meansClip': '50-house-is', 'picture': 'write_join_house'},
        'elephant': {'words': [it('الْفِيلُ', clip='50-elephant', say='the elephant'), it('جَمِيل', clip='50-jameel', say='beautiful')], 'clip': '50-elephantfull', 'say': 'al-feelu jameel', 'means': 'The elephant is beautiful', 'meansClip': '50-elephant-is', 'picture': 'write_join_elephant'}}
THREE = [it(picture=p) for p in ('house', 'elephant', 'moon')]
CORNER = {47: 'ء', 48: 'ش', 49: 'و', 50: '50'}      # on the sticker's gold badge
def lesson9(order, name, badge, note, pages, end, wide=False): return {'corner': CORNER[order], 'order': order, 'unit': 9, 'name': name, 'badge': pc(badge), 'note': note, 'pages': pages, 'end': end, **({'wide': True} if wide else {})}
firsts = [
 lesson9(47, 'Taa and Hamza', 'ة', 'Taa, Hamza', [
  page('tie', 'Tie Taa up!', '47-tie', 'At the end of a word', 'Bring its two ends together', shape=TIED, button=btn('tied taa', '47-name')),
  page('show', 'Now it says “ah”', '47-made', 'Tied Taa: two dots on top', 'Only ever the last letter', hero=it('بَ|b:ة', clip='47-bah', say='bah'),
       rows=[it('نَحْلَ|b:ة', 'bee', '47-bee', note='holding on'), it('وَرْدَ|b:ة', 'rose', '47-rose', note='on its own')]),
  page('pairs', 'Many, then just one', '47-many', cells=[[it('نَحْل', 'bees', '37-build'), it('نَحْلَ|b:ة', 'bee', '47-bee')], [it('سَمَك', 'manyfish', '38-build'), it('سَمَكَ|b:ة', 'onefish', '47-word')], [it('تُفَّاح', 'apples', '43-word'), it('تُفَّاحَ|b:ة', 'apple', '47-apple')]]),
  page('trace', 'Write tied Taa', '47-write', 'A round shape', 'All the way round, then two dots', shape=TIED, done={'title': 'Masha’Allah!', 'text': 'You wrote tied Taa 3 times.', 'clip': '47-wrote'}),
  page('play', 'Feed every', '47-feed', big='Two dots on a round Taa!', game='feed', hero=it('b:ة'), button=btn('taa', '47-name'), done={'title': 'Yum, yum, yum!', 'text': 'You fed the cat every tied Taa.', 'clip': '47-fed'},
       pop=[it('ت', clip='03-name'), it('ة', clip='47-name', right=True), it('ه', clip='26-name'), it('ث', clip='04-name')]),
  page('stop', 'Uh-oh! Meet Hamza', '47-stop', 'Hear the tiny stop in the middle?', 'That stop is Hamza', button=btn('uh-oh', '47-uhoh')),
  page('seats', 'Hamza needs a seat!', '47-seats', button=btn('hamza', '47-hamza'), seats=[{'seat': 'و', 'full': 'ؤ', 'name': 'on Waaw', **it('لُ|b:ؤْ|لُ|b:ؤ', 'pearls', '47-pearls')}, {'seat': 'ا', 'full': 'أ', 'name': 'on Alif', **it('فَ|b:أْ|ر', 'mouse', '47-mouse')},
       {'seat': 'ى', 'full': 'ئ', 'name': 'on Yaa', **it('بِ|b:ئْ|ر', 'well', '47-well')}, {'seat': '', 'full': 'ء', 'name': 'no seat', **it('مَا|b:ء', 'water', '47-water')}]),
  page('tap', 'Tap the Hamza', '47-tap', button=btn('hamza', '47-hamza'), tap=[tapped('maa', 'مَا ء', 1), tapped('far', 'فَ أْ ر', 1), tapped('bir', 'بِ ئْ ر', 1)]),
  page('read', word='samakah'), page('whole', word='samakah', write=[fish_pen()])],
  {'title': 'You tied up Taa!', 'note': 'And you found Hamza', 'gold': ['ة ء'], 'name': 'Taa and Hamza', 'art': ['write_join_cat'], 'words': ['samakah', 'maa', 'far', 'bir']}),
 lesson9(48, 'Sun and moon', 'الـ', 'Sun and moon', [
  page('add', 'A moon? The moon!', '48-add', 'Alif and Laam in front', 'They say “the”', piece='ال', before='', after='قَمَر', joined=pc('b:الْ|قَمَر'), pictures=['write_join_moon'], clip='48-moon', button=btn('al-qamar', '48-moon')),
  page('show', 'Moon letters', '48-night', 'At night, Laam is awake', 'You can hear the “L”', hero=it('w:ا|y:لْ|w:قَمَر', clip='48-moon', say='al-qamar', sky='night'), rows=[it('ا|b:لْ|بَيْت', 'house', '48-house', note='al-bayt'), it('ا|b:لْ|فِيل', 'elephant', '48-elephant', note='al-feel')]),
  page('rise', 'Push the sun up!', '48-day', 'In the day, Laam goes quiet', 'The next letter gets a Shadda', hero=it('ا|b:لْ|شَمْس', clip='48-quiet'), after=None, joined=pc('ا|g:ل|b:شَّ|مْس'), clip='48-sun', button=btn('ash-shams', '48-sun')),
  page('pairs', 'Two teams', '48-teams', 'Listen to the start', 'an-nahl, al-qalb', heads=['write_join_moon', 'write_join_sun'], cells=[[moon('قَمَر', '48-moon'), sun('شَّ', 'مْس', '48-sun')], [moon('بَيْت', '48-house'), sun('سَّ', 'مَك', '48-fish')], [moon('قَلْب', '48-heart'), sun('نَّ', 'حْل', '48-bees')]]),
  page('choose', 'Do you hear the “L”?', '48-hear', rounds=[ask(c, r, [NO_L, LL]) for c, r in (('48-bees', 0), ('48-moon', 1), ('48-house', 1), ('48-sun', 0))]),
  page('play', 'Sun or moon?', '48-home', big='Can you hear the “L”?', game='home', done={'title': 'Home, sweet home!', 'text': 'Every word found its home.', 'clip': '48-homes'},
       pop=[it('السَّمَك', clip='48-fish', say='as-samak', right=True), it('الْبَيْت', clip='48-house', say='al-bayt'), it('النَّحْل', clip='48-bees', say='an-nahl', right=True), it('الْقَلْب', clip='48-heart', say='al-qalb'), it('الْفِيل', clip='48-elephant', say='al-feel'), it('الشَّمْس', clip='48-sun', say='ash-shams', right=True)]),
  page('tap', 'Tap the quiet Laam', '48-tap', button=btn('laam', '23-name'), tap=[tapped('ashshams', 'ا ل شَّمْس', 1), tapped('annahl', 'ا ل نَّحْل', 1), tapped('attuffaah', 'ا ل تُّفَّاح', 1)]),
  page('build', word='assamakah'), page('read', word='ashshams'), page('whole', word='alqamar', write=[write_('alqamar', 'اi', 'لs', 'قm', 'مm', 'رe')])],
  {'title': 'Sun and moon!', 'note': 'You can say “the”', 'gold': ['الـ'], 'name': 'The', 'art': ['write_join_sun', 'write_join_moon'], 'words': ['alqamar', 'assamakah', 'ashshams']}),
 lesson9(49, 'Little words', 'فِي', 'Little words', [
  page('show', 'Where is the cat?', '49-where', rows=[it('فِي', 'in', '49-in', note='in'), it('عَلَى', 'on', '49-on', note='on'), it('تَحْتَ', 'below', '49-under', note='under')], tall=True),
  page('show', 'Yaa with no dots?', '49-yaa', 'Only at the end of a word', 'It says “aa”, just like Alif', hero=it('عَلَى', clip='49-ala', say='‘alaa'), rows=[it('ي', clip='41-name', say='ee', note='two dots'), it('b:ى', clip='40-name', say='aa', note='no dots')]),
  page('cat', 'Put the cat there!', '49-put', rounds=[{**cat(p), 'place': p, 'say': s, 'clip': c} for p, s, c in (('on', '‘alaa, on', '49-on'), ('in', 'fee, in', '49-in'), ('under', 'tahta, under', '49-under'), ('on', '‘alaa, on', '49-on'))]),
  page('choose', 'Which word fits?', '49-fits', across=3, rounds=[ask(None, r, CATS, picture='write_join_' + p) for p, r in (('in', 2), ('under', 1), ('on', 0), ('in', 2))]),
  page('add', 'Sun and moon', '49-and', 'Waaw says “and”', 'It holds on to the next word', piece='وَ', before='شَمْسٌ', after='قَمَر', joined=pc('شَمْسٌ |b:وَ|قَمَر'), pictures=['write_join_sun', 'write_join_moon'], clip='49-sunmoon', button=btn('wa', '49-wa')),
  page('play', 'Find every', '49-find', big='Look for Yaa at the end!', game='lantern', hero=it('b:فِي'), button=btn('fee', '49-fee'), done={'title': 'Glow, glow, glow!', 'text': 'You found every فِي.', 'clip': '49-found'},
       pop=[it('فِي', clip='49-fee', right=True), it('فُو'), it('فَا'), it('نَا'), it('مُو')]),
  page('read', word='feebayt'),
  page('words', 'Write two words', '49-write', 'Leave a gap, one finger wide', 'Then write the next word', word='feebayt', write=[write_('fee', 'فs', 'يe'), write_('bayt', 'بs', 'يm', 'تe')], done={'title': 'Masha’Allah!', 'text': 'You wrote fee bayt, in a house.', 'clip': '49-word'})],
  {'title': 'Little words, big help!', 'note': 'Now you can say where', 'gold': ['فِي'], 'name': 'In', 'art': ['write_join_in'], 'words': ['fee', 'ala', 'tahta', 'wa']}),
 lesson9(50, 'First sentence', 'جَمِيل', 'First sentence', [
  page('two', 'Two words. A sentence!', '50-two', 'No word for “is”', 'Arabic doesn’t need one here', says=[SAYS['moon']]),
  page('train', 'The word train', '50-train', big='Start on the right!', says=[SAYS['moon'], SAYS['elephant'], SAYS['house']], done={'title': 'Choo, choo!', 'text': 'You sent off 3 trains.', 'clip': '50-trains'}),
  page('swap', 'Change one word', '50-change', says=[SAYS['moon'], SAYS['house'], SAYS['elephant']]),
  page('choose', 'Read it. Which one?', '50-which', across=1, rounds=[ask(None, r, THREE, text=pc(t), after=c) for t, r, c in (('الْفِيلُ جَمِيل', 1, '50-elephantfull'), ('الْقَمَرُ جَمِيل', 2, '50-read'), ('الْبَيْتُ جَمِيل', 0, '50-housefull'))]),
  page('slide', 'Read your sentence', '50-slide', 'Slide your finger, right to left', 'The moon grows as you read', says=[SAYS['moon']]),
  page('words', 'Write a sentence', '50-write', 'Leave a gap, one finger wide', 'Then write the next word', word='moonsentence', write=[write_('alqamar', 'اi', 'لs', 'قm', 'مm', 'رe'), write_('jameel', 'جs', 'مm', 'يm', 'لe')], done={'title': 'Masha’Allah!', 'text': 'You wrote a whole sentence!', 'clip': '50-wrote'}),
  page('keep', 'You wrote this!', '50-keep', 'Your own letters', 'Show it to someone you love', says=[SAYS['moon']])],
  {'title': 'Your first sentence!', 'note': 'You can read and write Arabic', 'gold': ['الْقَمَرُ', 'جَمِيل'], 'name': 'Lesson 50', 'art': ['write_join_moon'], 'words': ['moonsentence']}, True)]
# ---- the review chest (iosApp/write-letters/shapes/words_chest.py), the end of the whole Write tab. Its pages are lesson pages (WriteFirstPage) where one will do.
WORDS |= {'qittah': fword('last-qittah', 'قِطَّة', 'qittah', 'A cat', 'cat'), 'nahlah': fword('47-bee', 'نَحْلَة', 'nahlah', 'A bee', 'bee'), 'wardah': fword('47-rose', 'وَرْدَة', 'wardah', 'A rose', 'rose'), 'lulu': fword('47-pearls', 'لُؤْلُؤ', 'lu’lu’', 'Pearls', 'pearls')}
PENS['طm'] = ([[(400, 331), (300, 331), (215, 331), (197, 322), (228, 262), (262, 226), (302, 213), (345, 232), (361, 275), (345, 315), (300, 331), (131, 331)], [(191, 116), (194, 300)]], [], 'Round the loop and on, then the tall line')
def cat_pen():
    """qittah: its letters with Kasra and Fatha put on for them, then the Shadda, then the two dots"""
    w_ = write_('qittah', 'قs', 'طm', 'ةe'); pen = w_['pen']; mid = lambda p: (min(xs(p)) + max(xs(p))) / 2; t = mid(pen[1]) + 22; x = min(xs(pen[2])) + 62
    faint = [put_('line', mid(pen[0]) + 8, 402, 22), put_('line', t + 2, 48, 22)]; twin = [put_('shadda', t, 118, 22, 1.2)]; dots = [[round(x + 33, 1), 92, 28.0], [round(x - 33, 1), 92, 28.0]]
    one = last('double-shadda', pen, faint, twin, 'shadda', 'Now, the Shadda', 'On top of Taa: down, up, down, up'); two_ = last('47-dots', pen, faint + twin, [], 'dots', 'Last, the two dots', 'Round Taa, tied up'); two_['pen']['dots'] = dots
    b = box([s for p in pen for s in p['strokes']] + faint + twin, dots + [d for p in pen for d in p['dots']])
    for p in pen + [one['pen'], two_['pen']]: p['box'] = b
    return {**w_, 'last': [one, two_]}
def pgap(word, letters, at, tiles): letters = letters.split(); tiles = tiles.split(); assert ''.join(letters) == WORDS[word]['text'], word; return {'word': word, 'letters': letters, 'at': at, 'tiles': tiles, 'right': tiles.index(letters[at])}
EL = it('الْفِيلُ', clip='50-elephant', say='the elephant'); HOME = it('بَيْت', clip='33-word', say='a house')
def trip(place, word, last_, say, means): return {'words': [EL, word, last_], 'clip': f'last-{place}', 'say': say, 'means': means, 'meansClip': f'last-{place}-is', 'picture': place}
TRIPS = [trip('in', it('فِي', clip='49-fee', say='in'), HOME, 'al-feelu fee bayt', 'The elephant is in a house'), trip('on', it('عَلَى', clip='49-ala', say='on'), HOME, 'al-feelu ‘alaa bayt', 'The elephant is on a house'),
         trip('under', it('تَحْتَ', clip='49-tahta', say='under'), it('سُلَّم', clip='43-ladder', say='a ladder'), 'al-feelu tahta sullam', 'The elephant is under a ladder')]
SILLY = [it(picture='elephant_' + p) for p in ('under', 'on', 'in')]; line3 = lambda t: ' '.join(bare_(w['text']) for w in t['words']); bare_ = lambda ps: ''.join(p for p, _ in ps)
words_ = lambda *a: [it(t, clip=c) for t, c in a]
firsts_review = [
 {'kind': 'last_hear', 'page': page('choose', 'Which one do you hear?', '29-hear', across=1, rounds=[ask(c, r, words_(*cards)) for c, r, cards in (
   ('48-moon', 1, (('قَمَر', '39-build'), ('الْقَمَر', '48-moon'), ('الشَّمْس', '48-sun'))), ('33-word', 0, (('بَيْت', '33-word'), ('الْبَيْت', '48-house'), ('بِنْت', '33-build'))),
   ('47-word', 2, (('سَمَك', '38-build'), ('السَّمَك', '48-fish'), ('سَمَكَة', '47-word'))), ('48-sun', 1, (('شَمْس', '38-word'), ('الشَّمْس', '48-sun'), ('الْقَمَر', '48-moon'))))])},
 {'kind': 'last_fits', 'blanks': [pgap('far', 'فَ أْ ر', 1, 'ؤْ أْ ئْ'), pgap('maa', 'مَا ء', 1, 'ء ة ؤ'), pgap('bir', 'بِ ئْ ر', 1, 'أْ ؤْ ئْ'), pgap('wardah', 'وَ رْ دَ ة', 3, 'ت ة ه')]},
 {'kind': 'last_pop', 'page': page('play', 'Pop every', 'last-pop', big='Look at the end!', game='pop', hero=it('b:ة'), button=btn('taa', '47-name'), done={'title': 'Pop, pop, pop!', 'text': 'You found every tied Taa.', 'clip': 'last-popped'},
   pop=[it('سَمَكَة', clip='47-word', right=True), it('نَحْل'), it('بِنْت'), it('وَرْدَة', clip='47-rose', right=True), it('بَيْت'), it('تُفَّاحَة', clip='47-apple', right=True), it('سَمَك'), it('نَحْلَة', clip='47-bee', right=True)])},
 {'kind': 'last_hop', 'page': page('hop', 'Hop to the house!', 'last-hop', big='Start on the right!', game='hop', says=TRIPS, done={'title': 'Hop, hop, hop!', 'text': 'You read 3 long sentences.', 'clip': 'last-hopped'})},
 {'kind': 'last_which', 'page': page('choose', 'Read it. Which one?', '50-which', across=1, rounds=[ask(None, r, SILLY, text=pc(line3(TRIPS[t])), after=TRIPS[t]['clip']) for t, r in ((1, 1), (2, 0), (0, 2))])},
 {'kind': 'last_write', 'page': page('whole', word='qittah', write=[cat_pen()])},
 # What the balloon flies past: every letter from the bottom up, each two from the right, then their marks, then words. read: the words on the end screen.
 {'kind': 'last_up', 'sky': [list('ابتثجحخدذرزسشصضطظعغفقكلمنهوي'), 'بَ بِ بُ بْ بَا بَّ بُو بٌ'.split(), 'شَمْس سَمَكَة بَاب وَرْدَة فِيل نَحْلَة مَاء قِطَّة'.split(), 'قَمَر بَيْت سَمَكَة نُور كِتَاب'.split()],
  'read': [r.split() for r in ('qamar alqamar shams ashshams', 'samakah nahlah wardah qittah', 'far bir maa lulu', 'fee ala tahta wa jameel')]}]
for l in firsts:
    for p in l['pages']: p.pop('after') if p.get('after', 1) is None else None
    l['pages'] = [{k: v for k, v in p.items() if not (k == 'title' and v == '')} for p in l['pages']]
# Every line a lesson says, to be fetched ahead
CLIP_KEYS = ('clip', 'line', 'said', 'meansClip', 'after')
def clips_of(o):
    if isinstance(o, dict):
        for k, v in o.items():
            if k in CLIP_KEYS and isinstance(v, str) and re.match(r'\d\d-|last-|double-', v): yield v
            elif k == 'word' and isinstance(v, str): w = WORDS[v]; yield w['clip']; yield from (s.get('said') or f"{ {29: 40, 30: 41, 31: 42}[s['mark']] if 'long' in s else s['mark'] }-s{s['letter']:02d}" for s in w['sounds'])
            else: yield from clips_of(v)
        if 'form' in o and 'strokes' in o and 'said' not in o and 'line' not in o: yield f"{o['letter']:02d}-name"
    elif isinstance(o, list):
        for v in o: yield from clips_of(v)
for l in firsts:
    for w in l['end']['words']: assert w in WORDS, w
    l['clips'] = sorted(set(clips_of(l['pages'])) | {WORDS[w]['clip'] for w in l['end']['words']} | {'29-read', f"{l['order']}-end"} | ({'49-gap'} if any(p['kind'] == 'words' for p in l['pages']) else set()) | ({'join-build'} if any(p['kind'] == 'build' for p in l['pages']) else set()))
UP = ['last-up', 'last-letters', 'last-marks', 'last-words', 'last-chest', 'last-done', 'last-keep']
for q in firsts_review: q['clips'] = sorted(set(clips_of(q)) | {'last_fits': {'long-fits'}, 'last_write': {'join-whole', 'join-whole-done'}, 'last_up': set(UP)}.get(q['kind'], set()))
for r in firsts_review[-1]['read']:
    for w in r: assert w in WORDS, w
if os.environ.get('SAY'): print('last chest, not made yet:', sorted({c for q in firsts_review for c in q['clips']} - set(json.load(open(D + '/voice.json'))['clips'])))
if os.environ.get('SAY'): print('first words, not made yet:', sorted({c for l in firsts for c in l['clips']} - set(json.load(open(D + '/voice.json'))['clips'])))
