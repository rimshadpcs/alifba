# Draws clean placeholder pictures for the Gates of Jannah activity's new art into art/, until the real art arrives.
# Flat pastel shapes with the app's dark outline, following docs/activities-style-guide.md (Explore → Gates of
# Jannah): no people, faces or hands in the scenes; Jannah shown only through light, gardens, rivers and fruit trees.
# The wudu step pictures are the one exception: simple outlines of just the part being washed (a hand, a mouth, a nose,
# a face with no features, an arm, the top of a head with its ears, a foot), never a whole person.
#
#   /usr/bin/python3 placeholders.py        (needs Pillow with WebP)
#
# The eight gate pictures (closed and open) are the book's, copied from content/books/gates-of-jannah/art.
# New here:
#   garden-path.webp   3900 x 900, the wide scene. The app stands the doors on it, so it draws none: their feet sit on
#                      the path at 0.86 of the height, the eight gates at 0.06, 0.148, ... 0.676 of the width, the
#                      finale arch (the wudu and the shahadah) at 0.79 and the quiz gate at the very end, 0.92
#   gate-quiz.webp, gate-quiz-open.webp  1200 x 1200, the quiz gate closed (a "?" on its plaque) and open, drawn as the
#                      book drew its gates, its doorway in the same box
#   wudu/{step}.webp   400 x 400 on a clear background, the wudu step pictures
#   finale-arch.webp   600 x 840 on a clear background, the large arch at the end of the path
#   symbols/{gate}.webp 300 x 300 on a clear background, the small sign over each door
#   deed-star.webp     200 x 200 on a clear background, the star a deed done today puts over a door
import math
import os

from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
K = 2
INK = (43, 43, 51, 255)
LINE = 7 * K

SKY_TOP, SKY_LOW = (176, 214, 240), (255, 236, 200)
LEAF, SOFT_GREEN, FOREST, MINT = (111, 180, 90), (184, 221, 160), (62, 142, 79), (201, 235, 216)
CREAM, BUTTER, GOLD, SUN = (251, 243, 227), (248, 227, 160), (232, 179, 58), (242, 199, 68)
ROSE, BLUSH, CORAL, ORANGE = (232, 122, 144), (246, 198, 207), (242, 140, 122), (242, 154, 85)
WATER, WATER_DEEP, BROWN, TEAL, NAVY, PURPLE = (160, 210, 238), (91, 168, 224), (166, 113, 75), (63, 175, 166), (58, 91, 160), (155, 127, 209)
STONE, BLACK = (236, 226, 206), (52, 52, 60)

DOORS = [0.06 + 0.088 * k for k in range(8)]
FINALE = 0.79
QUIZ = 0.92
# The fruit trees stand between the doors, between the arch and the quiz gate, and at both ends
TREES = [0.02] + [a + 0.044 for a in DOORS[:-1]] + [0.858, 0.98]
PATH_Y = 0.86
SKIN, SKIN_DARK, HAIR, LIP = (241, 194, 155), (217, 160, 111), (110, 74, 51), (226, 120, 130)


def canvas(w, h, bg=None):
    im = Image.new('RGBA', (w * K, h * K), bg + (255,) if bg else (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def save(im, name, w, h, opaque=False):
    path = os.path.join(ART, name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    out = im.resize((w, h), Image.LANCZOS)
    (out.convert('RGB') if opaque else out).save(path, 'WEBP', quality=88, method=6)


def s(*v):
    return [x * K for x in v]


def f(c):
    return c + (255,)


def vgrad(d, box, top, bottom):
    x0, y0, x1, y1 = box
    for y in range(int(y0 * K), int(y1 * K)):
        t = (y - y0 * K) / max((y1 - y0) * K, 1)
        d.line([(x0 * K, y), (x1 * K, y)], fill=tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)) + (255,))


def circle(d, cx, cy, r, colour, width=LINE):
    d.ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=f(colour), outline=INK, width=width)


def glow(im, cx, cy, r, colour=BUTTER, strength=190):
    # The clear part of the layer has the glow's own colour, so blurring it leaves no grey edge
    layer = Image.new('RGBA', im.size, colour + (0,))
    ImageDraw.Draw(layer).ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=colour + (strength,))
    im.alpha_composite(layer.filter(ImageFilter.GaussianBlur(r * K * 0.45)))


def tree(d, cx, base, r, fruit):
    d.rectangle(s(cx - r * 0.16, base - r * 1.4, cx + r * 0.16, base), fill=f(BROWN), outline=INK, width=LINE)
    for dx, dy, rr in ((-0.5, -1.5, 0.65), (0.5, -1.5, 0.65), (0, -2.0, 0.75)):
        circle(d, cx + dx * r, base + dy * r, rr * r, LEAF)
    for dx, dy in ((-0.6, -1.4), (0.35, -1.75), (0.7, -1.3), (-0.1, -2.25), (0.1, -1.2)):
        circle(d, cx + dx * r, base + dy * r, r * 0.12, fruit, LINE // 2)


def flower(d, cx, cy, r, petal):
    for k in range(5):
        a = k * 2 * math.pi / 5 - math.pi / 2
        circle(d, cx + math.cos(a) * r * 0.75, cy + math.sin(a) * r * 0.75, r * 0.55, petal, LINE // 2)
    circle(d, cx, cy, r * 0.42, SUN, LINE // 2)


def garden_path():
    W, H = 3900, 900
    im, d = canvas(W, H)
    vgrad(d, (0, 0, W, H), SKY_TOP, SKY_LOW)
    # Soft light across the sky
    for x in range(200, W, 700):
        glow(im, x, 140, 260, BUTTER, 120)
    d = ImageDraw.Draw(im)
    # Far hills, then a calm river behind the garden
    pts = [(0, H * K)] + [(x * K, (520 + 40 * math.sin(x / 380)) * K) for x in range(0, W + 1, 20)] + [(W * K, H * K)]
    d.polygon(pts, fill=f(MINT), outline=INK, width=LINE)
    d.rectangle(s(-10, 600, W + 10, 640), fill=f(WATER), outline=INK, width=LINE)
    for x in range(40, W, 180):
        d.arc(s(x, 610, x + 70, 630), 200, 340, fill=f(CREAM), width=LINE // 2)
    d.rectangle(s(-10, 640, W + 10, H + 10), fill=f(SOFT_GREEN), outline=INK, width=LINE)
    # Fruit trees between the doors
    fruits = [ORANGE, CORAL, SUN, ROSE]
    for k, x in enumerate(TREES):
        tree(d, x * W, 660, 70 + (k % 3) * 12, fruits[k % 4])
    # The softly glowing path the doors stand along
    glow(im, W / 2, PATH_Y * H, 1, BUTTER, 0)
    path = Image.new('RGBA', im.size, (255, 240, 196, 0))
    pd = ImageDraw.Draw(path)
    pd.rounded_rectangle(s(-40, PATH_Y * H - 34, W + 40, PATH_Y * H + 34), radius=34 * K, fill=(255, 240, 196, 255))
    im.alpha_composite(path.filter(ImageFilter.GaussianBlur(14 * K)))
    d = ImageDraw.Draw(im)
    d.rounded_rectangle(s(-40, PATH_Y * H - 22, W + 40, PATH_Y * H + 22), radius=22 * K, fill=f(STONE), outline=INK, width=LINE // 2)
    for x in range(30, W, 90):
        d.ellipse(s(x, PATH_Y * H - 8, x + 46, PATH_Y * H + 8), fill=f(CREAM), outline=(43, 43, 51, 90), width=K * 2)
    # Flowers along the front
    petals = [ROSE, BLUSH, CORAL, PURPLE]
    for k, x in enumerate(range(60, W, 140)):
        flower(d, x, 870 - (k % 2) * 12, 16, petals[k % 4])
    save(im, 'garden-path.webp', W, H, opaque=True)


def arch_points(cx, base, w, h, n=48):
    r = w / 2
    pts = [(cx - r, base), (cx - r, base - h + r)]
    for k in range(n + 1):
        a = math.pi + math.pi * k / n
        pts.append((cx + r * math.cos(a), base - h + r + r * math.sin(a)))
    pts.append((cx + r, base))
    return [(x * K, y * K) for x, y in pts]


def finale_arch():
    W, H = 600, 840
    im, d = canvas(W, H)
    glow(im, 300, 420, 300, BUTTER, 200)
    d = ImageDraw.Draw(im)
    d.polygon(arch_points(300, 820, 520, 760), fill=f(GOLD), outline=INK)
    d.line(arch_points(300, 820, 520, 760) + [arch_points(300, 820, 520, 760)[0]], fill=INK, width=LINE)
    d.polygon(arch_points(300, 820, 440, 690), fill=f(CREAM), outline=INK)
    d.line(arch_points(300, 820, 440, 690) + [arch_points(300, 820, 440, 690)[0]], fill=INK, width=LINE)
    # Light inside the arch
    inner = Image.new('RGBA', im.size, (255, 246, 214, 0))
    ImageDraw.Draw(inner).polygon(arch_points(300, 800, 380, 630), fill=(255, 246, 214, 255))
    im.alpha_composite(inner.filter(ImageFilter.GaussianBlur(10 * K)))
    glow(im, 300, 470, 150, (255, 255, 240), 230)
    d = ImageDraw.Draw(im)
    star(d, 300, 95, 42, SUN)
    save(im, 'finale-arch.webp', W, H)


def star(d, cx, cy, r, colour):
    pts = []
    for k in range(10):
        a = -math.pi / 2 + k * math.pi / 5
        rr = r if k % 2 == 0 else r * 0.45
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    d.polygon([(x * K, y * K) for x, y in pts], fill=f(colour), outline=INK, width=LINE)


def symbol(name):
    W = H = 300
    im, d = canvas(W, H)
    c = 150
    if name == 'salah':  # a prayer mat
        d.rounded_rectangle(s(80, 40, 220, 260), radius=14 * K, fill=f(TEAL), outline=INK, width=LINE)
        d.polygon(arch_points(150, 200, 80, 120), fill=f(CREAM), outline=INK)
        d.line(arch_points(150, 200, 80, 120) + [arch_points(150, 200, 80, 120)[0]], fill=INK, width=LINE // 2)
        for y in (226, 244):
            d.line(s(90, y, 210, y), fill=f(GOLD), width=LINE)
    elif name == 'rayyan':  # a crescent
        circle(d, c, c, 105, BUTTER)
        d.ellipse(s(c - 40 - 92, c - 50 - 92, c - 40 + 92, c - 50 + 92), fill=(0, 0, 0, 0))
        d.arc(s(c - 40 - 92, c - 50 - 92, c - 40 + 92, c - 50 + 92), 0, 360, fill=INK, width=LINE)
        clean = Image.new('RGBA', im.size, (0, 0, 0, 0))
        ImageDraw.Draw(clean).ellipse(s(c - 112, c - 112, c + 112, c + 112), fill=(255, 255, 255, 255))
        im.putalpha(Image.composite(im.getchannel('A'), Image.new('L', im.size, 0), clean.getchannel('A')))
    elif name == 'sadaqah':  # a gift
        d.rectangle(s(60, 120, 240, 260), fill=f(ROSE), outline=INK, width=LINE)
        d.rectangle(s(50, 90, 250, 130), fill=f(CORAL), outline=INK, width=LINE)
        d.rectangle(s(135, 90, 165, 260), fill=f(GOLD), outline=INK, width=LINE // 2)
        d.ellipse(s(95, 50, 150, 95), fill=f(GOLD), outline=INK, width=LINE // 2)
        d.ellipse(s(150, 50, 205, 95), fill=f(GOLD), outline=INK, width=LINE // 2)
    elif name == 'jihad':  # a rising sun
        for k in range(9):
            a = math.pi + k * math.pi / 8
            d.line(s(c + 85 * math.cos(a), 200 + 85 * math.sin(a), c + 130 * math.cos(a), 200 + 130 * math.sin(a)), fill=INK, width=LINE)
        d.pieslice(s(c - 75, 125, c + 75, 275), 180, 360, fill=f(SUN), outline=INK, width=LINE)
        d.line(s(30, 200, 270, 200), fill=INK, width=LINE)
        d.rectangle(s(40, 204, 260, 240), fill=f(SOFT_GREEN))
    elif name == 'hajj':  # the Kaaba
        d.polygon(s(70, 110, 150, 80, 230, 110, 230, 250, 150, 270, 70, 250), fill=f(BLACK), outline=INK)
        d.line(s(70, 110, 150, 80, 230, 110, 230, 250, 150, 270, 70, 250, 70, 110), fill=INK, width=LINE)
        d.line(s(150, 110, 150, 270), fill=(80, 80, 90, 255), width=LINE // 2)
        d.polygon(s(70, 140, 150, 115, 230, 140, 230, 160, 150, 135, 70, 160), fill=f(GOLD))
        d.line(s(70, 110, 150, 140, 230, 110), fill=(80, 80, 90, 255), width=LINE // 2)
    elif name == 'kazimin':  # two hearts
        heart(d, 115, 165, 62, ROSE)
        heart(d, 190, 140, 52, BLUSH)
    elif name == 'ayman':  # a garden path, winding between little trees
        d.ellipse(s(20, 150, 280, 290), fill=f(SOFT_GREEN), outline=INK, width=LINE)
        for x, y, w in ((175, 265, 64), (120, 238, 54), (165, 212, 44), (128, 190, 36), (158, 172, 28)):
            d.ellipse(s(x - w / 2, y - w / 4, x + w / 2, y + w / 4), fill=f(STONE), outline=INK, width=LINE // 2)
        for x, r in ((62, 46), (238, 46)):
            d.rectangle(s(x - 7, 170, x + 7, 215), fill=f(BROWN), outline=INK, width=LINE // 2)
            circle(d, x, 140, r, LEAF)
            circle(d, x + 12, 130, 9, ORANGE, LINE // 3)
    elif name == 'dhikr':  # a tasbih
        for k in range(33):
            a = -math.pi / 2 + k * 2 * math.pi / 33
            circle(d, c + 95 * math.cos(a), 140 + 95 * math.sin(a), 12, TEAL if k % 11 else GOLD, LINE // 3)
        d.line(s(c, 235, c, 275), fill=f(GOLD), width=LINE)
        circle(d, c, 282, 12, GOLD, LINE // 3)
    save(im, f'symbols/{name}.webp', W, H)


def heart(d, cx, cy, r, colour):
    pts = []
    for k in range(60):
        t = k / 60 * 2 * math.pi
        x = 16 * math.sin(t) ** 3
        y = -(13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t))
        pts.append(((cx + x * r / 16) * K, (cy + y * r / 16) * K))
    d.polygon(pts, fill=f(colour), outline=INK)
    d.line(pts + [pts[0]], fill=INK, width=LINE)


def deed_star():
    im, d = canvas(200, 200)
    glow(im, 100, 100, 80, BUTTER, 170)
    d = ImageDraw.Draw(im)
    star(d, 100, 104, 78, SUN)
    save(im, 'deed-star.webp', 200, 200)


def question_mark(d, cx, cy, size, colour=NAVY):
    from PIL import ImageFont
    font = ImageFont.truetype('/System/Library/Fonts/Supplemental/Arial Rounded Bold.ttf', int(size * K))
    d.text((cx * K, cy * K), '?', font=font, fill=f(colour), anchor='mm', stroke_width=3 * K, stroke_fill=INK)


def quiz_gate():
    """The quiz gate, drawn as the book drew its gates (its doorway in the same box), with a "?" on its plaque"""
    import importlib.util
    spec = importlib.util.spec_from_file_location('book_gates', os.path.join(HERE, '../../books/gates-of-jannah/placeholders.py'))
    kit = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(kit)
    kit.ART = ART
    kit.GATES['quiz'] = ((88, 110, 196), (215, 200, 238))
    plain = kit.motif

    def motif(d, name, cx, cy, sc=1.0):
        if name == 'quiz':
            question_mark(d, cx, cy + 6 * sc, 150 * sc / 0.45 * 0.45 if sc < 1 else 260 * sc)
        else:
            plain(d, name, cx, cy, sc)
    kit.motif = motif
    kit.gate_page('quiz', False)
    kit.gate_page('quiz', True)


def quiz_symbol():
    im, d = canvas(300, 300)
    circle(d, 150, 150, 120, BUTTER)
    question_mark(d, 150, 156, 190)
    save(im, 'symbols/quiz.webp', 300, 300)


def drop(d, cx, cy, r, colour=WATER_DEEP):
    d.polygon(s(cx, cy - r * 1.7, cx - r * 0.86, cy - r * 0.2, cx + r * 0.86, cy - r * 0.2), fill=f(colour))
    d.ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=f(colour))
    d.line(s(cx - r * 0.86, cy - r * 0.35, cx, cy - r * 1.7, cx + r * 0.86, cy - r * 0.35), fill=INK, width=LINE // 2)
    d.arc(s(cx - r, cy - r, cx + r, cy + r), 330, 210, fill=INK, width=LINE // 2)


def poly(d, pts, colour, width=LINE):
    d.polygon([(x * K, y * K) for x, y in pts], fill=f(colour))
    d.line([(x * K, y * K) for x, y in pts + [pts[0]]], fill=INK, width=width, joint='curve')


def blob(cx, cy, rx, ry, n=48, wobble=None):
    return [(cx + rx * math.cos(2 * math.pi * k / n) * (wobble(k / n) if wobble else 1), cy + ry * math.sin(2 * math.pi * k / n)) for k in range(n)]


def wudu(step):
    """A wudu step: just the part being washed, in a simple outline, with water"""
    W = H = 400
    im, d = canvas(W, H)
    if step == 'intention':  # a heart, glowing, for the intention made in the heart
        glow(im, 200, 205, 100, BUTTER, 200)
        d = ImageDraw.Draw(im)
        pts = []
        for k in range(80):
            t = k / 80 * 2 * math.pi
            pts.append((200 + 7.5 * 16 * math.sin(t) ** 3, 200 - 7.5 * (13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t))))
        poly(d, pts, ROSE)
        for x, y, r in ((300, 90, 20), (90, 110, 14), (320, 300, 12)):
            d.polygon(s(x, y - r * 2, x + r * 0.5, y - r * 0.5, x + r * 2, y, x + r * 0.5, y + r * 0.5, x, y + r * 2, x - r * 0.5, y + r * 0.5, x - r * 2, y, x - r * 0.5, y - r * 0.5), fill=f(SUN), outline=INK)
    elif step == 'hands':  # an open hand, palm up, with water falling on it
        poly(d, [(120, 330), (110, 230), (130, 215), (290, 215), (300, 235), (290, 330), (260, 360), (150, 360)], SKIN)
        for x, top in ((140, 120), (180, 100), (220, 104), (258, 126)):
            d.rounded_rectangle(s(x - 18, top, x + 18, 236), radius=18 * K, fill=f(SKIN), outline=INK, width=LINE)
        d.rectangle(s(124, 214, 296, 246), fill=f(SKIN))
        poly(d, [(296, 270), (350, 220), (372, 236), (330, 300), (296, 316)], SKIN)
        for x, y in ((170, 60), (230, 40), (290, 70)):
            drop(d, x, y, 14)
    elif step == 'mouth':  # lips, with a little water
        upper = [(90, 220), (140, 180), (180, 172), (200, 186), (220, 172), (260, 180), (310, 220), (200, 226)]
        lower = [(90, 220), (200, 226), (310, 220), (270, 268), (200, 286), (130, 268)]
        poly(d, upper, LIP)
        poly(d, lower, (238, 140, 150))
        for x, y in ((150, 110), (205, 90), (260, 112)):
            drop(d, x, y, 13)
    elif step == 'nose':  # a nose, from the side, with a little water
        poly(d, [(170, 60), (205, 60), (220, 170), (290, 270), (280, 300), (240, 312), (210, 300), (180, 306), (160, 290)], SKIN)
        d.arc(s(196, 270, 244, 312), 180, 320, fill=INK, width=LINE // 2)
        for x, y in ((310, 180), (330, 230)):
            drop(d, x, y, 13)
    elif step == 'face':  # a face, round, with no features, and water splashing
        poly(d, blob(200, 210, 110, 140), SKIN)
        for side in (-1, 1):
            d.ellipse(s(200 + side * 112 - 18, 190, 200 + side * 112 + 18, 250), fill=f(SKIN), outline=INK, width=LINE)
        d.chord(s(90, 64, 310, 220), 180, 360, fill=f(HAIR), outline=INK, width=LINE)
        for x, y in ((60, 120), (340, 130), (70, 300), (330, 310)):
            drop(d, x, y, 14)
    elif step == 'arms':  # a forearm lying across, from the round elbow to the hand, with water running along it
        # The forearm, wider at the elbow, narrower at the wrist
        elbow = [(86 + 42 * math.cos(math.radians(a)), 238 + 42 * math.sin(math.radians(a))) for a in range(90, 271, 10)]
        poly(d, elbow + [(262, 214), (262, 262)], SKIN)
        # The hand, closed softly, with its thumb on top
        d.rounded_rectangle(s(250, 204, 346, 272), radius=30 * K, fill=f(SKIN), outline=INK, width=LINE)
        d.ellipse(s(262, 176, 318, 222), fill=f(SKIN), outline=INK, width=LINE)
        d.rectangle(s(252, 214, 300, 262), fill=f(SKIN))
        for y in (222, 238, 254):
            d.line(s(318, y, 340, y), fill=INK, width=LINE // 2)
        d.line(s(262, 216, 262, 262), fill=INK, width=LINE // 2)
        # Water poured over it, running from the hand to the elbow
        for x, y in ((300, 120), (230, 140), (160, 130), (100, 150)):
            drop(d, x, y, 13)
        for x0 in (120, 190):
            d.arc(s(x0, 280, x0 + 60, 320), 20, 160, fill=f(WATER_DEEP), width=LINE)
    elif step == 'head':  # the top of a head with its ears, wiped with wet hands' worth of water (lines)
        poly(d, blob(200, 240, 120, 120), SKIN)
        d.chord(s(76, 116, 324, 330), 180, 360, fill=f(HAIR), outline=INK, width=LINE)
        for side in (-1, 1):
            d.ellipse(s(200 + side * 122 - 22, 210, 200 + side * 122 + 22, 280), fill=f(SKIN), outline=INK, width=LINE)
            d.arc(s(200 + side * 122 - 12, 222, 200 + side * 122 + 12, 268), 90 if side > 0 else 270, 270 if side > 0 else 90, fill=INK, width=LINE // 2)
        for y in (150, 180):
            d.arc(s(120, y - 40, 280, y + 40), 200, 340, fill=f(WATER_DEEP), width=LINE)
        d.rectangle(s(70, 300, 330, 400), fill=(0, 0, 0, 0))
    elif step == 'feet':  # a foot, from the side, up to the ankle, with water
        poly(d, [(140, 120), (200, 120), (205, 250), (290, 280), (340, 300), (345, 330), (120, 335), (110, 290), (130, 250)], SKIN)
        for x in (300, 322, 340):
            d.ellipse(s(x - 12, 296, x + 12, 320), fill=f(SKIN), outline=INK, width=LINE // 2)
        for x, y in ((240, 200), (300, 230), (90, 220)):
            drop(d, x, y, 13)
    save(im, f'wudu/{step}.webp', W, H)


if __name__ == '__main__':
    garden_path()
    finale_arch()
    for g in ('salah', 'rayyan', 'sadaqah', 'jihad', 'hajj', 'kazimin', 'ayman', 'dhikr'):
        symbol(g)
    deed_star()
    quiz_gate()
    quiz_symbol()
    for step in ('intention', 'hands', 'mouth', 'nose', 'face', 'arms', 'head', 'feet'):
        wudu(step)
    print('drew the placeholders in', ART)
