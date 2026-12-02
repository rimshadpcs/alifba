"""Softer placeholders for the elephant clock's elephant and bird (run from placeholders.py, after the rest).

Drawn three times larger and scaled down, so the edges are smooth. The elephant clock has no human figures on it.
"""

SS = 3
ELE = (176, 182, 200, 255)
ELE_DARK = (140, 146, 168, 255)
CLOTH = (196, 64, 72, 255)
TRIM = (240, 196, 80, 255)
BIRD = (90, 170, 220, 255)
BIRD_DARK = (60, 130, 185, 255)


def smooth(name, w, h, draw):
    big = Image.new('RGBA', (w * SS, h * SS), (0, 0, 0, 0))
    draw(ImageDraw.Draw(big), SS)
    big.resize((w, h), Image.LANCZOS).save(os.path.join(ART, name + '.webp'), 'WEBP', quality=90)
    return big.resize((w, h), Image.LANCZOS)


def elephant(d, s, ox=0, oy=0, k=1.0):
    def P(x, y):
        return (ox + x * k) * s, (oy + y * k) * s

    def E(x0, y0, x1, y1, **kw):
        d.ellipse([*P(x0, y0), *P(x1, y1)], **kw)
    lw = int(7 * s * k)
    # Legs (behind the body), round feet
    for x in (130, 205, 330, 405):
        d.rounded_rectangle([*P(x, 250), *P(x + 62, 395)], radius=int(26 * s * k), fill=ELE_DARK if x in (205, 405) else ELE, outline=INK, width=lw)
        E(x + 6, 375, x + 56, 395, fill=(235, 230, 220, 255))
    # Body
    E(90, 120, 470, 320, fill=ELE, outline=INK, width=lw)
    # Saddle cloth with a gold trim and a little pattern
    d.chord([*P(200, 90), *P(400, 300)], 180, 360, fill=CLOTH, outline=INK, width=lw)
    d.line([P(205, 195), P(395, 195)], fill=TRIM, width=int(10 * s * k))
    for x in range(225, 390, 34):
        E(x - 8, 150, x + 8, 166, fill=TRIM)
    # Tail
    d.line([P(95, 200), P(62, 250)], fill=INK, width=int(6 * s * k))
    E(52, 244, 72, 266, fill=INK)
    # Head, big soft ear, curled trunk
    E(420, 90, 560, 240, fill=ELE, outline=INK, width=lw)
    E(372, 100, 470, 230, fill=ELE_DARK, outline=INK, width=lw)
    E(392, 122, 452, 208, fill=(236, 190, 196, 255))
    # A trunk that curls up at the end: an ink stroke under a grey one, so it has an outline
    pts = [P(536, 196), P(556, 236), P(566, 276), P(560, 306), P(544, 318), P(530, 310)]
    d.line(pts, fill=INK, width=int(40 * s * k), joint='curve')
    d.line(pts, fill=ELE, width=int(28 * s * k), joint='curve')
    for q in pts:
        r = 14 * s * k
        d.ellipse([q[0] - r, q[1] - r, q[0] + r, q[1] + r], fill=ELE)
    d.ellipse([*P(518, 296), *P(542, 322)], fill=ELE, outline=INK, width=int(5 * s * k))
    # Tusk, a friendly eye and a rosy cheek
    d.polygon([P(500, 212), P(540, 236), P(506, 230)], fill=(250, 246, 236, 255), outline=INK)
    E(492, 136, 514, 162, fill=INK)
    E(498, 140, 505, 148, fill=(255, 255, 255, 255))
    E(470, 172, 502, 192, fill=(240, 150, 160, 170))


def elephant_base(d, s):
    elephant(d, s, ox=10, oy=10)


def bird(d, s):
    def E(x0, y0, x1, y1, **kw):
        d.ellipse([x0 * s, y0 * s, x1 * s, y1 * s], **kw)
    lw = 6 * s
    # Tail feathers, body, wing, head, beak, eye, cheek, little feet
    d.polygon([(30 * s, 120 * s), (75 * s, 95 * s), (80 * s, 145 * s)], fill=BIRD_DARK, outline=INK)
    E(60, 70, 190, 180, fill=BIRD, outline=INK, width=lw)
    E(85, 105, 160, 160, fill=BIRD_DARK, outline=INK, width=4 * s)
    E(150, 40, 230, 120, fill=BIRD, outline=INK, width=lw)
    d.polygon([(226 * s, 76 * s), (256 * s, 86 * s), (226 * s, 96 * s)], fill=TRIM, outline=INK)
    E(194, 64, 212, 84, fill=INK)
    E(199, 67, 205, 73, fill=(255, 255, 255, 255))
    E(176, 88, 200, 102, fill=(240, 150, 160, 170))
    for x in (110, 140):
        d.line([(x * s, 178 * s), (x * s, 200 * s)], fill=INK, width=5 * s)


smooth('elephant', 600, 420, elephant_base)
smooth('clock_bird', 260, 220, bird)


# The clock tower building, with the softer elephant under it (no human figures)
def clock_building(d, s):
    elephant(d, s, ox=10, oy=318, k=0.94)
    d.rounded_rectangle([230 * s, 60 * s, 370 * s, 420 * s], radius=10 * s, fill=(200, 80, 70, 255), outline=INK, width=6 * s)
    d.ellipse([245 * s, 120 * s, 355 * s, 230 * s], fill=CREAM, outline=INK, width=5 * s)
    d.line([(300 * s, 175 * s), (300 * s, 135 * s)], fill=INK, width=5 * s)
    d.line([(300 * s, 175 * s), (330 * s, 175 * s)], fill=INK, width=5 * s)
    d.chord([215 * s, 20 * s, 385 * s, 110 * s], 180, 360, fill=TRIM, outline=INK, width=5 * s)
    bird_small = Image.new('RGBA', (260 * s, 220 * s), (0, 0, 0, 0))
    bird(ImageDraw.Draw(bird_small), s)
    return bird_small


big = Image.new('RGBA', (600 * SS, 700 * SS), (0, 0, 0, 0))
bs = clock_building(ImageDraw.Draw(big), SS)
bs = bs.resize((bs.width * 2 // 5, bs.height * 2 // 5), Image.LANCZOS)
big.alpha_composite(bs, (300 * SS - bs.width // 2, -10 * SS))
big.resize((600, 700), Image.LANCZOS).save(os.path.join(ART, 'building_clock_tower.webp'), 'WEBP', quality=90)
