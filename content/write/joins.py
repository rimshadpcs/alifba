"""Unit 6, "Letters join up": lessons 33 to 39, one a group of letters (the plan: iosApp/write-letters/shapes/join.py). build.py runs this with its own names.
Forms: s start, m middle, e end, i on its own. A word's last letter shows no mark, because the voice stops there; read out letter by letter it has Sukoon's sound."""
from joined import SHAPES as JOINED, W as PEN, path as pen_path
HOW = {'بs': 'Down, then slide left', 'بm': 'Up to a little tooth, then slide on', 'بe': 'A little tooth, then a big bowl', 'جs': 'Over the top, then slide left', 'جm': 'Up, over the top, then slide on', 'جe': 'Up, over the top, then the big tail',
       'سs': 'Three little teeth, then slide left', 'سm': 'Three little teeth, and slide on', 'سe': 'Three little teeth, then the bowl', 'صs': 'Round the loop, one tooth, then slide', 'عs': 'Round the top, then slide left', 'عm': 'Make a closed top, then slide on', 'عe': 'A closed top, then the big tail',
       'طs': 'Round the loop, then the tall line', 'قs': 'Round the loop, then slide left', 'قm': 'A loop on the line, then slide on', 'قe': 'Round the loop, then the bowl', 'مm': 'A small loop, then slide on', 'هs': 'Two loops, then slide left', 'هm': 'One loop up, one loop down', 'هe': 'Up, then round the loop',
       'اe': 'Slide in, then straight up', 'دe': 'Up, then bend and stop', 'رe': 'Up, then swing down', 'وe': 'Round the loop, then swing down', 'مs': 'A small loop, then slide left', 'مe': 'A small loop, then straight down'}
shapes = {}
for n, (k, (lines, dots)) in enumerate(JOINED.items()):
    st = [{'d': pen_path(p), 'width': PEN} for p in lines]; ds = [[x, y, 29.0] for x, y in dots]; b = box(st, ds)
    shapes[k] = {'id': 1000 + n, 'letter': by_out[k[0]]['order'], 'form': k[1], 'strokes': st, 'dots': ds, 'box': [b[0], min(b[1], 150), b[2], max(b[3], 400)], 'how': HOW[k]}
o_ = lambda c: by_out[c]['order']
def word(clip, text, say, means, picture):
    parts = re.findall('[ء-ي][ً-ْ]*', text); sign = {FATHA: 29, KASRA: 30, DAMMA: 31, SUKOON: 32}; assert ''.join(parts) == text
    return {'clip': clip, 'text': text, 'parts': parts, 'say': say, 'means': means, 'picture': picture, 'sounds': [{'letter': o_(p[0]), 'mark': sign[p[1]] if len(p) > 1 else 32} for p in parts]}
WORDS = {
 'kataba': word('29-word', 'كَتَبَ', 'kataba', 'He wrote', 'write_shape_01'), 'shariba': word('30-word', 'شَرِبَ', 'shariba', 'He drank', 'write_word_30'), 'huwa': word('31-word', 'هُوَ', 'huwa', 'He', 'write_word_31'),
 'bint': word('33-build', 'بِنْت', 'bint', 'Girl', 'write_join_girl'), 'bayt': word('33-word', 'بَيْت', 'bayt', 'House', 'write_join_house'),
 'taht': word('34-build', 'تَحْت', 'taht', 'Under', 'write_join_under'), 'jubn': word('34-word', 'جُبْن', 'jubn', 'Cheese', 'write_join_cheese'),
 'sahn': word('35-build', 'صَحْن', 'sahn', 'Plate', 'write_join_plate'), 'bayd': word('35-word', 'بَيْض', 'bayd', 'Eggs', 'write_join_eggs'),
 'inab': word('36-build', 'عِنَب', '‘inab', 'Grapes', 'write_join_grapes'), 'ayn': word('36-word', 'عَيْن', '‘ayn', 'Eye', 'write_join_eye'),
 'nahl': word('37-build', 'نَحْل', 'nahl', 'Bees', 'write_join_bees'), 'qalb': word('37-word', 'قَلْب', 'qalb', 'Heart', 'write_join_heart'),
 'samak': word('38-build', 'سَمَك', 'samak', 'Fish', 'write_join_fish'), 'shams': word('38-word', 'شَمْس', 'shams', 'Sun', 'write_join_sun'),
 'qamar': word('39-build', 'قَمَر', 'qamar', 'Moon', 'write_join_moon'), 'masjid': word('39-word', 'مَسْجِد', 'masjid', 'Masjid', 'write_join_masjid')}
f_ = lambda s: {'letter': o_(s[0]), 'form': s[1]}                       # 'بs' -> Baa at the start
which = lambda *r: [{'show': f_(a), 'right': o_(a[0]), 'from': [o_(c) for c in b]} for a, b in r]
find = lambda *r: [{'word': w, 'at': i} for w, i in r]
swim = lambda s: [f_(x) for x in s.split()]
rows = lambda *r: [{**f_(a), 'label': b} for a, b in r]
ABOVE = {'ب': (273, 124), 'ج': (254, 122), 'س': (258, 146), 'ص': (330, 122), 'ط': (306, 122), 'ع': (268, 106), 'ق': (264, 56), 'د': (256, 90), 'ر': (276, 160)}
def dot(c, body):
    """Which dots c needs, over or under this shape without any"""
    x, y = ABOVE[body[0]]; x = {'بm': 257, 'جm': 232, 'سm': 256, 'عm': 256, 'قm': 256}.get(body, x); y = {'عm': 116, 'قm': 105, 'بm': 152}.get(body, y); low = 522 if body[0] == 'ر' else 426
    return {'letter': o_(c), 'form': body[1], 'shape': body, 'count': len(by_out[c]['dots']), 'answer': 'below' if c in 'بيج' else 'above', 'above': [x, y], 'below': [x, low]}
def lesson(order, name, sign, letters, hero, pages, **k):
    return {'order': order, 'unit': 6, 'name': name, 'sign': f_(sign), 'letters': [o_(c) for c in letters], 'hero': o_(hero), 'pages': pages, 'play': PLAY[order], **k}
# Its one game: a different one in each lesson, never the same twice running (user, 2026-12-24). The review chest keeps the koi.
PLAY = {33: 'frog', 34: 'clouds', 35: 'lantern', 36: 'cars', 37: 'basket', 38: 'bubbles', 39: 'koi'}
ALL = ['push', 'made', 'place', 'rows', 'which', 'find', 'dots', 'write', 'play', 'build', 'read']
joins = [
 lesson(33, 'Baa’s group', 'بs', 'بتثني', 'ب', ALL, look='Look for one dot below!',
    push={'before': '', 'letter': o_('ب'), 'after': 'يت', 'word': 'bayt', 'title': 'Letters like to join up', 'tip': 'Slide Baa to its friends', 'made': 'Baa got small to make room'},
    place={'kind': 'rows', 'letter': o_('ب'), 'title': 'Where is Baa?', 'say': '', 'tip': ''},
    rows={'title': 'Count the dots', 'clip': 'join-dots', 'list': rows(('بs', '1 below'), ('تs', '2 on top'), ('ثs', '3 on top'), ('نs', '1 on top'), ('يs', '2 below'))},
    which=which(('بm', 'بنتي'), ('نm', 'بنتي'), ('يm', 'بنتي'), ('ثm', 'بثتن')), find=find(('bayt', 2), ('kataba', 1), ('bint', 2)),
    dots=[dot('ت', 'بs'), dot('ب', 'بs'), dot('ث', 'بs'), dot('ي', 'بm')], pieces=[1, 2, 3], write=['بs', 'بm', 'بe'],
    pop=swim('بs تs بm يm نs بe تm بs ثm نe'), build='bint', read='bayt'),
 lesson(34, 'Jeem’s group', 'جs', 'جحخ', 'ج', ALL, look='Look for the dot!',
    push={'before': '', 'letter': o_('ج'), 'after': 'بن', 'word': 'jubn', 'title': 'Here comes Jeem', 'tip': 'Slide Jeem to its friends', 'made': 'Jeem tucked its big tail away'},
    place={'kind': 'grid', 'letter': o_('ح'), 'title': 'The tail hides', 'say': 'When a friend comes next', 'tip': 'The tail tucks in'},
    rows={'title': 'Count the dots', 'clip': 'join-dots', 'list': rows(('جs', '1 below'), ('حs', 'No dots'), ('خs', '1 on top'))},
    which=which(('حm', 'جحخع'), ('جm', 'جحخب'), ('خs', 'جحخن'), ('جs', 'جحخي')), find=find(('taht', 1), ('jubn', 0), ('bayt', 2)),
    dots=[dot('ج', 'جs'), dot('خ', 'جs'), dot('خ', 'جm')], pieces=[1, 2], write=['جs', 'جm', 'جe'],
    pop=swim('جs حs جm خs حm جe خm جs خe حs'), build='taht', read='jubn'),
 lesson(35, 'Seen’s group', 'سs', 'سشصض', 'س', ALL, look='Look for no dots!',
    push={'before': '', 'letter': o_('ص'), 'after': 'حن', 'word': 'sahn', 'title': 'Here comes Saad', 'tip': 'Slide Saad to its friends', 'made': 'Saad put its bowl away'},
    place={'kind': 'rows', 'letter': o_('س'), 'title': 'Where is Seen?', 'say': '', 'tip': ''},
    rows={'title': 'Count the dots', 'clip': 'join-dots', 'list': rows(('سs', 'No dots'), ('شs', '3 on top'), ('صs', 'No dots'), ('ضs', '1 on top'))},
    which=which(('شm', 'سشصض'), ('صm', 'سشصض'), ('سs', 'سشصب'), ('ضs', 'سشصض')), find=find(('sahn', 0), ('bayd', 2), ('jubn', 0)),
    dots=[dot('ش', 'سs'), dot('ض', 'صs'), dot('ش', 'سm')], pieces=[1, 2, 3], write=['سs', 'سm', 'سe', 'صs'],
    pop=swim('سs شs سm صs شm سe ضs سs صm شe'), build='sahn', read='bayd'),
 lesson(36, 'Ain’s group', 'عs', 'طظعغ', 'ع', ALL, look='Look for no dots!',
    push={'before': '', 'letter': o_('ع'), 'after': 'ين', 'word': 'ayn', 'title': 'Here comes Ain', 'tip': 'Slide Ain to its friends', 'made': 'Ain put its big tail away'},
    place={'kind': 'grid', 'letter': o_('ع'), 'title': 'Ain opens and shuts', 'say': 'Watch its top', 'tip': 'Open at the start, shut in the middle'},
    rows={'title': 'Count the dots', 'clip': 'join-dots', 'list': rows(('طs', 'No dots'), ('ظs', '1 on top'), ('عs', 'No dots'), ('غs', '1 on top'))},
    which=which(('عm', 'طظعغ'), ('غs', 'خظعغ'), ('طm', 'طظعص'), ('غm', 'فظعغ')), find=find(('ayn', 0), ('inab', 0), ('sahn', 0)),
    dots=[dot('ظ', 'طs'), dot('غ', 'عs'), dot('غ', 'عm')], pieces=[1, 2], write=['عs', 'عm', 'عe', 'طs'],
    pop=swim('عs غs عm طm غm عe ظs عs حs غe'), build='inab', read='ayn'),
 lesson(37, 'Qaaf’s group', 'قs', 'فقكل', 'ق', ALL, look='Look for two dots on top!',
    push={'before': '', 'letter': o_('ق'), 'after': 'لب', 'word': 'qalb', 'title': 'Here comes Qaaf', 'tip': 'Slide Qaaf to its friends', 'made': 'Qaaf put its bowl away'},
    place={'kind': 'rows', 'letter': o_('ق'), 'title': 'Where is Qaaf?', 'say': '', 'tip': ''},
    rows={'title': 'Look closely', 'clip': '37-rows', 'list': rows(('فs', '1 dot on top'), ('قs', '2 dots on top'), ('كs', 'Leans over'), ('لs', 'Stands up tall'))},
    which=which(('قm', 'فقكل'), ('كs', 'فقكل'), ('فm', 'فقغل'), ('لm', 'فقكل')), find=find(('qalb', 0), ('nahl', 2), ('kataba', 0)),
    dots=[dot('ف', 'قs'), dot('ق', 'قs'), dot('ق', 'قm'), dot('ف', 'قm')], pieces=[1, 2], write=['قs', 'قm', 'قe'],
    pop=swim('قs فs قm لm فm قe كs قs غm فe'), build='nahl', read='qalb'),
 lesson(38, 'Meem and Haa', 'هs', 'مه', 'ه', [p for p in ALL if p != 'dots'], look='It has many shapes!',
    push={'before': 'ش', 'letter': o_('م'), 'after': 'س', 'word': 'shams', 'title': 'Here comes Meem', 'tip': 'Slide Meem in the middle', 'made': 'Meem got small to fit in'},
    place={'kind': 'grid', 'letter': o_('ه'), 'title': 'Haa loves to change', 'say': 'Four shapes', 'tip': 'Same letter, same h sound'},
    rows={'title': 'Where is Meem?', 'clip': '38-rows', 'list': rows(('مs', 'Start'), ('مm', 'Middle'), ('مe', 'End'))},
    which=which(('هm', 'مهعف'), ('مm', 'مهعف'), ('هs', 'مهصق'), ('هe', 'مهدو')), find=find(('samak', 1), ('shams', 1), ('huwa', 0)),
    dots=[], pieces=[], write=['هs', 'هm', 'هe', 'مm'],
    pop=swim('هs مs هm فm مm هe عm هs صs قm'), build='samak', read='shams'),
 lesson(39, 'Raa’s group', 'رe', 'ادذرزو', 'ر', ALL, look='Look for no dots!',
    push={'before': 'قم', 'letter': o_('ر'), 'after': '', 'word': 'qamar', 'title': 'Here comes Raa', 'tip': 'Slide Raa to the end', 'made': 'Raa holds on to the letter before'},
    place={'kind': 'free', 'letter': o_('ر'), 'title': 'Raa lets go', 'say': 'The next letter starts again', 'tip': 'Three of them: no one joins', 'word': 'shariba', 'apart': 'ورد'},
    rows={'title': 'Six that let go', 'clip': '39-rows', 'list': rows(('اe', 'Alif'), ('دe', 'Daal'), ('ذe', 'Dhaal'), ('رe', 'Raa'), ('زe', 'Zay'), ('وe', 'Waaw'))},
    which=which(('رe', 'ردوا'), ('دe', 'ردوا'), ('وe', 'ردوز'), ('زe', 'رذوز')), find=find(('qamar', 2), ('masjid', 3), ('huwa', 1)),
    dots=[dot('ذ', 'دe'), dot('ز', 'رe')], pieces=[1, 2], write=['اe', 'دe', 'رe', 'وe'],
    pop=swim('رe زe رi دe وe رe زi رi ذe دi'), build='qamar', read='masjid')]
# Its review chest (iosApp/write-letters/shapes/join_chest.py): six questions with the groups mixed, so no one can guess by group.
def whole(name):
    """A word written in one go: each letter's shape moved to start where the last one stopped, all in the word's own box"""
    letters = [o_(p[0]) for p in WORDS[name]['parts']]; pen, x = [], None
    for i, n in enumerate(letters):
        c = out[n - 1]['letter']; before = i > 0 and out[letters[i - 1] - 1]['letter'] not in 'ادذرزو'; after = i + 1 < len(letters) and c not in 'ادذرزو'
        k = c + {(False, True): 's', (True, True): 'm', (True, False): 'e'}[before, after]; lines, dots = JOINED[k]; dx = 0 if x is None else x - lines[0][0][0]
        lines = [[p and (p[0] + dx, p[1]) for p in line] for line in lines]; x = min(line[-1][0] for line in lines)
        pen.append({'id': 1100 + i, 'letter': n, 'form': k[1], 'strokes': [{'d': pen_path(p), 'width': PEN} for p in lines], 'dots': [[a + dx, b, 29.0] for a, b in dots], 'how': HOW[k]})
    b = box([s for p in pen for s in p['strokes']], [d for p in pen for d in p['dots']])
    return [{**p, 'box': b} for p in pen]
joins_review = [
    {'kind': 'join_which', 'which': which(('جm', 'جبعك'), ('هm', 'معهق'), ('قs', 'قتغم'), ('عm', 'عفمج'))},
    # Two letters side by side: only the first one decides
    {'kind': 'join_will', 'will': [[o_(a), o_(b)] for a, b in ('نح', 'ور', 'كت', 'زه')]},
    # Meem has not been the one to catch in this unit
    {'kind': 'join_koi', 'hero': o_('م'), 'look': 'Look for the small loop!', 'swim': swim('مs عm مm فs مe قm مm وe مs هs')},
    {'kind': 'join_dots', 'dots': [dot('خ', 'جs'), dot('ض', 'صs'), dot('ق', 'قm'), dot('ي', 'بm')], 'pieces': [1, 2, 3]},
    {'kind': 'join_whole', 'word': 'qamar', 'pen': whole('qamar')},
    # The right one first
    {'kind': 'join_picture', 'read': [['bayd', 'bayt', 'sahn', 'inab'], ['shams', 'samak', 'qamar', 'masjid'], ['nahl', 'qamar', 'jubn', 'shams'], ['samak', 'shams', 'bint', 'qalb']]}]
