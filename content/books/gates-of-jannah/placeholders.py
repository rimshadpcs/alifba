# Draws clean placeholder pictures for "Gates of Jannah" into art/, until the real art arrives. Flat pastel shapes
# with the app's dark outline, following the art rules in docs/activities-style-guide.md (Bookshelf): no people,
# faces or hands; Jannah only through doors, light, gardens, rivers and fruit trees; each gate behind its door has its
# own calm theme; the wudu step icons are water drops and objects only.
#
#   /usr/bin/python3 placeholders.py        (needs Pillow with WebP)
#
# Sizes: the cover 900 x 1200; every page picture 1200 x 1200; the pop-up parts 1200 x 1200 on a clear background,
# drawn to sit exactly over their page's picture; the wudu icons 400 x 400 on a clear background.
import math
import os

from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
K = 2  # drawn at twice the size, then made smaller, for smooth edges
INK = (43, 43, 51, 255)
LINE = 7 * K

SKY, SKY_DEEP, MINT, SOFT_GREEN, LEAF, FOREST = (191, 221, 242), (91, 168, 224), (201, 235, 216), (184, 221, 160), (111, 180, 90), (62, 142, 79)
CREAM, BUTTER, SUN, PEACH, ROSE, BLUSH = (251, 243, 227), (248, 227, 160), (242, 199, 68), (248, 209, 176), (232, 122, 144), (246, 198, 207)
LAVENDER, PURPLE, NAVY, BROWN, CHOC, GOLD, CORAL, TEAL = (215, 200, 238), (155, 127, 209), (58, 91, 160), (166, 113, 75), (110, 74, 51), (232, 179, 58), (242, 140, 122), (63, 175, 166)
STONE = (236, 226, 206)


def canvas(w, h, bg=None):
    im = Image.new('RGBA', (w * K, h * K), bg + (255,) if bg else (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def save(im, name, w, h):
    path = os.path.join(ART, name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.resize((w, h), Image.LANCZOS).save(path, 'WEBP', quality=88, method=6)


def s(*v):
    return [x * K for x in v]


def vgrad(d, box, top, bottom):
    x0, y0, x1, y1 = box
    for y in range(int(y0 * K), int(y1 * K)):
        t = (y - y0 * K) / max((y1 - y0) * K, 1)
        c = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3))
        d.line([(x0 * K, y), (x1 * K, y)], fill=c + (255,))


def arch_poly(cx, base, w, h, n=40):
    """An arched doorway: straight sides and a round top"""
    r = w / 2
    pts = [(cx - r, base), (cx - r, base - h + r)]
    for k in range(n + 1):
        a = math.pi + math.pi * k / n
        pts.append((cx + r * math.cos(a), base - h + r + r * math.sin(a)))
    pts += [(cx + r, base)]
    return [(x * K, y * K) for x, y in pts]


def hills(d, w, h, top, colour, amp=40, phase=0.0):
    pts = [(0, h * K)]
    for x in range(0, w + 1, 10):
        pts.append((x * K, (top + amp * math.sin(x / w * math.pi * 2 + phase)) * K))
    pts.append((w * K, h * K))
    d.polygon(pts, fill=colour + (255,), outline=INK, width=LINE)


def tree(d, x, base, r, fruit=ORANGE if False else (242, 154, 85)):
    d.rectangle(s(x - 14, base - r * 1.2, x + 14, base), fill=BROWN + (255,), outline=INK, width=LINE)
    for dx, dy, rr in ((-0.5, -1.3, 0.7), (0.5, -1.3, 0.7), (0, -1.8, 0.8)):
        d.ellipse(s(x + dx * r - rr * r, base + dy * r - rr * r, x + dx * r + rr * r, base + dy * r + rr * r), fill=LEAF + (255,), outline=INK, width=LINE)
    for dx, dy in ((-0.6, -1.2), (0.3, -1.6), (0.7, -1.1), (-0.1, -2.1)):
        d.ellipse(s(x + dx * r - 12, base + dy * r - 12, x + dx * r + 12, base + dy * r + 12), fill=fruit + (255,), outline=INK, width=LINE // 2)


def river(d, w, h, y0):
    pts_l, pts_r = [], []
    for k in range(0, 21):
        t = k / 20
        y = y0 + (h - y0) * t
        x = w * 0.5 + math.sin(t * 3) * 120
        half = 30 + 160 * t * t
        pts_l.append(((x - half) * K, y * K))
        pts_r.append(((x + half) * K, y * K))
    d.polygon(pts_l + pts_r[::-1], fill=SKY + (255,), outline=INK, width=LINE)


def glow(im, cx, cy, r, colour=BUTTER, strength=200):
    g = Image.new('RGBA', im.size, (0, 0, 0, 0))
    gd = ImageDraw.Draw(g)
    gd.ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=colour + (strength,))
    g = g.filter(ImageFilter.GaussianBlur(r * K * 0.35))
    im.alpha_composite(g)


def star(d, cx, cy, r, colour=SUN):
    pts = []
    for k in range(10):
        rr = r if k % 2 == 0 else r * 0.45
        a = -math.pi / 2 + k * math.pi / 5
        pts.append(((cx + rr * math.cos(a)) * K, (cy + rr * math.sin(a)) * K))
    d.polygon(pts, fill=colour + (255,), outline=INK, width=LINE // 2)


# ---- the themes behind each gate ----

def motif(d, name, cx, cy, sc=1.0):
    """The gate's own calm theme, drawn small around (cx, cy)"""
    def S(*v):
        return [cx * K + x * K * sc if i % 2 == 0 else cy * K + x * K * sc for i, x in enumerate(v)]
    if name == 'salah':  # a prayer mat with its arch
        d.rectangle(S(-90, -130, 90, 130), fill=ROSE + (255,), outline=INK, width=LINE)
        d.rectangle(S(-66, -106, 66, 106), fill=BLUSH + (255,), outline=INK, width=LINE // 2)
        d.polygon(arch_poly_scaled(cx, cy + 40 * sc, 70 * sc, 110 * sc), fill=PEACH + (255,), outline=INK, width=LINE // 2)
    elif name == 'rayyan':  # a crescent and dates
        d.ellipse(S(-80, -150, 40, -30), fill=BUTTER + (255,), outline=INK, width=LINE)
        d.ellipse(S(-48, -168, 64, -56), fill=(255, 241, 199, 255))
        d.ellipse(S(-120, 30, 120, 90), fill=CREAM + (255,), outline=INK, width=LINE)
        for dx in (-60, 0, 60):
            d.ellipse(S(dx - 26, 10, dx + 26, 60), fill=CHOC + (255,), outline=INK, width=LINE // 2)
    elif name == 'sadaqah':  # a gift
        d.rectangle(S(-100, -40, 100, 110), fill=ROSE + (255,), outline=INK, width=LINE)
        d.rectangle(S(-112, -80, 112, -40), fill=CORAL + (255,), outline=INK, width=LINE)
        d.rectangle(S(-18, -80, 18, 110), fill=SUN + (255,), outline=INK, width=LINE // 2)
        d.ellipse(S(-70, -130, -6, -80), fill=SUN + (255,), outline=INK, width=LINE // 2)
        d.ellipse(S(6, -130, 70, -80), fill=SUN + (255,), outline=INK, width=LINE // 2)
    elif name == 'jihad':  # a mountain climbed, with a star at its top
        d.polygon(S(-150, 110, 0, -110, 150, 110), fill=LAVENDER + (255,), outline=INK, width=LINE)
        d.line(S(-60, 110, -10, 40, 30, 0, 0, -60), fill=CREAM + (255,), width=LINE * 2)
        star(d, cx, cy - 150 * sc, 34 * sc)
    elif name == 'hajj':  # the Kaaba
        d.polygon(S(-110, -60, 30, -90, 120, -60, 120, 100, 30, 130, -110, 100), fill=(31, 31, 36, 255), outline=INK, width=LINE)
        d.line(S(30, -90, 30, 130), fill=INK, width=LINE // 2)
        d.polygon(S(-110, -30, 30, -56, 120, -30, 120, -10, 30, -36, -110, -10), fill=GOLD + (255,))
    elif name == 'kazimin':  # a calm heart with a leaf
        d.ellipse(S(-100, -90, 0, 10), fill=BLUSH + (255,), outline=INK, width=LINE)
        d.ellipse(S(0, -90, 100, 10), fill=BLUSH + (255,), outline=INK, width=LINE)
        d.polygon(S(-96, -24, 0, 110, 96, -24), fill=BLUSH + (255,))
        d.line(S(-96, -24, 0, 110, 96, -24), fill=INK, width=LINE)
        d.ellipse(S(40, -150, 120, -110), fill=LEAF + (255,), outline=INK, width=LINE // 2)
    elif name == 'ayman':  # a bright star with its rays
        for k in range(12):
            a = k * math.pi / 6
            d.line(S(math.cos(a) * 110, math.sin(a) * 110, math.cos(a) * 160, math.sin(a) * 160), fill=SUN + (255,), width=LINE)
        star(d, cx, cy, 95 * sc)
    elif name == 'dhikr':  # prayer beads
        for k in range(33):
            a = k * 2 * math.pi / 33
            x, y = math.cos(a) * 100, math.sin(a) * 100
            d.ellipse(S(x - 13, y - 13, x + 13, y + 13), fill=TEAL + (255,), outline=INK, width=LINE // 3)
        d.polygon(S(-20, 100, 20, 100, 10, 170, -10, 170), fill=SUN + (255,), outline=INK, width=LINE // 2)


def arch_poly_scaled(cx, base, w, h):
    return arch_poly(cx, base, w, h)


GATES = {
    'salah': (SKY_DEEP, ROSE), 'rayyan': (TEAL, BUTTER), 'sadaqah': (CORAL, PEACH), 'jihad': (PURPLE, LAVENDER),
    'hajj': (BROWN, SAND := (227, 201, 160)), 'kazimin': (ROSE, BLUSH), 'ayman': (GOLD, BUTTER), 'dhikr': (FOREST, MINT),
}


def door(d, cx, base, w, h, colour, closed=True):
    """A gate: its stone frame, and the door, closed, with two panels and a ring handle"""
    d.polygon(arch_poly(cx, base, w + 70, h + 50), fill=STONE + (255,), outline=INK, width=LINE)
    if closed:
        d.polygon(arch_poly(cx, base, w, h), fill=colour + (255,), outline=INK, width=LINE)
        d.line(s(cx, base - h + 10, cx, base), fill=INK, width=LINE // 2)
        for side in (-1, 1):
            d.rounded_rectangle(s(cx + side * w * 0.08 if side > 0 else cx - w * 0.4, base - h * 0.62, cx + w * 0.4 if side > 0 else cx - w * 0.08, base - h * 0.12), radius=12 * K, outline=INK, width=LINE // 2)
            d.ellipse(s(cx + side * 22 - 12, base - h * 0.42 - 12, cx + side * 22 + 12, base - h * 0.42 + 12), outline=INK, width=LINE // 2)


def open_scene(im, d, cx, base, w, h, gate):
    """Behind an open door: warm light over a little garden with a river, and the gate's theme"""
    mask = Image.new('L', im.size, 0)
    ImageDraw.Draw(mask).polygon(arch_poly(cx, base, w, h), fill=255)
    scene = Image.new('RGBA', im.size, (0, 0, 0, 0))
    sd = ImageDraw.Draw(scene)
    vgrad(sd, (cx - w, base - h, cx + w, base), (255, 244, 205), (250, 214, 160))
    glow(scene, cx, base - h * 0.62, w * 0.45, (255, 255, 235), 255)
    sd.ellipse(s(cx - w * 0.9, base - h * 0.32, cx + w * 0.9, base + h * 0.3), fill=SOFT_GREEN + (255,), outline=INK, width=LINE)
    sd.polygon(s(cx - 30, base - h * 0.30, cx + 30, base - h * 0.30, cx + w * 0.3, base, cx - w * 0.3, base), fill=SKY + (255,), outline=INK, width=LINE // 2)
    motif(sd, gate, cx, base - h * 0.55, sc=w / 520)
    im.paste(scene, (0, 0), mask)
    d.polygon(arch_poly(cx, base, w, h), outline=INK, width=LINE)
    # The door, swung open against the frame
    d.polygon(s(cx + w / 2, base - h, cx + w / 2 + w * 0.22, base - h * 0.92, cx + w / 2 + w * 0.22, base + 18, cx + w / 2, base), fill=GATES[gate][0] + (255,), outline=INK, width=LINE)


def gate_page(gate, opened):
    W = H = 1200
    im, d = canvas(W, H, (0, 0, 0))
    vgrad(d, (0, 0, W, H), (214, 234, 248), SKY)
    for cx_, cy_, rr in ((220, 180, 60), (980, 140, 46)):
        d.ellipse(s(cx_ - rr * 1.6, cy_ - rr, cx_ + rr * 1.6, cy_ + rr * 0.6), fill=CREAM + (255,), outline=INK, width=LINE)
    hills(d, W, H, 980, SOFT_GREEN, amp=20)
    glow(im, 600, 560, 420, GATES[gate][1], 150)
    d = ImageDraw.Draw(im)
    door(d, 600, 1000, 460, 700, GATES[gate][0], closed=not opened)
    if opened:
        open_scene(im, d, 600, 1000, 460, 700, gate)
        d = ImageDraw.Draw(im)
    else:
        # The gate's theme on a round plaque over the door
        d.ellipse(s(520, 160, 680, 320), fill=CREAM + (255,), outline=INK, width=LINE)
        motif(d, gate, 600, 240, sc=0.45)
    for x in (140, 1060):
        d.ellipse(s(x - 60, 940, x + 60, 1020), fill=LEAF + (255,), outline=INK, width=LINE)
    save(im.convert('RGB'), f'gate-{gate}{"-open" if opened else ""}.webp', W, H)


def row_of_doors(d, y, n=8, x0=110, x1=1090, w=96, h=150, closed=True, im=None):
    step = (x1 - x0) / (n - 1)
    for k, gate in enumerate(GATES):
        cx = x0 + k * step
        if im is not None and not closed:
            glow(im, cx, y - h * 0.5, w, (255, 246, 205), 230)
            d = ImageDraw.Draw(im)
        d.polygon(arch_poly(cx, y, w + 24, h + 18), fill=STONE + (255,), outline=INK, width=LINE // 2)
        if closed:
            d.polygon(arch_poly(cx, y, w, h), fill=GATES[gate][0] + (255,), outline=INK, width=LINE // 2)
        else:
            d.polygon(arch_poly(cx, y, w, h), fill=(255, 241, 199, 255), outline=INK, width=LINE // 2)
    return d


def landscape(im, d, W, H):
    vgrad(d, (0, 0, W, H), (214, 234, 248), SKY)
    for cx_, cy_, rr in ((240, 170, 60), (900, 120, 50)):
        d.ellipse(s(cx_ - rr * 1.6, cy_ - rr, cx_ + rr * 1.6, cy_ + rr * 0.6), fill=CREAM + (255,), outline=INK, width=LINE)
    hills(d, W, H, 640, MINT, amp=30)
    hills(d, W, H, 820, SOFT_GREEN, amp=26, phase=1.4)
    river(d, W, H, 820)
    for x, base, r in ((160, 1090, 90), (1050, 1080, 84), (330, 900, 56), (880, 900, 56)):
        tree(d, x, base, r)


def intro():
    W = H = 1200
    im, d = canvas(W, H, (0, 0, 0))
    landscape(im, d, W, H)
    glow(im, 600, 560, 520, (255, 246, 205), 160)
    save(im.convert('RGB'), 'intro.webp', W, H)
    # Its pop-up parts: the row of eight gates on the far hill, and sparkles
    part, pd = canvas(W, H)
    row_of_doors(pd, 640, closed=True)
    save(part, 'parts/gates_row.webp', W, H)
    part, pd = canvas(W, H)
    for x, y, r in ((180, 420, 26), (420, 330, 20), (700, 380, 30), (980, 300, 22), (1080, 480, 18), (300, 520, 16), (860, 520, 18)):
        star(pd, x, y, r, (255, 241, 160))
    save(part, 'parts/sparkles.webp', W, H)


def abu_bakr():
    """No people: the eight gates in a calm arc under a soft sky"""
    W = H = 1200
    im, d = canvas(W, H, (0, 0, 0))
    vgrad(d, (0, 0, W, H), (232, 222, 246), (250, 222, 200))
    hills(d, W, H, 900, SOFT_GREEN, amp=20)
    d = ImageDraw.Draw(im)
    for k, gate in enumerate(GATES):
        a = math.pi * (0.15 + 0.7 * k / 7)
        cx, base = 600 - math.cos(a) * 470, 900 - math.sin(a) * 260
        d.polygon(arch_poly(cx, base, 116, 180), fill=STONE + (255,), outline=INK, width=LINE // 2)
        d.polygon(arch_poly(cx, base, 90, 154), fill=GATES[gate][0] + (255,), outline=INK, width=LINE // 2)
    save(im.convert('RGB'), 'abu-bakr.webp', W, H)
    # Its pop-up part: a golden glow round every gate
    part, pd = canvas(W, H)
    for k in range(8):
        a = math.pi * (0.15 + 0.7 * k / 7)
        cx, base = 600 - math.cos(a) * 470, 900 - math.sin(a) * 260
        glow(part, cx, base - 90, 120, (255, 220, 120), 220)
    save(part, 'parts/gates_glow.webp', W, H)


def all_gates(opened):
    W = H = 1200
    im, d = canvas(W, H, (0, 0, 0))
    vgrad(d, (0, 0, W, H), (214, 234, 248), SKY)
    hills(d, W, H, 980, SOFT_GREEN, amp=16)
    d = ImageDraw.Draw(im)
    for row, y in enumerate((520, 940)):
        for k in range(4):
            gate = list(GATES)[row * 4 + k]
            cx = 180 + k * 280
            if opened:
                glow(im, cx, y - 160, 170, (255, 246, 205), 230)
                d = ImageDraw.Draw(im)
            d.polygon(arch_poly(cx, y, 220, 340), fill=STONE + (255,), outline=INK, width=LINE)
            d.polygon(arch_poly(cx, y, 170, 300), fill=((255, 241, 199) if opened else GATES[gate][0]) + (255,), outline=INK, width=LINE)
            if opened:
                motif(d, gate, cx, y - 140, sc=0.4)
    save(im.convert('RGB'), f'all-gates{"-open" if opened else ""}.webp', W, H)


def cover():
    W, H = 900, 1200
    im, d = canvas(W, H, (0, 0, 0))
    vgrad(d, (0, 0, W, H), (58, 91, 160), (108, 99, 201))
    glow(im, 450, 640, 380, (255, 230, 160), 200)
    d = ImageDraw.Draw(im)
    for x, y, r in ((120, 140, 22), (760, 180, 26), (200, 380, 16), (700, 420, 18), (450, 110, 14)):
        star(d, x, y, r, (255, 230, 140))
    d.polygon(arch_poly(450, 1020, 420, 600), fill=STONE + (255,), outline=INK, width=LINE)
    d.polygon(arch_poly(450, 1020, 340, 540), fill=GOLD + (255,), outline=INK, width=LINE)
    d.line(s(450, 500, 450, 1020), fill=INK, width=LINE // 2)
    for k in range(8):
        a = math.pi * (1.1 + 0.8 * k / 7)
        cx, cy = 450 + math.cos(a) * 330, 640 + math.sin(a) * 330
        d.polygon(arch_poly(cx, cy + 40, 56, 90), fill=list(GATES.values())[k][0] + (255,), outline=INK, width=LINE // 2)
    hills(d, W, H, 1060, SOFT_GREEN, amp=14)
    save(im.convert('RGB'), 'cover.webp', W, H)


# ---- the wudu step icons: water drops and things, never hands or faces ----

def drop(d, cx, cy, r, colour=SKY_DEEP):
    d.polygon(s(cx, cy - r * 1.6, cx - r * 0.86, cy - r * 0.2, cx + r * 0.86, cy - r * 0.2), fill=colour + (255,))
    d.ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=colour + (255,))
    d.line(s(cx - r * 0.86, cy - r * 0.35, cx, cy - r * 1.6, cx + r * 0.86, cy - r * 0.35), fill=INK, width=LINE // 2)
    d.arc(s(cx - r, cy - r, cx + r, cy + r), 330, 210, fill=INK, width=LINE // 2)


def wudu_icon(step):
    W = H = 400
    im, d = canvas(W, H)
    if step == 'intention':  # a heart with a sparkle
        d.ellipse(s(90, 110, 210, 230), fill=BLUSH + (255,), outline=INK, width=LINE)
        d.ellipse(s(190, 110, 310, 230), fill=BLUSH + (255,), outline=INK, width=LINE)
        d.polygon(s(96, 190, 200, 320, 304, 190), fill=BLUSH + (255,))
        d.line(s(96, 190, 200, 320, 304, 190), fill=INK, width=LINE)
        star(d, 300, 100, 30)
    elif step == 'hands':  # a tap with drops
        d.rounded_rectangle(s(70, 90, 300, 150), radius=24 * K, fill=STONE + (255,), outline=INK, width=LINE)
        d.rounded_rectangle(s(250, 120, 300, 200), radius=18 * K, fill=STONE + (255,), outline=INK, width=LINE)
        d.ellipse(s(150, 50, 210, 100), fill=SKY_DEEP + (255,), outline=INK, width=LINE)
        for y in (250, 320):
            drop(d, 275, y, 22)
    elif step == 'mouth':  # a cup of water
        d.polygon(s(110, 120, 290, 120, 260, 330, 140, 330), fill=SKY + (255,), outline=INK, width=LINE)
        d.line(s(120, 180, 280, 180), fill=INK, width=LINE // 2)
        drop(d, 200, 70, 20)
    elif step == 'nose':  # three small drops
        for x, y, r in ((200, 140, 34), (130, 270, 28), (270, 270, 28)):
            drop(d, x, y, r)
    elif step == 'face':  # a splash of drops all round
        d.ellipse(s(120, 120, 280, 280), fill=SKY + (255,), outline=INK, width=LINE)
        for k in range(6):
            a = k * math.pi / 3
            drop(d, 200 + math.cos(a) * 130, 210 + math.sin(a) * 130, 16)
    elif step == 'arms':  # a jug pouring
        d.polygon(s(80, 140, 200, 140, 220, 320, 60, 320), fill=PEACH + (255,), outline=INK, width=LINE)
        d.polygon(s(200, 150, 270, 120, 280, 140, 210, 180), fill=PEACH + (255,), outline=INK, width=LINE)
        d.line(s(280, 135, 300, 220, 310, 330), fill=SKY_DEEP + (255,), width=LINE * 2)
    elif step == 'head':  # a soft wave of drops passing over
        d.arc(s(70, 120, 330, 380), 200, 340, fill=SKY_DEEP + (255,), width=LINE * 2)
        for x, y in ((110, 190), (200, 150), (290, 190)):
            drop(d, x, y, 18)
    elif step == 'feet':  # a basin with ripples
        d.ellipse(s(60, 200, 340, 330), fill=SKY + (255,), outline=INK, width=LINE)
        d.ellipse(s(110, 230, 290, 300), outline=INK, width=LINE // 2)
        drop(d, 200, 120, 28)
    save(im, f'wudu/{step}.webp', W, H)


def badge():
    """The book's badge, "Gate opener": a gold seal with a scalloped edge, a golden arched gate in its middle and eight
    little stars round it, on a clear background (512 x 512, PNG, beside the other stamps)"""
    W = H = 512
    im, d = canvas(W, H)
    pts = []
    for k in range(64):
        a = k * math.pi / 32
        r = 236 if k % 2 == 0 else 218
        pts.append(((256 + r * math.cos(a)) * K, (256 + r * math.sin(a)) * K))
    d.polygon(pts, fill=GOLD + (255,), outline=INK, width=LINE)
    d.ellipse(s(66, 66, 446, 446), fill=CREAM + (255,), outline=INK, width=LINE)
    d.ellipse(s(110, 110, 402, 402), fill=(255, 241, 199, 255))
    d.polygon(arch_poly(256, 370, 190, 250), fill=STONE + (255,), outline=INK, width=LINE)
    d.polygon(arch_poly(256, 370, 150, 220), fill=SUN + (255,), outline=INK, width=LINE)
    d.line(s(256, 150, 256, 370), fill=INK, width=LINE // 2)
    for k in range(8):
        a = -math.pi / 2 + k * math.pi / 4
        star(d, 256 + math.cos(a) * 150, 256 + math.sin(a) * 150, 16, (255, 230, 140))
    out = os.path.join(HERE, '..', '..', 'stamps', 'book_jannah_gates.png')
    im.resize((W, H), Image.LANCZOS).save(out, 'PNG')


if __name__ == '__main__':
    # The badge is real art now (content/stamps/book_jannah_gates.png); badge() is kept only as the placeholder it was
    cover()
    intro()
    abu_bakr()
    for g in GATES:
        gate_page(g, False)
        gate_page(g, True)
    all_gates(False)
    all_gates(True)
    for step in ('intention', 'hands', 'mouth', 'nose', 'face', 'arms', 'head', 'feet'):
        wudu_icon(step)
    print('drew', sum(len(f) for _, _, f in os.walk(ART)), 'pictures')
